package com.example.data.util

import android.accounts.Account
import android.accounts.AccountManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.coroutines.resume

data class DriveUserInfo(
    val email: String,
    val displayName: String
)

data class DriveBackupFile(
    val id: String,
    val name: String,
    val sizeBytes: Long,
    val modifiedTime: String
)

data class DriveUploadResult(
    val uploadedFile: DriveBackupFile,
    val deletedOldCount: Int,
    val folderId: String
)

sealed interface DriveAuthState {
    data class Authorized(val accessToken: String) : DriveAuthState
    data class NeedsUserConsent(val pendingIntent: PendingIntent) : DriveAuthState
    data class Error(val message: String, val cause: Throwable? = null) : DriveAuthState
}

class GoogleDriveException(
    val httpStatus: Int,
    message: String
) : Exception(message)

object GoogleDriveBackupClient {
    const val DRIVE_OAUTH_CLIENT_ID =
        "231067972062-26okti5v0dsqtj6s12vdkt1co0mqmlk2.apps.googleusercontent.com"
    const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
    private const val DRIVE_FOLDER_NAME = "دفتر حسابي - النسخ الاحتياطية"
    private const val APP_PROP_KEY = "hesabApp"
    private const val APP_PROP_FOLDER_VALUE = "daftar_hesabi_folder"
    private const val APP_PROP_BACKUP_VALUE = "daftar_hesabi_backup"

    private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
    private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
    private const val DRIVE_ABOUT_URL = "https://www.googleapis.com/drive/v3/about"

    private val SAFE_DRIVE_ID_REGEX = Regex("^[A-Za-z0-9_-]{8,128}$")

    fun isValidDriveId(id: String?): Boolean =
        !id.isNullOrBlank() && SAFE_DRIVE_ID_REGEX.matches(id.trim())

    fun selectOldDriveBackupIdsToDelete(
        files: List<DriveBackupFile>,
        keepFileId: String
    ): List<String> {
        if (!isValidDriveId(keepFileId)) return emptyList()
        return files.asSequence()
            .filter { it.id != keepFileId && isValidDriveId(it.id) }
            .filter { it.name.endsWith(".json", ignoreCase = true) }
            .map { it.id }
            .distinct()
            .toList()
    }

