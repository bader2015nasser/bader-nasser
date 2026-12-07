package com.example.data.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface ContactPickOutcome {
    data class Success(val phone: String, val displayName: String) : ContactPickOutcome
    data object EmptyPhone : ContactPickOutcome
    data object PermissionDenied : ContactPickOutcome
    data object Failed : ContactPickOutcome
}

object ContactPickerUtils {
    private val BIDI_CONTROL_REGEX = Regex("[\u200E\u200F\u202A-\u202E\u2066-\u2069]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    fun normalizePhoneNumber(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val converted = buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                    else -> append(ch)
                }
            }
        }
        val stripped = BIDI_CONTROL_REGEX.replace(converted, "")
        val filtered = buildString(stripped.length) {
            for (ch in stripped) {
                if (ch in '0'..'9' || ch == '+' || ch == '-' || ch == '(' || ch == ')' || ch == '*' || ch == '#') {
                    append(ch)
                } else if (ch.isWhitespace()) {
                    append(' ')
                }
            }
        }
        val collapsed = MULTI_SPACE_REGEX.replace(filtered, " ").trim()
        return SecurityUtils.sanitizeText(collapsed, 30)
    }

    suspend fun extractPickedPhone(context: Context, uri: Uri): ContactPickOutcome =
        withContext(Dispatchers.IO) {
            if (uri.scheme != ContentResolver.SCHEME_CONTENT) {
                return@withContext ContactPickOutcome.Failed
            }
            try {
                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                )
                context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    while (cursor.moveToNext()) {
                        val rawNumber = if (numberIdx >= 0) cursor.getString(numberIdx) else null
                        val normalized = normalizePhoneNumber(rawNumber)
                        if (normalized.isNotEmpty()) {
                            val name = if (nameIdx >= 0) {
                                SecurityUtils.sanitizeText(cursor.getString(nameIdx), 80)
                            } else {
                                ""
                            }
                            return@withContext ContactPickOutcome.Success(
                                phone = normalized,
                                displayName = name
                            )
                        }
                    }
                    ContactPickOutcome.EmptyPhone
                } ?: ContactPickOutcome.Failed
            } catch (_: SecurityException) {
                ContactPickOutcome.PermissionDenied
            } catch (_: Exception) {
                ContactPickOutcome.Failed
            }
        }
}
