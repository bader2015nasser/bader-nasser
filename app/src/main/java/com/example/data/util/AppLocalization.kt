package com.example.data.util

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ui.ReportType

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    AR("ar", "العربية", true),
    EN("en", "English", false),
    FR("fr", "Français", false);

    companion object {
        fun fromCode(code: String?): AppLanguage = when (code?.lowercase()) {
            "en" -> EN
            "fr" -> FR
            else -> AR
        }
    }
}

interface AppStrings {
    val lang: AppLanguage
    // App identity & Navigation
    val appName: String
    val appTagline: String
    val navDashboard: String
    val navShops: String
    val navTransactions: String
    val navShopping: String
    val navReports: String
    val navAnalytics: String
    val navAnalyticsShort: String
    val navBackup: String
    val navBackupShort: String
    val navSettings: String
    val navAbout: String
    val navAboutShort: String
    val aboutHubCardTitle: String
    val aboutHubCardDesc: String
    val openAboutHubBtn: String
    val backToHome: String
    val lockApp: String
    // Generic actions & status
    val save: String
    val saveChanges: String
    val cancel: String
    val close: String
    val confirm: String
    val edit: String
    val delete: String
    val add: String
    val share: String
    val call: String
    val whatsapp: String
    val repeat: String
    val optional: String
    val all: String
    val thisMonth: String
    val withReceipt: String
    val viewReceipt: String
    val receiptShort: String
    val statusDebtOwed: String
    val statusCreditYours: String
    val statusSettled: String
    val deletedShop: String
    // Dashboard
    val backupWarnOverdue: String
    val backupWarnNone: String
    val heroDebtTitle: String
    val heroDebtSub: String
    val quickShop: String
    val quickPurchase: String
    val quickPayment: String
    val quickExpense: String
    val statCreditPurchases: String
    val statPayments: String
    val statCashExpenses: String
    val statShopsCredit: String
    val shopDebtSummary: String
    val noShopsEmpty: String
    val monthlyBudgetTitle: String
    val noMonthlyBudgetHint: String
    val dueAlertsTitle: String
    val noDueAlerts: String
    val quickPay: String
    val recentOpsTitle: String
    val noRecentOps: String
    val recurringDueTitle: String
    val postNow: String
    val postAll: String
    val categoryBudgetsTitle: String
    val healthRepaymentRate: String
    val healthActiveShops: String
    val healthDueBillsCount: String
    // Shops
    val addNewShop: String
    val editShop: String
    val shopNameRequired: String
    val shopNamePlaceholder: String
    val shopCategoryLabel: String
    val newShopCategoryTitle: String
    val phoneLabel: String
    val contactsBtn: String
    val clearPhone: String
    val pickFromContacts: String
    val openingBalanceLabel: String
    val nextDueDateLabel: String
    val saveShopBtn: String
    val searchShopsHint: String
    val noMatchingShops: String
    val statementBtn: String
    val deleteShopTitle: String
    val sortHighestDebt: String
    val sortName: String
    val sortDueSoon: String
    val filterHasDebt: String
    val filterHasCredit: String
    val filterSettled: String
    val viewAllBtn: String
    val viewAllOpsBtn: String
    val setBudgetBtn: String
    val owedShopsCountLabel: String
    val creditShopsCountLabel: String
    val extraShopOptionsLabel: String
    val sortLabel: String
    // Transactions
    val tabPurchases: String
    val tabPayments: String
    val tabExpenses: String
    val addShopFirstPurchases: String
    val addShopFirstPayments: String
    val addShopBtn: String
    val recordPurchaseTitle: String
    val editPurchaseTitle: String
    val shopLabel: String
    val addShopFirstPlaceholder: String
    val dateLabel: String
    val purchaseDescRequired: String
    val purchaseDescPlaceholder: String
    val invoiceTotalRequired: String
    val paidCashLabel: String
    val purchaseReceiptAttached: String
    val removeReceipt: String
    val receiptPhotoOptional: String
    val saveInvoiceBtn: String
    val purchasesLogTitle: String
    val searchPurchasesHint: String
    val creditOnlyFilter: String
    val allShopsFilter: String
    val noMatchingPurchases: String
    val deletePurchaseTitle: String
    val recordPaymentTitle: String
    val editPaymentTitle: String
    val paymentDateLabel: String
    val notesLabel: String
    val paymentAmountRequired: String
    val paymentReceiptAttached: String
    val paymentPhotoOptional: String
    val savePaymentBtn: String
    val paymentsLogTitle: String
    val searchPaymentsHint: String
    val noMatchingPayments: String
    val deletePaymentTitle: String
    val recordExpenseTitle: String
    val editExpenseTitle: String
    val categoryLabel: String
    val newExpenseCategoryTitle: String
    val expenseDescRequired: String
    val expenseDescPlaceholder: String
    val amountRequired: String
    val expenseReceiptAttached: String
    val removeReceiptExp: String
    val receiptExpensePhotoOptional: String
    val saveExpenseBtn: String
    val expensesLogTitle: String
    val searchExpensesHint: String
    val allCategoriesFilter: String
    val noMatchingExpenses: String
    val deleteExpenseTitle: String
    val cashWord: String
    val creditWord: String
    val fullCreditChip: String
    val fullCashChip: String
    val payFullDebtBtn: String
    val recordPurchaseToggle: String
    val recordPaymentToggle: String
    val recordExpenseToggle: String
    // Recurring Bills & Category Budgets
    val recurringBillsTitle: String
    val manageRecurringBtn: String
    val addRecurringBill: String
    val editRecurringBill: String
    val billTitleRequired: String
    val billTitlePlaceholder: String
    val billDayOfMonthLabel: String
    val billActiveLabel: String
    val noRecurringBills: String
    val billPostedThisMonth: String
    val billPendingThisMonth: String
    val categoryBudgetsSection: String
    val addCategoryBudgetBtn: String
    val categoryLimitLabel: String
    val noCategoryBudgets: String
    // Shopping List
    val shoppingListTitle: String
    val itemNameRequired: String
    val itemNamePlaceholder: String
    val qtyLabel: String
    val qtyPlaceholder: String
    val estimatedPriceLabel: String
    val addToListBtn: String
    val shoppingListHint: String
    val transferToPurchase: String
    val clearPurchased: String
    val shareListBtn: String
    val emptyListMsg: String
    val deleteItemDesc: String
    val unitKg: String
    val unitPiece: String
    val unitCarton: String
    val unitPack: String
    val pendingSectionLabel: String
    val purchasedSectionLabel: String
    val estimatedTotalLabel: String
    // Reports
    val reportAll: String
    val reportPurchases: String
    val reportPayments: String
    val reportExpenses: String
    val fromDate: String
    val toDate: String
    val shopOptional: String
    val categoryOptional: String
    val presetThisMonth: String
    val presetLastMonth: String
    val presetLast30: String
    val presetAllTime: String
    val printPdfBtn: String
    val exportCsvBtn: String
    val sharePdfBtn: String
    val shareTextBtn: String
    val invalidDateRange: String
    val analyticsTitle: String
    val analyticsEmpty: String
    val purchasesWord: String
    val paymentsWord: String
    val expensesWord: String
    val shopBreakdownPayments: String
    val shopBreakdownPurchases: String
    val expenseBreakdownTitle: String
    val whatsappTextBtn: String
    val noMovementsPeriod: String
    val reportDetailsTitle: String
    val noOpsPeriod: String
    val devFooterTitle: String
    val devFooterLine: String
    val reportSummaryBoxTitle: String
    val selectedPeriodLabel: String
    val openAnalyticsShortcut: String
    val openReportsShortcut: String
    val totalBalanceBottomLabel: String
    val currentLedgerBalanceLabel: String
    val purchasesReportTableTitle: String
    val paymentsReportTableTitle: String
    val expensesReportTableTitle: String
    val allOpsReportTableTitle: String
    val typeColWord: String
    val detailsColWord: String
    val filterAndExportOptionsTitle: String
    val periodPurchasesLabel: String
    val periodPaymentsLabel: String
    val periodExpensesLabel: String
    val netMovementLabel: String
    val totalCashOutflowLabel: String
    // Analytics & Decision Support
    val healthScoreTitle: String
    val recommendationsTitle: String
    val monthComparisonTitle: String
    val spendingPaceTitle: String
    val debtPriorityTitle: String
    val cashVsCreditTitle: String
    val recurringLoadTitle: String
    val shareOfDebtLabel: String
    val dailyAvgLabel: String
    val projectedMonthLabel: String
    val safeDailyLabel: String
    val vsLastMonthLabel: String
    val newThisMonthLabel: String
    val paceDisclaimer: String
    val loadMoreRowsBtn: String
    // Backup
    val backupSectionTitle: String
    val backupInfoBanner: String
    val saveBackupInFolder: String
    val saveDownloadJson: String
    val shareBackupBtn: String
    val exportEncryptedBtn: String
    val shareEncryptedBtn: String
    val restoreExternalTitle: String
    val restoreExternalDesc: String
    val pickJsonRestoreBtn: String
    val backupFolderTitle: String
    val folderEmpty: String
    val restoreBtn: String
    val downloadBtn: String
    val encryptDialogTitle: String
    val encryptDialogDesc: String
    val passwordLabel: String
    val confirmPasswordLabel: String
    val passTooShort: String
    val passMismatch: String
    val continueBtn: String
    val encryptedBackupTitle: String
    val encryptedBackupPrompt: String
    val decryptPassLabel: String
    val decryptBtn: String
    val confirmRestoreTitle: String
    val confirmRestoreDesc: String
    val restoreAndReplaceBtn: String
    val externalRestoreWarningMsg: String
    val deleteBackupTitle: String
    val deleteBackupMsg: String
    val lastBackupLabel: String
    val emailBackupTitle: String
    val emailBackupDesc: String
    val backupEmailLabel: String
    val backupEmailHint: String
    val saveEmailBtn: String
    val sendBackupEmailBtn: String
    val sendEncryptedEmailBtn: String
    val emailBtn: String
    val invalidEmailError: String
    val noEmailAppError: String
    val emailBackupSubjectPrefix: String
    val emailRestoreHint: String
    val saveAndReplaceOldBtn: String
    // Settings
    val languageTitle: String
    val appearanceCurrencyBudget: String
    val appThemeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val currencySymbolLabel: String
    val monthlyBudgetLabel: String
    val saveSettingsBtn: String
    // Font Controls
    val fontSettingsTitle: String
    val fontSizeLabel: String
    val fontAutoPhone: String
    val fontSmall: String
    val fontMedium: String
    val fontLarge: String
    val fontXLarge: String
    val fontStyleLabel: String
    val fontStyleModern: String
    val fontStyleSystem: String
    val fontPreviewSample: String
    val customCategoriesTitle: String
    val customShopCatsLabel: String
    val customExpCatsLabel: String
    val noCustomCats: String
    val pinProtectionTitle: String
    val pinInputLabel: String
    val recoveryInputLabel: String
    val recoveryPlaceholder: String
    val savePinBtn: String
    val disablePinBtn: String
    val biometricTitle: String
    val biometricNeedPin: String
    val biometricUnavailable: String
    val biometricDesc: String
    val remindersAutoBackupTitle: String
    val dueNotificationsTitle: String
    val dueNotificationsDesc: String
    val autoBackupTitle: String
    val autoBackupDesc: String
    val googleDriveTitle: String
    val googleDriveDesc: String
    val connectGoogleDriveBtn: String
    val switchGoogleAccountBtn: String
    val disconnectGoogleDriveBtn: String
    val driveConnectedAsLabel: String
    val driveNotConnectedLabel: String
    val driveAutoDailyTitle: String
    val driveAutoDailyDesc: String
    val driveDeleteOldTitle: String
    val driveDeleteOldDesc: String
    val driveBackupNowBtn: String
    val driveRefreshListBtn: String
    val driveBackupsListTitle: String
    val driveBackupsEmpty: String
    val lastDriveBackupLabel: String
    val driveDeleteConfirmMsg: String
    val driveSyncingMsg: String
    val driveUploadSuccessMsg: String
    val driveAuthFailedMsg: String
    val driveManageInBackupHint: String
    val reportDisplaySettingsTitle: String
    val showExtraReportDetailsTitle: String
    val showExtraReportDetailsDesc: String
    val accountStatementTitle: String
    val selectAccountHint: String
    val periodAndExportLabel: String
    val dataManagementTitle: String
    val sampleDataBtn: String
    val clearAllBtn: String
    val devInfoTitle: String
    val devRights: String
    val sampleConfirmMsg: String
    val loadBtn: String
    val clearConfirmMsg: String
    val wipeBtn: String
    val saveCurrencyBudgetBtn: String
    val saveCategoryLimitBtn: String
    val deleteConfirmMsg: String
    // Lock Screen & Common Components
    val enterPinPrompt: String
    val unlockBtn: String
    val biometricUnlockBtn: String
    val forgotPinLink: String
    val recoverAccessTitle: String
    val recoverAccessPrompt: String
    val wrongRecoveryError: String
    val unlockAccessBtn: String
    val forgotPinTitle: String
    val noRecoveryHint: String
    val resetAppBtn: String
    val backBtn: String
    val addCategoryChip: String
    val categoryNameLabel: String
    val categoryNameHint: String
    val cameraBtn: String
    val galleryBtn: String
    val readyToAttach: String
    val receiptViewerPrefix: String
    val neverBackedUp: String
    val bytesUnit: String
    val kbUnit: String
    val mbUnit: String
    // Notifications & Toasts
    val notifChannelName: String
    val notifChannelDesc: String
    val notifTitle: String
    val toastSaved: String
    val toastUpdated: String
    val toastDeleted: String
    val toastSampleLoaded: String
    val toastAllCleared: String
    // Personal Debts, Vouchers & Startup Dhikr
    val navPersonalDebts: String
    val personalDebtsTitle: String
    val personalDebtsSubtitle: String
    val debtOwedByMe: String
    val debtOwedToMe: String
    val debtAllFilter: String
    val debtShowSettled: String
    val addPersonalDebt: String
    val editPersonalDebt: String
    val personNameRequired: String
    val personNameHint: String
    val debtCategoryLabel: String
    val debtDueDateOptional: String
    val netPersonalDebtOwedByMe: String
    val netPersonalDebtOwedToMe: String
    val totalPaidLabel: String
    val remainingLabel: String
    val settlePayBtn: String
    val collectBtn: String
    val recordSettlementTitle: String
    val settlementHistoryTitle: String
    val noPersonalDebtsEmpty: String
    val deletePersonalDebtTitle: String
    val deleteSettlementTitle: String
    val debtDocAttached: String
    val debtDocOptional: String
    val settlementDocOptional: String
    val voucherReceiptTitle: String
    val voucherPaymentTitle: String
    val voucherPromissoryTitle: String
    val issueVoucherBtn: String
    val shareVoucherPdf: String
    val printVoucherBtn: String
    val shareVoucherText: String
    val voucherNoLabel: String
    val voucherPartyLabel: String
    val voucherTypeLabel: String
    val voucherPaidAmountLabel: String
    val voucherOriginalDebtLabel: String
    val voucherRemainingLabel: String
    val voucherDocAttachedNote: String
    val reportPersonalDebts: String
    val personalDebtsReportTableTitle: String
    val navPersonalDebtsShort: String
    val personAccountReportTitle: String
    val tapPersonForReportHint: String
    val tapToViewReport: String
    val debtRecordsCountLabel: String
    val netAccountBalanceLabel: String
    val netBalanceOwedByMeLabel: String
    val netBalanceOwedToMeLabel: String
    val shareAccountReportText: String
    val printAccountReport: String
    val shareAccountReportPdf: String
    val noSettlementsYet: String
    val sectionVisibilityTitle: String
    val sectionVisibilityDesc: String
    val showAllSectionsBtn: String
    val dhikrSettingsTitle: String
    val dhikrEnableLabel: String
    val dhikrLine1Label: String
    val dhikrLine2Label: String
    val dhikrLine3Label: String
    val dhikrSaveBtn: String
    val dhikrResetDefaultBtn: String
    val startUsingAppBtn: String
    val debtMovementPayLabel: String
    val debtMovementReceiveLabel: String
    val debtMovementsSectionLabel: String
    val debtNoMovementsYet: String
    val previewPdfBtn: String
    val pdfPreviewTitle: String
    val pdfZoomInDesc: String
    val pdfZoomOutDesc: String
    val pdfResetZoomDesc: String
    val pdfRenderError: String
    // Shop-First Invoice & Payment Workflow
    val pickShopPurchaseTitle: String
    val pickShopPaymentTitle: String
    val pickShopScrollHint: String
    val owedOnlyFilter: String
    val tapToOpenInvoice: String
    val tapToOpenPayment: String
    val purchaseInvoicePrefix: String
    val paymentVoucherPrefix: String
    val changeShopBtn: String
    val shopPreviousBalanceLabel: String
    val newInvoiceTabLabel: String
    val newPaymentTabLabel: String
    val shopMovementsTabLabel: String
    val payInvoiceBtn: String
    val newInvoiceSameShopBtn: String
    val newPaymentSameShopBtn: String
    val shopInvoicesBtn: String
    val invoiceSavedSuccessMsg: String
    val paymentSavedSuccessMsg: String
    val noShopMovementsYet: String
    // Bottom Navigation Customization & Merged Shop Operations
    val bottomNavCustomizationTitle: String
    val bottomNavCustomizationDesc: String
    val resetBottomNavBtn: String
    val homeAlwaysVisibleNote: String
    val newInvoiceBtn: String
    val shopsDirectoryViewLabel: String
    val allShopsLogViewLabel: String
    val allShopsPaymentsViewLabel: String
    val thisShopOnlyFilter: String
    val payBtnLabel: String
    val searchBtnLabel: String
    val searchScreenHint: String
    val noSearchResults: String
    // Unified Date Filter, Statement Ledger Headers & Home Hub Tiles
    val filterToday: String
    val filterWeek: String
    val filterMonth: String
    val filterYear: String
    val filterSpecificDate: String
    val colDateLabel: String
    val colStatementLabel: String
    val colMovementLabel: String
    val colBalanceLabel: String
    val totalRecordsCountLabel: String
    val actionsMenuDesc: String
    val tileNewPurchase: String
    val tileNewPayment: String
    val tileNewExpense: String
    val tileNewDebt: String
    val tileReports: String
    val tileShops: String
    val tileOperations: String
    val tileCreditPurchases: String
    val tilePaymentsLog: String
    val tileExpensesLog: String
    val tileDebts: String
    val tileDebtForYou: String
    val tileDebtOnYou: String
    val tileShopping: String
    val tileAnalytics: String
    val tileBackup: String
    val tileSettings: String
    val tileAbout: String
    val homeIconsVisibilityTitle: String
    val homeIconsVisibilityDesc: String
    val showAllHomeIconsBtn: String
    val settingsPinnedNote: String
    // Home Groups & Accounting Constitution (Double-Entry, Validation, Universal Export)
    val groupQuickActions: String
    val groupShopsLedgers: String
    val groupPersonalDebts: String
    val groupReportsTools: String
    val invalidDateRequired: String
    val negativeAmountRejected: String
    val doubleEntryTitle: String
    val debitColLabel: String
    val creditColLabel: String
    val balancedStatusLabel: String
    val trialBalanceCountLabel: String
    val overpaymentCreditLabel: String
    // Custom Date Range Search & Modern Color Themes
    val filterDateRange: String
    val selectDateRangeTitle: String
    val rangeFromLabel: String
    val rangeToLabel: String
    val clearRangeBtn: String
    val colorThemeTitle: String
    val colorThemeDesc: String
    val themePaletteRoyalNavy: String
    val themePaletteEmerald: String
    val themePaletteSapphire: String
    val themePaletteAmethyst: String
    val themePaletteCopper: String
    val themePaletteTeal: String
    // PDF Report Color Themes
    val pdfColorThemeTitle: String
    val pdfColorThemeDesc: String
    val pdfThemeMatchApp: String
    val pdfThemeClassicNavy: String
    val pdfThemeEmerald: String
    val pdfThemeSapphire: String
    val pdfThemePurple: String
    val pdfThemeCopper: String
    val pdfThemeCharcoal: String
    // Double-Entry Trial Balance visibility in Reports
    val showDoubleEntryTitle: String
    val showDoubleEntryDesc: String
    val hideTrialBalanceBtn: String
    val showTrialBalanceBtn: String