    fun buildGoogleAccountChooserIntent(): Intent {
        return AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null
        )
    }

    suspend fun requestAuthorization(
        context: Context,
        accountEmail: String? = null
    ): DriveAuthState = suspendCancellableCoroutine { cont ->
        val cleanEmail = accountEmail?.trim()?.takeIf { it.contains("@") }
        val builder = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
        if (!cleanEmail.isNullOrBlank()) {
            builder.setAccount(Account(cleanEmail, "com.google"))
        }

        Identity.getAuthorizationClient(context)
            .authorize(builder.build())
            .addOnSuccessListener { result ->
                if (!cont.isActive) return@addOnSuccessListener
                val pending = result.pendingIntent
                val token = result.accessToken
                when {
                    result.hasResolution() && pending != null ->
                        cont.resume(DriveAuthState.NeedsUserConsent(pending))
                    !token.isNullOrBlank() ->
                        cont.resume(DriveAuthState.Authorized(token))
                    else ->
                        cont.resume(DriveAuthState.Error("لم يتم استلام رمز الوصول إلى Google Drive."))
                }
            }
            .addOnFailureListener { err ->
                if (!cont.isActive) return@addOnFailureListener
                cont.resume(DriveAuthState.Error(err.localizedMessage ?: "تعذر التفويض لـ Google Drive.", err))
            }
    }

    fun extractTokenFromConsentResult(context: Context, intentData: Intent?): String? {
        if (intentData == null) return null
        val authResult = Identity.getAuthorizationClient(context)
            .getAuthorizationResultFromIntent(intentData)
        return authResult.accessToken?.takeIf { it.isNotBlank() }
    }

    suspend fun getSilentAccessToken(
        context: Context,
        accountEmail: String? = null
    ): String? {
        return when (val auth = requestAuthorization(context.applicationContext, accountEmail)) {
            is DriveAuthState.Authorized -> auth.accessToken
            else -> null
        }
    }

    suspend fun clearCredentialSession(context: Context) {
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    suspend fun fetchUserInfo(accessToken: String): DriveUserInfo? = withContext(Dispatchers.IO) {
        val url = "$DRIVE_ABOUT_URL?fields=${urlEncode("user(emailAddress,displayName)")}"
        val (status, body) = executeJsonRequest(
            url = url,
            method = "GET",
            accessToken = accessToken
        )
        if (status !in 200..299) {
            throw GoogleDriveException(status, parseDriveError(body, status))
        }
        val json = JSONObject(body)
        val user = json.optJSONObject("user") ?: return@withContext null
        val email = SecurityUtils.sanitizeText(user.optString("emailAddress"), 120)
        val name = SecurityUtils.sanitizeText(user.optString("displayName"), 120)
        if (email.isBlank()) null else DriveUserInfo(email = email, displayName = name)
    }

    suspend fun ensureBackupFolder(
        accessToken: String,
        cachedFolderId: String? = null
    ): String = withContext(Dispatchers.IO) {
        val trimmedCache = cachedFolderId?.trim().orEmpty()
        if (isValidDriveId(trimmedCache)) {
            val checkUrl = "$DRIVE_FILES_URL/$trimmedCache?fields=${urlEncode("id,trashed,mimeType")}"
            val (status, body) = executeJsonRequest(checkUrl, "GET", accessToken)
            if (status in 200..299) {
                val obj = runCatching { JSONObject(body) }.getOrNull()
                val trashed = obj?.optBoolean("trashed", true) ?: true
                val mime = obj?.optString("mimeType").orEmpty()
                if (!trashed && mime == "application/vnd.google-apps.folder") {
                    return@withContext trimmedCache
                }
            }
        }

        val query = "mimeType='application/vnd.google-apps.folder' and trashed=false and " +
            "appProperties has { key='$APP_PROP_KEY' and value='$APP_PROP_FOLDER_VALUE' }"
        val listUrl = "$DRIVE_FILES_URL?q=${urlEncode(query)}&spaces=drive&pageSize=5&fields=${urlEncode("files(id,name)")}"
        val (listStatus, listBody) = executeJsonRequest(listUrl, "GET", accessToken)
        if (listStatus in 200..299) {
            val files = JSONObject(listBody).optJSONArray("files")
            if (files != null && files.length() > 0) {
                val firstId = files.optJSONObject(0)?.optString("id").orEmpty()
                if (isValidDriveId(firstId)) return@withContext firstId
            }
        } else if (listStatus == 401 || listStatus == 403) {
            throw GoogleDriveException(listStatus, parseDriveError(listBody, listStatus))
        }

        val createBody = JSONObject().apply {
            put("name", DRIVE_FOLDER_NAME)
            put("mimeType", "application/vnd.google-apps.folder")
            put("appProperties", JSONObject().apply {
                put(APP_PROP_KEY, APP_PROP_FOLDER_VALUE)
            })
        }.toString()

        val (createStatus, createResp) = executeJsonRequest(
            url = "$DRIVE_FILES_URL?fields=id",
            method = "POST",
            accessToken = accessToken,
            jsonBody = createBody
        )
        if (createStatus !in 200..299) {
            throw GoogleDriveException(createStatus, parseDriveError(createResp, createStatus))
        }
        val folderId = JSONObject(createResp).optString("id")
        if (!isValidDriveId(folderId)) {
            throw GoogleDriveException(500, "تعذر إنشاء مجلد النسخ الاحتياطي في Google Drive.")
        }
        folderId
    }

    suspend fun listBackupFiles(
        accessToken: String,
        folderId: String? = null
    ): List<DriveBackupFile> = withContext(Dispatchers.IO) {
        val parentFilter = if (isValidDriveId(folderId)) {
            " or '${escapeDriveQueryLiteral(folderId!!.trim())}' in parents"
        } else {
            ""
        }
        val query = "trashed=false and mimeType!='application/vnd.google-apps.folder' and " +
            "(appProperties has { key='$APP_PROP_KEY' and value='$APP_PROP_BACKUP_VALUE' }$parentFilter)"
        val url = "$DRIVE_FILES_URL?q=${urlEncode(query)}&orderBy=${urlEncode("modifiedTime desc")}" +
            "&pageSize=50&spaces=drive&fields=${urlEncode("files(id,name,size,modifiedTime)")}"

        val (status, body) = executeJsonRequest(url, "GET", accessToken)
        if (status !in 200..299) {
            throw GoogleDriveException(status, parseDriveError(body, status))
        }
        val arr = JSONObject(body).optJSONArray("files") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val name = SecurityUtils.sanitizeText(obj.optString("name"), 140)
                if (!isValidDriveId(id) || name.isBlank()) continue
                val sizeBytes = obj.optString("size").toLongOrNull()
                    ?: obj.optLong("size", 0L)
                val modifiedTime = SecurityUtils.sanitizeText(obj.optString("modifiedTime"), 40)
                add(
                    DriveBackupFile(
                        id = id,
                        name = name,
                        sizeBytes = sizeBytes.coerceAtLeast(0L),
                        modifiedTime = modifiedTime
                    )
                )
            }
        }
    }

    suspend fun uploadBackupFile(
        accessToken: String,
        cachedFolderId: String?,
        localFile: File,
        deleteOlderBackups: Boolean
    ): DriveUploadResult = withContext(Dispatchers.IO) {
        require(localFile.exists() && localFile.isFile && localFile.length() > 0L) {
            "ملف النسخة الاحتياطية غير موجود أو فارغ."
        }
        val folderId = ensureBackupFolder(accessToken, cachedFolderId)
        val safeName = SecurityUtils.sanitizeSafeFileName(localFile.name, "hesab-albayt-backup.json")

        val metadataJson = JSONObject().apply {
            put("name", safeName)
            put("parents", JSONArray().put(folderId))
            put("appProperties", JSONObject().apply {
                put(APP_PROP_KEY, APP_PROP_BACKUP_VALUE)
            })
        }.toString()

        val boundary = "HesabAlBaytDriveBoundary_${System.currentTimeMillis()}"
        val uploadUrl = "$DRIVE_UPLOAD_URL?uploadType=multipart&fields=${urlEncode("id,name,size,modifiedTime")}"
        val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            doInput = true
            connectTimeout = 25_000
            readTimeout = 90_000
            setChunkedStreamingMode(65536)
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
        }

        val status: Int
        val responseBody: String
        try {
            BufferedOutputStream(conn.outputStream, 65536).use { out ->
                val headerPart = buildString {
                    append("--").append(boundary).append("\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(metadataJson).append("\r\n")
                    append("--").append(boundary).append("\r\n")
                    append("Content-Type: application/json\r\n\r\n")
                }.toByteArray(Charsets.UTF_8)
                out.write(headerPart)

                FileInputStream(localFile).use { input ->
                    val buffer = ByteArray(16384)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                    }
                }

                val endPart = "\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8)
                out.write(endPart)
                out.flush()
            }
            status = conn.responseCode
            responseBody = readStreamText(if (status in 200..299) conn.inputStream else conn.errorStream)
        } finally {
            conn.disconnect()
        }

        if (status !in 200..299) {
            throw GoogleDriveException(status, parseDriveError(responseBody, status))
        }

        val obj = JSONObject(responseBody)
        val uploadedId = obj.optString("id")
        if (!isValidDriveId(uploadedId)) {
            throw GoogleDriveException(500, "فشل التحقق من الملف المرفوع في Google Drive.")
        }
        val uploadedFile = DriveBackupFile(
            id = uploadedId,
            name = SecurityUtils.sanitizeText(obj.optString("name"), 140).ifBlank { safeName },
            sizeBytes = obj.optString("size").toLongOrNull() ?: obj.optLong("size", localFile.length()),
            modifiedTime = SecurityUtils.sanitizeText(obj.optString("modifiedTime"), 40)
        )

        var deletedCount = 0
        if (deleteOlderBackups) {
            val allInDrive = runCatching { listBackupFiles(accessToken, folderId) }.getOrDefault(emptyList())
            val idsToDelete = selectOldDriveBackupIdsToDelete(allInDrive, uploadedFile.id)
            for (oldId in idsToDelete) {
                if (runCatching { deleteBackupFile(accessToken, oldId) }.getOrDefault(false)) {
                    deletedCount++
                }
            }
        }

        DriveUploadResult(
            uploadedFile = uploadedFile,
            deletedOldCount = deletedCount,
            folderId = folderId
        )
    }

    suspend fun downloadBackupFile(
        accessToken: String,
        fileId: String,
        destinationFile: File
    ): File = withContext(Dispatchers.IO) {
        val cleanId = fileId.trim()
        require(isValidDriveId(cleanId)) { "معرّف ملف Google Drive غير صالح." }
        val url = "$DRIVE_FILES_URL/$cleanId?alt=media"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            doInput = true
            connectTimeout = 25_000
            readTimeout = 90_000
            setRequestProperty("Authorization", "Bearer $accessToken")
        }
        try {
            val status = conn.responseCode
            if (status !in 200..299) {
                val errBody = readStreamText(conn.errorStream)
                throw GoogleDriveException(status, parseDriveError(errBody, status))
            }
            conn.inputStream.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    val buffer = ByteArray(16384)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        destinationFile
    }

    suspend fun deleteBackupFile(
        accessToken: String,
        fileId: String
    ): Boolean = withContext(Dispatchers.IO) {
        val cleanId = fileId.trim()
        require(isValidDriveId(cleanId)) { "معرّف ملف Google Drive غير صالح." }
        val url = "$DRIVE_FILES_URL/$cleanId"
        val (status, body) = executeJsonRequest(url, "DELETE", accessToken)
        if (status !in 200..299 && status != 404) {
            throw GoogleDriveException(status, parseDriveError(body, status))
        }
        true
    }

    private fun executeJsonRequest(
        url: String,
        method: String,
        accessToken: String,
        jsonBody: String? = null
    ): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            doInput = true
            connectTimeout = 20_000
            readTimeout = 45_000
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
        }
        return try {
            if (jsonBody != null) {
                conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            code to readStreamText(stream)
        } finally {
            conn.disconnect()
        }
    }

    private fun readStreamText(stream: InputStream?): String {
        if (stream == null) return ""
        return stream.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                out.write(buffer, 0, read)
            }
            out.toString(Charsets.UTF_8.name())
        }
    }

    private fun parseDriveError(rawBody: String, status: Int): String {
        val msg = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        return if (msg.isNotBlank()) "Google Drive ($status): $msg" else "Google Drive error ($status)"
    }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())

    private fun escapeDriveQueryLiteral(value: String): String =
        value.replace("\\", "\\\\").replace("'", "\\'")
}
