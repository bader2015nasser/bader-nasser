package com.example.data.util

import android.content.Context
import android.text.format.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class DateFilterPreset {
    ALL,
    TODAY,
    WEEK,
    MONTH,
    YEAR,
    SPECIFIC_DATE,
    CUSTOM_RANGE
}

object FormatUtils {
    val DEFAULT_SHOP_CATEGORIES = listOf(
        "بقالة", "خضار وفواكه", "مخبز", "لحوم ودواجن", "مياه وغاز", "صيدلية", "كهرباء وطاقة", "مواصلات", "أخرى"
    )

    val DEFAULT_EXPENSE_CATEGORIES = listOf(
        "طعام", "خضار وفواكه", "كهرباء", "ماء", "غاز", "إيجار", "مواصلات", "اتصالات", "صحة وعلاج", "أخرى"
    )

    val CURRENCY_PRESETS = listOf("ر.ي", "ر.س", "د.إ", "ج.م", "د.أ", "د.ك", "$")

    fun shopCategoryEmoji(category: String): String {
        val c = category.trim()
        return when {
            c.contains("بقال") || c.contains("سوبر") || c.contains("تموين") -> "🛒"
            c.contains("لحم") || c.contains("لحوم") || c.contains("دجاج") || c.contains("دواجن") -> "🍗"
            c.contains("خضار") || c.contains("فواك") -> "🥦"
            c.contains("مخبز") || c.contains("خبز") || c.contains("فرن") -> "🥖"
            c.contains("صيدل") || c.contains("دواء") || c.contains("طب") -> "💊"
            c.contains("كهرب") || c.contains("طاقة") || c.contains("مولد") -> "⚡"
            c.contains("مواصل") || c.contains("سيار") || c.contains("وقود") || c.contains("بترول") -> "🚕"
            c.contains("مياه") || c.contains("ماء") || c.contains("غاز") -> "🚰"
            c.contains("اتصال") || c.contains("نت") || c.contains("هاتف") -> "📱"
            else -> "🏪"
        }
    }

    fun expenseCategoryEmoji(category: String): String {
        val c = category.trim()
        return when {
            c.contains("طعام") || c.contains("أكل") || c.contains("مطعم") -> "🍽️"
            c.contains("خضار") || c.contains("فواك") -> "🥦"
            c.contains("كهرب") || c.contains("طاقة") -> "⚡"
            c.contains("ماء") || c.contains("مياه") -> "💧"
            c.contains("غاز") -> "🔥"
            c.contains("إيجار") || c.contains("سكن") -> "🏠"
            c.contains("مواصل") || c.contains("نقل") || c.contains("وقود") -> "🚕"
            c.contains("اتصال") || c.contains("نت") -> "📱"
            c.contains("صح") || c.contains("علاج") || c.contains("دواء") -> "💊"
            c.contains("تعليم") || c.contains("مدرس") -> "📚"
            else -> "📌"
        }
    }

    fun shopCategoryDisplay(category: String): String = "${shopCategoryEmoji(category)} $category"

    fun expenseCategoryDisplay(category: String): String = "${expenseCategoryEmoji(category)} $category"

    fun roundMoney(v: Double): Double =
        if (v.isFinite()) (v * 100.0).roundToLong() / 100.0 else 0.0