    fun pdfPageLabel(page: Int, total: Int): String = when (lang) {
        AppLanguage.AR -> "صفحة $page من $total"
        AppLanguage.EN -> "Page $page of $total"
        AppLanguage.FR -> "Page $page sur $total"
    }

    fun subWarningMessage(daysRemaining: Int, customMessage: String): String = when (lang) {
        AppLanguage.AR -> buildString {
            append("تنبيه من BM-SOFT®: متبقي لك $daysRemaining يوم قبل تفعيل نظام الاشتراك السنوي، يرجى التواصل للتفعيل")
            if (customMessage.isNotBlank()) append("\n$customMessage")
        }
        AppLanguage.EN -> buildString {
            append("Notice from BM-SOFT®: $daysRemaining days remaining before annual subscription activation is required. Please contact support to activate.")
            if (customMessage.isNotBlank()) append("\n$customMessage")
        }
        AppLanguage.FR -> buildString {
            append("Avis BM-SOFT® : Il vous reste $daysRemaining jours avant l'activation annuelle requise. Veuillez nous contacter pour activer.")
            if (customMessage.isNotBlank()) append("\n$customMessage")
        }
    }

    fun subDaysRemainingText(days: Int): String = when (lang) {
        AppLanguage.AR -> "متبقي $days يوم"
        AppLanguage.EN -> "$days days left"
        AppLanguage.FR -> "$days jours restants"
    }

    fun reportTitle(type: ReportType): String = when (type) {
        ReportType.ALL -> when (lang) {
            AppLanguage.AR -> "التقرير المالي الشامل"
            AppLanguage.EN -> "Comprehensive Financial Report"
            AppLanguage.FR -> "Rapport financier complet"
        }
        ReportType.PURCHASES -> when (lang) {
            AppLanguage.AR -> "تقرير المشتريات التفصيلي"
            AppLanguage.EN -> "Detailed Purchases Report"
            AppLanguage.FR -> "Rapport détaillé des achats"
        }
        ReportType.PAYMENTS -> when (lang) {
            AppLanguage.AR -> "تقرير التسديدات التفصيلي"
            AppLanguage.EN -> "Detailed Payments Report"
            AppLanguage.FR -> "Rapport détaillé des paiements"
        }
        ReportType.EXPENSES -> when (lang) {
            AppLanguage.AR -> "تقرير المصروفات النقدية"
            AppLanguage.EN -> "Cash Expenses Report"
            AppLanguage.FR -> "Rapport des dépenses en espèces"
        }
        ReportType.PERSONAL_DEBTS -> when (lang) {
            AppLanguage.AR -> "تقرير الديون الشخصية (لي وعليّ)"
            AppLanguage.EN -> "Personal Debts Report (Owed / Receivable)"
            AppLanguage.FR -> "Rapport des dettes personnelles"
        }
    }

    fun daysTiming(days: Int, dueDate: String): String = when (lang) {
        AppLanguage.AR -> when {
            days < 0 -> "متأخر ${kotlin.math.abs(days)} يوم"
            days == 0 -> "مستحق اليوم"
            else -> "خلال $days يوم ($dueDate)"
        }
        AppLanguage.EN -> when {
            days < 0 -> "${kotlin.math.abs(days)}d overdue"
            days == 0 -> "Due today"
            else -> "In $days days ($dueDate)"
        }
        AppLanguage.FR -> when {
            days < 0 -> "${kotlin.math.abs(days)}j de retard"
            days == 0 -> "Échéance aujourd'hui"
            else -> "Dans $days jours ($dueDate)"
        }
    }

    fun whatsAppReminder(shopName: String, amountFormatted: String, dueDate: String): String = when (lang) {
        AppLanguage.AR -> buildString {
            append("السلام عليكم، تحية طيبة من $shopName.\n")
            append("تذكير ودي بخصوص الحساب المستحق: $amountFormatted")
            if (dueDate.isNotBlank()) append(" (موعد السداد: $dueDate)")
            append(".\nتطبيق دفتر حسابي")
        }
        AppLanguage.EN -> buildString {
            append("Hello $shopName,\n")
            append("Friendly reminder regarding the balance due: $amountFormatted")
            if (dueDate.isNotBlank()) append(" (Due date: $dueDate)")
            append(".\nSent via Daftar Hesabi")
        }
        AppLanguage.FR -> buildString {
            append("Bonjour $shopName,\n")
            append("Rappel amical concernant le solde dû : $amountFormatted")
            if (dueDate.isNotBlank()) append(" (Échéance : $dueDate)")
            append(".\nEnvoyé via Daftar Hesabi")
        }
    }

    fun waitSeconds(sec: Int): String = when (lang) {
        AppLanguage.AR -> "انتظر $sec ث"
        AppLanguage.EN -> "Wait ${sec}s"
        AppLanguage.FR -> "Attendre ${sec}s"
    }

    fun tryAfterSeconds(sec: Int): String = when (lang) {
        AppLanguage.AR -> "حاول بعد $sec ثانية"
        AppLanguage.EN -> "Try again in $sec seconds"
        AppLanguage.FR -> "Réessayez dans $sec secondes"
    }

    fun wrongPinAttemptsLeft(left: Int): String = when (lang) {
        AppLanguage.AR -> "رمز خاطئ (متبقي $left محاولات)"
        AppLanguage.EN -> "Wrong PIN ($left attempts left)"
        AppLanguage.FR -> "Code incorrect ($left essais restants)"
    }

    fun notifDueBody(count: Int, firstShopName: String, firstAmount: String): String = when (lang) {
        AppLanguage.AR -> if (count == 1) {
            "موعد سداد قريب/مستحق: $firstShopName ($firstAmount)"
        } else {
            "لديك $count محلات بمواعيد سداد قريبة أو متأخرة، أبرزها: $firstShopName ($firstAmount)"
        }
        AppLanguage.EN -> if (count == 1) {
            "Upcoming/Due payment: $firstShopName ($firstAmount)"
        } else {
            "You have $count shops with due/overdue payments, top: $firstShopName ($firstAmount)"
        }
        AppLanguage.FR -> if (count == 1) {
            "Échéance proche/due : $firstShopName ($firstAmount)"
        } else {
            "Vous avez $count boutiques à échéance, principale : $firstShopName ($firstAmount)"
        }
    }
}

