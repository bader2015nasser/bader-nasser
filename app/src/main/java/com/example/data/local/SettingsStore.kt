package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "hesab_settings")

data class AppSettings(
    val currency: String = "ر.ي",
    val monthlyBudget: Double = 0.0,
    val pinCode: String = "",
    val pinRecoveryAnswer: String = "",
    val lastBackupAt: String = "",
    val lastAutoBackupDate: String = "",
    val backupEmail: String = "",
    val lockoutUntilEpochMs: Long = 0L,
    val customShopCategories: List<String> = emptyList(),
    val customExpenseCategories: List<String> = emptyList(),
    val themeMode: String = "DARK",
    val colorTheme: String = "ROYAL_NAVY",
    val pdfColorTheme: String = "MATCH_APP",
    val biometricEnabled: Boolean = false,
    val dueNotificationsEnabled: Boolean = false,
    val autoDailyBackupEnabled: Boolean = true,
    val googleDriveBackupEnabled: Boolean = false,
    val googleDriveDeleteOldEnabled: Boolean = true,
    val googleDriveEmail: String = "",
    val googleDriveFolderId: String = "",
    val lastDriveBackupAt: String = "",
    val lastDriveBackupDate: String = "",
    val lastDriveSyncStatus: String = "",
    val languageCode: String = "ar",
    val fontScale: Float = 0f,
    val fontStyleMode: String = "MODERN",
    val showExtraReportDetails: Boolean = false,
    val showDoubleEntryBalance: Boolean = true,
    val hiddenSections: Set<String> = emptySet(),
    val bottomNavSections: List<String> = DEFAULT_BOTTOM_NAV_SECTIONS,
    val startupDhikrEnabled: Boolean = true,
    val startupDhikrLine1: String = DEFAULT_DHIKR_LINE1,
    val startupDhikrLine2: String = DEFAULT_DHIKR_LINE2,
    val startupDhikrLine3: String = DEFAULT_DHIKR_LINE3
) {
    companion object {
        const val DEFAULT_DHIKR_LINE1 = "بسم الله نبدأ، وعلى الله نتوكل"
        const val DEFAULT_DHIKR_LINE2 = "مرحباً بك في دفتر حسابي — حساباتك واضحة، وحقوقك محفوظة بلمسة واحدة."
        const val DEFAULT_DHIKR_LINE3 = "صلِّ على النبي ﷺ واذكر الله"
        val DEFAULT_BOTTOM_NAV_SECTIONS = listOf(
            "DASHBOARD",
            "TRANSACTIONS",
            "PERSONAL_DEBTS",
            "REPORTS"
        )
        val ALL_BOTTOM_NAV_CANDIDATES = listOf(
            "DASHBOARD",
            "TRANSACTIONS",
            "CREDIT_PURCHASES",
            "PAYMENTS_LOG",
            "EXPENSES_LOG",
            "PERSONAL_DEBTS",
            "DEBTS_OWED_TO_ME",
            "DEBTS_OWED_BY_ME",
            "REPORTS",
            "SHOPPING_LIST",
            "ANALYTICS",
            "BACKUP",
            "SETTINGS",
            "ABOUT"
        )

        fun sanitizeBottomNavSections(raw: List<String>?): List<String> {
            if (raw == null) return DEFAULT_BOTTOM_NAV_SECTIONS
            val allowed = ALL_BOTTOM_NAV_CANDIDATES.toSet()
            val cleaned = raw
                .map { it.trim().uppercase() }
                .filter { it in allowed }
                .distinct()
            val withHome = if ("DASHBOARD" in cleaned) cleaned else listOf("DASHBOARD") + cleaned
            return ALL_BOTTOM_NAV_CANDIDATES.filter { it in withHome }
        }
    }
}