    fun parseLocalizedNumber(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null
        val sb = StringBuilder(raw.length)
        for (ch in raw.trim()) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                '٫', ',' -> sb.append('.')
                ' ' -> Unit
                else -> sb.append(ch)
            }
        }
        val parsed = sb.toString().toDoubleOrNull() ?: return null
        return if (parsed.isFinite()) parsed else null
    }

    /**
     * Strictly parses non-negative numbers. Rejects explicit '-' signs, NaN, Infinity, or negative values.
     */
    fun parseStrictNonNegativeNumber(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        if (trimmed.contains('-') || trimmed.contains('−')) return null
        val parsed = parseLocalizedNumber(trimmed) ?: return null
        if (!parsed.isFinite() || parsed < 0.0) return null
        return roundMoney(parsed)
    }

    fun parseStrictPositiveNumber(raw: String?): Double? {
        val v = parseStrictNonNegativeNumber(raw) ?: return null
        return if (v > 0.0) v else null
    }

    fun formatInputNumber(v: Double): String {
        val n = roundMoney(v)
        return if (abs(n - n.roundToLong()) < 1e-9) {
            n.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.2f", n).trimEnd('0').trimEnd('.')
        }
    }

    fun money(amount: Double, currency: String = ""): String {
        val n = roundMoney(amount)
        val isInt = abs(n - n.roundToLong()) < 1e-9
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (isInt) 0 else 2
            maximumFractionDigits = 2
        }
        val formatted = nf.format(n)
        return if (currency.isNotBlank()) "$formatted $currency" else formatted
    }

    fun todayISO(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun nowISO(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date())
    }

    fun monthStartISO(): String = todayISO().take(7) + "-01"

    fun lastMonthRange(): Pair<String, String> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.DAY_OF_MONTH, -1)
        val end = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val start = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        return start to end
    }

    fun daysAgoISO(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun daysAgoFromISO(baseIso: String, days: Int): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val parsed = sdf.parse(baseIso) ?: return daysAgoISO(days)
            val cal = Calendar.getInstance()
            cal.time = parsed
            cal.add(Calendar.DAY_OF_YEAR, -days)
            sdf.format(cal.time)
        } catch (_: Exception) {
            daysAgoISO(days)
        }
    }

    fun encodeDateRange(fromIso: String, toIso: String): String {
        val cleanFrom = fromIso.trim().takeIf { isISODate(it) } ?: ""
        val cleanTo = toIso.trim().takeIf { isISODate(it) } ?: ""
        if (cleanFrom.isBlank() && cleanTo.isBlank()) return ""
        val (orderedFrom, orderedTo) = if (
            cleanFrom.isNotBlank() && cleanTo.isNotBlank() && cleanFrom > cleanTo
        ) {
            cleanTo to cleanFrom
        } else {
            cleanFrom to cleanTo
        }
        return "$orderedFrom..$orderedTo"
    }

    fun decodeDateRange(raw: String?): Pair<String, String> {
        if (raw.isNullOrBlank()) return "" to ""
        val idx = raw.indexOf("..")
        if (idx < 0) {
            val single = raw.trim().takeIf { isISODate(it) } ?: ""
            return single to single
        }
        val f = raw.substring(0, idx).trim().takeIf { isISODate(it) } ?: ""
        val t = raw.substring(idx + 2).trim().takeIf { isISODate(it) } ?: ""
        return if (f.isNotBlank() && t.isNotBlank() && f > t) t to f else f to t
    }

    fun resolveDateRange(
        preset: DateFilterPreset,
        specificDateIso: String = "",
        todayIso: String = todayISO()
    ): Pair<String, String> = when (preset) {
        DateFilterPreset.ALL -> "" to ""
        DateFilterPreset.TODAY -> todayIso to todayIso
        DateFilterPreset.WEEK -> daysAgoFromISO(todayIso, 6) to todayIso
        DateFilterPreset.MONTH -> "${todayIso.take(7)}-01" to "${todayIso.take(7)}-31"
        DateFilterPreset.YEAR -> "${todayIso.take(4)}-01-01" to "${todayIso.take(4)}-12-31"
        DateFilterPreset.SPECIFIC_DATE -> {
            val picked = specificDateIso.trim().takeIf { isISODate(it) } ?: todayIso
            picked to picked
        }
        DateFilterPreset.CUSTOM_RANGE -> {
            val (from, to) = decodeDateRange(specificDateIso)
            if (from.isBlank() && to.isBlank()) todayIso to todayIso else from to to
        }
    }

    fun matchesDateRange(dateIso: String?, fromIso: String, toIso: String): Boolean {
        if (fromIso.isBlank() && toIso.isBlank()) return true
        val d = dateIso?.trim().orEmpty()
        if (d.isBlank()) return false
        if (fromIso.isNotBlank() && d < fromIso) return false
        if (toIso.isNotBlank() && d > toIso) return false
        return true
    }

    fun matchesDatePreset(
        dateIso: String?,
        preset: DateFilterPreset,
        specificDateIso: String = ""
    ): Boolean {
        if (preset == DateFilterPreset.ALL) return true
        val (fromIso, toIso) = resolveDateRange(preset, specificDateIso)
        return matchesDateRange(dateIso, fromIso, toIso)
    }

    fun isISODate(s: String?): Boolean {
        if (s == null || !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(s)) return false
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            sdf.parse(s) != null
        } catch (_: Exception) {
            false
        }
    }

    fun daysDiffFromToday(iso: String?): Int? {
        if (!isISODate(iso)) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val target = sdf.parse(iso!!) ?: return null
            val today = sdf.parse(todayISO()) ?: return null
            ((target.time - today.time).toDouble() / 86_400_000.0).roundToInt()
        } catch (_: Exception) {
            null
        }
    }

    fun formatDateTimeArabic(iso: String?, langCode: String = "ar", emptyLabel: String = "لم يتم أخذ نسخة احتياطية بعد"): String {
        if (iso.isNullOrBlank()) return emptyLabel
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(iso.take(19)) ?: return iso
            val tag = when (langCode.lowercase()) {
                "en" -> "en-US"
                "fr" -> "fr-FR"
                else -> "ar-EG"
            }
            val fmt = SimpleDateFormat("d MMM yyyy · h:mm a", Locale.forLanguageTag(tag))
            fmt.format(date)
        } catch (_: Exception) {
            iso
        }
    }

    fun formatPhoneDate(
        iso: String?,
        context: Context? = null,
        langCode: String = "ar",
        emptyLabel: String = "—"
    ): String {
        if (iso.isNullOrBlank()) return emptyLabel
        if (!isISODate(iso.trim())) return iso
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val parsed = parser.parse(iso.trim()) ?: return iso
            if (context != null) {
                DateFormat.getDateFormat(context).format(parsed)
            } else {
                val pattern = when (langCode.lowercase()) {
                    "en" -> "MMM d, yyyy"
                    "fr" -> "dd/MM/yyyy"
                    else -> "yyyy/MM/dd"
                }
                SimpleDateFormat(pattern, Locale.US).format(parsed)
            }
        } catch (_: Exception) {
            iso
        }
    }

    fun formatPhoneDateRange(
        from: String,
        to: String,
        context: Context? = null,
        startWord: String,
        nowWord: String,
        toWord: String,
        langCode: String = "ar"
    ): String {
        val fromText = if (from.isBlank()) startWord else formatPhoneDate(from, context, langCode, startWord)
        val toText = if (to.isBlank()) nowWord else formatPhoneDate(to, context, langCode, nowWord)
        return "$fromText $toWord $toText"
    }

    fun formatBytes(bytes: Long, bUnit: String = "بايت", kbUnit: String = "ك.ب", mbUnit: String = "م.ب"): String = when {
        bytes < 1024 -> "$bytes $bUnit"
        bytes < 1048576 -> String.format(Locale.US, "%.1f $kbUnit", bytes / 1024.0)
        else -> String.format(Locale.US, "%.2f $mbUnit", bytes / 1048576.0)
    }

    fun sanitizePhoneForWhatsApp(rawPhone: String?): String {
        if (rawPhone.isNullOrBlank()) return ""
        val digits = buildString {
            for (ch in rawPhone) {
                when (ch) {
                    in '0'..'9' -> append(ch)
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                }
            }
        }
        val cleaned = if (digits.startsWith("00")) digits.drop(2) else digits
        return if (cleaned.length >= 7) cleaned else ""
    }

    fun buildWhatsAppUrl(rawPhone: String?, message: String): String? {
        val digits = sanitizePhoneForWhatsApp(rawPhone)
        if (digits.isEmpty()) return null
        val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return "https://wa.me/$digits?text=$encoded"
    }

    fun csvCell(value: Any?): String {
        var s = value?.toString() ?: ""
        if (s.isNotEmpty() && s[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            s = "'$s"
        }
        return if (s.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"${s.replace("\"", "\"\"")}\""
        } else {
            s
        }
    }

    fun escapeHtml(s: String?): String {
        if (s == null) return ""
        return buildString(s.length) {
            for (c in s) {
                when (c) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(c)
                }
            }
        }
    }
}