object ArabicStrings : AppStrings {
    override val lang = AppLanguage.AR
    override val appName = "دفتر حسابي"
    override val appTagline = "أمانة الرقم، وراحة البال · بدون إنترنت"
    override val navDashboard = "الرئيسية"
    override val navShops = "المحلات"
    override val navTransactions = "العمليات"
    override val navShopping = "المقاضي"
    override val navReports = "التقارير"
    override val navAnalytics = "التحليلات والقرار"
    override val navAnalyticsShort = "التحليلات"
    override val navBackup = "النسخ الاحتياطي"
    override val navBackupShort = "النسخ"
    override val navSettings = "الإعدادات"
    override val navAbout = "الرؤية والخصوصية والشرح"
    override val navAboutShort = "دليل وأمان"
    override val aboutHubCardTitle = "عن دفتر حسابي · الرؤية والشعار والأمان"
    override val aboutHubCardDesc = "اطّلع على الرؤية والشعار، سياسة الخصوصية والأمان، إخلاء المسؤولية، والشرح التفصيلي لعمل البرنامج."
    override val openAboutHubBtn = "عرض الدليل والخصوصية"
    override val backToHome = "العودة للرئيسية"
    override val lockApp = "قفل التطبيق"
    override val save = "حفظ"
    override val saveChanges = "حفظ التعديلات"
    override val cancel = "إلغاء"
    override val close = "إغلاق"
    override val confirm = "تأكيد"
    override val edit = "تعديل"
    override val delete = "حذف"
    override val add = "إضافة"
    override val share = "مشاركة"
    override val call = "اتصال"
    override val whatsapp = "واتساب"
    override val repeat = "تكرار"
    override val optional = "اختياري"
    override val all = "الكل"
    override val thisMonth = "هذا الشهر"
    override val withReceipt = "بسند مرفق"
    override val viewReceipt = "عرض السند"
    override val receiptShort = "السند"
    override val statusDebtOwed = "عليك دين"
    override val statusCreditYours = "رصيد لك"
    override val statusSettled = "خالص"
    override val deletedShop = "محل محذوف"
    override val backupWarnOverdue = "مر أكثر من أسبوع على آخر نسخة احتياطية."
    override val backupWarnNone = "لم تقم بحفظ نسخة احتياطية بعد."
    override val heroDebtTitle = "إجمالي الديون المتبقية عليك لجميع المحلات"
    override val heroDebtSub = "يتم تحديث الرصيد تلقائياً بعد كل عملية"
    override val quickShop = "محل جديد"
    override val quickPurchase = "فاتورة مشتريات"
    override val quickPayment = "السداد"
    override val quickExpense = "مصروف نقدي"
    override val statCreditPurchases = "المشتريات الآجلة"
    override val statPayments = "التسديدات"
    override val statCashExpenses = "المصاريف النقدية"
    override val statShopsCredit = "المحلات / رصيد لك"
    override val shopDebtSummary = "ملخص ديون المحلات"
    override val noShopsEmpty = "لا توجد محلات مسجلة بعد. ابدأ بإضافة محل من الزر أعلاه."
    override val monthlyBudgetTitle = "ميزانية الشهر"
    override val noMonthlyBudgetHint = "لم تُحدد ميزانية شهرية (يمكنك تحديدها من الإعدادات)"
    override val dueAlertsTitle = "تنبيهات مواعيد السداد"
    override val noDueAlerts = "لا توجد مواعيد سداد قادمة أو متأخرة."
    override val quickPay = "تسديد"
    override val recentOpsTitle = "آخر العمليات"
    override val noRecentOps = "لا توجد عمليات مسجلة بعد."
    override val recurringDueTitle = "فواتير دورية مستحقة هذا الشهر"
    override val postNow = "تسجيل الآن"
    override val postAll = "تسجيل الكل"
    override val categoryBudgetsTitle = "مراقبة سقوف التصنيفات"
    override val healthRepaymentRate = "نسبة السداد"
    override val healthActiveShops = "محلات مدينة"
    override val healthDueBillsCount = "فواتير دورية"
    override val addNewShop = "إضافة محل جديد"
    override val editShop = "تعديل بيانات المحل"
    override val shopNameRequired = "اسم المحل *"
    override val shopNamePlaceholder = "مثال: بقالة الحارة"
    override val shopCategoryLabel = "نوع المحل"
    override val newShopCategoryTitle = "تصنيف محل جديد"
    override val phoneLabel = "رقم الهاتف"
    override val contactsBtn = "الأسماء"
    override val clearPhone = "مسح رقم الهاتف"
    override val pickFromContacts = "اختيار من الأسماء"
    override val openingBalanceLabel = "الرصيد السابق"
    override val nextDueDateLabel = "موعد السداد القادم (اختياري)"
    override val saveShopBtn = "حفظ المحل"
    override val searchShopsHint = "بحث بالاسم أو التصنيف أو الهاتف..."
    override val noMatchingShops = "لا توجد محلات مطابقة."
    override val statementBtn = "كشف"
    override val deleteShopTitle = "حذف المحل"
    override val sortHighestDebt = "الأعلى ديناً"
    override val sortName = "بالاسم"
    override val sortDueSoon = "الأقرب سداداً"
    override val filterHasDebt = "عليك دين"
    override val filterHasCredit = "رصيد لك"
    override val filterSettled = "خالص"
    override val viewAllBtn = "عرض الكل"
    override val viewAllOpsBtn = "عرض كل العمليات"
    override val setBudgetBtn = "تحديد ميزانية"
    override val owedShopsCountLabel = "محلات تطلبك"
    override val creditShopsCountLabel = "محلات لك رصيد عندها"
    override val extraShopOptionsLabel = "خيارات إضافية (رقم الهاتف، الرصيد السابق، موعد السداد)"
    override val sortLabel = "ترتيب"
    override val tabPurchases = "المشتريات"
    override val tabPayments = "التسديدات"
    override val tabExpenses = "المصاريف"
    override val addShopFirstPurchases = "لا توجد محلات مسجلة بعد. أضف محلاً أولاً لتسجيل فواتير المشتريات."
    override val addShopFirstPayments = "لا توجد محلات مسجلة بعد. أضف محلاً أولاً لتسجيل التسديدات."
    override val addShopBtn = "إضافة محل"
    override val recordPurchaseTitle = "تسجيل فاتورة مشتريات"
    override val editPurchaseTitle = "تعديل فاتورة مشتريات"
    override val shopLabel = "المحل"
    override val addShopFirstPlaceholder = "أضف محلاً أولاً"
    override val dateLabel = "التاريخ"
    override val purchaseDescRequired = "تفاصيل الأصناف أو المشتريات *"
    override val purchaseDescPlaceholder = "مثال: سكر، أرز، زيت"
    override val invoiceTotalRequired = "إجمالي الفاتورة *"
    override val paidCashLabel = "المدفوع نقداً"
    override val purchaseReceiptAttached = "يوجد سند مرفق حالياً مع هذه الفاتورة."
    override val removeReceipt = "إزالة السند"
    override val receiptPhotoOptional = "صورة السند أو الفاتورة (اختياري)"
    override val saveInvoiceBtn = "حفظ الفاتورة"
    override val purchasesLogTitle = "سجل المشتريات"
    override val searchPurchasesHint = "بحث بالمحل أو التفاصيل..."
    override val creditOnlyFilter = "آجل فقط"
    override val allShopsFilter = "كل المحلات"
    override val noMatchingPurchases = "لا توجد فواتير مطابقة."
    override val deletePurchaseTitle = "حذف الفاتورة"
    override val recordPaymentTitle = "تسجيل تسديد"
    override val editPaymentTitle = "تعديل تسديد"
    override val paymentDateLabel = "تاريخ التسديد"
    override val notesLabel = "ملاحظات"
    override val paymentAmountRequired = "المبلغ المسدد *"
    override val paymentReceiptAttached = "يوجد سند قبض مرفق حالياً مع هذا التسديد."
    override val paymentPhotoOptional = "صورة سند القبض (اختياري)"
    override val savePaymentBtn = "حفظ التسديد"
    override val paymentsLogTitle = "سجل التسديدات"
    override val searchPaymentsHint = "بحث بالمحل أو الملاحظات..."
    override val noMatchingPayments = "لا توجد تسديدات مطابقة."
    override val deletePaymentTitle = "حذف التسديد"
    override val recordExpenseTitle = "تسجيل مصروف نقدي"
    override val editExpenseTitle = "تعديل مصروف نقدي"
    override val categoryLabel = "التصنيف"
    override val newExpenseCategoryTitle = "تصنيف مصروف جديد"
    override val expenseDescRequired = "بيان المصروف *"
    override val expenseDescPlaceholder = "مثال: شراء خبز"
    override val amountRequired = "المبلغ *"
    override val expenseReceiptAttached = "يوجد إيصال مرفق حالياً مع هذا المصروف."
    override val removeReceiptExp = "إزالة الإيصال"
    override val receiptExpensePhotoOptional = "صورة الإيصال (اختياري)"
    override val saveExpenseBtn = "حفظ المصروف"
    override val expensesLogTitle = "سجل المصاريف النقدية"
    override val searchExpensesHint = "بحث بالتصنيف أو البيان..."
    override val allCategoriesFilter = "كل التصنيفات"
    override val noMatchingExpenses = "لا توجد مصاريف مطابقة."
    override val deleteExpenseTitle = "حذف المصروف"
    override val cashWord = "نقد"
    override val creditWord = "دين"
    override val fullCreditChip = "آجل بالكامل"
    override val fullCashChip = "مدفوع بالكامل"
    override val payFullDebtBtn = "تسديد كامل الدين"
    override val recordPurchaseToggle = "تسجيل فاتورة مشتريات"
    override val recordPaymentToggle = "تسجيل تسديد"
    override val recordExpenseToggle = "تسجيل مصروف نقدي"
    override val recurringBillsTitle = "المصاريف الدورية الثابتة"
    override val manageRecurringBtn = "إدارة الدورية"
    override val addRecurringBill = "إضافة مصروف دوري"
    override val editRecurringBill = "تعديل المصروف الدوري"
    override val billTitleRequired = "اسم الفاتورة / المصروف *"
    override val billTitlePlaceholder = "مثال: إيجار، كهرباء، إنترنت"
    override val billDayOfMonthLabel = "يوم الاستحقاق بالشهر (1-31)"
    override val billActiveLabel = "تفعيل التذكير الشهري"
    override val noRecurringBills = "لا توجد مصاريف دورية مسجلة بعد."
    override val billPostedThisMonth = "مسجلة هذا الشهر"
    override val billPendingThisMonth = "بانتظار التسجيل"
    override val categoryBudgetsSection = "سقوف ميزانية التصنيفات"
    override val addCategoryBudgetBtn = "تحديد سقف تصنيف"
    override val categoryLimitLabel = "الحد الأقصى الشهري *"
    override val noCategoryBudgets = "لم يتم تحديد سقف لأي تصنيف بعد."
    override val shoppingListTitle = "قائمة مقاضي المنزل"
    override val itemNameRequired = "اسم الصنف *"
    override val itemNamePlaceholder = "مثال: سكر"
    override val qtyLabel = "الكمية"
    override val qtyPlaceholder = "2 كيلو"
    override val estimatedPriceLabel = "السعر التقديري (اختياري)"
    override val addToListBtn = "إضافة للقائمة"
    override val shoppingListHint = "قائمة المقاضي مستقلة، ويمكنك تحويل الأصناف المشتراة إلى فاتورة مشتريات بضغطة واحدة."
    override val transferToPurchase = "تسجيل كفاتورة"
    override val clearPurchased = "حذف المشتراة"
    override val shareListBtn = "مشاركة القائمة"
    override val emptyListMsg = "القائمة فارغة."
    override val deleteItemDesc = "حذف الصنف"
    override val unitKg = "كيلو"
    override val unitPiece = "حبة"
    override val unitCarton = "كرتون"
    override val unitPack = "ربطة"
    override val pendingSectionLabel = "متبقي للشراء"
    override val purchasedSectionLabel = "تم شراؤه"
    override val estimatedTotalLabel = "التكلفة التقديرية"
    override val reportAll = "التقرير الشامل"
    override val reportPurchases = "تقرير المشتريات"
    override val reportPayments = "تقرير التسديدات"
    override val reportExpenses = "تقرير المصروفات"
    override val fromDate = "من تاريخ"
    override val toDate = "إلى تاريخ"
    override val shopOptional = "المحل (اختياري)"
    override val categoryOptional = "تصنيف المصروف (اختياري)"
    override val presetThisMonth = "هذا الشهر"
    override val presetLastMonth = "الشهر الماضي"
    override val presetLast30 = "آخر 30 يوم"
    override val presetAllTime = "كل الفترات"
    override val printPdfBtn = "طباعة / PDF"
    override val exportCsvBtn = "تصدير CSV"
    override val sharePdfBtn = "مشاركة PDF"
    override val shareTextBtn = "مشاركة نص"
    override val invalidDateRange = "تاريخ البداية أكبر من تاريخ النهاية."
    override val analyticsTitle = "التحليل الشهري (آخر 6 أشهر)"
    override val analyticsEmpty = "ستظهر الرسوم البيانية هنا عند تسجيل المشتريات أو التسديدات أو المصاريف."
    override val purchasesWord = "المشتريات"
    override val paymentsWord = "التسديدات"
    override val expensesWord = "المصاريف"
    override val shopBreakdownPayments = "توزيع التسديدات حسب المحلات"
    override val shopBreakdownPurchases = "تحليل المشتريات حسب المحلات"
    override val expenseBreakdownTitle = "توزيع المصاريف حسب التصنيف"
    override val whatsappTextBtn = "واتساب / نص"
    override val noMovementsPeriod = "لا توجد حركات خلال هذه الفترة."
    override val reportDetailsTitle = "تفاصيل التقرير"
    override val noOpsPeriod = "لا توجد عمليات في هذه الفترة."
    override val devFooterTitle = "تذييل التقرير المعتمد (BM-SOFT®)"
    override val devFooterLine = "تصميم وتطوير: BM-SOFT® — جميع الحقوق محفوظة"
    override val reportSummaryBoxTitle = "الملخص التنفيذي السريع"
    override val selectedPeriodLabel = "الفترة المحددة"
    override val openAnalyticsShortcut = "فتح التحليلات واتخاذ القرار"
    override val openReportsShortcut = "الذهاب إلى التقارير"
    override val totalBalanceBottomLabel = "صافي الرصيد"
    override val currentLedgerBalanceLabel = "إجمالي الرصيد المتبقي عليك بالدفتر"
    override val purchasesReportTableTitle = "سجل فواتير المشتريات"
    override val paymentsReportTableTitle = "سجل عمليات التسديد"
    override val expensesReportTableTitle = "سجل المصروفات النقدية"
    override val allOpsReportTableTitle = "كشف الحركات الشامل"
    override val typeColWord = "القسم"
    override val detailsColWord = "البيان / التفاصيل"
    override val filterAndExportOptionsTitle = "خيارات التصفية والتصدير"
    override val periodPurchasesLabel = "مشتريات الفترة"
    override val periodPaymentsLabel = "تسديدات الفترة"
    override val periodExpensesLabel = "مصاريف نقدية"
    override val netMovementLabel = "صافي الحركة"
    override val totalCashOutflowLabel = "إجمالي النقد المدفوع"
    override val healthScoreTitle = "مؤشر الصحة المالية"
    override val recommendationsTitle = "توصيات ذكية لاتخاذ القرار"
    override val monthComparisonTitle = "مقارنة هذا الشهر بالشهر الماضي"
    override val spendingPaceTitle = "وتيرة الصرف وتوقع نهاية الشهر"
    override val debtPriorityTitle = "تركّز الديون وأولوية السداد"
    override val cashVsCreditTitle = "نسبة الشراء النقدي مقابل الآجل"
    override val recurringLoadTitle = "التزامات الفواتير الدورية الشهرية"
    override val shareOfDebtLabel = "نسبة من إجمالي الدين"
    override val dailyAvgLabel = "المتوسط اليومي"
    override val projectedMonthLabel = "التوقع لنهاية الشهر"
    override val safeDailyLabel = "الحد اليومي الآمن"
    override val vsLastMonthLabel = "مقارنة بالشهر الماضي"
    override val newThisMonthLabel = "جديد هذا الشهر"
    override val paceDisclaimer = "تقدير تقريبي بناءً على متوسط الصرف اليومي هذا الشهر."
    override val loadMoreRowsBtn = "عرض 100 عملية إضافية"
    override val backupSectionTitle = "النسخ الاحتياطي اليدوي والتلقائي"
    override val backupInfoBanner = "النسخ التلقائي نهاية كل يوم يحفظ آخر نسخة معدلة فقط في الجهاز ويحذف الأقدم لتوفير المساحة. كما يمكنك أخذ نسخة يدوية أو إرسالها لبريدك الإلكتروني بأي وقت."
    override val saveBackupInFolder = "حفظ نسخة يدوية جديدة في الجهاز"
    override val saveDownloadJson = "تنزيل ملف JSON"
    override val shareBackupBtn = "مشاركة النسخة"
    override val exportEncryptedBtn = "تصدير مشفر"
    override val shareEncryptedBtn = "مشاركة مشفرة"
    override val restoreExternalTitle = "استعادة من البريد أو ملف خارجي"
    override val restoreExternalDesc = "اضغط على ملف النسخة في بريدك الإلكتروني لفتحه مباشرة، أو اختر ملف النسخة (.json) المحفوظ على جهازك:"
    override val pickJsonRestoreBtn = "اختيار ملف من الجهاز أو التنزيلات"
    override val backupFolderTitle = "النسخ المحفوظة على الجهاز (Hesab-AlBayt-Backups)"
    override val folderEmpty = "لا توجد نسخ محفوظة في المجلد حالياً."
    override val restoreBtn = "استعادة"
    override val downloadBtn = "تنزيل"
    override val encryptDialogTitle = "تشفير النسخة الاحتياطية"
    override val encryptDialogDesc = "أدخل كلمة مرور لحماية النسخة بتشفير AES-256. لن تتمكن من استعادتها بدون هذه الكلمة."
    override val passwordLabel = "كلمة المرور (4 أحرف فأكثر)"
    override val confirmPasswordLabel = "تأكيد كلمة المرور"
    override val passTooShort = "كلمة المرور قصيرة جداً (4 أحرف فأكثر)."
    override val passMismatch = "كلمتا المرور غير متطابقتين."
    override val continueBtn = "متابعة"
    override val encryptedBackupTitle = "نسخة احتياطية مشفرة"
    override val encryptedBackupPrompt = "أدخل كلمة المرور لفك تشفير النسخة الاحتياطية قبل الاستعادة:"
    override val decryptPassLabel = "كلمة مرور فك التشفير"
    override val decryptBtn = "فك التشفير"
    override val confirmRestoreTitle = "تأكيد استعادة النسخة"
    override val confirmRestoreDesc = "سيتم استبدال البيانات الحالية بما يلي:"
    override val restoreAndReplaceBtn = "استعادة واستبدال"
    override val externalRestoreWarningMsg = "تنبيه استبدال كامل: اختيار ملف نسخة احتياطية سيستبدل جميع بياناتك الحالية المسجلة في التطبيق. هل تريد المتابعة لاختيار الملف؟"
    override val deleteBackupTitle = "حذف النسخة الاحتياطية"
    override val deleteBackupMsg = "هل تريد حذف ملف النسخة الاحتياطية هذا نهائياً؟"
    override val lastBackupLabel = "آخر نسخة محفوظة"
    override val emailBackupTitle = "النسخ الاحتياطي عبر البريد الإلكتروني"
    override val emailBackupDesc = "احفظ بريدك الإلكتروني لإرسال نسخة كاملة (أو مشفرة بكلمة سر) إلى بريدك لضمان عدم ضياع بياناتك عند تغيير أو تلف الهاتف:"
    override val backupEmailLabel = "البريد الإلكتروني للنسخ الاحتياطي"
    override val backupEmailHint = "مثال: name@gmail.com"
    override val saveEmailBtn = "حفظ البريد"
    override val sendBackupEmailBtn = "إرسال نسخة إلى بريدي"
    override val sendEncryptedEmailBtn = "إرسال نسخة مشفرة لبريدي"
    override val emailBtn = "إرسال للبريد"
    override val invalidEmailError = "يرجى إدخال بريد إلكتروني صحيح أولاً."
    override val noEmailAppError = "لا يوجد تطبيق بريد إلكتروني مثبت على الجهاز."
    override val emailBackupSubjectPrefix = "نسخة احتياطية — دفتر حسابي"
    override val emailRestoreHint = "لاستعادة نسخة من بريدك: افتح الرسالة في تطبيق البريد واضغط على المرفق أو نزّله ثم اختره من زر الاستعادة أدناه."
    override val saveAndReplaceOldBtn = "تحديث النسخة وحذف الأقدم"
    override val languageTitle = "اللغة / Language / Langue"
    override val appearanceCurrencyBudget = "المظهر والعملة والميزانية الشهرية"
    override val appThemeLabel = "مظهر التطبيق"
    override val themeSystem = "تلقائي"
    override val themeLight = "فاتح"
    override val themeDark = "داكن"
    override val currencySymbolLabel = "رمز العملة"
    override val monthlyBudgetLabel = "الميزانية الشهرية (0 لإلغاء التتبع)"
    override val saveSettingsBtn = "حفظ الإعدادات"
    override val fontSettingsTitle = "حجم الخط ونوعه"
    override val fontSizeLabel = "حجم الخط"
    override val fontAutoPhone = "تلقائي (الهاتف)"
    override val fontSmall = "صغير"
    override val fontMedium = "متوسط"
    override val fontLarge = "كبير"
    override val fontXLarge = "كبير جداً"
    override val fontStyleLabel = "نوع الخط"
    override val fontStyleModern = "خط عصري واضح (Cairo)"
    override val fontStyleSystem = "خط النظام الافتراضي"
    override val fontPreviewSample = "معاينة: دفعت 1,250 ر.ي — رصيد البقالة محدث وواضح."
    override val customCategoriesTitle = "إدارة التصنيفات المخصصة"
    override val customShopCatsLabel = "تصنيفات المحلات المخصصة"
    override val customExpCatsLabel = "تصنيفات المصاريف المخصصة"
    override val noCustomCats = "لا توجد تصنيفات مخصصة."
    override val pinProtectionTitle = "حماية التطبيق برمز دخول (PIN)"
    override val pinInputLabel = "تعيين أو تغيير رمز الدخول (4 أرقام فأكثر)"
    override val recoveryInputLabel = "عبارة استرداد عند نسيان الرمز (اختياري)"
    override val recoveryPlaceholder = "مثال: كلمة سرية"
    override val savePinBtn = "حفظ وتشفير الحماية"
    override val disablePinBtn = "إلغاء القفل"
    override val biometricTitle = "الفتح ببصمة الإصبع / الوجه"
    override val biometricNeedPin = "عيّن رمز PIN أولاً لتفعيل الفتح بالبصمة"
    override val biometricUnavailable = "الجهاز غير مهيأ ببصمة أو قفل حيوي حالياً"
    override val biometricDesc = "يسمح بالفتح السريع بالبصمة مع إبقاء رمز PIN كبديل"
    override val remindersAutoBackupTitle = "التنبيهات والنسخ التلقائي"
    override val dueNotificationsTitle = "تذكير بمواعيد السداد"
    override val dueNotificationsDesc = "فحص يومي في الخلفية وإشعار عند اقتراب أو حلول موعد سداد أي محل"
    override val autoBackupTitle = "نسخ احتياطي تلقائي نهاية كل يوم"
    override val autoBackupDesc = "يحفظ نسخة محدثة تلقائياً الساعة 11:30 مساءً على الجهاز ويحذف النسخ الأقدم للإبقاء على النسخة المعدلة فقط"
    override val googleDriveTitle = "النسخ الاحتياطي في Google Drive"
    override val googleDriveDesc = "ارفع نسخك تلقائياً كل يوم إلى حساب Google Drive الخاص ببريدك، واحذف النسخ القديمة أو استعد أي نسخة مباشرة."
    override val connectGoogleDriveBtn = "ربط حساب Google Drive"
    override val switchGoogleAccountBtn = "تغيير الحساب"
    override val disconnectGoogleDriveBtn = "فصل الحساب"
    override val driveConnectedAsLabel = "الحساب المرتبط"
    override val driveNotConnectedLabel = "غير مرتبط بأي حساب Google بعد"
    override val driveAutoDailyTitle = "رفع تلقائي يومي إلى Google Drive"
    override val driveAutoDailyDesc = "يرفع نسخة محدثة تلقائياً كل يوم إلى حسابك في Google Drive إذا كانت لديك بيانات"
    override val driveDeleteOldTitle = "حذف النسخ القديمة في Google Drive"
    override val driveDeleteOldDesc = "يحذف النسخ الأقدم في مجلد التطبيق داخل Google Drive تلقائياً بعد نجاح رفع النسخة الجديدة"
    override val driveBackupNowBtn = "رفع نسخة إلى Google Drive الآن"
    override val driveRefreshListBtn = "تحديث"
    override val driveBackupsListTitle = "النسخ المحفوظة في Google Drive"
    override val driveBackupsEmpty = "لا توجد نسخ احتياطية محفوظة في Google Drive بعد."
    override val lastDriveBackupLabel = "آخر رفع إلى Drive"
    override val driveDeleteConfirmMsg = "سيتم حذف هذه النسخة من حسابك في Google Drive نهائياً."
    override val driveSyncingMsg = "جاري مزامنة Google Drive..."
    override val driveUploadSuccessMsg = "تم رفع النسخة إلى Google Drive بنجاح."
    override val driveAuthFailedMsg = "تعذر إكمال ربط حساب Google Drive على هذا الجهاز."
    override val driveManageInBackupHint = "اربط حسابك من شاشة «النسخ الاحتياطي» لتفعيل الرفع اليومي إلى Drive."
    override val reportDisplaySettingsTitle = "عرض قسم التقارير"
    override val showExtraReportDetailsTitle = "إظهار تفاصيل التقارير الإضافية"
    override val showExtraReportDetailsDesc = "إظهار تبويبات التقارير وأقسام المشتريات والتسديدات والمصاريف وصافي الحركة (الافتراضي يعرض كشف الحساب فقط لتسهيل القراءة)"
    override val accountStatementTitle = "كشف الحساب"
    override val selectAccountHint = "اختر المحل أو الحساب لعرض حركاته"
    override val periodAndExportLabel = "تحديد الفترة والتصدير (PDF / طباعة / مشاركة)"
    override val dataManagementTitle = "إدارة البيانات"
    override val sampleDataBtn = "بيانات تجريبية"
    override val clearAllBtn = "مسح جميع البيانات"
    override val devInfoTitle = "معلومات المطور والتواصل (BM-SOFT®)"
    override val devRights = "حقوق الملكية محفوظة BM-SOFT®"
    override val sampleConfirmMsg = "سيتم استبدال البيانات الحالية ببيانات تجريبية للمعاينة."
    override val loadBtn = "تحميل"
    override val clearConfirmMsg = "تحذير نهائي: سيتم مسح كافة المحلات والفواتير والتسديدات والمصاريف وصور السندات نهائياً ولا يمكن التراجع إلا عبر نسخة احتياطية."
    override val wipeBtn = "مسح نهائي"
    override val saveCurrencyBudgetBtn = "حفظ المظهر والعملة والميزانية"
    override val saveCategoryLimitBtn = "حفظ سقف التصنيف"
    override val deleteConfirmMsg = "هل أنت متأكد من الحذف؟ لا يمكن التراجع عن هذه العملية."
    override val enterPinPrompt = "أدخل رمز الدخول للمتابعة"
    override val unlockBtn = "دخول"
    override val biometricUnlockBtn = "فتح بالبصمة"
    override val forgotPinLink = "نسيت الرمز؟"
    override val recoverAccessTitle = "استرداد الدخول"
    override val recoverAccessPrompt = "أدخل عبارة الاسترداد لإلغاء القفل:"
    override val wrongRecoveryError = "عبارة الاسترداد غير صحيحة"
    override val unlockAccessBtn = "إلغاء القفل"
    override val forgotPinTitle = "نسيت الرمز"
    override val noRecoveryHint = "لم تُضف عبارة استرداد. يمكنك تصفير التطبيق لفتحه."
    override val resetAppBtn = "تصفير التطبيق"
    override val backBtn = "تراجع"
    override val addCategoryChip = "تصنيف"
    override val categoryNameLabel = "اسم التصنيف"
    override val categoryNameHint = "اكتب اسم التصنيف..."
    override val cameraBtn = "تصوير"
    override val galleryBtn = "إرفاق"
    override val readyToAttach = "جاهز للربط عند الحفظ"
    override val receiptViewerPrefix = "استدعاء السند"
    override val neverBackedUp = "لم يتم أخذ نسخة احتياطية بعد"
    override val bytesUnit = "بايت"
    override val kbUnit = "ك.ب"
    override val mbUnit = "م.ب"
    override val notifChannelName = "تذكير مواعيد السداد"
    override val notifChannelDesc = "إشعارات مواعيد سداد ديون المحلات المستحقة"
    override val notifTitle = "تذكير سداد — دفتر حسابي"
    override val toastSaved = "تم الحفظ بنجاح."
    override val toastUpdated = "تم التحديث بنجاح."
    override val toastDeleted = "تم الحذف بنجاح."
    override val toastSampleLoaded = "تم تحميل البيانات التجريبية."
    override val toastAllCleared = "تم مسح جميع البيانات."
    override val navPersonalDebts = "ديون لي وعليّ"
    override val personalDebtsTitle = "الديون الشخصية (لي وعليّ)"
    override val personalDebtsSubtitle = "تتبّع الديون التي عليك والتي لك عند الآخرين مع السندات والمستندات"
    override val debtOwedByMe = "ديون عليّ"
    override val debtOwedToMe = "ديون لي عند الآخرين"
    override val debtAllFilter = "الكل"
    override val debtShowSettled = "إظهار الخالصة"
    override val addPersonalDebt = "إضافة دين شخصي"
    override val editPersonalDebt = "تعديل الدين الشخصي"
    override val personNameRequired = "اسم الشخص أو الجهة *"
    override val personNameHint = "مثال: محمد علي"
    override val debtCategoryLabel = "سبب / تصنيف الدين"
    override val debtDueDateOptional = "تاريخ الاستحقاق (اختياري)"
    override val netPersonalDebtOwedByMe = "متبقي عليّ للآخرين"
    override val netPersonalDebtOwedToMe = "متبقي لي عند الآخرين"
    override val totalPaidLabel = "المدفوع / المستلم"
    override val remainingLabel = "المتبقي"
    override val settlePayBtn = "سداد دفعة"
    override val collectBtn = "استلام دفعة"
    override val recordSettlementTitle = "تسجيل دفعة سداد / استلام"
    override val settlementHistoryTitle = "سجل الدفعات والسندات"
    override val noPersonalDebtsEmpty = "لا توجد ديون شخصية مسجلة بعد. أضف ديناً عليك أو لك من الزر أعلاه."
    override val deletePersonalDebtTitle = "حذف سجل الدين"
    override val deleteSettlementTitle = "حذف الدفعة"
    override val debtDocAttached = "يوجد مستند / صورة مرفقة مع هذا السجل."
    override val debtDocOptional = "تصوير أو إرفاق مستند / إقرار (اختياري)"
    override val settlementDocOptional = "تصوير أو إرفاق سند السداد / الاستلام (اختياري)"
    override val voucherReceiptTitle = "سند قبض"
    override val voucherPaymentTitle = "سند دفع"
    override val voucherPromissoryTitle = "سند التزام مالي"
    override val issueVoucherBtn = "إصدار سند"
    override val shareVoucherPdf = "مشاركة السند PDF"
    override val printVoucherBtn = "طباعة السند"
    override val shareVoucherText = "مشاركة نص السند"
    override val voucherNoLabel = "رقم السند"
    override val voucherPartyLabel = "الطرف المقابل"
    override val voucherTypeLabel = "نوع السند"
    override val voucherPaidAmountLabel = "مبلغ الدفعة"
    override val voucherOriginalDebtLabel = "أصل الدين"
    override val voucherRemainingLabel = "المتبقي بعد السند"
    override val voucherDocAttachedNote = "مرتبط بصورة مستند موثقة داخل التطبيق"
    override val reportPersonalDebts = "الديون الشخصية"
    override val personalDebtsReportTableTitle = "كشف الديون الشخصية (لي وعليّ)"
    override val navPersonalDebtsShort = "الديون"
    override val personAccountReportTitle = "تقرير حساب"
    override val tapPersonForReportHint = "اضغط على أي اسم لعرض تقرير حسابه وتفاصيل الدفعات والسندات"
    override val tapToViewReport = "التقرير ›"
    override val debtRecordsCountLabel = "السجلات"
    override val netAccountBalanceLabel = "صافي الحساب"
    override val netBalanceOwedByMeLabel = "المتبقي عليك له"
    override val netBalanceOwedToMeLabel = "المتبقي لك عنده"
    override val shareAccountReportText = "مشاركة التقرير"
    override val printAccountReport = "طباعة التقرير"
    override val shareAccountReportPdf = "مشاركة PDF"
    override val noSettlementsYet = "لا توجد دفعات سداد أو استلام مسجلة بعد."
    override val sectionVisibilityTitle = "إظهار وإخفاء الأقسام"
    override val sectionVisibilityDesc = "تحكم في الأقسام الظاهرة في الشريط والتنقل لتبسيط الواجهة حسب احتياجك."
    override val showAllSectionsBtn = "إظهار جميع الأقسام"
    override val dhikrSettingsTitle = "رسالة الذكر عند فتح التطبيق"
    override val dhikrEnableLabel = "إظهار رسالة الذكر عند التشغيل"
    override val dhikrLine1Label = "السطر الأول (الافتتاحية)"
    override val dhikrLine2Label = "السطر الثاني (الصلاة على النبي)"
    override val dhikrLine3Label = "السطر الثالث (التذكير بالله)"
    override val dhikrSaveBtn = "حفظ رسالة الذكر"
    override val dhikrResetDefaultBtn = "استعادة النص الافتراضي"
    override val startUsingAppBtn = "بدء استخدام البرنامج"
    override val debtMovementPayLabel = "حركة دفع (سداد)"
    override val debtMovementReceiveLabel = "حركة استلام (تحصيل)"
    override val debtMovementsSectionLabel = "حركات الدفع والاستلام"
    override val debtNoMovementsYet = "لم تُسجل حركات دفع أو استلام لهذا الدين بعد"
    override val previewPdfBtn = "معاينة PDF"
    override val pdfPreviewTitle = "معاينة التقرير PDF"
    override val pdfZoomInDesc = "تكبير"
    override val pdfZoomOutDesc = "تصغير"
    override val pdfResetZoomDesc = "الحجم الافتراضي 100%"
    override val pdfRenderError = "تعذر عرض معاينة ملف PDF على هذا الجهاز."
    override val pickShopPurchaseTitle = "اختر المحل — فاتورة مشتريات"
    override val pickShopPaymentTitle = "اختر المحل المطلوب سداده"
    override val pickShopScrollHint = "مرّر أو ابحث لاختيار المحل وعرض رصيده وفواتيره"
    override val owedOnlyFilter = "عليك دين فقط"
    override val tapToOpenInvoice = "فتح الفاتورة ›"
    override val tapToOpenPayment = "فتح السداد ›"
    override val purchaseInvoicePrefix = "فاتورة مشتريات"
    override val paymentVoucherPrefix = "سند سداد"
    override val changeShopBtn = "تغيير المحل"
    override val shopPreviousBalanceLabel = "الرصيد السابق للمحل"
    override val newInvoiceTabLabel = "فاتورة جديدة"
    override val newPaymentTabLabel = "سند سداد"
    override val shopMovementsTabLabel = "سجل الحركات والفواتير"
    override val payInvoiceBtn = "سداد فاتورة"
    override val newInvoiceSameShopBtn = "فاتورة جديدة لنفس المحل"
    override val newPaymentSameShopBtn = "سند سداد جديد لنفس المحل"
    override val shopInvoicesBtn = "فواتير المحل"
    override val invoiceSavedSuccessMsg = "تم حفظ الفاتورة بنجاح وتحديث رصيد المحل."
    override val paymentSavedSuccessMsg = "تم حفظ سند السداد بنجاح وتحديث رصيد المحل."
    override val noShopMovementsYet = "لا توجد فواتير أو حركات مسجلة لهذا المحل بعد."
    override val bottomNavCustomizationTitle = "تخصيص أيقونات الشريط السفلي"
    override val bottomNavCustomizationDesc = "أضف أو أخفِ أي أيقونة قسم في الشريط السفلي لترتيب التطبيق حسب احتياجك."
    override val resetBottomNavBtn = "استعادة الافتراضي"
    override val homeAlwaysVisibleNote = "أيقونة الرئيسية تبقى ظاهرة دائماً كشاشة أساسية."
    override val newInvoiceBtn = "فاتورة جديدة"
    override val shopsDirectoryViewLabel = "قائمة المحلات"
    override val allShopsLogViewLabel = "سجل المشتريات (كل المحلات)"
    override val allShopsPaymentsViewLabel = "سجل التسديدات (كل المحلات)"
    override val thisShopOnlyFilter = "هذا المحل"
    override val payBtnLabel = "تسديد"
    override val searchBtnLabel = "بحث"
    override val searchScreenHint = "ابحث في هذه الشاشة..."
    override val noSearchResults = "لا توجد نتائج مطابقة للبحث."
    override val filterToday = "اليوم"
    override val filterWeek = "الأسبوع"
    override val filterMonth = "الشهر"
    override val filterYear = "السنة"
    override val filterSpecificDate = "تاريخ معين"
    override val colDateLabel = "التاريخ"
    override val colStatementLabel = "البيان"
    override val colMovementLabel = "الحركة"
    override val colBalanceLabel = "الرصيد"
    override val totalRecordsCountLabel = "السجلات"
    override val actionsMenuDesc = "خيارات السجل"
    override val tileNewPurchase = "فاتورة شراء"
    override val tileNewPayment = "تسديد"
    override val tileNewExpense = "مصروف"
    override val tileNewDebt = "دين"
    override val tileReports = "التقارير"
    override val tileShops = "المحلات"
    override val tileOperations = "سجل العمليات"
    override val tileCreditPurchases = "المشتريات الآجلة"
    override val tilePaymentsLog = "سجل التسديدات"
    override val tileExpensesLog = "المصاريف النقدية"
    override val tileDebts = "الديون"
    override val tileDebtForYou = "دين لك"
    override val tileDebtOnYou = "دين عليك"
    override val tileShopping = "المقاضي"
    override val tileAnalytics = "التحليلات"
    override val tileBackup = "النسخ الاحتياطي"
    override val tileSettings = "الإعدادات"
    override val tileAbout = "الدليل"
    override val homeIconsVisibilityTitle = "أيقونات الشاشة الرئيسية"
    override val homeIconsVisibilityDesc = "أظهر أو أخفِ أي أيقونة من الشاشة الرئيسية، مع بقاء الإعدادات ظاهرة."
    override val showAllHomeIconsBtn = "إظهار جميع الأيقونات"
    override val settingsPinnedNote = "أيقونة الإعدادات تبقى ظاهرة دائماً لكي لا تفقد الوصول."
    override val groupQuickActions = "العمليات السريعة"
    override val groupShopsLedgers = "المحلات والسجلات"
    override val groupPersonalDebts = "الديون الشخصية (لي وعليّ)"
    override val groupReportsTools = "التقارير والأدوات"
    override val invalidDateRequired = "يجب اختيار تاريخ صحيح؛ لا يُسمح بترك التاريخ فارغاً."
    override val negativeAmountRejected = "لا يُسمح بإدخال مبالغ سالبة أو غير صالحة."
    override val doubleEntryTitle = "ميزان القيد المزدوج"
    override val debitColLabel = "مدين"
    override val creditColLabel = "دائن"
    override val balancedStatusLabel = "القيد متوازن 100%"
    override val trialBalanceCountLabel = "عدد القيود المتوازنة"
    override val overpaymentCreditLabel = "رصيد دائن / فائض سداد"
    override val filterDateRange = "فترة من - إلى"
    override val selectDateRangeTitle = "تحديد فترة البحث"
    override val rangeFromLabel = "من تاريخ"
    override val rangeToLabel = "إلى تاريخ"
    override val clearRangeBtn = "مسح الفترة"
    override val colorThemeTitle = "ألوان وثيمات عصرية"
    override val colorThemeDesc = "اختر الطابع اللوني المفضل للتطبيق (يعمل مع الفاتح والداكن)"
    override val themePaletteRoyalNavy = "كحلي ملكي وذهبي"
    override val themePaletteEmerald = "زمردي عصري"
    override val themePaletteSapphire = "ياقوتي أزرق"
    override val themePaletteAmethyst = "بنفسجي جمشت"
    override val themePaletteCopper = "نحاسي دافئ"
    override val themePaletteTeal = "فيروزي أنيق"
    override val pdfColorThemeTitle = "ألوان وتصميم تقارير PDF"
    override val pdfColorThemeDesc = "اختر نظام الألوان المستخدم عند تصدير أو طباعة تقارير وكشوفات PDF"
    override val pdfThemeMatchApp = "مطابق لثيم التطبيق"
    override val pdfThemeClassicNavy = "كحلي وذهبي رسمي"
    override val pdfThemeEmerald = "زمردي مالي"
    override val pdfThemeSapphire = "أزرق ملكي"
    override val pdfThemePurple = "بنفسجي فاخر"
    override val pdfThemeCopper = "نحاسي دافئ"
    override val pdfThemeCharcoal = "رمادي فحمي أنيق"
    override val showDoubleEntryTitle = "عرض ميزان القيد المزدوج"
    override val showDoubleEntryDesc = "إظهار أو إخفاء بطاقة توازن المدين والدائن داخل التقارير"
    override val hideTrialBalanceBtn = "إخفاء الميزان"
    override val showTrialBalanceBtn = "عرض ميزان القيد المزدوج"
}