class SettingsStore(private val context: Context) {
    private object Keys {
        val CURRENCY = stringPreferencesKey("currency")
        val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val PIN_RECOVERY = stringPreferencesKey("pin_recovery")
        val LAST_BACKUP_AT = stringPreferencesKey("last_backup_at")
        val LAST_AUTO_BACKUP_DATE = stringPreferencesKey("last_auto_backup_date")
        val BACKUP_EMAIL = stringPreferencesKey("backup_email")
        val LOCKOUT_UNTIL = longPreferencesKey("lockout_until_ms")
        val CUSTOM_SHOP_CATS = stringPreferencesKey("custom_shop_cats")
        val CUSTOM_EXP_CATS = stringPreferencesKey("custom_exp_cats")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val PDF_COLOR_THEME = stringPreferencesKey("pdf_color_theme")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DUE_NOTIFICATIONS_ENABLED = booleanPreferencesKey("due_notifications_enabled")
        val AUTO_WEEKLY_BACKUP_ENABLED = booleanPreferencesKey("auto_weekly_backup_enabled")
        val AUTO_DAILY_BACKUP_ENABLED = booleanPreferencesKey("auto_daily_backup_enabled")
        val GOOGLE_DRIVE_BACKUP_ENABLED = booleanPreferencesKey("google_drive_backup_enabled")
        val GOOGLE_DRIVE_DELETE_OLD_ENABLED = booleanPreferencesKey("google_drive_delete_old_enabled")
        val GOOGLE_DRIVE_EMAIL = stringPreferencesKey("google_drive_email")
        val GOOGLE_DRIVE_FOLDER_ID = stringPreferencesKey("google_drive_folder_id")
        val LAST_DRIVE_BACKUP_AT = stringPreferencesKey("last_drive_backup_at")
        val LAST_DRIVE_BACKUP_DATE = stringPreferencesKey("last_drive_backup_date")
        val LAST_DRIVE_SYNC_STATUS = stringPreferencesKey("last_drive_sync_status")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val FONT_STYLE_MODE = stringPreferencesKey("font_style_mode")
        val SHOW_EXTRA_REPORT_DETAILS = booleanPreferencesKey("show_extra_report_details")
        val SHOW_DOUBLE_ENTRY_BALANCE = booleanPreferencesKey("show_double_entry_balance")
        val HIDDEN_SECTIONS = stringPreferencesKey("hidden_sections")
        val BOTTOM_NAV_SECTIONS = stringPreferencesKey("bottom_nav_sections")
        val STARTUP_DHIKR_ENABLED = booleanPreferencesKey("startup_dhikr_enabled")
        val STARTUP_DHIKR_LINE1 = stringPreferencesKey("startup_dhikr_line1")
        val STARTUP_DHIKR_LINE2 = stringPreferencesKey("startup_dhikr_line2")
        val STARTUP_DHIKR_LINE3 = stringPreferencesKey("startup_dhikr_line3")
    }

    private fun decodeSettings(prefs: Preferences): AppSettings = AppSettings(
        currency = prefs[Keys.CURRENCY] ?: "ر.ي",
        monthlyBudget = prefs[Keys.MONTHLY_BUDGET] ?: 0.0,
        pinCode = prefs[Keys.PIN_CODE] ?: "",
        pinRecoveryAnswer = prefs[Keys.PIN_RECOVERY] ?: "",
        lastBackupAt = prefs[Keys.LAST_BACKUP_AT] ?: "",
        lastAutoBackupDate = prefs[Keys.LAST_AUTO_BACKUP_DATE] ?: "",
        backupEmail = prefs[Keys.BACKUP_EMAIL] ?: "",
        lockoutUntilEpochMs = prefs[Keys.LOCKOUT_UNTIL] ?: 0L,
        customShopCategories = decodeList(prefs[Keys.CUSTOM_SHOP_CATS]),
        customExpenseCategories = decodeList(prefs[Keys.CUSTOM_EXP_CATS]),
        themeMode = prefs[Keys.THEME_MODE] ?: "DARK",
        colorTheme = prefs[Keys.COLOR_THEME] ?: "ROYAL_NAVY",
        pdfColorTheme = prefs[Keys.PDF_COLOR_THEME] ?: "MATCH_APP",
        biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
        dueNotificationsEnabled = prefs[Keys.DUE_NOTIFICATIONS_ENABLED] ?: false,
        autoDailyBackupEnabled = prefs[Keys.AUTO_DAILY_BACKUP_ENABLED]
            ?: prefs[Keys.AUTO_WEEKLY_BACKUP_ENABLED]
            ?: true,
        googleDriveBackupEnabled = prefs[Keys.GOOGLE_DRIVE_BACKUP_ENABLED] ?: false,
        googleDriveDeleteOldEnabled = prefs[Keys.GOOGLE_DRIVE_DELETE_OLD_ENABLED] ?: true,
        googleDriveEmail = prefs[Keys.GOOGLE_DRIVE_EMAIL] ?: "",
        googleDriveFolderId = prefs[Keys.GOOGLE_DRIVE_FOLDER_ID] ?: "",
        lastDriveBackupAt = prefs[Keys.LAST_DRIVE_BACKUP_AT] ?: "",
        lastDriveBackupDate = prefs[Keys.LAST_DRIVE_BACKUP_DATE] ?: "",
        lastDriveSyncStatus = prefs[Keys.LAST_DRIVE_SYNC_STATUS] ?: "",
        languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ar",
        fontScale = prefs[Keys.FONT_SCALE] ?: 0f,
        fontStyleMode = prefs[Keys.FONT_STYLE_MODE] ?: "MODERN",
        showExtraReportDetails = prefs[Keys.SHOW_EXTRA_REPORT_DETAILS] ?: false,
        showDoubleEntryBalance = prefs[Keys.SHOW_DOUBLE_ENTRY_BALANCE] ?: true,
        hiddenSections = decodeList(prefs[Keys.HIDDEN_SECTIONS]).toSet(),
        bottomNavSections = AppSettings.sanitizeBottomNavSections(
            prefs[Keys.BOTTOM_NAV_SECTIONS]?.let(::decodeList)
        ),
        startupDhikrEnabled = prefs[Keys.STARTUP_DHIKR_ENABLED] ?: true,
        startupDhikrLine1 = prefs[Keys.STARTUP_DHIKR_LINE1] ?: AppSettings.DEFAULT_DHIKR_LINE1,
        startupDhikrLine2 = prefs[Keys.STARTUP_DHIKR_LINE2] ?: AppSettings.DEFAULT_DHIKR_LINE2,
        startupDhikrLine3 = prefs[Keys.STARTUP_DHIKR_LINE3] ?: AppSettings.DEFAULT_DHIKR_LINE3
    )

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map(::decodeSettings)

