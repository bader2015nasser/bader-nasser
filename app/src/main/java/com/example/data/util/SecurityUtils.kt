package com.example.data.util

import java.io.File
import java.security.MessageDigest
import java.util.UUID

object SecurityUtils {
    private const val PIN_SALT = "bmsoft_hesab_albayt_pin_v1_salt"
    private val SAFE_ID_REGEX = Regex("[^A-Za-z0-9_-]")

    fun uid(prefix: String = "id"): String =
        "${prefix}_${UUID.randomUUID().toString().take(8)}"

    fun sanitizeSafeId(value: String?, fallbackPrefix: String = "id"): String {
        val raw = sanitizeText(value, 64)
        val cleaned = SAFE_ID_REGEX.replace(raw, "")
        return cleaned.ifEmpty { uid(fallbackPrefix) }
    }

    fun sanitizeSafeFileName(value: String?, fallback: String): String {
        val base = sanitizeText(value, 120)
            .replace('/', '_')
            .replace('\\', '_')
            .replace("..", "_")
            .trim('.')
        return base.ifEmpty { fallback }
    }

    fun resolveConfinedFile(baseDir: File, fileName: String): File {
        val canonicalBase = baseDir.canonicalFile
        val safeName = sanitizeSafeFileName(fileName, "file")
        val target = File(canonicalBase, safeName).canonicalFile
        val basePrefix = canonicalBase.path + File.separator
        require(target.path.startsWith(basePrefix)) {
            "مسار الملف خارج المجلد المسموح به."
        }
        return target
    }

    fun isPathInsideDir(baseDir: File, candidatePath: String?): Boolean {
        if (candidatePath.isNullOrBlank()) return false
        return try {
            val canonicalBase = baseDir.canonicalFile
            val canonicalTarget = File(candidatePath).canonicalFile
            canonicalTarget.path.startsWith(canonicalBase.path + File.separator)
        } catch (_: Exception) {
            false
        }
    }

    fun isHashed(v: String?): Boolean =
        v != null && v.startsWith("sha256:") && v.length == 71

    fun hashSecret(raw: String, context: String = "pin"): String {
        val norm = raw.trim()
        if (norm.isEmpty()) return ""
        if (isHashed(norm)) return norm
        val input = "$PIN_SALT:$context:$norm"
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        return "sha256:$hex"
    }

    fun verifySecret(candidate: String, stored: String, context: String = "pin"): Pair<Boolean, Boolean> {
        val c = candidate.trim()
        if (stored.isEmpty() || c.isEmpty()) return false to false
        return if (isHashed(stored)) {
            val hashed = hashSecret(c, context)
            constantTimeEquals(hashed, stored) to false
        } else {
            val ok = constantTimeEquals(c, stored)
            ok to ok
        }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    fun sanitizeText(value: String?, maxLen: Int = 300): String {
        if (value == null) return ""
        val sb = StringBuilder(value.length)
        for (ch in value) {
            val code = ch.code
            if (code >= 0x20 && code != 0x7F) {
                sb.append(ch)
            }
        }
        return sb.toString().trim().take(maxLen)
    }

    fun sanitizeNumber(value: Double?, min: Double = 0.0, max: Double = 1e9): Double {
        if (value == null || !value.isFinite()) return min
        val clamped = value.coerceIn(min, max)
        return Math.round(clamped * 100.0) / 100.0
    }

    fun isSafeBase64ImageDataUrl(url: String?): Boolean {
        if (url == null) return false
        val trimmed = url.trim()
        if (trimmed.length > 5 * 1024 * 1024) return false
        return Regex(
            "^data:image/(jpeg|jpg|png|webp);base64,[A-Za-z0-9+/=\\s]+$",
            RegexOption.IGNORE_CASE
        ).matches(trimmed)
    }
}