object EnglishStrings : AppStrings {
    override val lang = AppLanguage.EN
    override val appName = "Daftar Hesabi"
    override val appTagline = "Precision in Every Entry · Offline"
    override val navDashboard = "Home"
    override val navShops = "Shops"
    override val navTransactions = "Ledger"
    override val navShopping = "Groceries"
    override val navReports = "Reports"
    override val navAnalytics = "Analytics & Decisions"
    override val navAnalyticsShort = "Analytics"
    override val navBackup = "Backup"
    override val navBackupShort = "Backup"
    override val navSettings = "Settings"
    override val navAbout = "Vision, Privacy & Guide"
    override val navAboutShort = "Guide"
    override val aboutHubCardTitle = "About Daftar Hesabi · Vision & Security"
    override val aboutHubCardDesc = "Read our logo & vision, privacy & security policy, disclaimer, and step-by-step user guide."
    override val openAboutHubBtn = "Open Guide & Privacy"
    override val backToHome = "Back to Home"
    override val lockApp = "Lock App"
    override val save = "Save"
    override val saveChanges = "Save Changes"
    override val cancel = "Cancel"
    override val close = "Close"
    override val confirm = "Confirm"
    override val edit = "Edit"
    override val delete = "Delete"
    override val add = "Add"
    override val share = "Share"
    override val call = "Call"
    override val whatsapp = "WhatsApp"
    override val repeat = "Repeat"
    override val optional = "Optional"
    override val all = "All"
    override val thisMonth = "This Month"
    override val withReceipt = "With Receipt"
    override val viewReceipt = "View Receipt"
    override val receiptShort = "Receipt"
    override val statusDebtOwed = "You Owe"
    override val statusCreditYours = "Credit Yours"
    override val statusSettled = "Settled"
    override val deletedShop = "Deleted Shop"
    override val backupWarnOverdue = "More than a week since your last backup."
    override val backupWarnNone = "You haven't created a backup yet."
    override val heroDebtTitle = "Net Remaining Debt Across All Shops"
    override val heroDebtSub = "Balances update automatically after every entry"
    override val quickShop = "New Shop"
    override val quickPurchase = "Purchase"
    override val quickPayment = "Payment"
    override val quickExpense = "Expense"
    override val statCreditPurchases = "Credit Purchases"
    override val statPayments = "Total Payments"
    override val statCashExpenses = "Cash Expenses"
    override val statShopsCredit = "Shops / Your Credit"
    override val shopDebtSummary = "Shop Balances Summary"
    override val noShopsEmpty = "No shops yet. Start by adding a shop above."
    override val monthlyBudgetTitle = "Monthly Budget"
    override val noMonthlyBudgetHint = "No monthly budget set (configure it in Settings)"
    override val dueAlertsTitle = "Payment Due Alerts"
    override val noDueAlerts = "No upcoming or overdue payments."
    override val quickPay = "Pay"
    override val recentOpsTitle = "Recent Activity"
    override val noRecentOps = "No transactions recorded yet."
    override val recurringDueTitle = "Recurring Bills Due This Month"
    override val postNow = "Post Now"
    override val postAll = "Post All"
    override val categoryBudgetsTitle = "Category Budget Watch"
    override val healthRepaymentRate = "Paid Ratio"
    override val healthActiveShops = "Shops w/ Debt"
    override val healthDueBillsCount = "Due Bills"
    override val addNewShop = "Add New Shop"
    override val editShop = "Edit Shop Details"
    override val shopNameRequired = "Shop Name *"
    override val shopNamePlaceholder = "e.g., Corner Grocery"
    override val shopCategoryLabel = "Shop Type"
    override val newShopCategoryTitle = "New Shop Category"
    override val phoneLabel = "Phone Number"
    override val contactsBtn = "Contacts"
    override val clearPhone = "Clear phone"
    override val pickFromContacts = "Pick from contacts"
    override val openingBalanceLabel = "Opening Balance"
    override val nextDueDateLabel = "Next Due Date (Optional)"
    override val saveShopBtn = "Save Shop"
    override val searchShopsHint = "Search by name, category, or phone..."
    override val noMatchingShops = "No matching shops found."
    override val statementBtn = "Statement"
    override val deleteShopTitle = "Delete Shop"
    override val sortHighestDebt = "Highest Debt"
    override val sortName = "Name"
    override val sortDueSoon = "Due Soon"
    override val filterHasDebt = "You Owe"
    override val filterHasCredit = "Credit Yours"
    override val filterSettled = "Settled"
    override val viewAllBtn = "View All"
    override val viewAllOpsBtn = "View All Operations"
    override val setBudgetBtn = "Set Budget"
    override val owedShopsCountLabel = "Shops You Owe"
    override val creditShopsCountLabel = "Shops w/ Your Credit"
    override val extraShopOptionsLabel = "Extra options (phone, opening balance, due date)"
    override val sortLabel = "Sort"
    override val tabPurchases = "Purchases"
    override val tabPayments = "Payments"
    override val tabExpenses = "Expenses"
    override val addShopFirstPurchases = "No shops yet. Add a shop first to record purchase invoices."
    override val addShopFirstPayments = "No shops yet. Add a shop first to record payments."
    override val addShopBtn = "Add Shop"
    override val recordPurchaseTitle = "Record Purchase Invoice"
    override val editPurchaseTitle = "Edit Purchase Invoice"
    override val shopLabel = "Shop"
    override val addShopFirstPlaceholder = "Add a shop first"
    override val dateLabel = "Date"
    override val purchaseDescRequired = "Items / Purchase Details *"
    override val purchaseDescPlaceholder = "e.g., Sugar, Rice, Oil"
    override val invoiceTotalRequired = "Invoice Total *"
    override val paidCashLabel = "Paid in Cash"
    override val purchaseReceiptAttached = "A receipt image is currently attached."
    override val removeReceipt = "Remove Receipt"
    override val receiptPhotoOptional = "Receipt / Invoice Photo (Optional)"
    override val saveInvoiceBtn = "Save Invoice"
    override val purchasesLogTitle = "Purchases Log"
    override val searchPurchasesHint = "Search by shop or details..."
    override val creditOnlyFilter = "Credit Only"
    override val allShopsFilter = "All Shops"
    override val noMatchingPurchases = "No matching purchases."
    override val deletePurchaseTitle = "Delete Invoice"
    override val recordPaymentTitle = "Record Payment"
    override val editPaymentTitle = "Edit Payment"
    override val paymentDateLabel = "Payment Date"
    override val notesLabel = "Notes"
    override val paymentAmountRequired = "Amount Paid *"
    override val paymentReceiptAttached = "A payment receipt is currently attached."
    override val paymentPhotoOptional = "Payment Receipt Photo (Optional)"
    override val savePaymentBtn = "Save Payment"
    override val paymentsLogTitle = "Payments Log"
    override val searchPaymentsHint = "Search by shop or notes..."
    override val noMatchingPayments = "No matching payments."
    override val deletePaymentTitle = "Delete Payment"
    override val recordExpenseTitle = "Record Cash Expense"
    override val editExpenseTitle = "Edit Cash Expense"
    override val categoryLabel = "Category"
    override val newExpenseCategoryTitle = "New Expense Category"
    override val expenseDescRequired = "Expense Description *"
    override val expenseDescPlaceholder = "e.g., Fresh Bread"
    override val amountRequired = "Amount *"
    override val expenseReceiptAttached = "A receipt is currently attached to this expense."
    override val removeReceiptExp = "Remove Receipt"
    override val receiptExpensePhotoOptional = "Receipt Photo (Optional)"
    override val saveExpenseBtn = "Save Expense"
    override val expensesLogTitle = "Cash Expenses Log"
    override val searchExpensesHint = "Search by category or description..."
    override val allCategoriesFilter = "All Categories"
    override val noMatchingExpenses = "No matching expenses."
    override val deleteExpenseTitle = "Delete Expense"
    override val cashWord = "Cash"
    override val creditWord = "Credit"
    override val fullCreditChip = "Full Credit"
    override val fullCashChip = "Fully Paid"
    override val payFullDebtBtn = "Pay Full Debt"
    override val recordPurchaseToggle = "Record Purchase Invoice"
    override val recordPaymentToggle = "Record Payment"
    override val recordExpenseToggle = "Record Cash Expense"
    override val recurringBillsTitle = "Recurring Fixed Bills"
    override val manageRecurringBtn = "Manage Bills"
    override val addRecurringBill = "Add Recurring Bill"
    override val editRecurringBill = "Edit Recurring Bill"
    override val billTitleRequired = "Bill / Expense Title *"
    override val billTitlePlaceholder = "e.g., Rent, Electricity, Internet"
    override val billDayOfMonthLabel = "Billing Day (1-31)"
    override val billActiveLabel = "Enable Monthly Reminder"
    override val noRecurringBills = "No recurring bills added yet."
    override val billPostedThisMonth = "Posted this month"
    override val billPendingThisMonth = "Pending post"
    override val categoryBudgetsSection = "Category Spending Limits"
    override val addCategoryBudgetBtn = "Set Category Limit"
    override val categoryLimitLabel = "Monthly Limit *"
    override val noCategoryBudgets = "No category limits configured yet."
    override val shoppingListTitle = "Home Shopping List"
    override val itemNameRequired = "Item Name *"
    override val itemNamePlaceholder = "e.g., Sugar"
    override val qtyLabel = "Qty"
    override val qtyPlaceholder = "2 kg"
    override val estimatedPriceLabel = "Estimated Price (Optional)"
    override val addToListBtn = "Add to List"
    override val shoppingListHint = "Your shopping list is standalone — convert checked items to a purchase invoice with one tap."
    override val transferToPurchase = "Convert to Invoice"
    override val clearPurchased = "Clear Done"
    override val shareListBtn = "Share List"
    override val emptyListMsg = "Your list is empty."
    override val deleteItemDesc = "Delete item"
    override val unitKg = "kg"
    override val unitPiece = "pcs"
    override val unitCarton = "box"
    override val unitPack = "pack"
    override val pendingSectionLabel = "To Buy"
    override val purchasedSectionLabel = "Purchased"
    override val estimatedTotalLabel = "Est. Cost"
    override val reportAll = "Overview"
    override val reportPurchases = "Purchases"
    override val reportPayments = "Payments"
    override val reportExpenses = "Expenses"
    override val fromDate = "From Date"
    override val toDate = "To Date"
    override val shopOptional = "Shop (Optional)"
    override val categoryOptional = "Expense Category (Optional)"
    override val presetThisMonth = "This Month"
    override val presetLastMonth = "Last Month"
    override val presetLast30 = "Last 30 Days"
    override val presetAllTime = "All Time"
    override val printPdfBtn = "Print / PDF"
    override val exportCsvBtn = "Export CSV"
    override val sharePdfBtn = "Share PDF"
    override val shareTextBtn = "Share Text"
    override val invalidDateRange = "Start date is after end date."
    override val analyticsTitle = "Monthly Analytics (Last 6 Months)"
    override val analyticsEmpty = "Charts will appear once purchases, payments, or expenses are recorded."
    override val purchasesWord = "Purchases"
    override val paymentsWord = "Payments"
    override val expensesWord = "Expenses"
    override val shopBreakdownPayments = "Payments Breakdown by Shop"
    override val shopBreakdownPurchases = "Purchases Breakdown by Shop"
    override val expenseBreakdownTitle = "Expenses Breakdown by Category"
    override val whatsappTextBtn = "WhatsApp / Text"
    override val noMovementsPeriod = "No movements in this period."
    override val reportDetailsTitle = "Report Details"
    override val noOpsPeriod = "No transactions in this period."
    override val devFooterTitle = "Official Report Footer (BM-SOFT®)"
    override val devFooterLine = "Designed & Developed by BM-SOFT® — All Rights Reserved"
    override val reportSummaryBoxTitle = "Plain-Language Executive Summary"
    override val selectedPeriodLabel = "Selected Period"
    override val openAnalyticsShortcut = "Open Analytics & Decisions"
    override val openReportsShortcut = "Go to Reports"
    override val totalBalanceBottomLabel = "Net Balance"
    override val currentLedgerBalanceLabel = "Current Ledger Balance You Owe"
    override val purchasesReportTableTitle = "Purchase Invoices Register"
    override val paymentsReportTableTitle = "Payments Register"
    override val expensesReportTableTitle = "Cash Expenses Register"
    override val allOpsReportTableTitle = "Comprehensive Operations Statement"
    override val typeColWord = "Section"
    override val detailsColWord = "Description"
    override val filterAndExportOptionsTitle = "Filter & Export Options"
    override val periodPurchasesLabel = "Period Purchases"
    override val periodPaymentsLabel = "Period Payments"
    override val periodExpensesLabel = "Cash Expenses"
    override val netMovementLabel = "Net Movement"
    override val totalCashOutflowLabel = "Total Cash Outflow"
    override val healthScoreTitle = "Financial Health Score"
    override val recommendationsTitle = "Decision Recommendations"
    override val monthComparisonTitle = "This Month vs Last Month"
    override val spendingPaceTitle = "Spending Pace & Month-End Forecast"
    override val debtPriorityTitle = "Debt Concentration & Payoff Priority"
    override val cashVsCreditTitle = "Cash vs Credit Purchases Ratio"
    override val recurringLoadTitle = "Monthly Fixed Recurring Load"
    override val shareOfDebtLabel = "Share of Total Debt"
    override val dailyAvgLabel = "Daily Average"
    override val projectedMonthLabel = "Month-End Forecast"
    override val safeDailyLabel = "Safe Daily Limit"
    override val vsLastMonthLabel = "vs Last Month"
    override val newThisMonthLabel = "New this month"
    override val paceDisclaimer = "Rough estimate based on your current daily pace this month."
    override val loadMoreRowsBtn = "Load 100 More Rows"
    override val backupSectionTitle = "Manual & Daily Auto Backup"
    override val backupInfoBanner = "End-of-day auto backup saves only the latest updated copy on your device and deletes older ones. You can also create manual backups or send one to your email anytime."
    override val saveBackupInFolder = "Save New Manual Copy on Device"
    override val saveDownloadJson = "Export JSON File"
    override val shareBackupBtn = "Share Backup"
    override val exportEncryptedBtn = "Export Encrypted"
    override val shareEncryptedBtn = "Share Encrypted"
    override val restoreExternalTitle = "Restore from Email or File"
    override val restoreExternalDesc = "Tap the backup file attachment inside your email app to open it directly, or choose a saved .json file below:"
    override val pickJsonRestoreBtn = "Pick File from Device / Downloads"
    override val backupFolderTitle = "Device Backup Folder (Hesab-AlBayt-Backups)"
    override val folderEmpty = "No backups currently saved in folder."
    override val restoreBtn = "Restore"
    override val downloadBtn = "Export"
    override val encryptDialogTitle = "Encrypt Backup"
    override val encryptDialogDesc = "Enter a password to protect this backup with AES-256 encryption. You cannot restore it without this password."
    override val passwordLabel = "Password (4+ chars)"
    override val confirmPasswordLabel = "Confirm Password"
    override val passTooShort = "Password is too short (minimum 4 chars)."
    override val passMismatch = "Passwords do not match."
    override val continueBtn = "Continue"
    override val encryptedBackupTitle = "Encrypted Backup"
    override val encryptedBackupPrompt = "Enter the password to decrypt this backup before restoring:"
    override val decryptPassLabel = "Decryption Password"
    override val decryptBtn = "Decrypt"
    override val confirmRestoreTitle = "Confirm Restore"
    override val confirmRestoreDesc = "Current data will be replaced with:"
    override val restoreAndReplaceBtn = "Restore & Replace"
    override val externalRestoreWarningMsg = "Full Replace Warning: Choosing a backup file will replace all current app data. Continue to pick a file?"
    override val deleteBackupTitle = "Delete Backup"
    override val deleteBackupMsg = "Permanently delete this backup file?"
    override val lastBackupLabel = "Last Backup"
    override val emailBackupTitle = "Email Backup & Cloud Safety"
    override val emailBackupDesc = "Save your email address to send a full backup (plain or password-encrypted) to your inbox so you never lose your data:"
    override val backupEmailLabel = "Your Backup Email"
    override val backupEmailHint = "e.g. name@gmail.com"
    override val saveEmailBtn = "Save Email"
    override val sendBackupEmailBtn = "Send Backup to My Email"
    override val sendEncryptedEmailBtn = "Send Encrypted to Email"
    override val emailBtn = "Email"
    override val invalidEmailError = "Please enter a valid email address first."
    override val noEmailAppError = "No email app found on this device."
    override val emailBackupSubjectPrefix = "Backup — Daftar Hesabi"
    override val emailRestoreHint = "To restore from email: tap the attached .json/.enc.json file in your email app or download it and pick it below."
    override val saveAndReplaceOldBtn = "Update Copy & Remove Older"
    override val languageTitle = "Language / اللغة / Langue"
    override val appearanceCurrencyBudget = "Appearance, Currency & Monthly Budget"
    override val appThemeLabel = "App Theme"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val currencySymbolLabel = "Currency Symbol"
    override val monthlyBudgetLabel = "Monthly Budget (0 to disable)"
    override val saveSettingsBtn = "Save Settings"
    override val fontSettingsTitle = "Font Size & Style"
    override val fontSizeLabel = "Text Size"
    override val fontAutoPhone = "Auto (Phone)"
    override val fontSmall = "Small"
    override val fontMedium = "Medium"
    override val fontLarge = "Large"
    override val fontXLarge = "Extra Large"
    override val fontStyleLabel = "Font Family"
    override val fontStyleModern = "Modern Arabic/Sans (Cairo)"
    override val fontStyleSystem = "Phone System Font"
    override val fontPreviewSample = "Preview: Paid 1,250 — clear, legible ledger numbers."
    override val customCategoriesTitle = "Custom Categories"
    override val customShopCatsLabel = "Custom Shop Categories"
    override val customExpCatsLabel = "Custom Expense Categories"
    override val noCustomCats = "No custom categories added."
    override val pinProtectionTitle = "PIN Lock Protection"
    override val pinInputLabel = "Set or Change PIN (4+ digits)"
    override val recoveryInputLabel = "Recovery Phrase (Optional)"
    override val recoveryPlaceholder = "e.g., Secret word"
    override val savePinBtn = "Save Encrypted PIN"
    override val disablePinBtn = "Disable Lock"
    override val biometricTitle = "Fingerprint / Face Unlock"
    override val biometricNeedPin = "Set a PIN first to enable biometric unlock"
    override val biometricUnavailable = "No biometric hardware enrolled on this device"
    override val biometricDesc = "Allows quick biometric unlock with PIN fallback"
    override val remindersAutoBackupTitle = "Reminders & Auto Backup"
    override val dueNotificationsTitle = "Payment Due Reminders"
    override val dueNotificationsDesc = "Daily background check and notification when a shop due date approaches"
    override val autoBackupTitle = "Daily End-of-Day Auto Backup"
    override val autoBackupDesc = "Automatically saves an updated backup at 11:30 PM daily and deletes older device copies, keeping only the latest"
    override val googleDriveTitle = "Google Drive Cloud Backup"
    override val googleDriveDesc = "Automatically upload daily backups to your own Google Drive, delete older Drive copies, or restore directly from Drive."
    override val connectGoogleDriveBtn = "Connect Google Drive"
    override val switchGoogleAccountBtn = "Switch Account"
    override val disconnectGoogleDriveBtn = "Disconnect"
    override val driveConnectedAsLabel = "Connected Account"
    override val driveNotConnectedLabel = "No Google account connected yet"
    override val driveAutoDailyTitle = "Daily Auto-Upload to Google Drive"
    override val driveAutoDailyDesc = "Automatically uploads an updated backup every day to your own Google Drive account"
    override val driveDeleteOldTitle = "Delete Older Backups in Google Drive"
    override val driveDeleteOldDesc = "Automatically deletes older app backups in your Google Drive after a new backup succeeds"
    override val driveBackupNowBtn = "Back Up to Google Drive Now"
    override val driveRefreshListBtn = "Refresh"
    override val driveBackupsListTitle = "Backups in Your Google Drive"
    override val driveBackupsEmpty = "No backups found in your Google Drive yet."
    override val lastDriveBackupLabel = "Last Drive Upload"
    override val driveDeleteConfirmMsg = "This backup will be permanently deleted from your Google Drive."
    override val driveSyncingMsg = "Syncing with Google Drive..."
    override val driveUploadSuccessMsg = "Backup uploaded to Google Drive successfully."
    override val driveAuthFailedMsg = "Could not authorize Google Drive on this device."
    override val driveManageInBackupHint = "Connect your Google account in Backup to enable daily cloud uploads."
    override val reportDisplaySettingsTitle = "Reports Display"
    override val showExtraReportDetailsTitle = "Show Extra Report Details"
    override val showExtraReportDetailsDesc = "Show report type tabs, purchases, payments, expenses, and net movement breakdowns (default shows Account Statement only)"
    override val accountStatementTitle = "Account Statement"
    override val selectAccountHint = "Select an account / shop to view movements"
    override val periodAndExportLabel = "Period & Export (PDF / Print / Share)"
    override val dataManagementTitle = "Data Management"
    override val sampleDataBtn = "Sample Data"
    override val clearAllBtn = "Clear All Data"
    override val devInfoTitle = "Developer & Contact Info (BM-SOFT®)"
    override val devRights = "Copyright © BM-SOFT®"
    override val sampleConfirmMsg = "Current data will be replaced with demo records."
    override val loadBtn = "Load"
    override val clearConfirmMsg = "Final Warning: All shops, invoices, payments, expenses, and receipt photos will be permanently deleted unless you have a backup."
    override val wipeBtn = "Delete All"
    override val saveCurrencyBudgetBtn = "Save Theme, Currency & Budget"
    override val saveCategoryLimitBtn = "Save Category Limit"
    override val deleteConfirmMsg = "Are you sure you want to delete this record? This cannot be undone."
    override val enterPinPrompt = "Enter PIN to continue"
    override val unlockBtn = "Unlock"
    override val biometricUnlockBtn = "Unlock with Biometrics"
    override val forgotPinLink = "Forgot PIN?"
    override val recoverAccessTitle = "Recover Access"
    override val recoverAccessPrompt = "Enter your recovery phrase to unlock:"
    override val wrongRecoveryError = "Incorrect recovery phrase"
    override val unlockAccessBtn = "Unlock"
    override val forgotPinTitle = "Forgot PIN"
    override val noRecoveryHint = "No recovery phrase was set. You can reset the app to open it."
    override val resetAppBtn = "Reset App"
    override val backBtn = "Back"
    override val addCategoryChip = "Category"
    override val categoryNameLabel = "Category Name"
    override val categoryNameHint = "Enter category name..."
    override val cameraBtn = "Camera"
    override val galleryBtn = "Attach"
    override val readyToAttach = "Ready to attach on save"
    override val receiptViewerPrefix = "Receipt"
    override val neverBackedUp = "No backup created yet"
    override val bytesUnit = "B"
    override val kbUnit = "KB"
    override val mbUnit = "MB"
    override val notifChannelName = "Payment Due Reminders"
    override val notifChannelDesc = "Notifications for upcoming or overdue shop debts"
    override val notifTitle = "Payment Reminder — Daftar Hesabi"
    override val toastSaved = "Saved successfully."
    override val toastUpdated = "Updated successfully."
    override val toastDeleted = "Deleted successfully."
    override val toastSampleLoaded = "Sample data loaded."
    override val toastAllCleared = "All data cleared."
    override val navPersonalDebts = "Personal Debts"
    override val personalDebtsTitle = "Personal Debts (Owed & Receivable)"
    override val personalDebtsSubtitle = "Track debts you owe others and debts owed to you with vouchers & attachments"
    override val debtOwedByMe = "I Owe"
    override val debtOwedToMe = "Owed to Me"
    override val debtAllFilter = "All"
    override val debtShowSettled = "Show Settled"
    override val addPersonalDebt = "Add Personal Debt"
    override val editPersonalDebt = "Edit Personal Debt"
    override val personNameRequired = "Person / Party Name *"
    override val personNameHint = "e.g., Ahmed Ali"
    override val debtCategoryLabel = "Reason / Category"
    override val debtDueDateOptional = "Due Date (Optional)"
    override val netPersonalDebtOwedByMe = "Remaining I Owe"
    override val netPersonalDebtOwedToMe = "Remaining Owed to Me"
    override val totalPaidLabel = "Paid / Collected"
    override val remainingLabel = "Remaining"
    override val settlePayBtn = "Pay Installment"
    override val collectBtn = "Collect Payment"
    override val recordSettlementTitle = "Record Payment / Collection"
    override val settlementHistoryTitle = "Settlement History & Vouchers"
    override val noPersonalDebtsEmpty = "No personal debts recorded yet. Tap above to add one."
    override val deletePersonalDebtTitle = "Delete Debt Record"
    override val deleteSettlementTitle = "Delete Settlement"
    override val debtDocAttached = "A supporting document is attached to this entry."
    override val debtDocOptional = "Capture / Attach Document (Optional)"
    override val settlementDocOptional = "Capture / Attach Voucher Document (Optional)"
    override val voucherReceiptTitle = "Receipt Voucher"
    override val voucherPaymentTitle = "Payment Voucher"
    override val voucherPromissoryTitle = "Debt Acknowledgment Voucher"
    override val issueVoucherBtn = "Issue Voucher"
    override val shareVoucherPdf = "Share Voucher PDF"
    override val printVoucherBtn = "Print Voucher"
    override val shareVoucherText = "Share Voucher Text"
    override val voucherNoLabel = "Voucher No."
    override val voucherPartyLabel = "Counterparty"
    override val voucherTypeLabel = "Voucher Type"
    override val voucherPaidAmountLabel = "Settlement Amount"
    override val voucherOriginalDebtLabel = "Original Debt"
    override val voucherRemainingLabel = "Remaining Balance"
    override val voucherDocAttachedNote = "Linked to an attached document photo inside the app"
    override val reportPersonalDebts = "Personal Debts"
    override val personalDebtsReportTableTitle = "Personal Debts Statement"
    override val navPersonalDebtsShort = "Debts"
    override val personAccountReportTitle = "Account Report"
    override val tapPersonForReportHint = "Tap any name to open their full account report and settlements"
    override val tapToViewReport = "Report ›"
    override val debtRecordsCountLabel = "Entries"
    override val netAccountBalanceLabel = "Net Balance"
    override val netBalanceOwedByMeLabel = "Remaining You Owe"
    override val netBalanceOwedToMeLabel = "Remaining Owed to You"
    override val shareAccountReportText = "Share Report"
    override val printAccountReport = "Print Report"
    override val shareAccountReportPdf = "Share PDF"
    override val noSettlementsYet = "No settlements recorded yet."
    override val sectionVisibilityTitle = "Show & Hide Sections"
    override val sectionVisibilityDesc = "Choose which app categories appear in navigation and home shortcuts."
    override val showAllSectionsBtn = "Show All Sections"
    override val dhikrSettingsTitle = "Startup Greeting & Dhikr"
    override val dhikrEnableLabel = "Show Dhikr greeting on app open"
    override val dhikrLine1Label = "Line 1 (Opening)"
    override val dhikrLine2Label = "Line 2 (Blessings on the Prophet)"
    override val dhikrLine3Label = "Line 3 (Remembrance)"
    override val dhikrSaveBtn = "Save Greeting"
    override val dhikrResetDefaultBtn = "Reset to Default"
    override val startUsingAppBtn = "Start Using App"
    override val debtMovementPayLabel = "Payment (Paid)"
    override val debtMovementReceiveLabel = "Receipt (Collected)"
    override val debtMovementsSectionLabel = "Payment & Receipt Movements"
    override val debtNoMovementsYet = "No payment or receipt movements recorded yet"
    override val previewPdfBtn = "Preview PDF"
    override val pdfPreviewTitle = "PDF Report Preview"
    override val pdfZoomInDesc = "Zoom In"
    override val pdfZoomOutDesc = "Zoom Out"
    override val pdfResetZoomDesc = "Reset Zoom 100%"
    override val pdfRenderError = "Unable to render PDF preview on this device."
    override val pickShopPurchaseTitle = "Select Shop — Purchase Invoice"
    override val pickShopPaymentTitle = "Select Shop to Pay"
    override val pickShopScrollHint = "Scroll or search to pick a shop and view its balance"
    override val owedOnlyFilter = "Debt Due Only"
    override val tapToOpenInvoice = "Open Invoice ›"
    override val tapToOpenPayment = "Open Payment ›"
    override val purchaseInvoicePrefix = "Purchase Invoice"
    override val paymentVoucherPrefix = "Payment Voucher"
    override val changeShopBtn = "Change Shop"
    override val shopPreviousBalanceLabel = "Previous Shop Balance"
    override val newInvoiceTabLabel = "New Invoice"
    override val newPaymentTabLabel = "New Payment"
    override val shopMovementsTabLabel = "History & Invoices"
    override val payInvoiceBtn = "Pay Invoice"
    override val newInvoiceSameShopBtn = "New Invoice (Same Shop)"
    override val newPaymentSameShopBtn = "New Payment (Same Shop)"
    override val shopInvoicesBtn = "Shop Invoices"
    override val invoiceSavedSuccessMsg = "Invoice saved successfully and shop balance updated."
    override val paymentSavedSuccessMsg = "Payment saved successfully and shop balance updated."
    override val noShopMovementsYet = "No invoices or payments recorded for this shop yet."
    override val bottomNavCustomizationTitle = "Customize Bottom Bar Icons"
    override val bottomNavCustomizationDesc = "Add or hide any section icon in the bottom navigation bar to suit your workflow."
    override val resetBottomNavBtn = "Reset Default"
    override val homeAlwaysVisibleNote = "The Home icon remains pinned as your main starting screen."
    override val newInvoiceBtn = "New Invoice"
    override val shopsDirectoryViewLabel = "Shops List"
    override val allShopsLogViewLabel = "Purchases Log (All)"
    override val allShopsPaymentsViewLabel = "Payments Log (All)"
    override val thisShopOnlyFilter = "This Shop"
    override val payBtnLabel = "Pay"
    override val searchBtnLabel = "Search"
    override val searchScreenHint = "Search this screen..."
    override val noSearchResults = "No matching results found."
    override val filterToday = "Today"
    override val filterWeek = "Week"
    override val filterMonth = "Month"
    override val filterYear = "Year"
    override val filterSpecificDate = "Specific Date"
    override val colDateLabel = "Date"
    override val colStatementLabel = "Statement"
    override val colMovementLabel = "Movement"
    override val colBalanceLabel = "Balance"
    override val totalRecordsCountLabel = "Records"
    override val actionsMenuDesc = "Row Actions"
    override val tileNewPurchase = "Purchase Invoice"
    override val tileNewPayment = "Payment"
    override val tileNewExpense = "Expense"
    override val tileNewDebt = "New Debt"
    override val tileReports = "Reports"
    override val tileShops = "Shops"
    override val tileOperations = "Operations Log"
    override val tileCreditPurchases = "Credit Purchases"
    override val tilePaymentsLog = "Payments Log"
    override val tileExpensesLog = "Cash Expenses"
    override val tileDebts = "Personal Debts"
    override val tileDebtForYou = "Owed to You"
    override val tileDebtOnYou = "You Owe"
    override val tileShopping = "Shopping List"
    override val tileAnalytics = "Analytics"
    override val tileBackup = "Backup"
    override val tileSettings = "Settings"
    override val tileAbout = "Guide"
    override val homeIconsVisibilityTitle = "Home Screen Icons"
    override val homeIconsVisibilityDesc = "Show or hide any tile from the Home screen. Settings always stays visible."
    override val showAllHomeIconsBtn = "Show All Icons"
    override val settingsPinnedNote = "Settings remains visible so you can always adjust preferences."
    override val groupQuickActions = "Quick Entry"
    override val groupShopsLedgers = "Shops & Ledgers"
    override val groupPersonalDebts = "Personal Debts"
    override val groupReportsTools = "Reports & Tools"
    override val invalidDateRequired = "A valid date is required; empty dates are not allowed."
    override val negativeAmountRejected = "Negative or invalid amounts are not permitted."
    override val doubleEntryTitle = "Double-Entry Trial Balance"
    override val debitColLabel = "Debit"
    override val creditColLabel = "Credit"
    override val balancedStatusLabel = "Ledger Balanced 100%"
    override val trialBalanceCountLabel = "Balanced Entries"
    override val overpaymentCreditLabel = "Credit Surplus"
    override val filterDateRange = "From - To"
    override val selectDateRangeTitle = "Select Search Period"
    override val rangeFromLabel = "From Date"
    override val rangeToLabel = "To Date"
    override val clearRangeBtn = "Clear"
    override val colorThemeTitle = "Modern Color Themes"
    override val colorThemeDesc = "Pick a curated color palette (works with Light & Dark)"
    override val themePaletteRoyalNavy = "Royal Navy & Gold"
    override val themePaletteEmerald = "Modern Emerald"
    override val themePaletteSapphire = "Sapphire Tech"
    override val themePaletteAmethyst = "Indigo Amethyst"
    override val themePaletteCopper = "Warm Copper"
    override val themePaletteTeal = "Slate Teal"
    override val pdfColorThemeTitle = "PDF Report Color Design"
    override val pdfColorThemeDesc = "Choose the color palette applied to exported & printed PDF reports"
    override val pdfThemeMatchApp = "Match App Theme"
    override val pdfThemeClassicNavy = "Classic Navy & Gold"
    override val pdfThemeEmerald = "Emerald Finance"
    override val pdfThemeSapphire = "Royal Sapphire"
    override val pdfThemePurple = "Royal Purple"
    override val pdfThemeCopper = "Warm Copper"
    override val pdfThemeCharcoal = "Charcoal Minimal"
    override val showDoubleEntryTitle = "Show Trial Balance Card"
    override val showDoubleEntryDesc = "Show or hide the double-entry Debit/Credit card in Reports"
    override val hideTrialBalanceBtn = "Hide"
    override val showTrialBalanceBtn = "Show Trial Balance"
}

