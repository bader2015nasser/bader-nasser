package com.example.data.util

import android.util.Base64
import org.json.JSONObject
import java.io.File
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BackupCrypto {
    private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val CIPHER_ALGORITHM = "AES/GCM/NoPadding"
    private const val DEFAULT_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128

    internal data class EncryptedPayload(
        val salt: ByteArray,
        val iv: ByteArray,
        val ciphertext: ByteArray,
        val iterations: Int = DEFAULT_ITERATIONS
    )

    fun isEncryptedBackup(raw: String): Boolean {
        val trimmed = raw.trimStart()
        if (!trimmed.startsWith("{")) return false
        return try {
            JSONObject(trimmed).optBoolean("hesabEncryptedBackup", false)
        } catch (_: Exception) {
            false
        }
    }

    internal fun encryptPayload(plainBytes: ByteArray, password: String): EncryptedPayload {
        require(password.length >= 4) {
            "يجب أن تتكون كلمة مرور التشفير من 4 أحرف أو أرقام على الأقل."
        }
        val rng = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also { rng.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { rng.nextBytes(it) }
        val keySpec = deriveKey(password, salt, DEFAULT_ITERATIONS)

        val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plainBytes)
        return EncryptedPayload(salt = salt, iv = iv, ciphertext = ciphertext, iterations = DEFAULT_ITERATIONS)
    }

    internal fun decryptPayload(payload: EncryptedPayload, password: String): ByteArray {
        if (password.isEmpty()) {
            throw IllegalArgumentException("أدخل كلمة مرور فك التشفير.")
        }
        val keySpec = deriveKey(password, payload.salt, payload.iterations.coerceIn(10_000, 500_000))
        val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
        return try {
            cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(TAG_BITS, payload.iv))
            cipher.doFinal(payload.ciphertext)
        } catch (_: Exception) {
            throw IllegalArgumentException("كلمة المرور غير صحيحة أو أن الملف تالف.")
        }
    }

    fun encryptBackup(plainJson: String, password: String): String {
        val payload = encryptPayload(plainJson.toByteArray(Charsets.UTF_8), password)
        return JSONObject().apply {
            put("hesabEncryptedBackup", true)
            put("version", 1)
            put("kdf", KDF_ALGORITHM)
            put("iterations", payload.iterations)
            put("salt", Base64.encodeToString(payload.salt, Base64.NO_WRAP))
            put("iv", Base64.encodeToString(payload.iv, Base64.NO_WRAP))
            put("ciphertext", Base64.encodeToString(payload.ciphertext, Base64.NO_WRAP))
        }.toString(2)
    }

    fun decryptBackup(encryptedRaw: String, password: String): String {
        if (password.isEmpty()) {
            throw IllegalArgumentException("أدخل كلمة مرور فك التشفير.")
        }
        val root = try {
            JSONObject(encryptedRaw)
        } catch (_: Exception) {
            throw IllegalArgumentException("صيغة الملف المشفر غير صالحة.")
        }
        if (!root.optBoolean("hesabEncryptedBackup", false)) {
            return encryptedRaw
        }
        val iterations = root.optInt("iterations", DEFAULT_ITERATIONS).coerceIn(10_000, 500_000)
        val salt = try {
            Base64.decode(root.getString("salt"), Base64.DEFAULT)
        } catch (_: Exception) {
            throw IllegalArgumentException("بيانات الملح في الملف غير صالحة.")
        }
        val iv = try {
            Base64.decode(root.getString("iv"), Base64.DEFAULT)
        } catch (_: Exception) {
            throw IllegalArgumentException("بيانات التهيئة في الملف غير صالحة.")
        }
        val ciphertext = try {
            Base64.decode(root.getString("ciphertext"), Base64.DEFAULT)
        } catch (_: Exception) {
            throw IllegalArgumentException("محتوى الملف المشفر غير صالح.")
        }

        val plainBytes = decryptPayload(
            EncryptedPayload(salt = salt, iv = iv, ciphertext = ciphertext, iterations = iterations),
            password
        )
        return String(plainBytes, Charsets.UTF_8)
    }

    fun isEncryptedFile(file: File): Boolean {
        if (!file.exists()) return false
        return runCatching {
            file.bufferedReader(Charsets.UTF_8).use { reader ->
                val buf = CharArray(512)
                val read = reader.read(buf)
                if (read <= 0) return@use false
                val head = String(buf, 0, read)
                head.contains("\"hesabEncryptedBackup\"") && head.contains("true")
            }
        }.getOrDefault(false)
    }

    fun encryptFileToFile(plainFile: File, outFile: File, password: String) {
        val plainBytes = plainFile.readBytes()
        val payload = encryptPayload(plainBytes, password)
        outFile.bufferedWriter(Charsets.UTF_8).use { writer ->
            android.util.JsonWriter(writer).use { jw ->
                jw.beginObject()
                jw.name("hesabEncryptedBackup").value(true)
                jw.name("version").value(1)
                jw.name("kdf").value(KDF_ALGORITHM)
                jw.name("iterations").value(payload.iterations)
                jw.name("salt").value(Base64.encodeToString(payload.salt, Base64.NO_WRAP))
                jw.name("iv").value(Base64.encodeToString(payload.iv, Base64.NO_WRAP))
                jw.name("ciphertext").value(Base64.encodeToString(payload.ciphertext, Base64.NO_WRAP))
                jw.endObject()
            }
        }
    }

    fun decryptFileToFile(encryptedFile: File, outPlainFile: File, password: String) {
        if (password.isEmpty()) {
            throw IllegalArgumentException("أدخل كلمة مرور فك التشفير.")
        }
        var isEnc = false
        var iterations = DEFAULT_ITERATIONS
        var saltB64: String? = null
        var ivB64: String? = null
        var cipherB64: String? = null

        try {
            encryptedFile.bufferedReader(Charsets.UTF_8).use { reader ->
                android.util.JsonReader(reader).use { jr ->
                    jr.beginObject()
                    while (jr.hasNext()) {
                        when (jr.nextName()) {
                            "hesabEncryptedBackup" -> isEnc = jr.nextBoolean()
                            "iterations" -> iterations = jr.nextInt().coerceIn(10_000, 500_000)
                            "salt" -> saltB64 = jr.nextString()
                            "iv" -> ivB64 = jr.nextString()
                            "ciphertext" -> cipherB64 = jr.nextString()
                            else -> jr.skipValue()
                        }
                    }
                    jr.endObject()
                }
            }
        } catch (_: Exception) {
            throw IllegalArgumentException("صيغة الملف المشفر غير صالحة.")
        }

        if (!isEnc) {
            encryptedFile.copyTo(outPlainFile, overwrite = true)
            return
        }

        val salt = try {
            Base64.decode(saltB64 ?: error("missing salt"), Base64.DEFAULT)
        } catch (_: Exception) {
            throw IllegalArgumentException("بيانات الملح في الملف غير صالحة.")
        }
        val iv = try {
            Base64.decode(ivB64 ?: error("missing iv"), Base64.DEFAULT)
        } catch (_: Exception) {
            throw IllegalArgumentException("بيانات التهيئة في الملف غير صالحة.")
        }
        val ciphertext = try {
            Base64.decode(cipherB64 ?: error("missing cipher"), Base64.DEFAULT)
        } catch (_: Exception) {
            throw IllegalArgumentException("محتوى الملف المشفر غير صالح.")
        }

        val plainBytes = decryptPayload(
            EncryptedPayload(salt = salt, iv = iv, ciphertext = ciphertext, iterations = iterations),
            password
        )
        outPlainFile.writeBytes(plainBytes)
    }

    private fun deriveKey(password: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        return try {
            val encoded = factory.generateSecret(spec).encoded
            SecretKeySpec(encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}