    suspend fun getOnce(): AppSettings = settingsFlow.first()

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = decodeSettings(prefs)
            val next = transform(current)
            prefs[Keys.CURRENCY] = next.currency
            prefs[Keys.MONTHLY_BUDGET] = next.monthlyBudget
            prefs[Keys.PIN_CODE] = next.pinCode
            prefs[Keys.PIN_RECOVERY] = next.pinRecoveryAnswer
            prefs[Keys.LAST_BACKUP_AT] = next.lastBackupAt
            prefs[Keys.LAST_AUTO_BACKUP_DATE] = next.lastAutoBackupDate
            prefs[Keys.BACKUP_EMAIL] = next.backupEmail
            prefs[Keys.LOCKOUT_UNTIL] = next.lockoutUntilEpochMs
            prefs[Keys.CUSTOM_SHOP_CATS] = encodeList(next.customShopCategories)
            prefs[Keys.CUSTOM_EXP_CATS] = encodeList(next.customExpenseCategories)
            prefs[Keys.THEME_MODE] = next.themeMode
            prefs[Keys.COLOR_THEME] = next.colorTheme
            prefs[Keys.PDF_COLOR_THEME] = next.pdfColorTheme
            prefs[Keys.BIOMETRIC_ENABLED] = next.biometricEnabled
            prefs[Keys.DUE_NOTIFICATIONS_ENABLED] = next.dueNotificationsEnabled
            prefs[Keys.AUTO_DAILY_BACKUP_ENABLED] = next.autoDailyBackupEnabled
            prefs[Keys.GOOGLE_DRIVE_BACKUP_ENABLED] = next.googleDriveBackupEnabled
            prefs[Keys.GOOGLE_DRIVE_DELETE_OLD_ENABLED] = next.googleDriveDeleteOldEnabled
            prefs[Keys.GOOGLE_DRIVE_EMAIL] = next.googleDriveEmail
            prefs[Keys.GOOGLE_DRIVE_FOLDER_ID] = next.googleDriveFolderId
            prefs[Keys.LAST_DRIVE_BACKUP_AT] = next.lastDriveBackupAt
            prefs[Keys.LAST_DRIVE_BACKUP_DATE] = next.lastDriveBackupDate
            prefs[Keys.LAST_DRIVE_SYNC_STATUS] = next.lastDriveSyncStatus
            prefs[Keys.LANGUAGE_CODE] = next.languageCode
            prefs[Keys.FONT_SCALE] = next.fontScale
            prefs[Keys.FONT_STYLE_MODE] = next.fontStyleMode
            prefs[Keys.SHOW_EXTRA_REPORT_DETAILS] = next.showExtraReportDetails
            prefs[Keys.SHOW_DOUBLE_ENTRY_BALANCE] = next.showDoubleEntryBalance
            prefs[Keys.HIDDEN_SECTIONS] = encodeList(next.hiddenSections.toList())
            prefs[Keys.BOTTOM_NAV_SECTIONS] = encodeList(
                AppSettings.sanitizeBottomNavSections(next.bottomNavSections)
            )
            prefs[Keys.STARTUP_DHIKR_ENABLED] = next.startupDhikrEnabled
            prefs[Keys.STARTUP_DHIKR_LINE1] = next.startupDhikrLine1
            prefs[Keys.STARTUP_DHIKR_LINE2] = next.startupDhikrLine2
            prefs[Keys.STARTUP_DHIKR_LINE3] = next.startupDhikrLine3
        }
    }

    private fun encodeList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