object FrenchStrings : AppStrings {
    override val lang = AppLanguage.FR
    override val appName = "Daftar Hesabi"
    override val appTagline = "Précision & Sérénité · Hors ligne"
    override val navDashboard = "Accueil"
    override val navShops = "Boutiques"
    override val navTransactions = "Opérations"
    override val navShopping = "Courses"
    override val navReports = "Rapports"
    override val navAnalytics = "Analyses & Décisions"
    override val navAnalyticsShort = "Analyses"
    override val navBackup = "Sauvegarde"
    override val navBackupShort = "Sauv."
    override val navSettings = "Paramètres"
    override val navAbout = "Vision, Confidentialité & Guide"
    override val navAboutShort = "Guide"
    override val aboutHubCardTitle = "À propos · Vision, Sécurité & Guide"
    override val aboutHubCardDesc = "Découvrez notre devise, vision, politique de confidentialité, avis légal et guide d'utilisation."
    override val openAboutHubBtn = "Ouvrir le guide et sécurité"
    override val backToHome = "Retour à l'accueil"
    override val lockApp = "Verrouiller"
    override val save = "Enregistrer"
    override val saveChanges = "Mettre à jour"
    override val cancel = "Annuler"
    override val close = "Fermer"
    override val confirm = "Confirmer"
    override val edit = "Modifier"
    override val delete = "Supprimer"
    override val add = "Ajouter"
    override val share = "Partager"
    override val call = "Appeler"
    override val whatsapp = "WhatsApp"
    override val repeat = "Répéter"
    override val optional = "Optionnel"
    override val all = "Tout"
    override val thisMonth = "Ce mois"
    override val withReceipt = "Avec reçu"
    override val viewReceipt = "Voir reçu"
    override val receiptShort = "Reçu"
    override val statusDebtOwed = "Vous devez"
    override val statusCreditYours = "Votre crédit"
    override val statusSettled = "Soldé"
    override val deletedShop = "Boutique supprimée"
    override val backupWarnOverdue = "Plus d'une semaine depuis la dernière sauvegarde."
    override val backupWarnNone = "Aucune sauvegarde effectuée pour le moment."
    override val heroDebtTitle = "Dette nette restante auprès des boutiques"
    override val heroDebtSub = "Les soldes sont mis à jour après chaque opération"
    override val quickShop = "Boutique"
    override val quickPurchase = "Achat"
    override val quickPayment = "Paiement"
    override val quickExpense = "Dépense"
    override val statCreditPurchases = "Achats à crédit"
    override val statPayments = "Paiements"
    override val statCashExpenses = "Dépenses cash"
    override val statShopsCredit = "Boutiques / Crédit"
    override val shopDebtSummary = "Résumé des dettes"
    override val noShopsEmpty = "Aucune boutique. Ajoutez-en une ci-dessus."
    override val monthlyBudgetTitle = "Budget mensuel"
    override val noMonthlyBudgetHint = "Aucun budget défini (à configurer dans Paramètres)"
    override val dueAlertsTitle = "Alertes d'échéance"
    override val noDueAlerts = "Aucune échéance proche ou en retard."
    override val quickPay = "Payer"
    override val recentOpsTitle = "Activité récente"
    override val noRecentOps = "Aucune opération enregistrée."
    override val recurringDueTitle = "Factures fixes à enregistrer ce mois"
    override val postNow = "Enregistrer"
    override val postAll = "Tout enregistrer"
    override val categoryBudgetsTitle = "Suivi des plafonds par catégorie"
    override val healthRepaymentRate = "Taux payé"
    override val healthActiveShops = "Endettées"
    override val healthDueBillsCount = "Factures dues"
    override val addNewShop = "Ajouter une boutique"
    override val editShop = "Modifier la boutique"
    override val shopNameRequired = "Nom de la boutique *"
    override val shopNamePlaceholder = "Ex: Épicerie du quartier"
    override val shopCategoryLabel = "Type de boutique"
    override val newShopCategoryTitle = "Nouvelle catégorie"
    override val phoneLabel = "Téléphone"
    override val contactsBtn = "Contacts"
    override val clearPhone = "Effacer le numéro"
    override val pickFromContacts = "Choisir un contact"
    override val openingBalanceLabel = "Solde initial"
    override val nextDueDateLabel = "Prochaine échéance (Optionnel)"
    override val saveShopBtn = "Enregistrer"
    override val searchShopsHint = "Rechercher par nom, catégorie ou tél..."
    override val noMatchingShops = "Aucune boutique correspondante."
    override val statementBtn = "Relevé"
    override val deleteShopTitle = "Supprimer la boutique"
    override val sortHighestDebt = "Plus grande dette"
    override val sortName = "Nom"
    override val sortDueSoon = "Échéance proche"
    override val filterHasDebt = "Vous devez"
    override val filterHasCredit = "Votre crédit"
    override val filterSettled = "Soldé"
    override val viewAllBtn = "Tout voir"
    override val viewAllOpsBtn = "Voir toutes les opérations"
    override val setBudgetBtn = "Définir budget"
    override val owedShopsCountLabel = "Boutiques dues"
    override val creditShopsCountLabel = "À votre crédit"
    override val extraShopOptionsLabel = "Options supplémentaires (tél., solde initial, échéance)"
    override val sortLabel = "Trier"
    override val tabPurchases = "Achats"
    override val tabPayments = "Paiements"
    override val tabExpenses = "Dépenses"
    override val addShopFirstPurchases = "Ajoutez d'abord une boutique pour saisir des factures."
    override val addShopFirstPayments = "Ajoutez d'abord une boutique pour saisir des paiements."
    override val addShopBtn = "Ajouter"
    override val recordPurchaseTitle = "Nouvelle facture d'achat"
    override val editPurchaseTitle = "Modifier l'achat"
    override val shopLabel = "Boutique"
    override val addShopFirstPlaceholder = "Ajoutez une boutique"
    override val dateLabel = "Date"
    override val purchaseDescRequired = "Détails des articles *"
    override val purchaseDescPlaceholder = "Ex: Sucre, Riz, Huile"
    override val invoiceTotalRequired = "Total facture *"
    override val paidCashLabel = "Payé comptant"
    override val purchaseReceiptAttached = "Un reçu est actuellement joint."
    override val removeReceipt = "Retirer le reçu"
    override val receiptPhotoOptional = "Photo du reçu (Optionnel)"
    override val saveInvoiceBtn = "Enregistrer l'achat"
    override val purchasesLogTitle = "Journal des achats"
    override val searchPurchasesHint = "Rechercher par boutique ou détail..."
    override val creditOnlyFilter = "Crédit seul"
    override val allShopsFilter = "Toutes boutiques"
    override val noMatchingPurchases = "Aucun achat correspondant."
    override val deletePurchaseTitle = "Supprimer l'achat"
    override val recordPaymentTitle = "Nouveau paiement"
    override val editPaymentTitle = "Modifier le paiement"
    override val paymentDateLabel = "Date du paiement"
    override val notesLabel = "Notes"
    override val paymentAmountRequired = "Montant payé *"
    override val paymentReceiptAttached = "Un reçu de paiement est joint."
    override val paymentPhotoOptional = "Photo du reçu (Optionnel)"
    override val savePaymentBtn = "Enregistrer le paiement"
    override val paymentsLogTitle = "Journal des paiements"
    override val searchPaymentsHint = "Rechercher par boutique ou note..."
    override val noMatchingPayments = "Aucun paiement correspondant."
    override val deletePaymentTitle = "Supprimer le paiement"
    override val recordExpenseTitle = "Nouvelle dépense en espèces"
    override val editExpenseTitle = "Modifier la dépense"
    override val categoryLabel = "Catégorie"
    override val newExpenseCategoryTitle = "Nouvelle catégorie"
    override val expenseDescRequired = "Libellé de la dépense *"
    override val expenseDescPlaceholder = "Ex: Pain frais"
    override val amountRequired = "Montant *"
    override val expenseReceiptAttached = "Un justificatif est joint à cette dépense."
    override val removeReceiptExp = "Retirer le justificatif"
    override val receiptExpensePhotoOptional = "Photo du reçu (Optionnel)"
    override val saveExpenseBtn = "Enregistrer la dépense"
    override val expensesLogTitle = "Journal des dépenses"
    override val searchExpensesHint = "Rechercher par catégorie ou libellé..."
    override val allCategoriesFilter = "Toutes catégories"
    override val noMatchingExpenses = "Aucune dépense correspondante."
    override val deleteExpenseTitle = "Supprimer la dépense"
    override val cashWord = "Cash"
    override val creditWord = "Crédit"
    override val fullCreditChip = "Tout à crédit"
    override val fullCashChip = "Payé comptant"
    override val payFullDebtBtn = "Régler toute la dette"
    override val recordPurchaseToggle = "Enregistrer un achat"
    override val recordPaymentToggle = "Enregistrer un paiement"
    override val recordExpenseToggle = "Enregistrer une dépense"
    override val recurringBillsTitle = "Dépenses récurrentes fixes"
    override val manageRecurringBtn = "Gérer fixes"
    override val addRecurringBill = "Ajouter dépense fixe"
    override val editRecurringBill = "Modifier dépense fixe"
    override val billTitleRequired = "Titre de la facture *"
    override val billTitlePlaceholder = "Ex: Loyer, Électricité, Internet"
    override val billDayOfMonthLabel = "Jour d'échéance (1-31)"
    override val billActiveLabel = "Activer le rappel mensuel"
    override val noRecurringBills = "Aucune dépense récurrente définie."
    override val billPostedThisMonth = "Enregistrée ce mois"
    override val billPendingThisMonth = "À enregistrer"
    override val categoryBudgetsSection = "Plafonds par catégorie"
    override val addCategoryBudgetBtn = "Définir un plafond"
    override val categoryLimitLabel = "Limite mensuelle *"
    override val noCategoryBudgets = "Aucun plafond par catégorie défini."
    override val shoppingListTitle = "Liste de courses"
    override val itemNameRequired = "Article *"
    override val itemNamePlaceholder = "Ex: Sucre"
    override val qtyLabel = "Qté"
    override val qtyPlaceholder = "2 kg"
    override val estimatedPriceLabel = "Prix estimé (Optionnel)"
    override val addToListBtn = "Ajouter à la liste"
    override val shoppingListHint = "Liste indépendante : convertissez les articles cochés en facture d'achat en un clic."
    override val transferToPurchase = "Créer facture"
    override val clearPurchased = "Effacer cochés"
    override val shareListBtn = "Partager la liste"
    override val emptyListMsg = "La liste est vide."
    override val deleteItemDesc = "Supprimer l'article"
    override val unitKg = "kg"
    override val unitPiece = "pce"
    override val unitCarton = "carton"
    override val unitPack = "lot"
    override val pendingSectionLabel = "À acheter"
    override val purchasedSectionLabel = "Acheté"
    override val estimatedTotalLabel = "Coût estimé"
    override val reportAll = "Complet"
    override val reportPurchases = "Achats"
    override val reportPayments = "Paiements"
    override val reportExpenses = "Dépenses"
    override val fromDate = "Date début"
    override val toDate = "Date fin"
    override val shopOptional = "Boutique (Optionnel)"
    override val categoryOptional = "Catégorie (Optionnel)"
    override val presetThisMonth = "Ce mois"
    override val presetLastMonth = "Mois dernier"
    override val presetLast30 = "30 derniers jours"
    override val presetAllTime = "Tout"
    override val printPdfBtn = "Imprimer / PDF"
    override val exportCsvBtn = "Exporter CSV"
    override val sharePdfBtn = "Partager PDF"
    override val shareTextBtn = "Partager Texte"
    override val invalidDateRange = "La date de début dépasse la date de fin."
    override val analyticsTitle = "Analyse mensuelle (6 derniers mois)"
    override val analyticsEmpty = "Les graphiques s'afficheront après l'ajout d'opérations."
    override val purchasesWord = "Achats"
    override val paymentsWord = "Paiements"
    override val expensesWord = "Dépenses"
    override val shopBreakdownPayments = "Paiements par boutique"
    override val shopBreakdownPurchases = "Achats par boutique"
    override val expenseBreakdownTitle = "Dépenses par catégorie"
    override val whatsappTextBtn = "WhatsApp / Texte"
    override val noMovementsPeriod = "Aucun mouvement sur cette période."
    override val reportDetailsTitle = "Détails du rapport"
    override val noOpsPeriod = "Aucune opération sur cette période."
    override val devFooterTitle = "Pied de page officiel (BM-SOFT®)"
    override val devFooterLine = "Conçu et développé par BM-SOFT® — Tous droits réservés"
    override val reportSummaryBoxTitle = "Résumé exécutif simplifié"
    override val selectedPeriodLabel = "Période sélectionnée"
    override val openAnalyticsShortcut = "Ouvrir Analyses & Décisions"
    override val openReportsShortcut = "Aller aux Rapports"
    override val totalBalanceBottomLabel = "Solde net"
    override val currentLedgerBalanceLabel = "Solde net actuel dû"
    override val purchasesReportTableTitle = "Registre des achats"
    override val paymentsReportTableTitle = "Registre des paiements"
    override val expensesReportTableTitle = "Registre des dépenses"
    override val allOpsReportTableTitle = "Relevé complet des opérations"
    override val typeColWord = "Section"
    override val detailsColWord = "Libellé"
    override val filterAndExportOptionsTitle = "Options de filtre et d'export"
    override val periodPurchasesLabel = "Achats de la période"
    override val periodPaymentsLabel = "Paiements de la période"
    override val periodExpensesLabel = "Dépenses en espèces"
    override val netMovementLabel = "Mouvement net"
    override val totalCashOutflowLabel = "Total des sorties cash"
    override val healthScoreTitle = "Indice de santé financière"
    override val recommendationsTitle = "Recommandations de décision"
    override val monthComparisonTitle = "Ce mois vs Mois dernier"
    override val spendingPaceTitle = "Rythme & Prévision de fin de mois"
    override val debtPriorityTitle = "Concentration des dettes & Priorités"
    override val cashVsCreditTitle = "Part des achats comptant vs crédit"
    override val recurringLoadTitle = "Charges fixes récurrentes"
    override val shareOfDebtLabel = "Part de la dette totale"
    override val dailyAvgLabel = "Moyenne / jour"
    override val projectedMonthLabel = "Prévision fin de mois"
    override val safeDailyLabel = "Plafond / jour sûr"
    override val vsLastMonthLabel = "vs mois dernier"
    override val newThisMonthLabel = "Nouveau ce mois"
    override val paceDisclaimer = "Estimation basée sur votre rythme quotidien ce mois-ci."
    override val loadMoreRowsBtn = "Charger 100 lignes de plus"
    override val backupSectionTitle = "Sauvegarde Manuelle & Quotidienne"
    override val backupInfoBanner = "La sauvegarde automatique de fin de journée conserve uniquement la dernière version modifiée sur l'appareil et supprime les anciennes."
    override val saveBackupInFolder = "Enregistrer une copie manuelle"
    override val saveDownloadJson = "Exporter fichier JSON"
    override val shareBackupBtn = "Partager"
    override val exportEncryptedBtn = "Export chiffré"
    override val shareEncryptedBtn = "Partage chiffré"
    override val restoreExternalTitle = "Restaurer depuis e-mail ou fichier"
    override val restoreExternalDesc = "Ouvrez la pièce jointe .json depuis votre application e-mail ou choisissez un fichier enregistré :"
    override val pickJsonRestoreBtn = "Choisir un fichier sur l'appareil"
    override val backupFolderTitle = "Dossier de sauvegarde (Hesab-AlBayt-Backups)"
    override val folderEmpty = "Le dossier est vide."
    override val restoreBtn = "Restaurer"
    override val downloadBtn = "Exporter"
    override val encryptDialogTitle = "Chiffrer la sauvegarde"
    override val encryptDialogDesc = "Saisissez un mot de passe AES-256. Indispensable pour restaurer ce fichier."
    override val passwordLabel = "Mot de passe (4+ car.)"
    override val confirmPasswordLabel = "Confirmer le mot de passe"
    override val passTooShort = "Mot de passe trop court (min 4 car.)."
    override val passMismatch = "Les mots de passe ne correspondent pas."
    override val continueBtn = "Continuer"
    override val encryptedBackupTitle = "Sauvegarde chiffrée"
    override val encryptedBackupPrompt = "Entrez le mot de passe pour déchiffrer la sauvegarde :"
    override val decryptPassLabel = "Mot de passe"
    override val decryptBtn = "Déchiffrer"
    override val confirmRestoreTitle = "Confirmer la restauration"
    override val confirmRestoreDesc = "Les données actuelles seront remplacées par :"
    override val restoreAndReplaceBtn = "Restaurer et remplacer"
    override val externalRestoreWarningMsg = "Avertissement : restaurer un fichier remplacera toutes vos données actuelles. Continuer ?"
    override val deleteBackupTitle = "Supprimer la sauvegarde"
    override val deleteBackupMsg = "Supprimer définitivement ce fichier de sauvegarde ?"
    override val lastBackupLabel = "Dernière sauvegarde"
    override val emailBackupTitle = "Sauvegarde par E-mail"
    override val emailBackupDesc = "Enregistrez votre adresse e-mail pour vous envoyer une sauvegarde complète (simple ou chiffrée) et la restaurer facilement :"
    override val backupEmailLabel = "Votre adresse e-mail"
    override val backupEmailHint = "Ex : nom@gmail.com"
    override val saveEmailBtn = "Enregistrer e-mail"
    override val sendBackupEmailBtn = "Envoyer par e-mail"
    override val sendEncryptedEmailBtn = "Envoyer version chiffrée"
    override val emailBtn = "E-mail"
    override val invalidEmailError = "Veuillez saisir une adresse e-mail valide."
    override val noEmailAppError = "Aucune application e-mail détectée."
    override val emailBackupSubjectPrefix = "Sauvegarde — Daftar Hesabi"
    override val emailRestoreHint = "Pour restaurer depuis votre e-mail : touchez la pièce jointe .json/.enc.json dans l'e-mail ou sélectionnez-la ci-dessous."
    override val saveAndReplaceOldBtn = "Mettre à jour et supprimer anciennes"
    override val languageTitle = "Langue / اللغة / Language"
    override val appearanceCurrencyBudget = "Thème, Devise & Budget mensuel"
    override val appThemeLabel = "Thème"
    override val themeSystem = "Système"
    override val themeLight = "Clair"
    override val themeDark = "Sombre"
    override val currencySymbolLabel = "Symbole devise"
    override val monthlyBudgetLabel = "Budget mensuel (0 pour désactiver)"
    override val saveSettingsBtn = "Enregistrer les paramètres"
    override val fontSettingsTitle = "Taille & Style de police"
    override val fontSizeLabel = "Taille du texte"
    override val fontAutoPhone = "Auto (Téléphone)"
    override val fontSmall = "Petit"
    override val fontMedium = "Moyen"
    override val fontLarge = "Grand"
    override val fontXLarge = "Très grand"
    override val fontStyleLabel = "Police d'écriture"
    override val fontStyleModern = "Moderne lisible (Cairo)"
    override val fontStyleSystem = "Police du téléphone"
    override val fontPreviewSample = "Aperçu : Payé 1 250 — chiffres nets et faciles à lire."
    override val customCategoriesTitle = "Catégories personnalisées"
    override val customShopCatsLabel = "Catégories de boutiques"
    override val customExpCatsLabel = "Catégories de dépenses"
    override val noCustomCats = "Aucune catégorie personnalisée."
    override val pinProtectionTitle = "Protection par code PIN"
    override val pinInputLabel = "Définir / Modifier le PIN (4+ chiffres)"
    override val recoveryInputLabel = "Phrase de récupération (Optionnel)"
    override val recoveryPlaceholder = "Ex: Mot secret"
    override val savePinBtn = "Enregistrer le PIN"
    override val disablePinBtn = "Désactiver"
    override val biometricTitle = "Empreinte / Reconnaissance faciale"
    override val biometricNeedPin = "Définissez d'abord un PIN pour activer la biométrie"
    override val biometricUnavailable = "Biométrie indisponible sur cet appareil"
    override val biometricDesc = "Déverrouillage rapide par biométrie avec code PIN de secours"
    override val remindersAutoBackupTitle = "Rappels & Sauvegarde auto"
    override val dueNotificationsTitle = "Rappels d'échéance"
    override val dueNotificationsDesc = "Vérification quotidienne et alerte à l'approche d'une échéance"
    override val autoBackupTitle = "Sauvegarde auto fin de journée"
    override val autoBackupDesc = "Enregistre une copie à jour chaque soir à 23h30 et supprime les anciennes copies locales"
    override val googleDriveTitle = "Sauvegarde Google Drive"
    override val googleDriveDesc = "Envoyez vos sauvegardes chaque jour vers votre propre Google Drive, supprimez les anciennes ou restaurez directement."
    override val connectGoogleDriveBtn = "Connecter Google Drive"
    override val switchGoogleAccountBtn = "Changer de compte"
    override val disconnectGoogleDriveBtn = "Déconnecter"
    override val driveConnectedAsLabel = "Compte connecté"
    override val driveNotConnectedLabel = "Aucun compte Google connecté"
    override val driveAutoDailyTitle = "Envoi auto quotidien sur Google Drive"
    override val driveAutoDailyDesc = "Envoie automatiquement une copie à jour chaque jour sur votre compte Google Drive"
    override val driveDeleteOldTitle = "Supprimer les anciennes copies sur Drive"
    override val driveDeleteOldDesc = "Supprime automatiquement les anciennes sauvegardes sur Google Drive après chaque nouvel envoi"
    override val driveBackupNowBtn = "Sauvegarder sur Drive maintenant"
    override val driveRefreshListBtn = "Actualiser"
    override val driveBackupsListTitle = "Sauvegardes sur Google Drive"
    override val driveBackupsEmpty = "Aucune sauvegarde trouvée sur Google Drive."
    override val lastDriveBackupLabel = "Dernier envoi Drive"
    override val driveDeleteConfirmMsg = "Cette sauvegarde sera supprimée définitivement de votre Google Drive."
    override val driveSyncingMsg = "Synchronisation avec Google Drive..."
    override val driveUploadSuccessMsg = "Sauvegarde envoyée sur Google Drive."
    override val driveAuthFailedMsg = "Impossible d'autoriser Google Drive sur cet appareil."
    override val driveManageInBackupHint = "Connectez votre compte Google dans Sauvegarde pour activer l'envoi quotidien."
    override val reportDisplaySettingsTitle = "Affichage des rapports"
    override val showExtraReportDetailsTitle = "Afficher les détails des rapports"
    override val showExtraReportDetailsDesc = "Afficher les onglets, achats, paiements, dépenses et mouvement net (par défaut : relevé de compte uniquement)"
    override val accountStatementTitle = "Relevé de compte"
    override val selectAccountHint = "Sélectionnez une boutique / compte pour voir les mouvements"
    override val periodAndExportLabel = "Période & Export (PDF / Imprimer / Partager)"
    override val dataManagementTitle = "Gestion des données"
    override val sampleDataBtn = "Données démo"
    override val clearAllBtn = "Tout effacer"
    override val devInfoTitle = "Développeur & Contact (BM-SOFT®)"
    override val devRights = "Copyright © BM-SOFT®"
    override val sampleConfirmMsg = "Les données actuelles seront remplacées par des exemples."
    override val loadBtn = "Charger"
    override val clearConfirmMsg = "Avertissement final : toutes les données et photos seront définitivement supprimées et irrécupérables sans sauvegarde."
    override val wipeBtn = "Tout supprimer"
    override val saveCurrencyBudgetBtn = "Enregistrer thème, devise & budget"
    override val saveCategoryLimitBtn = "Enregistrer le plafond"
    override val deleteConfirmMsg = "Voulez-vous vraiment supprimer cet élément ? Action irréversible."
    override val enterPinPrompt = "Entrez votre code PIN"
    override val unlockBtn = "Déverrouiller"
    override val biometricUnlockBtn = "Déverrouiller par biométrie"
    override val forgotPinLink = "Code oublié ?"
    override val recoverAccessTitle = "Récupération d'accès"
    override val recoverAccessPrompt = "Entrez votre phrase de récupération :"
    override val wrongRecoveryError = "Phrase incorrecte"
    override val unlockAccessBtn = "Déverrouiller"
    override val forgotPinTitle = "Code oublié"
    override val noRecoveryHint = "Aucune phrase définie. Vous pouvez réinitialiser l'application."
    override val resetAppBtn = "Réinitialiser"
    override val backBtn = "Retour"
    override val addCategoryChip = "Catégorie"
    override val categoryNameLabel = "Nom de la catégorie"
    override val categoryNameHint = "Saisir le nom..."
    override val cameraBtn = "Caméra"
    override val galleryBtn = "Joindre"
    override val readyToAttach = "Prêt à joindre"
    override val receiptViewerPrefix = "Reçu"
    override val neverBackedUp = "Aucune sauvegarde effectuée"
    override val bytesUnit = "o"
    override val kbUnit = "Ko"
    override val mbUnit = "Mo"
    override val notifChannelName = "Rappels d'échéance"
    override val notifChannelDesc = "Notifications d'échéance de paiement des boutiques"
    override val notifTitle = "Rappel de paiement — Daftar Hesabi"
    override val toastSaved = "Enregistré avec succès."
    override val toastUpdated = "Mis à jour avec succès."
    override val toastDeleted = "Supprimé avec succès."
    override val toastSampleLoaded = "Données de démonstration chargées."
    override val toastAllCleared = "Toutes les données ont été effacées."
    override val navPersonalDebts = "Dettes Perso"
    override val personalDebtsTitle = "Dettes Personnelles (Dues & Créances)"
    override val personalDebtsSubtitle = "Suivez ce que vous devez et ce qu'on vous doit avec reçus et justificatifs"
    override val debtOwedByMe = "Je dois"
    override val debtOwedToMe = "On me doit"
    override val debtAllFilter = "Tout"
    override val debtShowSettled = "Voir soldées"
    override val addPersonalDebt = "Ajouter une dette"
    override val editPersonalDebt = "Modifier la dette"
    override val personNameRequired = "Nom de la personne *"
    override val personNameHint = "Ex: Ahmed Ali"
    override val debtCategoryLabel = "Motif / Catégorie"
    override val debtDueDateOptional = "Échéance (Optionnel)"
    override val netPersonalDebtOwedByMe = "Reste que je dois"
    override val netPersonalDebtOwedToMe = "Reste qu'on me doit"
    override val totalPaidLabel = "Payé / Encaissé"
    override val remainingLabel = "Reste"
    override val settlePayBtn = "Payer"
    override val collectBtn = "Encaisser"
    override val recordSettlementTitle = "Enregistrer paiement / encaissement"
    override val settlementHistoryTitle = "Historique & Reçus"
    override val noPersonalDebtsEmpty = "Aucune dette personnelle enregistrée."
    override val deletePersonalDebtTitle = "Supprimer la dette"
    override val deleteSettlementTitle = "Supprimer le règlement"
    override val debtDocAttached = "Un document justificatif est joint."
    override val debtDocOptional = "Photo / Document justificatif (Optionnel)"
    override val settlementDocOptional = "Photo du reçu de paiement (Optionnel)"
    override val voucherReceiptTitle = "Reçu d'encaissement"
    override val voucherPaymentTitle = "Bon de paiement"
    override val voucherPromissoryTitle = "Reconnaissance de dette"
    override val issueVoucherBtn = "Émettre un reçu"
    override val shareVoucherPdf = "Partager PDF"
    override val printVoucherBtn = "Imprimer"
    override val shareVoucherText = "Partager Texte"
    override val voucherNoLabel = "N° Reçu"
    override val voucherPartyLabel = "Tiers"
    override val voucherTypeLabel = "Type"
    override val voucherPaidAmountLabel = "Montant réglé"
    override val voucherOriginalDebtLabel = "Dette initiale"
    override val voucherRemainingLabel = "Solde restant"
    override val voucherDocAttachedNote = "Lié à un document photo dans l'application"
    override val reportPersonalDebts = "Dettes Perso"
    override val personalDebtsReportTableTitle = "Relevé des dettes personnelles"
    override val navPersonalDebtsShort = "Dettes"
    override val personAccountReportTitle = "Relevé de compte"
    override val tapPersonForReportHint = "Touchez un nom pour voir son relevé complet et ses règlements"
    override val tapToViewReport = "Relevé ›"
    override val debtRecordsCountLabel = "Écritures"
    override val netAccountBalanceLabel = "Solde net"
    override val netBalanceOwedByMeLabel = "Reste que vous devez"
    override val netBalanceOwedToMeLabel = "Reste qu'on vous doit"
    override val shareAccountReportText = "Partager"
    override val printAccountReport = "Imprimer"
    override val shareAccountReportPdf = "PDF"
    override val noSettlementsYet = "Aucun règlement enregistré."
    override val sectionVisibilityTitle = "Afficher / Masquer les sections"
    override val sectionVisibilityDesc = "Choisissez les sections visibles dans la navigation et les raccourcis."
    override val showAllSectionsBtn = "Tout afficher"
    override val dhikrSettingsTitle = "Message Dhikr au démarrage"
    override val dhikrEnableLabel = "Afficher le message au lancement"
    override val dhikrLine1Label = "Ligne 1 (Ouverture)"
    override val dhikrLine2Label = "Ligne 2 (Prière sur le Prophète)"
    override val dhikrLine3Label = "Ligne 3 (Rappel)"
    override val dhikrSaveBtn = "Enregistrer"
    override val dhikrResetDefaultBtn = "Réinitialiser"
    override val startUsingAppBtn = "Commencer l'utilisation"
    override val debtMovementPayLabel = "Paiement (Payé)"
    override val debtMovementReceiveLabel = "Encaissement (Reçu)"
    override val debtMovementsSectionLabel = "Mouvements de paiement et d'encaissement"
    override val debtNoMovementsYet = "Aucun mouvement enregistré pour le moment"
    override val previewPdfBtn = "Aperçu PDF"
    override val pdfPreviewTitle = "Aperçu du rapport PDF"
    override val pdfZoomInDesc = "Zoom avant"
    override val pdfZoomOutDesc = "Zoom arrière"
    override val pdfResetZoomDesc = "Réinitialiser à 100%"
    override val pdfRenderError = "Impossible d'afficher l'aperçu PDF sur cet appareil."
    override val pickShopPurchaseTitle = "Choisir la boutique — Facture"
    override val pickShopPaymentTitle = "Choisir la boutique à payer"
    override val pickShopScrollHint = "Faites défiler ou recherchez une boutique pour voir son solde"
    override val owedOnlyFilter = "Dettes dues"
    override val tapToOpenInvoice = "Facture ›"
    override val tapToOpenPayment = "Paiement ›"
    override val purchaseInvoicePrefix = "Facture d'achat"
    override val paymentVoucherPrefix = "Bon de paiement"
    override val changeShopBtn = "Changer"
    override val shopPreviousBalanceLabel = "Solde précédent"
    override val newInvoiceTabLabel = "Nouvelle facture"
    override val newPaymentTabLabel = "Nouveau paiement"
    override val shopMovementsTabLabel = "Historique & Factures"
    override val payInvoiceBtn = "Payer facture"
    override val newInvoiceSameShopBtn = "Nouvelle facture (même boutique)"
    override val newPaymentSameShopBtn = "Nouveau paiement (même boutique)"
    override val shopInvoicesBtn = "Factures boutique"
    override val invoiceSavedSuccessMsg = "Facture enregistrée et solde de la boutique mis à jour."
    override val paymentSavedSuccessMsg = "Paiement enregistré et solde de la boutique mis à jour."
    override val noShopMovementsYet = "Aucune facture ou paiement enregistré pour cette boutique."
    override val bottomNavCustomizationTitle = "Personnaliser la barre inférieure"
    override val bottomNavCustomizationDesc = "Ajoutez ou masquez n'importe quelle icône de section dans la barre de navigation."
    override val resetBottomNavBtn = "Réinitialiser"
    override val homeAlwaysVisibleNote = "L'icône Accueil reste toujours épinglée comme écran principal."
    override val newInvoiceBtn = "Nouvelle facture"
    override val shopsDirectoryViewLabel = "Boutiques"
    override val allShopsLogViewLabel = "Journal achats (Tout)"
    override val allShopsPaymentsViewLabel = "Journal paiements (Tout)"
    override val thisShopOnlyFilter = "Cette boutique"
    override val payBtnLabel = "Payer"
    override val searchBtnLabel = "Rechercher"
    override val searchScreenHint = "Rechercher sur cet écran..."
    override val noSearchResults = "Aucun résultat correspondant."
    override val filterToday = "Aujourd'hui"
    override val filterWeek = "Semaine"
    override val filterMonth = "Mois"
    override val filterYear = "Année"
    override val filterSpecificDate = "Date précise"
    override val colDateLabel = "Date"
    override val colStatementLabel = "Libellé"
    override val colMovementLabel = "Mouvement"
    override val colBalanceLabel = "Solde"
    override val totalRecordsCountLabel = "Écritures"
    override val actionsMenuDesc = "Actions"
    override val tileNewPurchase = "Facture achat"
    override val tileNewPayment = "Paiement"
    override val tileNewExpense = "Dépense"
    override val tileNewDebt = "Nouvelle dette"
    override val tileReports = "Rapports"
    override val tileShops = "Boutiques"
    override val tileOperations = "Opérations"
    override val tileCreditPurchases = "Achats crédit"
    override val tilePaymentsLog = "Paiements"
    override val tileExpensesLog = "Dépenses cash"
    override val tileDebts = "Dettes"
    override val tileDebtForYou = "On vous doit"
    override val tileDebtOnYou = "Vous devez"
    override val tileShopping = "Courses"
    override val tileAnalytics = "Analyses"
    override val tileBackup = "Sauvegarde"
    override val tileSettings = "Paramètres"
    override val tileAbout = "Guide"
    override val homeIconsVisibilityTitle = "Icônes de l'accueil"
    override val homeIconsVisibilityDesc = "Affichez ou masquez chaque icône de l'accueil. Paramètres reste toujours visible."
    override val showAllHomeIconsBtn = "Tout afficher"
    override val settingsPinnedNote = "Paramètres reste toujours visible pour ajuster vos préférences."
    override val groupQuickActions = "Actions rapides"
    override val groupShopsLedgers = "Boutiques & Journaux"
    override val groupPersonalDebts = "Dettes personnelles"
    override val groupReportsTools = "Rapports & Outils"
    override val invalidDateRequired = "Une date valide est requise ; les dates vides sont interdites."
    override val negativeAmountRejected = "Les montants négatifs ou invalides sont interdits."
    override val doubleEntryTitle = "Balance en partie double"
    override val debitColLabel = "Débit"
    override val creditColLabel = "Crédit"
    override val balancedStatusLabel = "Écriture équilibrée 100%"
    override val trialBalanceCountLabel = "Écritures équilibrées"
    override val overpaymentCreditLabel = "Surplus créditeur"
    override val filterDateRange = "De - À"
    override val selectDateRangeTitle = "Période de recherche"
    override val rangeFromLabel = "Date début"
    override val rangeToLabel = "Date fin"
    override val clearRangeBtn = "Effacer"
    override val colorThemeTitle = "Thèmes & Couleurs modernes"
    override val colorThemeDesc = "Choisissez votre palette moderne (Clair & Sombre)"
    override val themePaletteRoyalNavy = "Bleu Royal & Or"
    override val themePaletteEmerald = "Émeraude Moderne"
    override val themePaletteSapphire = "Saphir Tech"
    override val themePaletteAmethyst = "Indigo Améthyste"
    override val themePaletteCopper = "Cuivre Chaleureux"
    override val themePaletteTeal = "Turquoise Ardoise"
    override val pdfColorThemeTitle = "Couleurs des rapports PDF"
    override val pdfColorThemeDesc = "Choisissez la palette des rapports et relevés PDF exportés ou imprimés"
    override val pdfThemeMatchApp = "Identique au thème"
    override val pdfThemeClassicNavy = "Marine & Or Classique"
    override val pdfThemeEmerald = "Émeraude Finance"
    override val pdfThemeSapphire = "Saphir Royal"
    override val pdfThemePurple = "Violet Prestige"
    override val pdfThemeCopper = "Cuivre Chaleureux"
    override val pdfThemeCharcoal = "Anthracite Épuré"
    override val showDoubleEntryTitle = "Afficher la balance double"
    override val showDoubleEntryDesc = "Afficher ou masquer la balance débit/crédit dans les rapports"
    override val hideTrialBalanceBtn = "Masquer"
    override val showTrialBalanceBtn = "Afficher la balance"
}

fun stringsForLanguage(code: String?): AppStrings = when (AppLanguage.fromCode(code)) {
    AppLanguage.AR -> ArabicStrings
    AppLanguage.EN -> EnglishStrings
    AppLanguage.FR -> FrenchStrings
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { ArabicStrings }
