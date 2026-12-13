package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettings
import com.example.data.local.BackupRecordEntity
import com.example.data.local.CategoryBudgetEntity
import com.example.data.local.CategorySumTuple
import com.example.data.local.DebtDirection
import com.example.data.local.ExpenseEntity
import com.example.data.local.FilteredSummary
import com.example.data.local.GlobalExpenseTotals
import com.example.data.local.GlobalPaymentTotals
import com.example.data.local.GlobalPurchaseTotals
import com.example.data.local.MonthSumTuple
import com.example.data.local.PaymentEntity
import com.example.data.local.PersonalDebtEntity
import com.example.data.local.PersonalDebtPaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ReceiptEntity
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShopEntity
import com.example.data.local.ShopPaymentAgg
import com.example.data.local.ShopPurchaseAgg
import com.example.data.local.ShoppingItemEntity
import com.example.data.local.UnifiedOperationRow
import com.example.data.repository.HesabRepository
import com.example.data.repository.PrepareRestoreResult
import android.app.PendingIntent
import android.content.Intent
import com.example.data.util.AppStrings
import com.example.data.util.DateFilterPreset
import com.example.data.util.DriveAuthState
import com.example.data.util.DriveBackupFile
import com.example.data.util.FormatUtils
import com.example.data.util.GoogleDriveBackupClient
import com.example.data.util.ParsedBackupData
import com.example.data.util.SecurityUtils
import com.example.data.util.StatementShareUtils
import com.example.data.util.TrialBalanceReport
import com.example.data.util.stringsForLanguage
import com.example.worker.HesabReminderWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class AppSection {
    DASHBOARD,
    SHOPS,
    OPERATIONS,
    CREDIT_PURCHASES,
    PAYMENTS_LOG,
    EXPENSES_LOG,
    TRANSACTIONS,
    SHOPPING_LIST,
    PERSONAL_DEBTS,
    DEBTS_OWED_TO_ME,
    DEBTS_OWED_BY_ME,
    REPORTS,
    ANALYTICS,
    BACKUP,
    SETTINGS,
    ABOUT
}

enum class DashboardTile(val canHide: Boolean = true) {
    NEW_PURCHASE,
    NEW_PAYMENT,
    NEW_EXPENSE,
    NEW_DEBT,
    SHOPS,
    OPERATIONS,
    CREDIT_PURCHASES,
    PAYMENTS_LOG,
    EXPENSES_LOG,
    PERSONAL_DEBTS,
    DEBTS_OWED_TO_ME,
    DEBTS_OWED_BY_ME,
    REPORTS,
    SHOPPING_LIST,
    ANALYTICS,
    BACKUP,
    SETTINGS(canHide = false),
    ABOUT
}

enum class QuickEntryKind {
    PURCHASE, PAYMENT, EXPENSE, DEBT, SHOP
}

enum class TransactionTab {
    PURCHASES, PAYMENTS, EXPENSES
}

enum class ReceiptKind {
    PURCHASE, PAYMENT, EXPENSE, PERSONAL_DEBT, PERSONAL_DEBT_PAYMENT
}

data class DraftReceipt(
    val file: File,
    val fileName: String
)

data class ShopBalance(
    val shop: ShopEntity,
    val totalPurchases: Double,
    val totalPaidAtPurchase: Double,
    val totalPayments: Double,
    val balance: Double
)

data class DueAlert(
    val shopBalance: ShopBalance,
    val daysRemaining: Int
)

data class PersonalDebtSummary(
    val debt: PersonalDebtEntity,
    val payments: List<PersonalDebtPaymentEntity>,
    val totalSettled: Double,
    val remaining: Double
)

data class RecentOperation(
    val date: String,
    val createdAt: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val sign: String,
    val isPositive: Boolean,
    val receiptId: String?
)

enum class ReportType(val titleAr: String, val shortLabel: String, val fileSlug: String) {
    ALL("التقرير المالي الشامل", "الشامل", "all"),
    PURCHASES("تقرير المشتريات التفصيلي", "المشتريات", "purchases"),
    PAYMENTS("تقرير التسديدات التفصيلي", "التسديدات", "payments"),
    EXPENSES("تقرير المصروفات النقدية", "المصاريف", "expenses"),
    PERSONAL_DEBTS("تقرير الديون الشخصية (لي وعليّ)", "الديون الشخصية", "personal-debts")
}

data class ReportRow(
    val date: String,
    val createdAt: String,
    val type: String,
    val label: String,
    val detail: String = "",
    val amount: Double,
    val receiptId: String?,
    val paidAmount: Double = 0.0,
    val creditAmount: Double = 0.0,
    val isPositive: Boolean = false,
    val movements: List<StatementShareUtils.DebtMovementDetail> = emptyList()
)

data class ExpenseCategoryBreakdown(
    val category: String,
    val total: Double,
    val percent: Int
)

data class ShopReportBreakdown(
    val shopName: String,
    val count: Int,
    val total: Double,
    val paid: Double,
    val credit: Double,
    val percent: Int
)

data class StatementRow(
    val date: String,
    val title: String,
    val debit: Double,
    val credit: Double,
    val balance: Double,
    val receiptId: String?
)

data class ShopStatement(
    val shopBalance: ShopBalance,
    val openingForPeriod: Double,
    val rows: List<StatementRow>,
    val totalRowsCount: Int = rows.size
)

data class CategoryBudgetStatus(
    val category: String,
    val spentThisMonth: Double,
    val monthlyLimit: Double,
    val percent: Int,
    val isNearLimit: Boolean,
    val isOverBudget: Boolean
)

data class MonthlyTrendPoint(
    val monthKey: String,
    val label: String,
    val purchases: Double,
    val payments: Double,
    val expenses: Double
)

data class ReportCalculation(
    val reportType: ReportType = ReportType.ALL,
    val from: String,
    val to: String,
    val selectedShopName: String = "",
    val selectedExpenseCategory: String = "",
    val totalPurchases: Double,
    val totalPaidAtPurchase: Double = 0.0,
    val totalCreditFromPurchases: Double = 0.0,
    val totalPayments: Double,
    val totalExpenses: Double,
    val netDebtChange: Double,
    val purchaseCount: Int = 0,
    val paymentCount: Int = 0,
    val expenseCount: Int = 0,
    val rows: List<ReportRow>,
    val purchaseRows: List<ReportRow> = emptyList(),
    val paymentRows: List<ReportRow> = emptyList(),
    val expenseRows: List<ReportRow> = emptyList(),
    val expenseBreakdown: List<ExpenseCategoryBreakdown>,
    val shopBreakdown: List<ShopReportBreakdown> = emptyList(),
    val statement: ShopStatement?,
    val totalRowsCount: Int = rows.size,
    val maxPaymentAmount: Double = 0.0,
    val currentLedgerBalance: Double = 0.0,
    val personalOwedByMeTotal: Double = 0.0,
    val personalOwedByMePaid: Double = 0.0,
    val personalOwedByMeRemaining: Double = 0.0,
    val personalOwedToMeTotal: Double = 0.0,
    val personalOwedToMeCollected: Double = 0.0,
    val personalOwedToMeRemaining: Double = 0.0,
    val personalDebtsCount: Int = 0,
    val selectedDebtDirection: String = "ALL"
)

data class HesabUiState(
    val currentSection: AppSection = AppSection.DASHBOARD,
    val transactionTab: TransactionTab = TransactionTab.PURCHASES,
    val quickEntryKind: QuickEntryKind? = null,
    val screenSearchQuery: String = "",
    val dateFilterPreset: DateFilterPreset = DateFilterPreset.ALL,
    val specificDateIso: String = "",
    val shops: List<ShopEntity> = emptyList(),
    val shopBalances: List<ShopBalance> = emptyList(),
    val pagedOperations: List<UnifiedOperationRow> = emptyList(),
    val operationsFilteredCount: Int = 0,
    val totalOperationsCount: Int = 0,
    val pagedPurchases: List<PurchaseEntity> = emptyList(),
    val purchasesFilteredCount: Int = 0,
    val purchasesFilteredTotal: Double = 0.0,
    val totalPurchasesCount: Int = 0,
    val purchasesSearchQuery: String = "",
    val purchasesFilterMode: String = "ALL",
    val purchasesShopFilterId: String = "",
    val pagedPayments: List<PaymentEntity> = emptyList(),
    val paymentsFilteredCount: Int = 0,
    val paymentsFilteredTotal: Double = 0.0,
    val totalPaymentsCount: Int = 0,
    val paymentsSearchQuery: String = "",
    val paymentsFilterMode: String = "ALL",
    val pagedExpenses: List<ExpenseEntity> = emptyList(),
    val expensesFilteredCount: Int = 0,
    val expensesFilteredTotal: Double = 0.0,
    val totalExpensesCount: Int = 0,
    val expensesSearchQuery: String = "",
    val expensesFilterMode: String = "ALL",
    val expensesCategoryFilter: String = "",
    val shoppingList: List<ShoppingItemEntity> = emptyList(),
    val recurringExpenses: List<RecurringExpenseEntity> = emptyList(),
    val dueRecurringBills: List<RecurringExpenseEntity> = emptyList(),
    val categoryBudgets: List<CategoryBudgetEntity> = emptyList(),
    val categoryBudgetStatuses: List<CategoryBudgetStatus> = emptyList(),
    val backups: List<BackupRecordEntity> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val allShopCategories: List<String> = FormatUtils.DEFAULT_SHOP_CATEGORIES,
    val allExpenseCategories: List<String> = FormatUtils.DEFAULT_EXPENSE_CATEGORIES,
    val netDebt: Double = 0.0,
    val userCredit: Double = 0.0,
    val totalCreditPurchases: Double = 0.0,
    val totalPayments: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val monthlySpend: Double = 0.0,
    val budgetPercent: Int = 0,
    val repaymentRatioPercent: Int = 100,
    val activeDebtShopsCount: Int = 0,
    val showBackupWarning: Boolean = false,
    val dueAlerts: List<DueAlert> = emptyList(),
    val recentOperations: List<RecentOperation> = emptyList(),
    val isLocked: Boolean = false,
    val initialLockChecked: Boolean = false,
    val failedPinAttempts: Int = 0,
    val cooldownSecondsLeft: Int = 0,
    val pinError: String = "",
    val editingShop: ShopEntity? = null,
    val editingPurchase: PurchaseEntity? = null,
    val editingPayment: PaymentEntity? = null,
    val editingExpense: ExpenseEntity? = null,
    val editingPersonalDebt: PersonalDebtEntity? = null,
    val openAddShopTick: Long = 0L,
    val openQuickTxTick: Long = 0L,
    val activePurchaseShopId: String? = null,
    val activePaymentShopId: String? = null,
    val purchaseInnerHistoryTick: Long = 0L,
    val activePurchaseShopPurchases: List<PurchaseEntity> = emptyList(),
    val activePurchaseShopPayments: List<PaymentEntity> = emptyList(),
    val activePaymentShopPurchases: List<PurchaseEntity> = emptyList(),
    val activePaymentShopPayments: List<PaymentEntity> = emptyList(),
    val prefilledPayShopId: String? = null,
    val prefilledPurchaseShopId: String? = null,
    val prefilledPurchaseDesc: String? = null,
    val prefilledPurchaseAmount: String? = null,
    val prefilledExpenseCategory: String? = null,
    val prefilledExpenseDesc: String? = null,
    val prefilledExpenseAmount: String? = null,
    val draftPurchaseReceipt: DraftReceipt? = null,
    val draftPaymentReceipt: DraftReceipt? = null,
    val draftExpenseReceipt: DraftReceipt? = null,
    val draftPersonalDebtReceipt: DraftReceipt? = null,
    val draftPersonalDebtPaymentReceipt: DraftReceipt? = null,
    val personalDebtSummaries: List<PersonalDebtSummary> = emptyList(),
    val personalOwedByMeTotal: Double = 0.0,
    val personalOwedByMeRemaining: Double = 0.0,
    val personalOwedToMeTotal: Double = 0.0,
    val personalOwedToMeRemaining: Double = 0.0,
    val viewingReceipt: Pair<ReceiptEntity, Pair<String, String>>? = null,
    val viewingPdfPreview: PdfPreviewPayload? = null,
    val pendingRestore: ParsedBackupData? = null,
    val pendingEncryptedRestoreFilePath: String? = null,
    val driveBackups: List<DriveBackupFile> = emptyList(),
    val isDriveBusy: Boolean = false,
    val monthlyTrends: List<MonthlyTrendPoint> = emptyList(),
    val monthExpenseBreakdown: List<ExpenseCategoryBreakdown> = emptyList(),
    val allTimeTotalPurchases: Double = 0.0,
    val allTimePaidAtPurchase: Double = 0.0,
    val activeRecurringMonthlyTotal: Double = 0.0,
    val reportType: ReportType = ReportType.ALL,
    val reportFrom: String = FormatUtils.monthStartISO(),
    val reportTo: String = FormatUtils.todayISO(),
    val reportShopId: String = "",
    val reportExpenseCategory: String = "",
    val reportDebtDirection: String = "ALL",
    val reportCalculation: ReportCalculation = ReportCalculation(
        from = FormatUtils.monthStartISO(),
        to = FormatUtils.todayISO(),
        totalPurchases = 0.0,
        totalPayments = 0.0,
        totalExpenses = 0.0,
        netDebtChange = 0.0,
        rows = emptyList(),
        expenseBreakdown = emptyList(),
        statement = null
    ),
    val trialBalance: TrialBalanceReport = TrialBalanceReport()
)

sealed interface UiEvent {
    data class Toast(val message: String, val isError: Boolean = false) : UiEvent
    data class ExportJsonFile(val fileName: String, val filePath: String) : UiEvent
    data class ShareJson(val fileName: String, val filePath: String) : UiEvent
    data class ExportCsvFile(val fileName: String, val filePath: String) : UiEvent
    data class ShareImage(val filePath: String, val fileName: String) : UiEvent
    data class ShareText(val subject: String, val text: String) : UiEvent
    data class SharePdf(val fileName: String, val filePath: String) : UiEvent
    data class PrintReportHtml(val jobName: String, val html: String) : UiEvent
    data class PrintPdfFile(val jobName: String, val filePath: String) : UiEvent
    data class SendBackupEmail(
        val email: String,
        val fileName: String,
        val filePath: String,
        val subject: String,
        val bodyText: String
    ) : UiEvent
    data class RequestDriveConsent(val pendingIntent: PendingIntent) : UiEvent
    data object RequestGoogleAccountPicker : UiEvent
}

data class PdfPreviewPayload(
    val filePath: String,
    val fileName: String,
    val title: String
)

private data class TransientUiState(
    val currentSection: AppSection = AppSection.DASHBOARD,
    val transactionTab: TransactionTab = TransactionTab.PURCHASES,
    val quickEntryKind: QuickEntryKind? = null,
    val isLocked: Boolean = false,
    val initialLockChecked: Boolean = false,
    val failedPinAttempts: Int = 0,
    val cooldownSecondsLeft: Int = 0,
    val pinError: String = "",
    val editingShop: ShopEntity? = null,
    val editingPurchase: PurchaseEntity? = null,
    val editingPayment: PaymentEntity? = null,
    val editingExpense: ExpenseEntity? = null,
    val editingPersonalDebt: PersonalDebtEntity? = null,
    val openAddShopTick: Long = 0L,
    val openQuickTxTick: Long = 0L,
    val activePurchaseShopId: String? = null,
    val activePaymentShopId: String? = null,
    val purchaseInnerHistoryTick: Long = 0L,
    val prefilledPayShopId: String? = null,
    val prefilledPurchaseShopId: String? = null,
    val prefilledPurchaseDesc: String? = null,
    val prefilledPurchaseAmount: String? = null,
    val prefilledExpenseCategory: String? = null,
    val prefilledExpenseDesc: String? = null,
    val prefilledExpenseAmount: String? = null,
    val draftPurchaseReceipt: DraftReceipt? = null,
    val draftPaymentReceipt: DraftReceipt? = null,
    val draftExpenseReceipt: DraftReceipt? = null,
    val draftPersonalDebtReceipt: DraftReceipt? = null,
    val draftPersonalDebtPaymentReceipt: DraftReceipt? = null,
    val viewingReceipt: Pair<ReceiptEntity, Pair<String, String>>? = null,
    val viewingPdfPreview: PdfPreviewPayload? = null,
    val pendingRestore: ParsedBackupData? = null,
    val pendingEncryptedRestoreFilePath: String? = null,
    val driveBackups: List<DriveBackupFile> = emptyList(),
    val isDriveBusy: Boolean = false
)

private data class PersonalDebtBundle(
    val summaries: List<PersonalDebtSummary>,
    val owedByMeTotal: Double,
    val owedByMeRemaining: Double,
    val owedToMeTotal: Double,
    val owedToMeRemaining: Double
)

private data class ReportFilterCriteria(
    val reportType: ReportType = ReportType.ALL,
    val reportFrom: String = FormatUtils.monthStartISO(),
    val reportTo: String = FormatUtils.todayISO(),
    val reportShopId: String = "",
    val reportExpenseCategory: String = "",
    val reportDebtDirection: String = "ALL",
    val rowsLimit: Int = 80,
    val statementLimit: Int = 80
)

private data class ShopSummaryBundle(
    val shops: List<ShopEntity>,
    val shopBalances: List<ShopBalance>,
    val shopMap: Map<String, ShopBalance>
)

private data class GlobalTotalsBundle(
    val purchaseTotals: GlobalPurchaseTotals,
    val paymentTotals: GlobalPaymentTotals,
    val expenseTotals: GlobalExpenseTotals
)

private data class MonthStatsBundle(
    val monthPurchaseTotal: Double,
    val monthExpenseTotal: Double,
    val monthExpByCategory: List<CategorySumTuple>,
    val purMonthly: List<MonthSumTuple>,
    val payMonthly: List<MonthSumTuple>,
    val expMonthly: List<MonthSumTuple>
)

private data class ShopFocusedHistoryBundle(
    val purchaseShopPurchases: List<PurchaseEntity> = emptyList(),
    val purchaseShopPayments: List<PaymentEntity> = emptyList(),
    val paymentShopPurchases: List<PurchaseEntity> = emptyList(),
    val paymentShopPayments: List<PaymentEntity> = emptyList()
)

private data class RecentRawBundle(
    val purchases: List<PurchaseEntity>,
    val payments: List<PaymentEntity>,
    val expenses: List<ExpenseEntity>
)

private data class MetaListsBundle(
    val shoppingList: List<ShoppingItemEntity>,
    val recurringExpenses: List<RecurringExpenseEntity>,
    val categoryBudgets: List<CategoryBudgetEntity>,
    val backups: List<BackupRecordEntity>,
    val settings: AppSettings
)

private data class DashboardSummaryState(
    val shops: List<ShopEntity>,
    val shopBalances: List<ShopBalance>,
    val shopMap: Map<String, ShopBalance>,
    val totalPurchasesCount: Int,
    val totalPaymentsCount: Int,
    val totalExpensesCount: Int,
    val shoppingList: List<ShoppingItemEntity>,
    val recurringExpenses: List<RecurringExpenseEntity>,
    val dueRecurringBills: List<RecurringExpenseEntity>,
    val categoryBudgets: List<CategoryBudgetEntity>,
    val categoryBudgetStatuses: List<CategoryBudgetStatus>,
    val backups: List<BackupRecordEntity>,
    val settings: AppSettings,
    val allShopCategories: List<String>,
    val allExpenseCategories: List<String>,
    val netDebt: Double,
    val userCredit: Double,
    val totalCreditPurchases: Double,
    val totalPayments: Double,
    val totalExpenses: Double,
    val monthlySpend: Double,
    val budgetPercent: Int,
    val repaymentRatioPercent: Int,
    val activeDebtShopsCount: Int,
    val showBackupWarning: Boolean,
    val dueAlerts: List<DueAlert>,
    val recentOperations: List<RecentOperation>,
    val monthlyTrends: List<MonthlyTrendPoint>,
    val monthExpenseBreakdown: List<ExpenseCategoryBreakdown>,
    val allTimeTotalPurchases: Double,
    val allTimePaidAtPurchase: Double,
    val activeRecurringMonthlyTotal: Double
)

private data class PurchasesPageState(
    val list: List<PurchaseEntity>,
    val summary: FilteredSummary,
    val rawQuery: String,
    val mode: String,
    val shopFilterId: String
)

private data class PaymentsPageState(
    val list: List<PaymentEntity>,
    val summary: FilteredSummary,
    val rawQuery: String,
    val mode: String
)

private data class ExpensesPageState(
    val list: List<ExpenseEntity>,
    val summary: FilteredSummary,
    val rawQuery: String,
    val mode: String,
    val categoryFilter: String
)

private data class OperationsPageState(
    val list: List<UnifiedOperationRow>,
    val filteredCount: Int
)

private data class FilterMetaState(
    val query: String,
    val datePreset: DateFilterPreset,
    val specificDateIso: String
)

private data class TransactionsPagesBundle(
    val purchases: PurchasesPageState,
    val payments: PaymentsPageState,
    val expenses: ExpensesPageState,
    val operations: OperationsPageState,
    val filterMeta: FilterMetaState
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class HesabViewModel(application: Application) : AndroidViewModel(application) {
    val repository = HesabRepository(application)

    private val transient = MutableStateFlow(TransientUiState())
    private val reportCriteria = MutableStateFlow(ReportFilterCriteria())
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val screenSearchInput = MutableStateFlow("")
    private val dateFilterPresetInput = MutableStateFlow(DateFilterPreset.ALL)
    private val specificDateIsoInput = MutableStateFlow("")
    private val operationsLimitInput = MutableStateFlow(60)

    private val purchasesQueryInput = MutableStateFlow("")
    private val purchasesModeInput = MutableStateFlow("ALL")
    private val purchasesShopFilterInput = MutableStateFlow("")
    private val purchasesLimitInput = MutableStateFlow(50)

    private val paymentsQueryInput = MutableStateFlow("")
    private val paymentsModeInput = MutableStateFlow("ALL")
    private val paymentsLimitInput = MutableStateFlow(50)

    private val expensesQueryInput = MutableStateFlow("")
    private val expensesModeInput = MutableStateFlow("ALL")
    private val expensesCategoryInput = MutableStateFlow("")
    private val expensesLimitInput = MutableStateFlow(50)

    private var cooldownJob: Job? = null
    private var pendingDriveAction: (suspend (String) -> Unit)? = null

    private val currentMonthPrefix: String
    private val sixMonthsMinDate: String

    init {
        val today = FormatUtils.todayISO()
        currentMonthPrefix = "${today.take(7)}%"
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, -5)
        sixMonthsMinDate = SimpleDateFormat("yyyy-MM-01", Locale.US).format(cal.time)

        viewModelScope.launch {
            val s = repository.settingsStore.getOnce()
            HesabReminderWorker.syncSchedule(
                getApplication(),
                s.dueNotificationsEnabled || s.autoDailyBackupEnabled || s.googleDriveBackupEnabled
            )
            if (s.autoDailyBackupEnabled && (s.lastAutoBackupDate.isBlank() || s.lastAutoBackupDate < today)) {
                launch(Dispatchers.IO) {
                    if (repository.hasAnyRecordsOnce()) {
                        runCatching { repository.createAutoDailyBackupAndPruneOlder() }
                    }
                }
            }
            if (s.googleDriveBackupEnabled && s.googleDriveEmail.isNotBlank() &&
                (s.lastDriveBackupDate.isBlank() || s.lastDriveBackupDate < today)
            ) {
                launch(Dispatchers.IO) {
                    if (repository.hasAnyRecordsOnce()) {
                        runCatching { repository.performDailyGoogleDriveBackupIfDue(forceTodayCheck = true) }
                    }
                }
            }
            val remainingSec = ((s.lockoutUntilEpochMs - System.currentTimeMillis()) / 1000L)
                .toInt()
                .coerceAtLeast(0)
            transient.update {
                it.copy(
                    isLocked = s.pinCode.isNotEmpty(),
                    initialLockChecked = true
                )
            }
            if (remainingSec > 0) {
                runCooldownLoop(remainingSec)
            }
        }
    }

    private val shopSummaryFlow = combine(
        repository.shopsFlow,
        repository.shopPurchaseAggFlow,
        repository.shopPaymentAggFlow
    ) { shops, purAggs, payAggs ->
        computeShopSummaryBundle(shops, purAggs, payAggs)
    }.flowOn(Dispatchers.Default)

    private val globalTotalsFlow = combine(
        repository.purchaseTotalsFlow,
        repository.paymentTotalsFlow,
        repository.expenseTotalsFlow
    ) { purTotals, payTotals, expTotals ->
        GlobalTotalsBundle(purTotals, payTotals, expTotals)
    }

    private val monthStatsFlow = combine(
        combine(
            repository.monthPurchaseTotalFlow(currentMonthPrefix),
            repository.monthExpenseTotalFlow(currentMonthPrefix),
            repository.monthExpenseByCategoryFlow(currentMonthPrefix)
        ) { purMonth, expMonth, catSums -> Triple(purMonth, expMonth, catSums) },
        combine(
            repository.purchaseMonthlySumsFlow(sixMonthsMinDate),
            repository.paymentMonthlySumsFlow(sixMonthsMinDate),
            repository.expenseMonthlySumsFlow(sixMonthsMinDate)
        ) { purM, payM, expM -> Triple(purM, payM, expM) }
    ) { currentMonthTuple, monthlyTrendsTuple ->
        MonthStatsBundle(
            monthPurchaseTotal = currentMonthTuple.first,
            monthExpenseTotal = currentMonthTuple.second,
            monthExpByCategory = currentMonthTuple.third,
            purMonthly = monthlyTrendsTuple.first,
            payMonthly = monthlyTrendsTuple.second,
            expMonthly = monthlyTrendsTuple.third
        )
    }

    private val recentOpsFlow = combine(
        repository.recentPurchasesFlow(8),
        repository.recentPaymentsFlow(8),
        repository.recentExpensesFlow(8)
    ) { pur, pay, exp ->
        RecentRawBundle(pur, pay, exp)
    }

    private val metaListsFlow = combine(
        repository.shoppingListFlow,
        repository.recurringExpensesFlow,
        repository.categoryBudgetsFlow,
        repository.backupsFlow,
        repository.settingsFlow
    ) { shopping, recurring, catBudgets, backups, settings ->
        MetaListsBundle(shopping, recurring, catBudgets, backups, settings)
    }

    private val dashboardSummaryFlow = combine(
        shopSummaryFlow,
        globalTotalsFlow,
        monthStatsFlow,
        recentOpsFlow,
        metaListsFlow
    ) { shopSum, totals, monthStats, recentRaw, meta ->
        buildDashboardSummary(shopSum, totals, monthStats, recentRaw, meta)
    }.flowOn(Dispatchers.Default)

    private val filterMetaFlow = combine(
        screenSearchInput,
        dateFilterPresetInput,
        specificDateIsoInput
    ) { q, preset, specific ->
        FilterMetaState(q, preset, specific)
    }

    private val dateRangeFlow = combine(
        dateFilterPresetInput,
        specificDateIsoInput
    ) { preset, specific ->
        FormatUtils.resolveDateRange(preset, specific)
    }

    private val operationsPageFlow = combine(
        screenSearchInput.debounce(180).distinctUntilChanged(),
        dateRangeFlow,
        operationsLimitInput
    ) { q, (fromDate, toDate), limit ->
        Triple(q, fromDate to toDate, limit)
    }.flatMapLatest { (q, range, limit) ->
        combine(
            repository.observeAllOperations(q, range.first, range.second, limit),
            repository.observeAllOperationsCount(q, range.first, range.second)
        ) { list, count ->
            OperationsPageState(list, count)
        }
    }

    private val creditOnlySectionFlow = transient
        .map { it.currentSection == AppSection.CREDIT_PURCHASES }
        .distinctUntilChanged()

    private val purchasesPageFlow = combine(
        combine(
            combine(
                purchasesQueryInput,
                screenSearchInput
            ) { legacyQ, globalQ -> globalQ.ifBlank { legacyQ } }.debounce(180).distinctUntilChanged(),
            combine(
                purchasesModeInput,
                creditOnlySectionFlow
            ) { mode, isCreditSection -> if (isCreditSection) "CREDIT" else mode },
            purchasesShopFilterInput,
            combine(dateRangeFlow, purchasesLimitInput) { range, limit -> range to limit }
        ) { q, mode, shopId, (range, limit) ->
            Pair(Quad(q, mode, shopId, limit), range)
        }.flatMapLatest { (quad, range) ->
            val (q, mode, shopId, limit) = quad
            val (fromDate, toDate) = if (mode == "MONTH") {
                FormatUtils.resolveDateRange(DateFilterPreset.MONTH, "")
            } else {
                range
            }
            val creditOnly = mode == "CREDIT"
            val withRcpt = mode == "RECEIPT"
            combine(
                repository.observeFilteredPurchases(q, creditOnly, withRcpt, fromDate, toDate, shopId, limit),
                repository.observeFilteredPurchasesSummary(q, creditOnly, withRcpt, fromDate, toDate, shopId)
            ) { list, summary -> list to summary }
        },
        combine(purchasesQueryInput, screenSearchInput) { lq, gq -> gq.ifBlank { lq } },
        combine(purchasesModeInput, creditOnlySectionFlow) { mode, isCredit -> if (isCredit) "CREDIT" else mode },
        purchasesShopFilterInput
    ) { (list, summary), rawQ, mode, shopId ->
        PurchasesPageState(list, summary, rawQ, mode, shopId)
    }

    private val paymentsPageFlow = combine(
        combine(
            combine(
                paymentsQueryInput,
                screenSearchInput
            ) { legacyQ, globalQ -> globalQ.ifBlank { legacyQ } }.debounce(180).distinctUntilChanged(),
            paymentsModeInput,
            dateRangeFlow,
            paymentsLimitInput
        ) { q, mode, range, limit -> Quad(q, mode, range, limit) }.flatMapLatest { (q, mode, range, limit) ->
            val (fromDate, toDate) = if (mode == "MONTH") {
                FormatUtils.resolveDateRange(DateFilterPreset.MONTH, "")
            } else {
                range
            }
            val withRcpt = mode == "RECEIPT"
            combine(
                repository.observeFilteredPayments(q, withRcpt, fromDate, toDate, limit),
                repository.observeFilteredPaymentsSummary(q, withRcpt, fromDate, toDate)
            ) { list, summary -> list to summary }
        },
        combine(paymentsQueryInput, screenSearchInput) { lq, gq -> gq.ifBlank { lq } },
        paymentsModeInput
    ) { (list, summary), rawQ, mode ->
        PaymentsPageState(list, summary, rawQ, mode)
    }

    private val expensesPageFlow = combine(
        combine(
            combine(
                expensesQueryInput,
                screenSearchInput
            ) { legacyQ, globalQ -> globalQ.ifBlank { legacyQ } }.debounce(180).distinctUntilChanged(),
            expensesModeInput,
            expensesCategoryInput,
            combine(dateRangeFlow, expensesLimitInput) { range, limit -> range to limit }
        ) { q, mode, cat, (range, limit) ->
            Pair(Quad(q, mode, cat, limit), range)
        }.flatMapLatest { (quad, range) ->
            val (q, mode, cat, limit) = quad
            val (fromDate, toDate) = if (mode == "MONTH") {
                FormatUtils.resolveDateRange(DateFilterPreset.MONTH, "")
            } else {
                range
            }
            val withRcpt = mode == "RECEIPT"
            combine(
                repository.observeFilteredExpenses(q, withRcpt, fromDate, toDate, cat, limit),
                repository.observeFilteredExpensesSummary(q, withRcpt, fromDate, toDate, cat)
            ) { list, summary -> list to summary }
        },
        combine(expensesQueryInput, screenSearchInput) { lq, gq -> gq.ifBlank { lq } },
        expensesModeInput,
        expensesCategoryInput
    ) { (list, summary), rawQ, mode, cat ->
        ExpensesPageState(list, summary, rawQ, mode, cat)
    }

    private val transactionsPagesFlow = combine(
        purchasesPageFlow,
        paymentsPageFlow,
        expensesPageFlow,
        operationsPageFlow,
        filterMetaFlow
    ) { purPage, payPage, expPage, opsPage, filterMeta ->
        TransactionsPagesBundle(purPage, payPage, expPage, opsPage, filterMeta)
    }

    private val personalDebtsSummaryFlow = combine(
        repository.personalDebtsFlow,
        repository.personalDebtPaymentsFlow
    ) { debts, payments ->
        val paymentsByDebt = payments.groupBy { it.debtId }
        var owedByMeTotal = 0.0
        var owedByMeRem = 0.0
        var owedToMeTotal = 0.0
        var owedToMeRem = 0.0
        val summaries = debts.map { debt ->
            val debtPays = paymentsByDebt[debt.id] ?: emptyList()
            val settled = FormatUtils.roundMoney(debtPays.sumOf { it.amount })
            val rem = FormatUtils.roundMoney(debt.amount - settled)
            if (debt.direction == DebtDirection.OWED_TO_ME) {
                owedToMeTotal += debt.amount
                owedToMeRem += rem
            } else {
                owedByMeTotal += debt.amount
                owedByMeRem += rem
            }
            PersonalDebtSummary(
                debt = debt,
                payments = debtPays,
                totalSettled = settled,
                remaining = rem
            )
        }
        PersonalDebtBundle(
            summaries = summaries,
            owedByMeTotal = FormatUtils.roundMoney(owedByMeTotal),
            owedByMeRemaining = FormatUtils.roundMoney(owedByMeRem),
            owedToMeTotal = FormatUtils.roundMoney(owedToMeTotal),
            owedToMeRemaining = FormatUtils.roundMoney(owedToMeRem)
        )
    }.flowOn(Dispatchers.Default)

    private val reportStateFlow = combine(
        reportCriteria,
        shopSummaryFlow,
        globalTotalsFlow,
        repository.settingsFlow,
        personalDebtsSummaryFlow
    ) { criteria, shopSum, _, settings, _ ->
        Quad(criteria, shopSum, settings, Unit)
    }.mapLatest { (criteria, shopSum, settings, _) ->
        val str = stringsForLanguage(settings.languageCode)
        val calc = repository.calculateReportFromDb(
            reportType = criteria.reportType,
            from = criteria.reportFrom,
            to = criteria.reportTo,
            shopId = criteria.reportShopId,
            expenseCategory = criteria.reportExpenseCategory,
            debtDirection = criteria.reportDebtDirection,
            shopMap = shopSum.shopMap,
            str = str,
            rowsLimit = criteria.rowsLimit,
            statementLimit = criteria.statementLimit
        )
        criteria to calc
    }.flowOn(Dispatchers.IO)

    private val shopFocusedHistoryFlow = combine(
        transient.map { it.activePurchaseShopId }.distinctUntilChanged().flatMapLatest { shopId ->
            if (shopId.isNullOrBlank()) {
                flowOf(emptyList<PurchaseEntity>() to emptyList<PaymentEntity>())
            } else {
                combine(
                    repository.observeShopPurchases(shopId),
                    repository.observeShopPayments(shopId)
                ) { pur, pay -> pur to pay }
            }
        },
        transient.map { it.activePaymentShopId }.distinctUntilChanged().flatMapLatest { shopId ->
            if (shopId.isNullOrBlank()) {
                flowOf(emptyList<PurchaseEntity>() to emptyList<PaymentEntity>())
            } else {
                combine(
                    repository.observeShopPurchases(shopId),
                    repository.observeShopPayments(shopId)
                ) { pur, pay -> pur to pay }
            }
        }
    ) { (purShopPurchases, purShopPayments), (payShopPurchases, payShopPayments) ->
        ShopFocusedHistoryBundle(
            purchaseShopPurchases = purShopPurchases,
            purchaseShopPayments = purShopPayments,
            paymentShopPurchases = payShopPurchases,
            paymentShopPayments = payShopPayments
        )
    }

    private val trialBalanceFlow = combine(
        repository.shopsFlow,
        globalTotalsFlow,
        personalDebtsSummaryFlow
    ) { _, _, _ -> Unit }
        .mapLatest { repository.buildCurrentTrialBalance() }
        .flowOn(Dispatchers.IO)

    private val transientWithHistoryFlow = combine(transient, shopFocusedHistoryFlow, trialBalanceFlow) { tr, hist, tb ->
        Triple(tr, hist, tb)
    }

    val uiState: StateFlow<HesabUiState> = combine(
        dashboardSummaryFlow,
        transactionsPagesFlow,
        reportStateFlow,
        personalDebtsSummaryFlow,
        transientWithHistoryFlow
    ) { dash, txPages, (repCriteria, repCalc), personalBundle, (tr, hist, trialBal) ->
        HesabUiState(
            currentSection = tr.currentSection,
            transactionTab = tr.transactionTab,
            quickEntryKind = tr.quickEntryKind,
            screenSearchQuery = txPages.filterMeta.query,
            dateFilterPreset = txPages.filterMeta.datePreset,
            specificDateIso = txPages.filterMeta.specificDateIso,
            shops = dash.shops,
            shopBalances = dash.shopBalances,
            pagedOperations = txPages.operations.list,
            operationsFilteredCount = txPages.operations.filteredCount,
            totalOperationsCount = dash.totalPurchasesCount + dash.totalPaymentsCount + dash.totalExpensesCount,
            pagedPurchases = txPages.purchases.list,
            purchasesFilteredCount = txPages.purchases.summary.count,
            purchasesFilteredTotal = FormatUtils.roundMoney(txPages.purchases.summary.totalAmount),
            totalPurchasesCount = dash.totalPurchasesCount,
            purchasesSearchQuery = txPages.purchases.rawQuery,
            purchasesFilterMode = txPages.purchases.mode,
            purchasesShopFilterId = txPages.purchases.shopFilterId,
            pagedPayments = txPages.payments.list,
            paymentsFilteredCount = txPages.payments.summary.count,
            paymentsFilteredTotal = FormatUtils.roundMoney(txPages.payments.summary.totalAmount),
            totalPaymentsCount = dash.totalPaymentsCount,
            paymentsSearchQuery = txPages.payments.rawQuery,
            paymentsFilterMode = txPages.payments.mode,
            pagedExpenses = txPages.expenses.list,
            expensesFilteredCount = txPages.expenses.summary.count,
            expensesFilteredTotal = FormatUtils.roundMoney(txPages.expenses.summary.totalAmount),
            totalExpensesCount = dash.totalExpensesCount,
            expensesSearchQuery = txPages.expenses.rawQuery,
            expensesFilterMode = txPages.expenses.mode,
            expensesCategoryFilter = txPages.expenses.categoryFilter,
            shoppingList = dash.shoppingList,
            recurringExpenses = dash.recurringExpenses,
            dueRecurringBills = dash.dueRecurringBills,
            categoryBudgets = dash.categoryBudgets,
            categoryBudgetStatuses = dash.categoryBudgetStatuses,
            backups = dash.backups,
            settings = dash.settings,
            allShopCategories = dash.allShopCategories,
            allExpenseCategories = dash.allExpenseCategories,
            netDebt = dash.netDebt,
            userCredit = dash.userCredit,
            totalCreditPurchases = dash.totalCreditPurchases,
            totalPayments = dash.totalPayments,
            totalExpenses = dash.totalExpenses,
            monthlySpend = dash.monthlySpend,
            budgetPercent = dash.budgetPercent,
            repaymentRatioPercent = dash.repaymentRatioPercent,
            activeDebtShopsCount = dash.activeDebtShopsCount,
            showBackupWarning = dash.showBackupWarning,
            dueAlerts = dash.dueAlerts,
            recentOperations = dash.recentOperations,
            isLocked = tr.isLocked,
            initialLockChecked = tr.initialLockChecked,
            failedPinAttempts = tr.failedPinAttempts,
            cooldownSecondsLeft = tr.cooldownSecondsLeft,
            pinError = tr.pinError,
            editingShop = tr.editingShop,
            editingPurchase = tr.editingPurchase,
            editingPayment = tr.editingPayment,
            editingExpense = tr.editingExpense,
            editingPersonalDebt = tr.editingPersonalDebt,
            openAddShopTick = tr.openAddShopTick,
            openQuickTxTick = tr.openQuickTxTick,
            activePurchaseShopId = tr.activePurchaseShopId,
            activePaymentShopId = tr.activePaymentShopId,
            purchaseInnerHistoryTick = tr.purchaseInnerHistoryTick,
            activePurchaseShopPurchases = hist.purchaseShopPurchases,
            activePurchaseShopPayments = hist.purchaseShopPayments,
            activePaymentShopPurchases = hist.paymentShopPurchases,
            activePaymentShopPayments = hist.paymentShopPayments,
            prefilledPayShopId = tr.prefilledPayShopId,
            prefilledPurchaseShopId = tr.prefilledPurchaseShopId,
            prefilledPurchaseDesc = tr.prefilledPurchaseDesc,
            prefilledPurchaseAmount = tr.prefilledPurchaseAmount,
            prefilledExpenseCategory = tr.prefilledExpenseCategory,
            prefilledExpenseDesc = tr.prefilledExpenseDesc,
            prefilledExpenseAmount = tr.prefilledExpenseAmount,
            draftPurchaseReceipt = tr.draftPurchaseReceipt,
            draftPaymentReceipt = tr.draftPaymentReceipt,
            draftExpenseReceipt = tr.draftExpenseReceipt,
            draftPersonalDebtReceipt = tr.draftPersonalDebtReceipt,
            draftPersonalDebtPaymentReceipt = tr.draftPersonalDebtPaymentReceipt,
            personalDebtSummaries = personalBundle.summaries,
            personalOwedByMeTotal = personalBundle.owedByMeTotal,
            personalOwedByMeRemaining = personalBundle.owedByMeRemaining,
            personalOwedToMeTotal = personalBundle.owedToMeTotal,
            personalOwedToMeRemaining = personalBundle.owedToMeRemaining,
            viewingReceipt = tr.viewingReceipt,
            viewingPdfPreview = tr.viewingPdfPreview,
            pendingRestore = tr.pendingRestore,
            pendingEncryptedRestoreFilePath = tr.pendingEncryptedRestoreFilePath,
            driveBackups = tr.driveBackups,
            isDriveBusy = tr.isDriveBusy,
            monthlyTrends = dash.monthlyTrends,
            monthExpenseBreakdown = dash.monthExpenseBreakdown,
            allTimeTotalPurchases = dash.allTimeTotalPurchases,
            allTimePaidAtPurchase = dash.allTimePaidAtPurchase,
            activeRecurringMonthlyTotal = dash.activeRecurringMonthlyTotal,
            reportType = repCriteria.reportType,
            reportFrom = repCriteria.reportFrom,
            reportTo = repCriteria.reportTo,
            reportShopId = repCriteria.reportShopId,
            reportExpenseCategory = repCriteria.reportExpenseCategory,
            reportDebtDirection = repCriteria.reportDebtDirection,
            reportCalculation = repCalc,
            trialBalance = trialBal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HesabUiState()
    )

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private fun currentStrings(): AppStrings = stringsForLanguage(uiState.value.settings.languageCode)

    private fun computeShopSummaryBundle(
        shops: List<ShopEntity>,
        purAggs: List<ShopPurchaseAgg>,
        payAggs: List<ShopPaymentAgg>
    ): ShopSummaryBundle {
        val purMap = purAggs.associateBy { it.shopId }
        val payMap = payAggs.associateBy { it.shopId }
        val shopBalances = shops.map { shop ->
            val pa = purMap[shop.id]
            val py = payMap[shop.id]
            val tp = FormatUtils.roundMoney(pa?.totalAmount ?: 0.0)
            val tpd = FormatUtils.roundMoney(pa?.totalPaid ?: 0.0)
            val tpay = FormatUtils.roundMoney(py?.totalPayments ?: 0.0)
            val bal = FormatUtils.roundMoney(shop.openingBalance + (tp - tpd) - tpay)
            ShopBalance(shop, tp, tpd, tpay, bal)
        }
        return ShopSummaryBundle(
            shops = shops,
            shopBalances = shopBalances,
            shopMap = shopBalances.associateBy { it.shop.id }
        )
    }

    private fun buildDashboardSummary(
        shopSum: ShopSummaryBundle,
        totals: GlobalTotalsBundle,
        monthStats: MonthStatsBundle,
        recentRaw: RecentRawBundle,
        meta: MetaListsBundle
    ): DashboardSummaryState {
        val settings = meta.settings
        val str = stringsForLanguage(settings.languageCode)
        val shopBalances = shopSum.shopBalances
        val shopMap = shopSum.shopMap

        val netDebt = FormatUtils.roundMoney(shopBalances.sumOf { it.balance })
        val userCredit = FormatUtils.roundMoney(
            shopBalances.filter { it.balance < 0.0 }.sumOf { abs(it.balance) }
        )
        val totalCreditPurchases = FormatUtils.roundMoney(totals.purchaseTotals.totalCredit)
        val totalPayments = FormatUtils.roundMoney(totals.paymentTotals.totalAmount)
        val totalExpenses = FormatUtils.roundMoney(totals.expenseTotals.totalAmount)

        val totalOwedOverall = FormatUtils.roundMoney(
            shopSum.shops.sumOf { max(0.0, it.openingBalance) } + totalCreditPurchases
        )
        val repaymentRatioPercent = if (totalOwedOverall > 0.0) {
            min(100, ((totalPayments / totalOwedOverall) * 100.0).roundToInt())
        } else 100
        val activeDebtShopsCount = shopBalances.count { it.balance > 0.009 }

        val todayIso = FormatUtils.todayISO()
        val currentMonth = todayIso.take(7)
        val todayDay = todayIso.takeLast(2).toIntOrNull() ?: 1
        val monthlySpend = FormatUtils.roundMoney(
            monthStats.monthExpenseTotal + monthStats.monthPurchaseTotal
        )
        val budget = settings.monthlyBudget
        val budgetPercent = if (budget > 0.0) {
            min(100, ((monthlySpend / budget) * 100.0).roundToInt())
        } else 0

        val dueRecurringBills = meta.recurringExpenses
            .filter { it.isActive && it.lastPostedMonth != currentMonth }
            .sortedWith(compareBy<RecurringExpenseEntity> { abs(it.dayOfMonth - todayDay) }.thenBy { it.dayOfMonth })

        val monthlyExpByCat = monthStats.monthExpByCategory.associate {
            it.category to FormatUtils.roundMoney(it.total)
        }

        val categoryBudgetStatuses = meta.categoryBudgets.map { cb ->
            val spent = monthlyExpByCat[cb.category] ?: 0.0
            val pct = if (cb.monthlyLimit > 0.0) ((spent / cb.monthlyLimit) * 100.0).roundToInt() else 0
            CategoryBudgetStatus(
                category = cb.category,
                spentThisMonth = spent,
                monthlyLimit = cb.monthlyLimit,
                percent = pct,
                isNearLimit = pct in 80..100,
                isOverBudget = spent > cb.monthlyLimit + 0.009
            )
        }.sortedByDescending { it.percent }

        val hasData = shopSum.shops.isNotEmpty() || totals.purchaseTotals.count > 0 ||
            totals.paymentTotals.count > 0 || totals.expenseTotals.count > 0
        val showBackupWarning = hasData && isBackupOverdue(settings.lastBackupAt)

        val dueAlerts = shopBalances
            .filter { it.shop.dueDate.isNotBlank() && it.balance > 0.009 }
            .map { sb -> DueAlert(sb, FormatUtils.daysDiffFromToday(sb.shop.dueDate) ?: 999) }
            .sortedBy { it.daysRemaining }

        val recentOperations = buildList {
            recentRaw.purchases.forEach { p ->
                add(
                    RecentOperation(
                        date = p.date,
                        createdAt = p.createdAt,
                        title = "${str.purchasesWord} · ${shopMap[p.shopId]?.shop?.name ?: str.deletedShop}",
                        subtitle = p.description,
                        amount = p.amount,
                        sign = "-",
                        isPositive = false,
                        receiptId = p.receiptId
                    )
                )
            }
            recentRaw.payments.forEach { p ->
                add(
                    RecentOperation(
                        date = p.date,
                        createdAt = p.createdAt,
                        title = "${str.paymentsWord} · ${shopMap[p.shopId]?.shop?.name ?: str.deletedShop}",
                        subtitle = p.note.ifBlank { str.tabPayments },
                        amount = p.amount,
                        sign = "+",
                        isPositive = true,
                        receiptId = p.receiptId
                    )
                )
            }
            recentRaw.expenses.forEach { e ->
                add(
                    RecentOperation(
                        date = e.date,
                        createdAt = e.createdAt,
                        title = "${str.expensesWord} · ${e.category}",
                        subtitle = e.description,
                        amount = e.amount,
                        sign = "-",
                        isPositive = false,
                        receiptId = e.receiptId
                    )
                )
            }
        }.sortedWith(
            compareByDescending<RecentOperation> { it.date }
                .thenByDescending { it.createdAt }
        ).take(8)

        val allShopCats = (FormatUtils.DEFAULT_SHOP_CATEGORIES + settings.customShopCategories).distinct()
        val allExpCats = (FormatUtils.DEFAULT_EXPENSE_CATEGORIES + settings.customExpenseCategories).distinct()

        val monthlyTrends = buildMonthlyTrendsFromTuples(
            purMonthly = monthStats.purMonthly,
            payMonthly = monthStats.payMonthly,
            expMonthly = monthStats.expMonthly,
            langCode = settings.languageCode
        )
        val monthExpenseSum = FormatUtils.roundMoney(monthStats.monthExpenseTotal)
        val monthExpBreakdown = if (monthExpenseSum > 0.0) {
            monthStats.monthExpByCategory.map { tuple ->
                val tot = FormatUtils.roundMoney(tuple.total)
                ExpenseCategoryBreakdown(
                    category = tuple.category,
                    total = tot,
                    percent = ((tot / monthExpenseSum) * 100.0).roundToInt()
                )
            }
        } else emptyList()
        val allTimePurchases = FormatUtils.roundMoney(totals.purchaseTotals.totalAmount)
        val allTimePaidPurchase = FormatUtils.roundMoney(totals.purchaseTotals.totalPaid)
        val activeRecurringTotal = FormatUtils.roundMoney(
            meta.recurringExpenses.filter { it.isActive }.sumOf { it.amount }
        )

        return DashboardSummaryState(
            shops = shopSum.shops,
            shopBalances = shopBalances,
            shopMap = shopMap,
            totalPurchasesCount = totals.purchaseTotals.count,
            totalPaymentsCount = totals.paymentTotals.count,
            totalExpensesCount = totals.expenseTotals.count,
            shoppingList = meta.shoppingList,
            recurringExpenses = meta.recurringExpenses,
            dueRecurringBills = dueRecurringBills,
            categoryBudgets = meta.categoryBudgets,
            categoryBudgetStatuses = categoryBudgetStatuses,
            backups = meta.backups,
            settings = settings,
            allShopCategories = allShopCats,
            allExpenseCategories = allExpCats,
            netDebt = netDebt,
            userCredit = userCredit,
            totalCreditPurchases = totalCreditPurchases,
            totalPayments = totalPayments,
            totalExpenses = totalExpenses,
            monthlySpend = monthlySpend,
            budgetPercent = budgetPercent,
            repaymentRatioPercent = repaymentRatioPercent,
            activeDebtShopsCount = activeDebtShopsCount,
            showBackupWarning = showBackupWarning,
            dueAlerts = dueAlerts,
            recentOperations = recentOperations,
            monthlyTrends = monthlyTrends,
            monthExpenseBreakdown = monthExpBreakdown,
            allTimeTotalPurchases = allTimePurchases,
            allTimePaidAtPurchase = allTimePaidPurchase,
            activeRecurringMonthlyTotal = activeRecurringTotal
        )
    }

    private fun buildMonthlyTrendsFromTuples(
        purMonthly: List<MonthSumTuple>,
        payMonthly: List<MonthSumTuple>,
        expMonthly: List<MonthSumTuple>,
        langCode: String
    ): List<MonthlyTrendPoint> {
        val purMap = purMonthly.associate { it.monthKey to FormatUtils.roundMoney(it.total) }
        val payMap = payMonthly.associate { it.monthKey to FormatUtils.roundMoney(it.total) }
        val expMap = expMonthly.associate { it.monthKey to FormatUtils.roundMoney(it.total) }

        val localeTag = when (langCode.lowercase()) {
            "en" -> "en-US"
            "fr" -> "fr-FR"
            else -> "ar-EG"
        }
        val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val localMonthFmt = SimpleDateFormat("MMM", Locale.forLanguageTag(localeTag))
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, -5)
        return (0 until 6).map { offset ->
            if (offset > 0) cal.add(Calendar.MONTH, 1)
            val key = monthFmt.format(cal.time)
            val label = localMonthFmt.format(cal.time)
            MonthlyTrendPoint(
                monthKey = key,
                label = label,
                purchases = purMap[key] ?: 0.0,
                payments = payMap[key] ?: 0.0,
                expenses = expMap[key] ?: 0.0
            )
        }
    }

    private fun isBackupOverdue(lastBackupAt: String): Boolean {
        if (lastBackupAt.isBlank()) return true
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val dt = parser.parse(lastBackupAt.take(19)) ?: return true
            System.currentTimeMillis() - dt.time > 7L * 86_400_000L
        } catch (_: Exception) {
            true
        }
    }

    // Filter & pagination actions for TransactionsScreen
    fun setPurchasesSearch(query: String) {
        purchasesQueryInput.value = query
        purchasesLimitInput.value = 50
    }

    fun setPurchasesFilter(mode: String) {
        purchasesModeInput.value = mode
        purchasesLimitInput.value = 50
    }

    fun setPurchasesShopFilter(shopId: String) {
        purchasesShopFilterInput.value = shopId
        purchasesLimitInput.value = 50
    }

    fun loadMorePurchases() {
        val state = uiState.value
        if (state.pagedPurchases.size < state.purchasesFilteredCount) {
            purchasesLimitInput.update { it + 50 }
        }
    }

    fun setPaymentsSearch(query: String) {
        paymentsQueryInput.value = query
        paymentsLimitInput.value = 50
    }

    fun setPaymentsFilter(mode: String) {
        paymentsModeInput.value = mode
        paymentsLimitInput.value = 50
    }

    fun loadMorePayments() {
        val state = uiState.value
        if (state.pagedPayments.size < state.paymentsFilteredCount) {
            paymentsLimitInput.update { it + 50 }
        }
    }

    fun setExpensesSearch(query: String) {
        expensesQueryInput.value = query
        expensesLimitInput.value = 50
    }

    fun setExpensesFilter(mode: String) {
        expensesModeInput.value = mode
        expensesLimitInput.value = 50
    }

    fun setExpensesCategoryFilter(category: String) {
        expensesCategoryInput.value = category
        expensesLimitInput.value = 50
    }

    fun loadMoreExpenses() {
        val state = uiState.value
        if (state.pagedExpenses.size < state.expensesFilteredCount) {
            expensesLimitInput.update { it + 50 }
        }
    }

    fun loadMoreReportRows() {
        val rep = uiState.value.reportCalculation
        if (rep.rows.size < rep.totalRowsCount) {
            reportCriteria.update { it.copy(rowsLimit = it.rowsLimit + 100) }
        }
    }

    fun loadMoreStatementRows() {
        val stmt = uiState.value.reportCalculation.statement ?: return
        if (stmt.rows.size < stmt.totalRowsCount) {
            reportCriteria.update { it.copy(statementLimit = it.statementLimit + 80) }
        }
    }

    fun setScreenSearchQuery(query: String) {
        screenSearchInput.value = query
        operationsLimitInput.value = 60
        purchasesLimitInput.value = 50
        paymentsLimitInput.value = 50
        expensesLimitInput.value = 50
    }

    fun setDateFilterPreset(preset: DateFilterPreset, specificIso: String = "") {
        dateFilterPresetInput.value = preset
        specificDateIsoInput.value = if (
            preset == DateFilterPreset.SPECIFIC_DATE || preset == DateFilterPreset.CUSTOM_RANGE
        ) specificIso else ""
        operationsLimitInput.value = 60
        purchasesLimitInput.value = 50
        paymentsLimitInput.value = 50
        expensesLimitInput.value = 50
        if (transient.value.currentSection == AppSection.REPORTS) {
            val (from, to) = FormatUtils.resolveDateRange(preset, specificIso)
            reportCriteria.update {
                it.copy(
                    reportFrom = from,
                    reportTo = to,
                    rowsLimit = 80,
                    statementLimit = 80
                )
            }
        }
    }

    fun clearScreenSearchAndDate() {
        screenSearchInput.value = ""
        dateFilterPresetInput.value = DateFilterPreset.ALL
        specificDateIsoInput.value = ""
        operationsLimitInput.value = 60
        purchasesLimitInput.value = 50
        paymentsLimitInput.value = 50
        expensesLimitInput.value = 50
        if (transient.value.currentSection == AppSection.REPORTS) {
            reportCriteria.update {
                it.copy(
                    reportFrom = "",
                    reportTo = "",
                    rowsLimit = 80,
                    statementLimit = 80
                )
            }
        }
    }

    fun loadMoreOperations() {
        val state = uiState.value
        if (state.pagedOperations.size < state.operationsFilteredCount) {
            operationsLimitInput.update { it + 60 }
        }
    }

    fun openQuickEntryDialog(kind: QuickEntryKind) {
        when (kind) {
            QuickEntryKind.PURCHASE -> clearDraftReceipt(ReceiptKind.PURCHASE)
            QuickEntryKind.PAYMENT -> clearDraftReceipt(ReceiptKind.PAYMENT)
            QuickEntryKind.EXPENSE -> clearDraftReceipt(ReceiptKind.EXPENSE)
            QuickEntryKind.DEBT -> clearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
            QuickEntryKind.SHOP -> Unit
        }
        transient.update {
            it.copy(
                quickEntryKind = kind,
                activePurchaseShopId = if (kind == QuickEntryKind.PURCHASE) null else it.activePurchaseShopId,
                prefilledPurchaseShopId = if (kind == QuickEntryKind.PURCHASE) null else it.prefilledPurchaseShopId,
                activePaymentShopId = if (kind == QuickEntryKind.PAYMENT) null else it.activePaymentShopId,
                prefilledPayShopId = if (kind == QuickEntryKind.PAYMENT) null else it.prefilledPayShopId,
                editingPurchase = null,
                editingPayment = null,
                editingExpense = null,
                editingShop = null,
                editingPersonalDebt = null
            )
        }
    }

    fun closeQuickEntryDialog() {
        transient.update { it.copy(quickEntryKind = null) }
    }

    fun startEditOperationByKind(kind: String, entityId: String) {
        viewModelScope.launch {
            when (kind) {
                "PURCHASE" -> repository.getPurchaseById(entityId)?.let { startEditPurchase(it) }
                "PAYMENT" -> repository.getPaymentById(entityId)?.let { startEditPayment(it) }
                "EXPENSE" -> repository.getExpenseById(entityId)?.let { startEditExpense(it) }
            }
        }
    }

    fun deleteOperationByKind(kind: String, entityId: String) {
        viewModelScope.launch {
            when (kind) {
                "PURCHASE" -> repository.getPurchaseById(entityId)?.let { deletePurchase(it) }
                "PAYMENT" -> repository.getPaymentById(entityId)?.let { deletePayment(it) }
                "EXPENSE" -> repository.getExpenseById(entityId)?.let { deleteExpense(it) }
            }
        }
    }

    fun payPurchaseById(entityId: String) {
        viewModelScope.launch {
            val purchase = repository.getPurchaseById(entityId) ?: return@launch
            openQuickPay(purchase.shopId)
        }
    }

    fun navigateTo(section: AppSection) {
        val normalized = if (section == AppSection.TRANSACTIONS) AppSection.OPERATIONS else section
        val tileKey = when (normalized) {
            AppSection.SHOPS -> DashboardTile.SHOPS.name
            AppSection.OPERATIONS -> DashboardTile.OPERATIONS.name
            AppSection.CREDIT_PURCHASES -> DashboardTile.CREDIT_PURCHASES.name
            AppSection.PAYMENTS_LOG -> DashboardTile.PAYMENTS_LOG.name
            AppSection.EXPENSES_LOG -> DashboardTile.EXPENSES_LOG.name
            AppSection.PERSONAL_DEBTS -> DashboardTile.PERSONAL_DEBTS.name
            AppSection.DEBTS_OWED_TO_ME -> DashboardTile.DEBTS_OWED_TO_ME.name
            AppSection.DEBTS_OWED_BY_ME -> DashboardTile.DEBTS_OWED_BY_ME.name
            AppSection.REPORTS -> DashboardTile.REPORTS.name
            AppSection.SHOPPING_LIST -> DashboardTile.SHOPPING_LIST.name
            AppSection.ANALYTICS -> DashboardTile.ANALYTICS.name
            AppSection.BACKUP -> DashboardTile.BACKUP.name
            AppSection.ABOUT -> DashboardTile.ABOUT.name
            else -> ""
        }
        val target = if (
            normalized != AppSection.DASHBOARD &&
            normalized != AppSection.SETTINGS &&
            (normalized.name in uiState.value.settings.hiddenSections ||
                (tileKey.isNotEmpty() && tileKey in uiState.value.settings.hiddenSections))
        ) {
            AppSection.DASHBOARD
        } else {
            normalized
        }
        screenSearchInput.value = ""
        dateFilterPresetInput.value = DateFilterPreset.ALL
        specificDateIsoInput.value = ""
        if (target == AppSection.REPORTS) {
            val state = uiState.value
            val currentShopId = reportCriteria.value.reportShopId
            val validShopId = currentShopId.takeIf { id -> id.isNotBlank() && state.shops.any { it.id == id } }
                ?: state.shopBalances.firstOrNull()?.shop?.id.orEmpty()
            val (from, to) = if (dateFilterPresetInput.value != DateFilterPreset.ALL) {
                FormatUtils.resolveDateRange(dateFilterPresetInput.value, specificDateIsoInput.value)
            } else {
                reportCriteria.value.reportFrom to reportCriteria.value.reportTo
            }
            reportCriteria.update {
                val keepType = if (it.reportType == ReportType.PERSONAL_DEBTS) ReportType.PERSONAL_DEBTS else ReportType.ALL
                it.copy(
                    reportType = keepType,
                    reportFrom = from,
                    reportTo = to,
                    reportExpenseCategory = if (!state.settings.showExtraReportDetails) "" else it.reportExpenseCategory,
                    reportShopId = validShopId
                )
            }
        }
        transient.update {
            it.copy(
                currentSection = target,
                quickEntryKind = null,
                activePurchaseShopId = if (target == AppSection.OPERATIONS || target == AppSection.CREDIT_PURCHASES) null else it.activePurchaseShopId,
                activePaymentShopId = if (target == AppSection.PAYMENTS_LOG) null else it.activePaymentShopId
            )
        }
        if (target == AppSection.BACKUP) {
            val email = uiState.value.settings.googleDriveEmail
            if (email.isNotBlank() && transient.value.driveBackups.isEmpty() && !transient.value.isDriveBusy) {
                viewModelScope.launch {
                    val token = GoogleDriveBackupClient.getSilentAccessToken(getApplication(), email)
                    if (!token.isNullOrBlank()) {
                        runCatching { repository.listGoogleDriveBackups(token) }
                            .onSuccess { files -> transient.update { it.copy(driveBackups = files) } }
                    }
                }
            }
        }
    }

    fun setTransactionTab(tab: TransactionTab) {
        transient.update {
            it.copy(
                transactionTab = tab,
                activePurchaseShopId = if (tab == TransactionTab.PURCHASES) null else it.activePurchaseShopId,
                activePaymentShopId = if (tab == TransactionTab.PAYMENTS) null else it.activePaymentShopId
            )
        }
    }

    fun selectPurchaseShop(shopId: String?) {
        transient.update {
            it.copy(
                activePurchaseShopId = shopId,
                editingPurchase = if (shopId == null) null else it.editingPurchase
            )
        }
    }

    fun selectPaymentShop(shopId: String?) {
        transient.update {
            it.copy(
                activePaymentShopId = shopId,
                editingPayment = if (shopId == null) null else it.editingPayment
            )
        }
    }

    fun openPurchaseForShop(shopId: String, showHistoryFirst: Boolean = false) {
        clearDraftReceipt(ReceiptKind.PURCHASE)
        transient.update {
            it.copy(
                quickEntryKind = QuickEntryKind.PURCHASE,
                activePurchaseShopId = shopId,
                prefilledPurchaseShopId = shopId,
                editingPurchase = null,
                purchaseInnerHistoryTick = if (showHistoryFirst) System.nanoTime() else it.purchaseInnerHistoryTick
            )
        }
    }

    fun openAddShop() {
        transient.update {
            it.copy(
                quickEntryKind = QuickEntryKind.SHOP,
                editingShop = null,
                openAddShopTick = System.nanoTime()
            )
        }
    }

    fun openQuickTransaction(tab: TransactionTab) {
        val kind = when (tab) {
            TransactionTab.PURCHASES -> QuickEntryKind.PURCHASE
            TransactionTab.PAYMENTS -> QuickEntryKind.PAYMENT
            TransactionTab.EXPENSES -> QuickEntryKind.EXPENSE
        }
        openQuickEntryDialog(kind)
    }

    fun openShopStatement(shopId: String) {
        reportCriteria.update {
            it.copy(
                reportType = ReportType.ALL,
                reportShopId = shopId,
                rowsLimit = 80,
                statementLimit = 80
            )
        }
        transient.update { it.copy(currentSection = AppSection.REPORTS, quickEntryKind = null) }
    }

    fun openQuickPay(shopId: String) {
        clearDraftReceipt(ReceiptKind.PAYMENT)
        transient.update {
            it.copy(
                quickEntryKind = QuickEntryKind.PAYMENT,
                activePaymentShopId = shopId,
                prefilledPayShopId = shopId,
                editingPayment = null
            )
        }
    }

    fun consumePrefilledPayShopId() {
        transient.update { it.copy(prefilledPayShopId = null) }
    }

    fun transferDoneItemsToPurchase() {
        val checked = uiState.value.shoppingList.filter { it.done }
        if (checked.isEmpty()) return
        val desc = checked.joinToString("، ") { item ->
            if (item.qty.isNotBlank()) "${item.name} (${item.qty})" else item.name
        }
        val estimatedTotal = FormatUtils.roundMoney(checked.sumOf { it.estimatedPrice })
        val prefillAmt = if (estimatedTotal > 0.0) FormatUtils.formatInputNumber(estimatedTotal) else null
        clearDraftReceipt(ReceiptKind.PURCHASE)
        transient.update {
            it.copy(
                quickEntryKind = QuickEntryKind.PURCHASE,
                activePurchaseShopId = null,
                prefilledPurchaseDesc = desc,
                prefilledPurchaseAmount = prefillAmt,
                editingPurchase = null
            )
        }
    }

    fun consumePrefilledPurchaseDesc() {
        transient.update {
            it.copy(
                prefilledPurchaseShopId = null,
                prefilledPurchaseDesc = null,
                prefilledPurchaseAmount = null
            )
        }
    }

    fun consumePrefilledExpense() {
        transient.update {
            it.copy(
                prefilledExpenseCategory = null,
                prefilledExpenseDesc = null,
                prefilledExpenseAmount = null
            )
        }
    }

    fun repeatPurchase(purchase: PurchaseEntity) {
        clearDraftReceipt(ReceiptKind.PURCHASE)
        transient.update {
            it.copy(
                quickEntryKind = QuickEntryKind.PURCHASE,
                editingPurchase = null,
                activePurchaseShopId = purchase.shopId,
                prefilledPurchaseShopId = purchase.shopId,
                prefilledPurchaseDesc = purchase.description,
                prefilledPurchaseAmount = FormatUtils.formatInputNumber(purchase.amount)
            )
        }
    }

    fun repeatExpense(expense: ExpenseEntity) {
        clearDraftReceipt(ReceiptKind.EXPENSE)
        transient.update {
            it.copy(
                quickEntryKind = QuickEntryKind.EXPENSE,
                editingExpense = null,
                prefilledExpenseCategory = expense.category,
                prefilledExpenseDesc = expense.description,
                prefilledExpenseAmount = FormatUtils.formatInputNumber(expense.amount)
            )
        }
    }

    fun shareShoppingListText() {
        val state = uiState.value
        val str = currentStrings()
        if (state.shoppingList.isEmpty()) {
            emitToast(str.emptyListMsg, true)
            return
        }
        val text = StatementShareUtils.buildShoppingListText(
            items = state.shoppingList,
            currency = state.settings.currency,
            strings = str
        )
        viewModelScope.launch {
            _events.emit(UiEvent.ShareText(str.shoppingListTitle, text))
        }
    }

    // Recurring Fixed Bills
    fun saveRecurringExpense(
        editingId: String?,
        title: String,
        category: String,
        amountRaw: String,
        dayRaw: String,
        isActive: Boolean
    ): Boolean {
        val str = currentStrings()
        val cleanTitle = SecurityUtils.sanitizeText(title, 120)
        val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw)
        val parsedDay = (FormatUtils.parseStrictPositiveNumber(dayRaw)?.toInt() ?: 1).coerceIn(1, 31)
        if (cleanTitle.isEmpty()) {
            emitToast(str.billTitleRequired, true)
            return false
        }
        if (parsedAmt == null || parsedAmt <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val existing = editingId?.let { id -> uiState.value.recurringExpenses.find { it.id == id } }
        val entity = RecurringExpenseEntity(
            id = existing?.id ?: SecurityUtils.uid("rec"),
            title = cleanTitle,
            category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
            amount = SecurityUtils.sanitizeNumber(parsedAmt, 0.01),
            dayOfMonth = parsedDay,
            lastPostedMonth = existing?.lastPostedMonth ?: "",
            isActive = isActive,
            createdAt = existing?.createdAt ?: FormatUtils.nowISO()
        )
        viewModelScope.launch {
            repository.saveRecurringExpense(entity)
            emitToast(if (existing != null) str.toastUpdated else str.toastSaved)
        }
        return true
    }

    fun toggleRecurringActive(id: String, active: Boolean) {
        viewModelScope.launch { repository.toggleRecurringActive(id, active) }
    }

    fun deleteRecurringExpense(id: String) {
        val str = currentStrings()
        viewModelScope.launch {
            repository.deleteRecurringExpense(id)
            emitToast(str.toastDeleted)
        }
    }

    fun postRecurringExpense(item: RecurringExpenseEntity) {
        val str = currentStrings()
        viewModelScope.launch {
            repository.postRecurringExpense(item, FormatUtils.todayISO())
            emitToast(str.toastSaved)
        }
    }

    fun postAllDueRecurring() {
        val due = uiState.value.dueRecurringBills
        if (due.isEmpty()) return
        val str = currentStrings()
        val today = FormatUtils.todayISO()
        viewModelScope.launch {
            due.forEach { repository.postRecurringExpense(it, today) }
            emitToast(str.toastSaved)
        }
    }

    // Category Budgets
    fun saveCategoryBudget(category: String, limitRaw: String): Boolean {
        val str = currentStrings()
        val parsedLimit = FormatUtils.parseStrictPositiveNumber(limitRaw)
        if (category.isBlank()) return false
        if (parsedLimit == null || parsedLimit <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        viewModelScope.launch {
            repository.saveCategoryBudget(category, parsedLimit)
            emitToast(str.toastSaved)
        }
        return true
    }

    fun deleteCategoryBudget(category: String) {
        val str = currentStrings()
        viewModelScope.launch {
            repository.deleteCategoryBudget(category)
            emitToast(str.toastDeleted)
        }
    }

    fun shareShopSummary(shopId: String) {
        val state = uiState.value
        val str = currentStrings()
        val sb = state.shopBalances.find { it.shop.id == shopId } ?: return
        viewModelScope.launch {
            val (recentPurchases, recentPayments) = repository.getRecentShopPurchasesAndPayments(shopId, 3)
            val text = StatementShareUtils.buildShopSummaryText(
                shopBalance = sb,
                currency = state.settings.currency,
                purchases = recentPurchases,
                payments = recentPayments,
                strings = str
            )
            _events.emit(UiEvent.ShareText("${str.statementBtn} - ${sb.shop.name}", text))
        }
    }

    // Shop CRUD
    fun startEditShop(shop: ShopEntity) {
        transient.update { it.copy(editingShop = shop) }
    }

    fun cancelEditShop() {
        transient.update { it.copy(editingShop = null) }
    }

    fun saveShop(name: String, category: String, phone: String, openingBalanceRaw: String, dueDate: String): Boolean {
        val str = currentStrings()
        val cleanName = SecurityUtils.sanitizeText(name, 120)
        if (cleanName.isEmpty()) {
            emitToast(str.shopNameRequired, true)
            return false
        }
        val parsedOpening = if (openingBalanceRaw.isBlank()) 0.0 else FormatUtils.parseStrictNonNegativeNumber(openingBalanceRaw)
        if (parsedOpening == null || parsedOpening < 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val editing = transient.value.editingShop
        val entity = ShopEntity(
            id = editing?.id ?: SecurityUtils.uid("shop"),
            name = cleanName,
            category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
            phone = SecurityUtils.sanitizeText(phone, 30),
            openingBalance = SecurityUtils.sanitizeNumber(parsedOpening, 0.0),
            dueDate = if (FormatUtils.isISODate(dueDate)) dueDate else "",
            createdAt = editing?.createdAt ?: FormatUtils.nowISO()
        )
        viewModelScope.launch {
            repository.saveShop(entity)
            transient.update { it.copy(editingShop = null) }
            emitToast(if (editing != null) str.toastUpdated else str.toastSaved)
        }
        return true
    }

    fun deleteShop(shopId: String) {
        val str = currentStrings()
        viewModelScope.launch {
            transient.update {
                it.copy(
                    editingShop = if (it.editingShop?.id == shopId) null else it.editingShop,
                    activePurchaseShopId = if (it.activePurchaseShopId == shopId) null else it.activePurchaseShopId,
                    activePaymentShopId = if (it.activePaymentShopId == shopId) null else it.activePaymentShopId
                )
            }
            repository.deleteShopAndRecords(shopId)
            emitToast(str.toastDeleted)
        }
    }

    // Purchases CRUD
    fun startEditPurchase(purchase: PurchaseEntity) {
        clearDraftReceipt(ReceiptKind.PURCHASE)
        transient.update {
            it.copy(
                editingPurchase = purchase,
                activePurchaseShopId = purchase.shopId
            )
        }
    }

    fun cancelEditPurchase() {
        clearDraftReceipt(ReceiptKind.PURCHASE)
        transient.update { it.copy(editingPurchase = null) }
    }

    fun savePurchase(
        shopId: String,
        date: String,
        description: String,
        amountRaw: String,
        paidRaw: String,
        removeExistingReceipt: Boolean
    ): Boolean {
        val str = currentStrings()
        val cleanDesc = SecurityUtils.sanitizeText(description, 300)
        val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw)
        val parsedPaid = if (paidRaw.isBlank()) 0.0 else FormatUtils.parseStrictNonNegativeNumber(paidRaw)
        if (shopId.isBlank()) {
            emitToast(str.addShopFirstPlaceholder, true)
            return false
        }
        if (!FormatUtils.isISODate(date)) {
            emitToast(str.invalidDateRequired, true)
            return false
        }
        if (cleanDesc.isEmpty()) {
            emitToast(str.purchaseDescRequired, true)
            return false
        }
        if (parsedAmt == null || parsedAmt <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        if (parsedPaid == null || parsedPaid < 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val cleanAmt = SecurityUtils.sanitizeNumber(parsedAmt, 0.01)
        val cleanPaid = SecurityUtils.sanitizeNumber(parsedPaid, 0.0)
        val editing = transient.value.editingPurchase
        val draft = transient.value.draftPurchaseReceipt

        viewModelScope.launch {
            repository.savePurchase(
                PurchaseEntity(
                    id = editing?.id ?: SecurityUtils.uid("pur"),
                    shopId = shopId,
                    date = date.trim(),
                    description = cleanDesc,
                    amount = cleanAmt,
                    paid = cleanPaid,
                    receiptId = editing?.receiptId,
                    createdAt = editing?.createdAt ?: FormatUtils.nowISO()
                ),
                draft?.file,
                draft?.fileName,
                removeExistingReceipt
            )
            transient.update { it.copy(draftPurchaseReceipt = null, editingPurchase = null) }
            emitToast(if (editing != null) str.toastUpdated else str.toastSaved)
        }
        return true
    }

    fun deletePurchase(purchase: PurchaseEntity) {
        val str = currentStrings()
        viewModelScope.launch {
            if (transient.value.editingPurchase?.id == purchase.id) {
                transient.update { it.copy(editingPurchase = null) }
            }
            repository.deletePurchase(purchase)
            emitToast(str.toastDeleted)
        }
    }

    // Payments CRUD
    fun startEditPayment(payment: PaymentEntity) {
        clearDraftReceipt(ReceiptKind.PAYMENT)
        transient.update {
            it.copy(
                editingPayment = payment,
                activePaymentShopId = payment.shopId
            )
        }
    }

    fun cancelEditPayment() {
        clearDraftReceipt(ReceiptKind.PAYMENT)
        transient.update { it.copy(editingPayment = null) }
    }

    fun savePayment(
        shopId: String,
        date: String,
        amountRaw: String,
        note: String,
        removeExistingReceipt: Boolean
    ): Boolean {
        val str = currentStrings()
        val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw)
        if (shopId.isBlank()) {
            emitToast(str.addShopFirstPlaceholder, true)
            return false
        }
        if (!FormatUtils.isISODate(date)) {
            emitToast(str.invalidDateRequired, true)
            return false
        }
        if (parsedAmt == null || parsedAmt <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val cleanAmt = SecurityUtils.sanitizeNumber(parsedAmt, 0.01)
        val editing = transient.value.editingPayment
        val draft = transient.value.draftPaymentReceipt

        viewModelScope.launch {
            repository.savePayment(
                PaymentEntity(
                    id = editing?.id ?: SecurityUtils.uid("pay"),
                    shopId = shopId,
                    date = date.trim(),
                    amount = cleanAmt,
                    note = SecurityUtils.sanitizeText(note, 250),
                    receiptId = editing?.receiptId,
                    createdAt = editing?.createdAt ?: FormatUtils.nowISO()
                ),
                draft?.file,
                draft?.fileName,
                removeExistingReceipt
            )
            transient.update { it.copy(draftPaymentReceipt = null, editingPayment = null) }
            emitToast(if (editing != null) str.toastUpdated else str.toastSaved)
        }
        return true
    }

    fun deletePayment(payment: PaymentEntity) {
        val str = currentStrings()
        viewModelScope.launch {
            if (transient.value.editingPayment?.id == payment.id) {
                transient.update { it.copy(editingPayment = null) }
            }
            repository.deletePayment(payment)
            emitToast(str.toastDeleted)
        }
    }

    // Expenses CRUD
    fun startEditExpense(expense: ExpenseEntity) {
        clearDraftReceipt(ReceiptKind.EXPENSE)
        transient.update { it.copy(editingExpense = expense) }
    }

    fun cancelEditExpense() {
        clearDraftReceipt(ReceiptKind.EXPENSE)
        transient.update { it.copy(editingExpense = null) }
    }

    fun saveExpense(
        category: String,
        date: String,
        description: String,
        amountRaw: String,
        removeExistingReceipt: Boolean
    ): Boolean {
        val str = currentStrings()
        val cleanDesc = SecurityUtils.sanitizeText(description, 300)
        val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw)
        if (!FormatUtils.isISODate(date)) {
            emitToast(str.invalidDateRequired, true)
            return false
        }
        if (cleanDesc.isEmpty()) {
            emitToast(str.expenseDescRequired, true)
            return false
        }
        if (parsedAmt == null || parsedAmt <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val cleanAmt = SecurityUtils.sanitizeNumber(parsedAmt, 0.01)
        val editing = transient.value.editingExpense
        val draft = transient.value.draftExpenseReceipt

        viewModelScope.launch {
            repository.saveExpense(
                ExpenseEntity(
                    id = editing?.id ?: SecurityUtils.uid("exp"),
                    category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
                    date = date.trim(),
                    description = cleanDesc,
                    amount = cleanAmt,
                    receiptId = editing?.receiptId,
                    createdAt = editing?.createdAt ?: FormatUtils.nowISO()
                ),
                draft?.file,
                draft?.fileName,
                removeExistingReceipt
            )
            transient.update { it.copy(draftExpenseReceipt = null, editingExpense = null) }
            emitToast(if (editing != null) str.toastUpdated else str.toastSaved)
        }
        return true
    }

    fun deleteExpense(expense: ExpenseEntity) {
        val str = currentStrings()
        viewModelScope.launch {
            if (transient.value.editingExpense?.id == expense.id) {
                transient.update { it.copy(editingExpense = null) }
            }
            repository.deleteExpense(expense)
            emitToast(str.toastDeleted)
        }
    }

    // Personal Debts & Vouchers CRUD
    fun startEditPersonalDebt(debt: PersonalDebtEntity) {
        clearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
        transient.update { it.copy(editingPersonalDebt = debt) }
    }

    fun cancelEditPersonalDebt() {
        clearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
        transient.update { it.copy(editingPersonalDebt = null) }
    }

    fun savePersonalDebt(
        personName: String,
        phone: String,
        direction: String,
        category: String,
        amountRaw: String,
        date: String,
        dueDate: String,
        notes: String,
        removeExistingReceipt: Boolean
    ): Boolean {
        val str = currentStrings()
        val cleanName = SecurityUtils.sanitizeText(personName, 120)
        val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw)
        if (!FormatUtils.isISODate(date)) {
            emitToast(str.invalidDateRequired, true)
            return false
        }
        if (cleanName.isEmpty()) {
            emitToast(str.personNameRequired, true)
            return false
        }
        if (parsedAmt == null || parsedAmt <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val cleanAmt = SecurityUtils.sanitizeNumber(parsedAmt, 0.01)
        val safeDirection = if (direction == DebtDirection.OWED_TO_ME) DebtDirection.OWED_TO_ME else DebtDirection.OWED_BY_ME
        val editing = transient.value.editingPersonalDebt
        val draft = transient.value.draftPersonalDebtReceipt

        viewModelScope.launch {
            repository.savePersonalDebt(
                PersonalDebtEntity(
                    id = editing?.id ?: SecurityUtils.uid("pdebt"),
                    personName = cleanName,
                    phone = SecurityUtils.sanitizeText(phone, 30),
                    direction = safeDirection,
                    category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "سلفة" },
                    amount = cleanAmt,
                    date = date.trim(),
                    dueDate = if (FormatUtils.isISODate(dueDate)) dueDate else "",
                    notes = SecurityUtils.sanitizeText(notes, 300),
                    receiptId = editing?.receiptId,
                    createdAt = editing?.createdAt ?: FormatUtils.nowISO()
                ),
                draft?.file,
                draft?.fileName,
                removeExistingReceipt
            )
            transient.update { it.copy(draftPersonalDebtReceipt = null, editingPersonalDebt = null) }
            emitToast(if (editing != null) str.toastUpdated else str.toastSaved)
        }
        return true
    }

    fun deletePersonalDebt(debtId: String) {
        val str = currentStrings()
        viewModelScope.launch {
            if (transient.value.editingPersonalDebt?.id == debtId) {
                transient.update { it.copy(editingPersonalDebt = null) }
            }
            repository.deletePersonalDebt(debtId)
            emitToast(str.toastDeleted)
        }
    }

    fun savePersonalDebtPayment(
        summary: PersonalDebtSummary,
        amountRaw: String,
        date: String,
        note: String,
        issueVoucherAfter: String = "" // "", "PDF", "PRINT", "TEXT"
    ): Boolean {
        val str = currentStrings()
        val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw)
        if (!FormatUtils.isISODate(date)) {
            emitToast(str.invalidDateRequired, true)
            return false
        }
        if (parsedAmt == null || parsedAmt <= 0.0) {
            emitToast(str.negativeAmountRejected, true)
            return false
        }
        val cleanAmt = SecurityUtils.sanitizeNumber(parsedAmt, 0.01)
        val draft = transient.value.draftPersonalDebtPaymentReceipt
        val cleanNote = SecurityUtils.sanitizeText(note, 250)
        val cleanDate = date.trim()
        val paymentEntity = PersonalDebtPaymentEntity(
            id = SecurityUtils.uid("pdp"),
            debtId = summary.debt.id,
            amount = cleanAmt,
            date = cleanDate,
            note = cleanNote,
            receiptId = null,
            createdAt = FormatUtils.nowISO()
        )
        val newTotalSettled = FormatUtils.roundMoney(summary.totalSettled + cleanAmt)
        val newRemaining = FormatUtils.roundMoney(summary.debt.amount - newTotalSettled)
        val voucherKind = if (summary.debt.direction == DebtDirection.OWED_TO_ME) {
            StatementShareUtils.DebtVoucherKind.RECEIPT
        } else {
            StatementShareUtils.DebtVoucherKind.PAYMENT
        }
        val voucherPayload = StatementShareUtils.DebtVoucherPayload(
            voucherNo = paymentEntity.id.takeLast(8).uppercase(),
            kind = voucherKind,
            direction = summary.debt.direction,
            personName = summary.debt.personName,
            phone = summary.debt.phone,
            category = summary.debt.category,
            voucherDate = cleanDate,
            voucherAmount = cleanAmt,
            originalDebtAmount = summary.debt.amount,
            totalSettledBeforeOrWithVoucher = newTotalSettled,
            remainingBalance = newRemaining,
            note = cleanNote,
            hasAttachedDocument = draft != null
        )

        viewModelScope.launch {
            repository.savePersonalDebtPayment(
                payment = paymentEntity,
                draftImageFile = draft?.file,
                draftFileName = draft?.fileName,
                removeExistingReceipt = false
            )
            transient.update { it.copy(draftPersonalDebtPaymentReceipt = null) }
            emitToast(str.toastSaved)
            when (issueVoucherAfter) {
                "PDF" -> emitDebtVoucherPdf(voucherPayload)
                "PRINT" -> emitDebtVoucherPrint(voucherPayload)
                "TEXT" -> emitDebtVoucherText(voucherPayload)
            }
        }
        return true
    }

    fun deletePersonalDebtPayment(payment: PersonalDebtPaymentEntity) {
        val str = currentStrings()
        viewModelScope.launch {
            repository.deletePersonalDebtPayment(payment)
            emitToast(str.toastDeleted)
        }
    }

    fun buildDebtVoucherPayload(
        summary: PersonalDebtSummary,
        payment: PersonalDebtPaymentEntity? = null
    ): StatementShareUtils.DebtVoucherPayload {
        val debt = summary.debt
        return if (payment != null) {
            val kind = if (debt.direction == DebtDirection.OWED_TO_ME) {
                StatementShareUtils.DebtVoucherKind.RECEIPT
            } else {
                StatementShareUtils.DebtVoucherKind.PAYMENT
            }
            StatementShareUtils.DebtVoucherPayload(
                voucherNo = payment.id.takeLast(8).uppercase(),
                kind = kind,
                direction = debt.direction,
                personName = debt.personName,
                phone = debt.phone,
                category = debt.category,
                voucherDate = payment.date,
                voucherAmount = payment.amount,
                originalDebtAmount = debt.amount,
                totalSettledBeforeOrWithVoucher = summary.totalSettled,
                remainingBalance = summary.remaining,
                note = payment.note,
                hasAttachedDocument = payment.receiptId != null || debt.receiptId != null
            )
        } else {
            StatementShareUtils.DebtVoucherPayload(
                voucherNo = debt.id.takeLast(8).uppercase(),
                kind = StatementShareUtils.DebtVoucherKind.PROMISSORY,
                direction = debt.direction,
                personName = debt.personName,
                phone = debt.phone,
                category = debt.category,
                voucherDate = debt.date,
                voucherAmount = debt.amount,
                originalDebtAmount = debt.amount,
                totalSettledBeforeOrWithVoucher = summary.totalSettled,
                remainingBalance = summary.remaining,
                note = debt.notes,
                hasAttachedDocument = debt.receiptId != null
            )
        }
    }

    fun issueDebtVoucherText(summary: PersonalDebtSummary, payment: PersonalDebtPaymentEntity? = null) {
        val payload = buildDebtVoucherPayload(summary, payment)
        viewModelScope.launch { emitDebtVoucherText(payload) }
    }

    fun issueDebtVoucherPdf(summary: PersonalDebtSummary, payment: PersonalDebtPaymentEntity? = null) {
        val payload = buildDebtVoucherPayload(summary, payment)
        viewModelScope.launch { emitDebtVoucherPdf(payload) }
    }

    fun printDebtVoucher(summary: PersonalDebtSummary, payment: PersonalDebtPaymentEntity? = null) {
        val payload = buildDebtVoucherPayload(summary, payment)
        viewModelScope.launch { emitDebtVoucherPrint(payload) }
    }

    private fun activePdfPalette(): StatementShareUtils.PdfPaletteSpec {
        val settings = uiState.value.settings
        return StatementShareUtils.resolvePdfPalette(settings.pdfColorTheme, settings.colorTheme)
    }

    fun previewDebtVoucherPdf(summary: PersonalDebtSummary, payment: PersonalDebtPaymentEntity? = null) {
        val payload = buildDebtVoucherPayload(summary, payment)
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val pdfTheme = activePdfPalette()
        val title = "${StatementShareUtils.resolveVoucherTitle(payload.kind, str)} - ${payload.personName}"
        viewModelScope.launch {
            runCatching {
                StatementShareUtils.generateDebtVoucherPdf(getApplication(), payload, cur, str, pdfTheme)
            }.onSuccess { file ->
                transient.update {
                    it.copy(viewingPdfPreview = PdfPreviewPayload(file.absolutePath, file.name, title))
                }
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    private suspend fun emitDebtVoucherText(payload: StatementShareUtils.DebtVoucherPayload) {
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val title = StatementShareUtils.resolveVoucherTitle(payload.kind, str)
        val text = StatementShareUtils.buildDebtVoucherText(payload, cur, str, getApplication())
        _events.emit(UiEvent.ShareText("$title - ${payload.personName}", text))
    }

    private suspend fun emitDebtVoucherPdf(payload: StatementShareUtils.DebtVoucherPayload) {
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val pdfTheme = activePdfPalette()
        runCatching {
            StatementShareUtils.generateDebtVoucherPdf(getApplication(), payload, cur, str, pdfTheme)
        }.onSuccess { file ->
            _events.emit(UiEvent.SharePdf(file.name, file.absolutePath))
        }.onFailure { err ->
            emitToast(err.message ?: "PDF error", true)
        }
    }

    private suspend fun emitDebtVoucherPrint(payload: StatementShareUtils.DebtVoucherPayload) {
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val pdfTheme = activePdfPalette()
        val html = withContext(Dispatchers.Default) {
            StatementShareUtils.buildDebtVoucherHtml(payload, cur, str, getApplication(), pdfTheme)
        }
        val title = StatementShareUtils.resolveVoucherTitle(payload.kind, str)
        _events.emit(UiEvent.PrintReportHtml("$title - ${payload.personName}", html))
    }

    private fun buildPersonDebtStatementPayload(
        personName: String,
        summaries: List<PersonalDebtSummary>,
        str: AppStrings
    ): StatementShareUtils.PersonDebtStatementPayload {
        val phone = summaries.firstOrNull { it.debt.phone.isNotBlank() }?.debt?.phone.orEmpty()
        val owedByMeRem = FormatUtils.roundMoney(
            summaries.filter { it.debt.direction == DebtDirection.OWED_BY_ME }.sumOf { it.remaining }
        )
        val owedToMeRem = FormatUtils.roundMoney(
            summaries.filter { it.debt.direction == DebtDirection.OWED_TO_ME }.sumOf { it.remaining }
        )
        val totalOrig = FormatUtils.roundMoney(summaries.sumOf { it.debt.amount })
        val totalSettled = FormatUtils.roundMoney(summaries.sumOf { it.totalSettled })
        val netSigned = FormatUtils.roundMoney(owedToMeRem - owedByMeRem)
        val rows = summaries.sortedByDescending { it.debt.date }.map { s ->
            val kindLabel = if (s.debt.direction == DebtDirection.OWED_TO_ME) {
                str.debtOwedToMe
            } else {
                str.debtOwedByMe
            }
            val detail = buildString {
                append(s.debt.category.ifBlank { "—" })
                if (s.debt.notes.isNotBlank()) append(" · ${s.debt.notes}")
            }
            val sortedMovements = s.payments
                .sortedWith(compareBy({ it.date }, { it.createdAt }))
                .map { p ->
                    val isReceipt = s.debt.direction == DebtDirection.OWED_TO_ME
                    StatementShareUtils.DebtMovementDetail(
                        date = p.date,
                        movementTypeLabel = if (isReceipt) str.debtMovementReceiveLabel else str.debtMovementPayLabel,
                        amount = p.amount,
                        note = p.note,
                        hasDocument = !p.receiptId.isNullOrBlank(),
                        isReceipt = isReceipt
                    )
                }
            StatementShareUtils.PersonDebtStatementRow(
                date = s.debt.date,
                kindLabel = kindLabel,
                detail = detail,
                originalAmount = s.debt.amount,
                settledAmount = s.totalSettled,
                remainingAmount = s.remaining,
                direction = s.debt.direction,
                settlements = sortedMovements
            )
        }
        return StatementShareUtils.PersonDebtStatementPayload(
            personName = personName,
            phone = phone,
            totalOwedByMeRemaining = owedByMeRem,
            totalOwedToMeRemaining = owedToMeRem,
            totalOriginalAmount = totalOrig,
            totalSettledAmount = totalSettled,
            netBalanceSigned = netSigned,
            rows = rows
        )
    }

    fun sharePersonDebtReportText(personName: String, summaries: List<PersonalDebtSummary>) {
        if (summaries.isEmpty()) return
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val payload = buildPersonDebtStatementPayload(personName, summaries, str)
        val text = StatementShareUtils.buildPersonDebtStatementText(payload, cur, str, getApplication())
        viewModelScope.launch {
            _events.emit(UiEvent.ShareText("${str.personAccountReportTitle}: $personName", text))
        }
    }

    fun printPersonDebtReport(personName: String, summaries: List<PersonalDebtSummary>) {
        if (summaries.isEmpty()) return
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val pdfTheme = activePdfPalette()
        val payload = buildPersonDebtStatementPayload(personName, summaries, str)
        viewModelScope.launch {
            val html = withContext(Dispatchers.Default) {
                StatementShareUtils.buildPersonDebtStatementHtml(payload, cur, str, getApplication(), pdfTheme)
            }
            _events.emit(UiEvent.PrintReportHtml("${str.personAccountReportTitle}: $personName", html))
        }
    }

    fun sharePersonDebtReportPdf(personName: String, summaries: List<PersonalDebtSummary>) {
        if (summaries.isEmpty()) return
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val pdfTheme = activePdfPalette()
        val payload = buildPersonDebtStatementPayload(personName, summaries, str)
        viewModelScope.launch {
            runCatching {
                StatementShareUtils.generatePersonDebtStatementPdf(getApplication(), payload, cur, str, pdfTheme)
            }.onSuccess { file ->
                _events.emit(UiEvent.SharePdf(file.name, file.absolutePath))
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    fun previewPersonDebtReportPdf(personName: String, summaries: List<PersonalDebtSummary>) {
        if (summaries.isEmpty()) return
        val str = currentStrings()
        val cur = uiState.value.settings.currency
        val pdfTheme = activePdfPalette()
        val payload = buildPersonDebtStatementPayload(personName, summaries, str)
        viewModelScope.launch {
            runCatching {
                StatementShareUtils.generatePersonDebtStatementPdf(getApplication(), payload, cur, str, pdfTheme)
            }.onSuccess { file ->
                transient.update {
                    it.copy(
                        viewingPdfPreview = PdfPreviewPayload(
                            filePath = file.absolutePath,
                            fileName = file.name,
                            title = "${str.personAccountReportTitle}: $personName"
                        )
                    )
                }
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    // Receipts
    fun attachReceiptFromUri(kind: ReceiptKind, uri: Uri) {
        viewModelScope.launch {
            repository.mediaStorage.compressUriToTempFile(uri)
                .onSuccess { (file, name) ->
                    val oldFile = when (kind) {
                        ReceiptKind.PURCHASE -> transient.value.draftPurchaseReceipt?.file
                        ReceiptKind.PAYMENT -> transient.value.draftPaymentReceipt?.file
                        ReceiptKind.EXPENSE -> transient.value.draftExpenseReceipt?.file
                        ReceiptKind.PERSONAL_DEBT -> transient.value.draftPersonalDebtReceipt?.file
                        ReceiptKind.PERSONAL_DEBT_PAYMENT -> transient.value.draftPersonalDebtPaymentReceipt?.file
                    }
                    repository.mediaStorage.deleteTempDraftFile(oldFile)
                    val draft = DraftReceipt(file, name)
                    transient.update {
                        when (kind) {
                            ReceiptKind.PURCHASE -> it.copy(draftPurchaseReceipt = draft)
                            ReceiptKind.PAYMENT -> it.copy(draftPaymentReceipt = draft)
                            ReceiptKind.EXPENSE -> it.copy(draftExpenseReceipt = draft)
                            ReceiptKind.PERSONAL_DEBT -> it.copy(draftPersonalDebtReceipt = draft)
                            ReceiptKind.PERSONAL_DEBT_PAYMENT -> it.copy(draftPersonalDebtPaymentReceipt = draft)
                        }
                    }
                    emitToast(currentStrings().toastSaved)
                }
                .onFailure { err ->
                    emitToast(err.message ?: "تعذر تحميل الصورة.", true)
                }
        }
    }

    fun clearDraftReceipt(kind: ReceiptKind) {
        val oldFile = when (kind) {
            ReceiptKind.PURCHASE -> transient.value.draftPurchaseReceipt?.file
            ReceiptKind.PAYMENT -> transient.value.draftPaymentReceipt?.file
            ReceiptKind.EXPENSE -> transient.value.draftExpenseReceipt?.file
            ReceiptKind.PERSONAL_DEBT -> transient.value.draftPersonalDebtReceipt?.file
            ReceiptKind.PERSONAL_DEBT_PAYMENT -> transient.value.draftPersonalDebtPaymentReceipt?.file
        }
        repository.mediaStorage.deleteTempDraftFile(oldFile)
        transient.update {
            when (kind) {
                ReceiptKind.PURCHASE -> it.copy(draftPurchaseReceipt = null)
                ReceiptKind.PAYMENT -> it.copy(draftPaymentReceipt = null)
                ReceiptKind.EXPENSE -> it.copy(draftExpenseReceipt = null)
                ReceiptKind.PERSONAL_DEBT -> it.copy(draftPersonalDebtReceipt = null)
                ReceiptKind.PERSONAL_DEBT_PAYMENT -> it.copy(draftPersonalDebtPaymentReceipt = null)
            }
        }
    }

    fun openReceiptViewer(receiptId: String, title: String, subtitle: String) {
        viewModelScope.launch {
            val rec = repository.getReceiptById(receiptId)
            if (rec == null || !File(rec.filePath).exists()) {
                emitToast("تعذر العثور على صورة هذا السند.", true)
                return@launch
            }
            transient.update { it.copy(viewingReceipt = rec to (title to subtitle)) }
        }
    }

    fun closeReceiptViewer() {
        transient.update { it.copy(viewingReceipt = null) }
    }

    fun shareReceiptImage(filePath: String, fileName: String) {
        if (!repository.mediaStorage.isReceiptPathSafe(filePath)) {
            emitToast("مسار الصورة غير صالح.", true)
            return
        }
        viewModelScope.launch {
            _events.emit(UiEvent.ShareImage(filePath, fileName))
        }
    }

    // Shopping list
    fun addShoppingItem(name: String, qty: String, estimatedPriceRaw: String = "") {
        val str = currentStrings()
        if (SecurityUtils.sanitizeText(name, 120).isEmpty()) {
            emitToast(str.itemNameRequired, true)
            return
        }
        val parsedPrice = if (estimatedPriceRaw.isBlank()) {
            0.0
        } else {
            FormatUtils.parseStrictNonNegativeNumber(estimatedPriceRaw) ?: run {
                emitToast(str.negativeAmountRejected, true)
                return
            }
        }
        viewModelScope.launch {
            repository.addShoppingItem(name, qty, parsedPrice)
            emitToast(str.toastSaved)
        }
    }

    fun toggleShoppingItem(id: String, done: Boolean) {
        viewModelScope.launch { repository.toggleShoppingItem(id, done) }
    }

    fun deleteShoppingItem(id: String) {
        viewModelScope.launch { repository.deleteShoppingItem(id) }
    }

    fun clearDoneShoppingItems() {
        viewModelScope.launch {
            repository.clearDoneShoppingItems()
            emitToast("تم تنظيف الأصناف المشتراة.")
        }
    }

    // Categories
    fun addShopCategory(name: String) {
        viewModelScope.launch {
            repository.addCustomShopCategory(name)
            emitToast("تمت إضافة التصنيف.")
        }
    }

    fun removeShopCategory(name: String) {
        viewModelScope.launch {
            repository.removeCustomShopCategory(name)
            emitToast("تم حذف التصنيف.")
        }
    }

    fun addExpenseCategory(name: String) {
        viewModelScope.launch {
            repository.addCustomExpenseCategory(name)
            emitToast("تمت إضافة التصنيف.")
        }
    }

    fun removeExpenseCategory(name: String) {
        viewModelScope.launch {
            repository.removeCustomExpenseCategory(name)
            emitToast("تم حذف التصنيف.")
        }
    }

    // Reports
    fun setReportType(type: ReportType) {
        reportCriteria.update { it.copy(reportType = type, rowsLimit = 80, statementLimit = 80) }
    }

    fun setReportFrom(date: String) {
        reportCriteria.update { it.copy(reportFrom = date, rowsLimit = 80, statementLimit = 80) }
    }

    fun setReportTo(date: String) {
        reportCriteria.update { it.copy(reportTo = date, rowsLimit = 80, statementLimit = 80) }
    }

    fun setReportShopId(shopId: String) {
        reportCriteria.update { it.copy(reportShopId = shopId, rowsLimit = 80, statementLimit = 80) }
    }

    fun setReportExpenseCategory(category: String) {
        reportCriteria.update { it.copy(reportExpenseCategory = category, rowsLimit = 80, statementLimit = 80) }
    }

    fun setReportDebtDirection(direction: String) {
        reportCriteria.update { it.copy(reportDebtDirection = direction, rowsLimit = 80, statementLimit = 80) }
    }

    fun applyReportPreset(preset: String) {
        val today = FormatUtils.todayISO()
        val (f, t) = when (preset) {
            "month" -> FormatUtils.monthStartISO() to today
            "lastMonth" -> FormatUtils.lastMonthRange()
            "30" -> FormatUtils.daysAgoISO(29) to today
            else -> "" to ""
        }
        reportCriteria.update { it.copy(reportFrom = f, reportTo = t, rowsLimit = 80, statementLimit = 80) }
    }

    fun exportReportCsv() {
        val state = uiState.value
        val str = currentStrings()
        val c = reportCriteria.value
        if (c.reportFrom.isNotBlank() && c.reportTo.isNotBlank() && c.reportFrom > c.reportTo) {
            emitToast(str.invalidDateRange, true)
            return
        }
        val shopNameMap = state.shops.associate { it.id to it.name }
        viewModelScope.launch {
            runCatching {
                repository.streamReportCsvToFile(
                    reportType = c.reportType,
                    from = c.reportFrom,
                    to = c.reportTo,
                    shopId = c.reportShopId,
                    expenseCategory = c.reportExpenseCategory,
                    shopNameMap = shopNameMap,
                    str = str
                )
            }.onSuccess { file ->
                _events.emit(UiEvent.ExportCsvFile(file.name, file.absolutePath))
            }.onFailure { err ->
                emitToast(err.message ?: "CSV error", true)
            }
        }
    }

    fun exportStatementCsv() {
        val str = currentStrings()
        val state = uiState.value
        val stmt = state.reportCalculation.statement ?: return
        val c = reportCriteria.value
        viewModelScope.launch {
            runCatching {
                repository.streamStatementCsvToFile(
                    shopBalance = stmt.shopBalance,
                    from = c.reportFrom,
                    to = c.reportTo,
                    str = str
                )
            }.onSuccess { file ->
                _events.emit(UiEvent.ExportCsvFile(file.name, file.absolutePath))
            }.onFailure { err ->
                emitToast(err.message ?: "CSV error", true)
            }
        }
    }

    fun shareStatementText() {
        val state = uiState.value
        val str = currentStrings()
        val rep = state.reportCalculation
        if (rep.from.isNotBlank() && rep.to.isNotBlank() && rep.from > rep.to) {
            emitToast(str.invalidDateRange, true)
            return
        }
        val subject = rep.statement?.let { "${str.statementBtn} - ${it.shopBalance.shop.name}" }
            ?: "${str.reportTitle(rep.reportType)} - ${str.appName}"
        val text = StatementShareUtils.buildStatementText(
            reportCalc = rep,
            currency = state.settings.currency,
            strings = str,
            context = getApplication()
        )
        viewModelScope.launch {
            _events.emit(UiEvent.ShareText(subject, text))
        }
    }

    fun previewReportPdf() {
        val state = uiState.value
        val str = currentStrings()
        val c = reportCriteria.value
        if (c.reportFrom.isNotBlank() && c.reportTo.isNotBlank() && c.reportFrom > c.reportTo) {
            emitToast(str.invalidDateRange, true)
            return
        }
        val shopMap = state.shopBalances.associateBy { it.shop.id }
        viewModelScope.launch {
            runCatching {
                val fullRep = repository.calculateReportFromDb(
                    reportType = c.reportType,
                    from = c.reportFrom,
                    to = c.reportTo,
                    shopId = c.reportShopId,
                    expenseCategory = c.reportExpenseCategory,
                    debtDirection = c.reportDebtDirection,
                    shopMap = shopMap,
                    str = str,
                    rowsLimit = 1500,
                    statementLimit = 2500
                )
                val pdfTheme = StatementShareUtils.resolvePdfPalette(state.settings.pdfColorTheme, state.settings.colorTheme)
                fullRep to StatementShareUtils.generateReportPdf(getApplication(), fullRep, state.settings.currency, str, pdfTheme)
            }.onSuccess { (fullRep, file) ->
                transient.update {
                    it.copy(
                        viewingPdfPreview = PdfPreviewPayload(
                            filePath = file.absolutePath,
                            fileName = file.name,
                            title = str.reportTitle(fullRep.reportType)
                        )
                    )
                }
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    fun closePdfPreview() {
        transient.update { it.copy(viewingPdfPreview = null) }
    }

    fun sharePreviewPdf(filePath: String, fileName: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.SharePdf(fileName, filePath))
        }
    }

    fun printPreviewPdf(filePath: String, title: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.PrintPdfFile(title, filePath))
        }
    }

    fun shareReportPdf() {
        val state = uiState.value
        val str = currentStrings()
        val c = reportCriteria.value
        if (c.reportFrom.isNotBlank() && c.reportTo.isNotBlank() && c.reportFrom > c.reportTo) {
            emitToast(str.invalidDateRange, true)
            return
        }
        val shopMap = state.shopBalances.associateBy { it.shop.id }
        val pdfTheme = StatementShareUtils.resolvePdfPalette(state.settings.pdfColorTheme, state.settings.colorTheme)
        viewModelScope.launch {
            runCatching {
                val fullRep = repository.calculateReportFromDb(
                    reportType = c.reportType,
                    from = c.reportFrom,
                    to = c.reportTo,
                    shopId = c.reportShopId,
                    expenseCategory = c.reportExpenseCategory,
                    debtDirection = c.reportDebtDirection,
                    shopMap = shopMap,
                    str = str,
                    rowsLimit = 1500,
                    statementLimit = 2500
                )
                StatementShareUtils.generateReportPdf(getApplication(), fullRep, state.settings.currency, str, pdfTheme)
            }.onSuccess { file ->
                _events.emit(UiEvent.SharePdf(file.name, file.absolutePath))
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    fun printReport() {
        val state = uiState.value
        val str = currentStrings()
        val c = reportCriteria.value
        if (c.reportFrom.isNotBlank() && c.reportTo.isNotBlank() && c.reportFrom > c.reportTo) {
            emitToast(str.invalidDateRange, true)
            return
        }
        val shopMap = state.shopBalances.associateBy { it.shop.id }
        val pdfTheme = StatementShareUtils.resolvePdfPalette(state.settings.pdfColorTheme, state.settings.colorTheme)
        viewModelScope.launch {
            runCatching {
                val fullRep = repository.calculateReportFromDb(
                    reportType = c.reportType,
                    from = c.reportFrom,
                    to = c.reportTo,
                    shopId = c.reportShopId,
                    expenseCategory = c.reportExpenseCategory,
                    debtDirection = c.reportDebtDirection,
                    shopMap = shopMap,
                    str = str,
                    rowsLimit = 1500,
                    statementLimit = 2500
                )
                withContext(Dispatchers.Default) {
                    val html = StatementShareUtils.buildPrintableReportHtml(
                        rep = fullRep,
                        cur = state.settings.currency,
                        strings = str,
                        context = getApplication(),
                        pdfTheme = pdfTheme
                    )
                    val jobName = "${str.reportTitle(fullRep.reportType)} - ${FormatUtils.todayISO()}"
                    jobName to html
                }
            }.onSuccess { (jobName, html) ->
                _events.emit(UiEvent.PrintReportHtml(jobName, html))
            }.onFailure { err ->
                emitToast(err.message ?: "Print error", true)
            }
        }
    }

    // Universal Section Export (Preview PDF / Print / Share PDF / Share Text)
    private fun buildSectionExportPayload(section: AppSection): StatementShareUtils.SectionTableExportPayload {
        val state = uiState.value
        val str = currentStrings()
        val cur = state.settings.currency
        val tb = state.trialBalance
        val queryHint = if (state.screenSearchQuery.isNotBlank()) " · ${str.searchBtnLabel}: ${state.screenSearchQuery}" else ""
        val periodHint = if (state.dateFilterPreset != DateFilterPreset.ALL) {
            val (f, t) = FormatUtils.resolveDateRange(state.dateFilterPreset, state.specificDateIso)
            "${f.ifBlank { "…" }} → ${t.ifBlank { "…" }}"
        } else str.presetAllTime
        val subtitle = "$periodHint$queryHint"

        return when (section) {
            AppSection.SHOPS -> {
                val filtered = state.shopBalances.filter { sb ->
                    val q = state.screenSearchQuery.trim()
                    q.isBlank() || sb.shop.name.contains(q, true) || sb.shop.category.contains(q, true) || sb.shop.phone.contains(q, true)
                }
                val rows = filtered.map { sb ->
                    val status = when {
                        sb.balance > 0.009 -> str.statusDebtOwed
                        sb.balance < -0.009 -> str.statusCreditYours
                        else -> str.statusSettled
                    }
                    listOf(
                        sb.shop.name,
                        sb.shop.category,
                        status,
                        FormatUtils.money(abs(sb.balance), cur)
                    )
                }
                val net = FormatUtils.roundMoney(filtered.sumOf { it.balance })
                StatementShareUtils.SectionTableExportPayload(
                    slug = "shops",
                    title = str.tileShops,
                    subtitle = subtitle,
                    columns = listOf(str.shopLabel, str.categoryLabel, str.colMovementLabel, str.colBalanceLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.totalRecordsCountLabel to "${filtered.size}",
                        str.owedShopsCountLabel to "${filtered.count { it.balance > 0.009 }}",
                        str.creditShopsCountLabel to "${filtered.count { it.balance < -0.009 }}"
                    ),
                    footerLabel = str.totalBalanceBottomLabel,
                    footerValue = FormatUtils.money(abs(net), cur),
                    footerIsOwed = net > 0.009,
                    footerIsCredit = net < -0.009
                )
            }

            AppSection.OPERATIONS, AppSection.TRANSACTIONS -> {
                val rows = state.pagedOperations.map { op ->
                    val sign = if (op.kind == "PAYMENT") "-" else "+"
                    val amtStr = "$sign${FormatUtils.money(op.amount, cur)}"
                    val balStr = when (op.kind) {
                        "PURCHASE" -> FormatUtils.money(abs(op.amount - op.paid), cur)
                        "PAYMENT" -> FormatUtils.money(op.amount, cur)
                        else -> FormatUtils.money(op.amount, cur)
                    }
                    listOf(
                        FormatUtils.formatPhoneDate(op.date, getApplication(), str.lang.code),
                        if (op.subTitle.isNotBlank()) "${op.title} — ${op.subTitle}" else op.title,
                        amtStr,
                        balStr
                    )
                }
                StatementShareUtils.SectionTableExportPayload(
                    slug = "operations",
                    title = str.tileOperations,
                    subtitle = subtitle,
                    columns = listOf(str.colDateLabel, str.colStatementLabel, str.colMovementLabel, str.colBalanceLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.totalRecordsCountLabel to "${state.operationsFilteredCount}",
                        str.purchasesWord to FormatUtils.money(state.totalCreditPurchases, cur),
                        str.paymentsWord to FormatUtils.money(state.totalPayments, cur),
                        str.expensesWord to FormatUtils.money(state.totalExpenses, cur)
                    ),
                    footerLabel = str.totalBalanceBottomLabel,
                    footerValue = FormatUtils.money(abs(state.netDebt), cur),
                    footerIsOwed = state.netDebt > 0.009,
                    footerIsCredit = state.netDebt < -0.009
                )
            }

            AppSection.CREDIT_PURCHASES -> {
                val shopNames = state.shops.associate { it.id to it.name }
                val rows = state.pagedPurchases.map { p ->
                    val rem = FormatUtils.roundMoney(p.amount - p.paid)
                    listOf(
                        FormatUtils.formatPhoneDate(p.date, getApplication(), str.lang.code),
                        "${shopNames[p.shopId] ?: str.deletedShop} — ${p.description}",
                        FormatUtils.money(p.amount, cur),
                        FormatUtils.money(abs(rem), cur)
                    )
                }
                StatementShareUtils.SectionTableExportPayload(
                    slug = "purchases",
                    title = str.tileCreditPurchases,
                    subtitle = subtitle,
                    columns = listOf(str.colDateLabel, str.colStatementLabel, str.invoiceTotalRequired.trimEnd(' ', '*'), str.remainingLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.totalRecordsCountLabel to "${state.purchasesFilteredCount}",
                        str.tileCreditPurchases to FormatUtils.money(state.purchasesFilteredTotal, cur)
                    ),
                    footerLabel = str.totalBalanceBottomLabel,
                    footerValue = FormatUtils.money(state.purchasesFilteredTotal, cur),
                    footerIsOwed = state.purchasesFilteredTotal > 0.009
                )
            }

            AppSection.PAYMENTS_LOG -> {
                val shopNames = state.shops.associate { it.id to it.name }
                val rows = state.pagedPayments.map { p ->
                    val desc = (shopNames[p.shopId] ?: str.deletedShop) + if (p.note.isNotBlank()) " — ${p.note}" else ""
                    listOf(
                        FormatUtils.formatPhoneDate(p.date, getApplication(), str.lang.code),
                        desc,
                        FormatUtils.money(p.amount, cur),
                        str.paymentsWord
                    )
                }
                StatementShareUtils.SectionTableExportPayload(
                    slug = "payments",
                    title = str.tilePaymentsLog,
                    subtitle = subtitle,
                    columns = listOf(str.colDateLabel, str.colStatementLabel, str.paymentAmountRequired.trimEnd(' ', '*'), str.typeColWord),
                    rows = rows,
                    summaryPairs = listOf(
                        str.totalRecordsCountLabel to "${state.paymentsFilteredCount}",
                        str.tilePaymentsLog to FormatUtils.money(state.paymentsFilteredTotal, cur)
                    ),
                    footerLabel = str.tilePaymentsLog,
                    footerValue = FormatUtils.money(state.paymentsFilteredTotal, cur),
                    footerIsCredit = state.paymentsFilteredTotal > 0.009
                )
            }

            AppSection.EXPENSES_LOG -> {
                val rows = state.pagedExpenses.map { e ->
                    listOf(
                        FormatUtils.formatPhoneDate(e.date, getApplication(), str.lang.code),
                        e.description,
                        e.category,
                        FormatUtils.money(e.amount, cur)
                    )
                }
                StatementShareUtils.SectionTableExportPayload(
                    slug = "expenses",
                    title = str.tileExpensesLog,
                    subtitle = subtitle,
                    columns = listOf(str.colDateLabel, str.colStatementLabel, str.categoryLabel, str.amountRequired.trimEnd(' ', '*')),
                    rows = rows,
                    summaryPairs = listOf(
                        str.totalRecordsCountLabel to "${state.expensesFilteredCount}",
                        str.tileExpensesLog to FormatUtils.money(state.expensesFilteredTotal, cur)
                    ),
                    footerLabel = str.tileExpensesLog,
                    footerValue = FormatUtils.money(state.expensesFilteredTotal, cur),
                    footerIsOwed = state.expensesFilteredTotal > 0.009
                )
            }

            AppSection.PERSONAL_DEBTS, AppSection.DEBTS_OWED_TO_ME, AppSection.DEBTS_OWED_BY_ME -> {
                val q = state.screenSearchQuery.trim()
                val dirFilter = when (section) {
                    AppSection.DEBTS_OWED_TO_ME -> DebtDirection.OWED_TO_ME
                    AppSection.DEBTS_OWED_BY_ME -> DebtDirection.OWED_BY_ME
                    else -> null
                }
                val filtered = state.personalDebtSummaries.filter { s ->
                    (dirFilter == null || s.debt.direction == dirFilter) &&
                        FormatUtils.matchesDatePreset(s.debt.date, state.dateFilterPreset, state.specificDateIso) &&
                        (q.isBlank() || s.debt.personName.contains(q, true) || s.debt.category.contains(q, true) || s.debt.notes.contains(q, true))
                }
                val rows = filtered.map { s ->
                    val dLabel = if (s.debt.direction == DebtDirection.OWED_TO_ME) str.debtOwedToMe else str.debtOwedByMe
                    val remTxt = if (s.remaining < -0.009) {
                        "${FormatUtils.money(abs(s.remaining), cur)} (${str.overpaymentCreditLabel})"
                    } else {
                        FormatUtils.money(s.remaining, cur)
                    }
                    listOf(
                        FormatUtils.formatPhoneDate(s.debt.date, getApplication(), str.lang.code),
                        "${s.debt.personName} · $dLabel",
                        FormatUtils.money(s.debt.amount, cur),
                        remTxt
                    )
                }
                val netSigned = FormatUtils.roundMoney(
                    filtered.sumOf {
                        if (it.debt.direction == DebtDirection.OWED_TO_ME) it.remaining else -it.remaining
                    }
                )
                StatementShareUtils.SectionTableExportPayload(
                    slug = "personal-debts",
                    title = when (section) {
                        AppSection.DEBTS_OWED_TO_ME -> str.tileDebtForYou
                        AppSection.DEBTS_OWED_BY_ME -> str.tileDebtOnYou
                        else -> str.personalDebtsTitle
                    },
                    subtitle = subtitle,
                    columns = listOf(str.colDateLabel, str.colStatementLabel, str.voucherOriginalDebtLabel, str.remainingLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.netPersonalDebtOwedToMe to FormatUtils.money(state.personalOwedToMeRemaining, cur),
                        str.netPersonalDebtOwedByMe to FormatUtils.money(state.personalOwedByMeRemaining, cur)
                    ),
                    footerLabel = str.netAccountBalanceLabel,
                    footerValue = FormatUtils.money(abs(netSigned), cur),
                    footerIsCredit = netSigned > 0.009,
                    footerIsOwed = netSigned < -0.009
                )
            }

            AppSection.SHOPPING_LIST -> {
                val q = state.screenSearchQuery.trim()
                val filtered = state.shoppingList.filter { item ->
                    q.isBlank() || item.name.contains(q, true) || item.qty.contains(q, true)
                }
                val rows = filtered.map { item ->
                    listOf(
                        if (item.done) "✓" else "•",
                        item.name,
                        item.qty.ifBlank { "—" },
                        if (item.estimatedPrice > 0.0) FormatUtils.money(item.estimatedPrice, cur) else "—"
                    )
                }
                val estTotal = FormatUtils.roundMoney(filtered.filter { !it.done }.sumOf { it.estimatedPrice })
                StatementShareUtils.SectionTableExportPayload(
                    slug = "shopping-list",
                    title = str.shoppingListTitle,
                    subtitle = subtitle,
                    columns = listOf(str.typeColWord, str.itemNameRequired.trimEnd(' ', '*'), str.qtyLabel, str.estimatedPriceLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.pendingSectionLabel to "${filtered.count { !it.done }}",
                        str.purchasedSectionLabel to "${filtered.count { it.done }}",
                        str.estimatedTotalLabel to FormatUtils.money(estTotal, cur)
                    ),
                    footerLabel = str.estimatedTotalLabel,
                    footerValue = FormatUtils.money(estTotal, cur)
                )
            }

            AppSection.ANALYTICS -> {
                val rows = state.monthlyTrends.map { pt ->
                    val totalOut = FormatUtils.roundMoney(pt.payments + pt.expenses)
                    listOf(
                        pt.label,
                        FormatUtils.money(pt.purchases, cur),
                        FormatUtils.money(pt.payments, cur),
                        FormatUtils.money(totalOut, cur)
                    )
                }
                StatementShareUtils.SectionTableExportPayload(
                    slug = "analytics",
                    title = str.analyticsTitle,
                    subtitle = subtitle,
                    columns = listOf(str.colDateLabel, str.purchasesWord, str.paymentsWord, str.totalCashOutflowLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.healthRepaymentRate to "${state.repaymentRatioPercent}%",
                        str.healthActiveShops to "${state.activeDebtShopsCount}",
                        str.doubleEntryTitle to "${FormatUtils.money(tb.totalDebit, cur)} / ${FormatUtils.money(tb.totalCredit, cur)}"
                    ),
                    footerLabel = str.totalBalanceBottomLabel,
                    footerValue = FormatUtils.money(abs(state.netDebt), cur),
                    footerIsOwed = state.netDebt > 0.009,
                    footerIsCredit = state.netDebt < -0.009
                )
            }

            else -> {
                // DASHBOARD / Double-Entry Trial Balance Report
                val rows = tb.accountRows.map { row ->
                    val netBal = FormatUtils.roundMoney(row.netBalance)
                    val netTxt = FormatUtils.money(abs(netBal), cur) +
                        if (netBal > 0.009) " (${str.debitColLabel})" else if (netBal < -0.009) " (${str.creditColLabel})" else ""
                    listOf(
                        "${row.account.code} · ${row.account.localizedTitle(str.lang)}",
                        FormatUtils.money(row.totalDebit, cur),
                        FormatUtils.money(row.totalCredit, cur),
                        netTxt
                    )
                }
                StatementShareUtils.SectionTableExportPayload(
                    slug = "trial-balance",
                    title = str.doubleEntryTitle,
                    subtitle = "${str.trialBalanceCountLabel}: ${tb.entryCount} · ${if (tb.isBalanced) str.balancedStatusLabel else ""}",
                    columns = listOf(str.colStatementLabel, str.debitColLabel, str.creditColLabel, str.colBalanceLabel),
                    rows = rows,
                    summaryPairs = listOf(
                        str.debitColLabel to FormatUtils.money(tb.totalDebit, cur),
                        str.creditColLabel to FormatUtils.money(tb.totalCredit, cur),
                        str.currentLedgerBalanceLabel to FormatUtils.money(abs(state.netDebt), cur)
                    ),
                    footerLabel = str.totalBalanceBottomLabel,
                    footerValue = "${FormatUtils.money(abs(state.netDebt), cur)} · ${if (tb.isBalanced) str.balancedStatusLabel else ""}",
                    footerIsOwed = state.netDebt > 0.009,
                    footerIsCredit = state.netDebt < -0.009
                )
            }
        }
    }

    fun previewSectionReport(section: AppSection) {
        if (section == AppSection.REPORTS) {
            previewReportPdf()
            return
        }
        val str = currentStrings()
        val payload = buildSectionExportPayload(section)
        val pdfTheme = activePdfPalette()
        viewModelScope.launch {
            runCatching {
                StatementShareUtils.generateSectionExportPdf(getApplication(), payload, str, pdfTheme)
            }.onSuccess { file ->
                transient.update {
                    it.copy(viewingPdfPreview = PdfPreviewPayload(file.absolutePath, file.name, payload.title))
                }
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    fun printSectionReport(section: AppSection) {
        if (section == AppSection.REPORTS) {
            printReport()
            return
        }
        val str = currentStrings()
        val payload = buildSectionExportPayload(section)
        val pdfTheme = activePdfPalette()
        viewModelScope.launch {
            val html = withContext(Dispatchers.Default) {
                StatementShareUtils.buildSectionExportHtml(payload, str, pdfTheme)
            }
            _events.emit(UiEvent.PrintReportHtml("${payload.title} - ${FormatUtils.todayISO()}", html))
        }
    }

    fun shareSectionReportPdf(section: AppSection) {
        if (section == AppSection.REPORTS) {
            shareReportPdf()
            return
        }
        val str = currentStrings()
        val payload = buildSectionExportPayload(section)
        val pdfTheme = activePdfPalette()
        viewModelScope.launch {
            runCatching {
                StatementShareUtils.generateSectionExportPdf(getApplication(), payload, str, pdfTheme)
            }.onSuccess { file ->
                _events.emit(UiEvent.SharePdf(file.name, file.absolutePath))
            }.onFailure { err ->
                emitToast(err.message ?: "PDF error", true)
            }
        }
    }

    fun shareSectionReportText(section: AppSection) {
        if (section == AppSection.REPORTS) {
            shareStatementText()
            return
        }
        val str = currentStrings()
        val payload = buildSectionExportPayload(section)
        val text = StatementShareUtils.buildSectionExportText(payload, str)
        viewModelScope.launch {
            _events.emit(UiEvent.ShareText("${payload.title} - ${str.appName}", text))
        }
    }

    // Backups
    fun createBackup(
        alsoDownload: Boolean,
        encryptionPassword: String? = null,
        replaceOlderLocalCopies: Boolean = false
    ) {
        val str = currentStrings()
        viewModelScope.launch {
            runCatching {
                val record = repository.createBackup(replaceOlderLocalCopies = replaceOlderLocalCopies)
                if (alsoDownload && !encryptionPassword.isNullOrBlank()) {
                    val encName = record.fileName.replace(".json", ".enc.json")
                    val encFile = repository.createEncryptedExportCopy(record.filePath, encName, encryptionPassword)
                    UiEvent.ExportJsonFile(encFile.name, encFile.absolutePath)
                } else if (alsoDownload) {
                    UiEvent.ExportJsonFile(record.fileName, record.filePath)
                } else {
                    null
                }
            }.onSuccess { exportEvent ->
                if (exportEvent != null) {
                    _events.emit(exportEvent)
                } else {
                    emitToast(str.toastSaved)
                }
            }.onFailure { err ->
                emitToast(err.message ?: "تعذر إنشاء النسخة الاحتياطية.", true)
            }
        }
    }

    fun shareLatestBackup(encryptionPassword: String? = null) {
        viewModelScope.launch {
            runCatching {
                val record = repository.createBackup()
                if (!encryptionPassword.isNullOrBlank()) {
                    val encName = record.fileName.replace(".json", ".enc.json")
                    val encFile = repository.createEncryptedExportCopy(record.filePath, encName, encryptionPassword)
                    UiEvent.ShareJson(encFile.name, encFile.absolutePath)
                } else {
                    UiEvent.ShareJson(record.fileName, record.filePath)
                }
            }.onSuccess { shareEvent ->
                _events.emit(shareEvent)
            }.onFailure { err ->
                emitToast(err.message ?: "تعذر مشاركة النسخة الاحتياطية.", true)
            }
        }
    }

    fun saveBackupEmail(rawEmail: String): Boolean {
        val str = currentStrings()
        val trimmed = rawEmail.trim()
        if (trimmed.isNotEmpty() && !isValidBackupEmail(trimmed)) {
            emitToast(str.invalidEmailError, true)
            return false
        }
        viewModelScope.launch {
            repository.updateBackupEmail(trimmed)
            emitToast(str.toastSaved)
        }
        return true
    }

    fun sendBackupToEmail(rawEmailInput: String, encryptionPassword: String? = null) {
        val str = currentStrings()
        val targetEmail = rawEmailInput.trim().ifBlank { uiState.value.settings.backupEmail.trim() }
        if (!isValidBackupEmail(targetEmail)) {
            emitToast(str.invalidEmailError, true)
            return
        }
        viewModelScope.launch {
            repository.updateBackupEmail(targetEmail)
            runCatching {
                val record = repository.createBackup()
                val (fileName, filePath) = if (!encryptionPassword.isNullOrBlank()) {
                    val encName = record.fileName.replace(".json", ".enc.json")
                    val encFile = repository.createEncryptedExportCopy(record.filePath, encName, encryptionPassword)
                    encFile.name to encFile.absolutePath
                } else {
                    record.fileName to record.filePath
                }
                buildEmailEvent(targetEmail, fileName, filePath, record, str)
            }.onSuccess { event ->
                _events.emit(event)
            }.onFailure { err ->
                emitToast(err.message ?: "تعذر تجهيز النسخة للبريد.", true)
            }
        }
    }

    fun emailFolderBackup(record: BackupRecordEntity, rawEmailInput: String = uiState.value.settings.backupEmail) {
        val str = currentStrings()
        val targetEmail = rawEmailInput.trim().ifBlank { uiState.value.settings.backupEmail.trim() }
        if (!isValidBackupEmail(targetEmail)) {
            emitToast(str.invalidEmailError, true)
            return
        }
        if (!repository.backupEngine.isBackupPathSafe(record.filePath) || !File(record.filePath).exists()) {
            emitToast("تعذر قراءة النسخة.", true)
            return
        }
        viewModelScope.launch {
            _events.emit(buildEmailEvent(targetEmail, record.fileName, record.filePath, record, str))
        }
    }

    private fun buildEmailEvent(
        email: String,
        fileName: String,
        filePath: String,
        record: BackupRecordEntity,
        str: AppStrings
    ): UiEvent.SendBackupEmail {
        val subject = "${str.emailBackupSubjectPrefix} · ${FormatUtils.todayISO()}"
        val body = buildString {
            appendLine("${str.appName} (${str.devRights})")
            appendLine("${str.lastBackupLabel}: ${FormatUtils.formatDateTimeArabic(record.createdAt, str.lang.code, str.neverBackedUp)}")
            appendLine("${str.navShops}: ${record.shopsCount} · ${str.navTransactions}: ${record.transactionsCount} · ${str.receiptShort}: ${record.receiptsCount}")
            appendLine()
            append(str.emailRestoreHint)
        }
        return UiEvent.SendBackupEmail(
            email = email,
            fileName = fileName,
            filePath = filePath,
            subject = subject,
            bodyText = body
        )
    }

    private fun isValidBackupEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.length in 5..120 &&
            EMAIL_REGEX.matches(trimmed)
    }

    fun downloadFolderBackup(record: BackupRecordEntity) {
        if (!repository.backupEngine.isBackupPathSafe(record.filePath) || !File(record.filePath).exists()) {
            emitToast("تعذر قراءة النسخة.", true)
            return
        }
        viewModelScope.launch {
            _events.emit(UiEvent.ExportJsonFile(record.fileName, record.filePath))
        }
    }

    fun shareFolderBackup(record: BackupRecordEntity) {
        if (!repository.backupEngine.isBackupPathSafe(record.filePath)) {
            emitToast("مسار النسخة غير صالح.", true)
            return
        }
        viewModelScope.launch {
            _events.emit(UiEvent.ShareJson(record.fileName, record.filePath))
        }
    }

    fun deleteFolderBackup(record: BackupRecordEntity) {
        viewModelScope.launch {
            repository.deleteBackupRecord(record)
            emitToast("تم حذف النسخة.")
        }
    }

    fun prepareRestoreFromFolder(record: BackupRecordEntity) {
        if (!repository.backupEngine.isBackupPathSafe(record.filePath)) {
            emitToast("مسار النسخة غير صالح.", true)
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.prepareRestoreFromBackupFile(File(record.filePath))
            }.onSuccess { res ->
                when (res) {
                    PrepareRestoreResult.NeedsPassword ->
                        transient.update { it.copy(pendingEncryptedRestoreFilePath = record.filePath) }
                    is PrepareRestoreResult.Ready ->
                        transient.update { it.copy(pendingRestore = res.data) }
                }
            }.onFailure { err ->
                emitToast(err.message ?: "تعذر قراءة النسخة.", true)
            }
        }
    }

    fun handleIncomingBackupUri(uri: Uri) {
        navigateTo(AppSection.BACKUP)
        prepareRestoreFromUri(uri)
    }

    fun prepareRestoreFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val tempFile = repository.copyUriToTempBackupFile(uri)
                tempFile to repository.prepareRestoreFromBackupFile(tempFile)
            }.onSuccess { (tempFile, res) ->
                when (res) {
                    PrepareRestoreResult.NeedsPassword ->
                        transient.update { it.copy(pendingEncryptedRestoreFilePath = tempFile.absolutePath) }
                    is PrepareRestoreResult.Ready ->
                        transient.update { it.copy(pendingRestore = res.data) }
                }
            }.onFailure { err ->
                emitToast(err.message ?: "ملف غير صالح.", true)
            }
        }
    }

    fun decryptAndPrepareRestore(password: String) {
        val filePath = transient.value.pendingEncryptedRestoreFilePath ?: return
        viewModelScope.launch {
            runCatching {
                repository.prepareRestoreFromBackupFile(File(filePath), password)
            }.onSuccess { res ->
                if (res is PrepareRestoreResult.Ready) {
                    transient.update {
                        it.copy(
                            pendingEncryptedRestoreFilePath = null,
                            pendingRestore = res.data
                        )
                    }
                }
            }.onFailure { err ->
                emitToast(err.message ?: "فشل فك تشفير النسخة.", true)
            }
        }
    }

    fun cancelEncryptedRestore() {
        transient.update { it.copy(pendingEncryptedRestoreFilePath = null) }
    }

    fun cancelRestore() {
        repository.mediaStorage.clearRestoreTempFiles()
        transient.update { it.copy(pendingRestore = null) }
    }

    fun confirmRestore() {
        val pending = transient.value.pendingRestore ?: return
        viewModelScope.launch {
            runCatching { repository.restoreBackup(pending) }
                .onSuccess {
                    transient.update { it.copy(pendingRestore = null) }
                    emitToast("تمت استعادة البيانات والسندات بنجاح.")
                }
                .onFailure { err ->
                    repository.mediaStorage.clearRestoreTempFiles()
                    transient.update { it.copy(pendingRestore = null) }
                    emitToast(err.message ?: "تعذر استعادة النسخة.", true)
                }
        }
    }

    // Google Drive Backup, Auto-Prune & Restore
    fun connectGoogleDrive(chosenEmail: String? = null) {
        val targetEmail = chosenEmail?.trim()?.takeIf { it.contains("@") }
        runWithDriveToken(accountEmailOverride = targetEmail) { token ->
            val info = runCatching { GoogleDriveBackupClient.fetchUserInfo(token) }.getOrNull()
            val resolvedEmail = info?.email?.ifBlank { targetEmail.orEmpty() } ?: targetEmail.orEmpty()
            repository.saveGoogleDriveConnection(
                email = resolvedEmail,
                enableAutoUpload = true
            )
            val files = repository.listGoogleDriveBackups(token)
            transient.update { it.copy(driveBackups = files) }
            val updatedSettings = repository.settingsStore.getOnce()
            HesabReminderWorker.syncSchedule(
                getApplication(),
                updatedSettings.dueNotificationsEnabled ||
                    updatedSettings.autoDailyBackupEnabled ||
                    updatedSettings.googleDriveBackupEnabled
            )
            emitToast(currentStrings().toastUpdated)
        }
    }

    fun requestSwitchGoogleDriveAccount() {
        viewModelScope.launch {
            _events.emit(UiEvent.RequestGoogleAccountPicker)
        }
    }

    fun disconnectGoogleDrive() {
        viewModelScope.launch {
            pendingDriveAction = null
            repository.clearGoogleDriveConnection()
            transient.update { it.copy(driveBackups = emptyList(), isDriveBusy = false) }
            val s = repository.settingsStore.getOnce()
            HesabReminderWorker.syncSchedule(
                getApplication(),
                s.dueNotificationsEnabled || s.autoDailyBackupEnabled
            )
            emitToast(currentStrings().toastUpdated)
        }
    }

    fun refreshGoogleDriveBackups() {
        runWithDriveToken { token ->
            val files = repository.listGoogleDriveBackups(token)
            transient.update { it.copy(driveBackups = files) }
        }
    }

    fun uploadBackupToGoogleDriveNow() {
        val str = currentStrings()
        runWithDriveToken { token ->
            val deleteOld = uiState.value.settings.googleDriveDeleteOldEnabled
            val result = repository.uploadBackupToGoogleDrive(
                accessToken = token,
                deleteOlderBackups = deleteOld,
                markAsDaily = false
            )
            val files = repository.listGoogleDriveBackups(token)
            transient.update { it.copy(driveBackups = files) }
            val msg = if (result.deletedOldCount > 0) {
                "${str.driveUploadSuccessMsg} (-${result.deletedOldCount})"
            } else {
                str.driveUploadSuccessMsg
            }
            emitToast(msg)
        }
    }

    fun prepareRestoreFromGoogleDrive(driveFile: DriveBackupFile) {
        runWithDriveToken { token ->
            val tempFile = repository.downloadDriveBackupToTempFile(token, driveFile)
            when (val res = repository.prepareRestoreFromBackupFile(tempFile)) {
                PrepareRestoreResult.NeedsPassword ->
                    transient.update { it.copy(pendingEncryptedRestoreFilePath = tempFile.absolutePath) }
                is PrepareRestoreResult.Ready ->
                    transient.update { it.copy(pendingRestore = res.data) }
            }
        }
    }

    fun deleteGoogleDriveBackup(driveFile: DriveBackupFile) {
        runWithDriveToken { token ->
            repository.deleteGoogleDriveBackup(token, driveFile.id)
            val files = repository.listGoogleDriveBackups(token)
            transient.update { it.copy(driveBackups = files) }
            emitToast(currentStrings().toastDeleted)
        }
    }

    fun setGoogleDriveBackupEnabled(enabled: Boolean) {
        val str = currentStrings()
        if (enabled && uiState.value.settings.googleDriveEmail.isBlank()) {
            connectGoogleDrive(null)
            return
        }
        viewModelScope.launch {
            repository.setGoogleDriveBackupEnabled(enabled)
            val s = repository.settingsStore.getOnce()
            HesabReminderWorker.syncSchedule(
                getApplication(),
                s.dueNotificationsEnabled || s.autoDailyBackupEnabled || enabled
            )
            emitToast(str.toastUpdated)
        }
    }

    fun setGoogleDriveDeleteOldEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setGoogleDriveDeleteOldEnabled(enabled)
            emitToast(currentStrings().toastUpdated)
        }
    }

    fun onDriveConsentResult(resultCode: Int, data: Intent?) {
        val str = currentStrings()
        val action = pendingDriveAction
        pendingDriveAction = null
        if (action == null) {
            transient.update { it.copy(isDriveBusy = false) }
            return
        }
        val token = runCatching {
            GoogleDriveBackupClient.extractTokenFromConsentResult(getApplication(), data)
        }.getOrNull()
        if (token.isNullOrBlank()) {
            transient.update { it.copy(isDriveBusy = false) }
            viewModelScope.launch {
                repository.setGoogleDriveSyncStatus(str.driveAuthFailedMsg)
            }
            emitToast(str.driveAuthFailedMsg, true)
            return
        }
        viewModelScope.launch {
            transient.update { it.copy(isDriveBusy = true) }
            runCatching { action(token) }
                .onFailure { err ->
                    val errMsg = err.message ?: str.driveAuthFailedMsg
                    repository.setGoogleDriveSyncStatus(errMsg)
                    emitToast(errMsg, true)
                }
            transient.update { it.copy(isDriveBusy = false) }
        }
    }

    private fun runWithDriveToken(
        accountEmailOverride: String? = null,
        block: suspend (String) -> Unit
    ) {
        val str = currentStrings()
        val targetEmail = accountEmailOverride ?: uiState.value.settings.googleDriveEmail.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            transient.update { it.copy(isDriveBusy = true) }
            when (val auth = GoogleDriveBackupClient.requestAuthorization(getApplication(), targetEmail)) {
                is DriveAuthState.Authorized -> {
                    runCatching { block(auth.accessToken) }
                        .onFailure { err ->
                            val msg = err.message ?: str.driveAuthFailedMsg
                            repository.setGoogleDriveSyncStatus(msg)
                            emitToast(msg, true)
                        }
                    transient.update { it.copy(isDriveBusy = false) }
                }
                is DriveAuthState.NeedsUserConsent -> {
                    pendingDriveAction = block
                    _events.emit(UiEvent.RequestDriveConsent(auth.pendingIntent))
                }
                is DriveAuthState.Error -> {
                    val msg = auth.message.ifBlank { str.driveAuthFailedMsg }
                    repository.setGoogleDriveSyncStatus(msg)
                    transient.update { it.copy(isDriveBusy = false) }
                    emitToast(msg, true)
                }
            }
        }
    }

    // Settings & PIN
    fun saveGeneralSettings(currency: String, budgetRaw: String) {
        val parsedBudget = if (budgetRaw.isBlank()) 0.0 else FormatUtils.parseLocalizedNumber(budgetRaw)
        if (parsedBudget == null || parsedBudget < 0.0) {
            emitToast("أدخل ميزانية شهرية صحيحة (0 أو أكثر).", true)
            return
        }
        viewModelScope.launch {
            repository.updateCurrencyAndBudget(currency, parsedBudget)
            emitToast("تم حفظ الإعدادات.")
        }
    }

    fun savePinSettings(rawPin: String, rawRecovery: String) {
        val trimmedPin = rawPin.trim()
        val trimmedRec = rawRecovery.trim()
        val hasExisting = uiState.value.settings.pinCode.isNotEmpty()
        if (trimmedPin.isEmpty() && !hasExisting) {
            emitToast("أدخل رمزاً من 4 أرقام فأكثر.", true)
            return
        }
        if (trimmedPin.isEmpty() && trimmedRec.isEmpty()) {
            emitToast("أدخل رمزاً جديداً أو عبارة استرداد للتحديث.", true)
            return
        }
        if (trimmedPin.isNotEmpty() && trimmedPin.length < 4) {
            emitToast("يفضل أن يكون الرمز 4 أرقام فأكثر.", true)
            return
        }
        viewModelScope.launch {
            repository.savePinProtection(trimmedPin, trimmedRec)
            emitToast("تم حفظ وتشفير القفل.")
        }
    }

    fun disablePinProtection() {
        viewModelScope.launch {
            repository.removePinProtection()
            transient.update { it.copy(isLocked = false, pinError = "", failedPinAttempts = 0, cooldownSecondsLeft = 0) }
            emitToast("تم إلغاء قفل التطبيق.")
        }
    }

    fun lockNow() {
        if (uiState.value.settings.pinCode.isNotEmpty()) {
            transient.update { it.copy(isLocked = true, pinError = "") }
        }
    }

    fun setThemeMode(themeMode: String) {
        viewModelScope.launch {
            repository.setThemeMode(themeMode)
        }
    }

    fun setColorTheme(colorTheme: String) {
        viewModelScope.launch {
            repository.setColorTheme(colorTheme)
        }
    }

    fun setPdfColorTheme(pdfColorTheme: String) {
        viewModelScope.launch {
            repository.setPdfColorTheme(pdfColorTheme)
        }
    }

    fun setShowDoubleEntryBalance(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowDoubleEntryBalance(enabled)
        }
    }

    fun setLanguageCode(languageCode: String) {
        viewModelScope.launch {
            repository.setLanguageCode(languageCode)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            repository.setFontScale(scale)
        }
    }

    fun setFontStyleMode(mode: String) {
        viewModelScope.launch {
            repository.setFontStyleMode(mode)
        }
    }

    fun setShowExtraReportDetails(enabled: Boolean) {
        if (!enabled) {
            val state = uiState.value
            val currentShopId = reportCriteria.value.reportShopId
            val validShopId = currentShopId.takeIf { id -> id.isNotBlank() && state.shops.any { it.id == id } }
                ?: state.shopBalances.firstOrNull()?.shop?.id.orEmpty()
            reportCriteria.update {
                val keepType = if (it.reportType == ReportType.PERSONAL_DEBTS) ReportType.PERSONAL_DEBTS else ReportType.ALL
                it.copy(
                    reportType = keepType,
                    reportExpenseCategory = "",
                    reportShopId = validShopId
                )
            }
        }
        viewModelScope.launch {
            repository.setShowExtraReportDetails(enabled)
        }
    }

    fun setSectionVisible(section: AppSection, visible: Boolean) {
        if (section == AppSection.DASHBOARD || section == AppSection.SETTINGS) return
        viewModelScope.launch {
            repository.setSectionVisible(section.name, visible)
            if (!visible && transient.value.currentSection == section) {
                transient.update { it.copy(currentSection = AppSection.DASHBOARD) }
            }
        }
    }

    fun setDashboardTileVisible(tile: DashboardTile, visible: Boolean) {
        if (!tile.canHide) return
        viewModelScope.launch {
            repository.setSectionVisible(tile.name, visible)
        }
    }

    fun showAllSections() {
        viewModelScope.launch {
            repository.showAllSections()
            emitToast(currentStrings().toastUpdated)
        }
    }

    fun setBottomNavSectionVisible(section: AppSection, visible: Boolean) {
        if (section == AppSection.DASHBOARD || section == AppSection.SHOPS) return
        viewModelScope.launch {
            repository.setBottomNavSectionVisible(section.name, visible)
        }
    }

    fun resetBottomNavSections() {
        viewModelScope.launch {
            repository.resetBottomNavSections()
            emitToast(currentStrings().toastUpdated)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBiometricEnabled(enabled)
            emitToast(if (enabled) "تم تفعيل الفتح بالبصمة." else "تم إيقاف الفتح بالبصمة.")
        }
    }

    fun setDueNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDueNotificationsEnabled(enabled)
            val s = uiState.value.settings
            HesabReminderWorker.syncSchedule(
                getApplication(),
                enabled || s.autoDailyBackupEnabled || s.googleDriveBackupEnabled
            )
            emitToast(if (enabled) "تم تفعيل تنبيهات مواعيد السداد." else "تم إيقاف تنبيهات مواعيد السداد.")
        }
    }

    fun setAutoDailyBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoDailyBackupEnabled(enabled)
            val s = uiState.value.settings
            HesabReminderWorker.syncSchedule(
                getApplication(),
                s.dueNotificationsEnabled || enabled || s.googleDriveBackupEnabled
            )
            emitToast(if (enabled) "تم تفعيل النسخ الاحتياطي التلقائي نهاية كل يوم." else "تم إيقاف النسخ التلقائي.")
        }
    }

    fun unlockViaBiometric() {
        if (transient.value.cooldownSecondsLeft > 0) return
        viewModelScope.launch {
            repository.setLockoutUntil(0L)
            transient.update {
                it.copy(
                    isLocked = false,
                    failedPinAttempts = 0,
                    cooldownSecondsLeft = 0,
                    pinError = ""
                )
            }
        }
    }

    fun attemptUnlock(pinInput: String) {
        if (transient.value.cooldownSecondsLeft > 0) return
        val storedPin = uiState.value.settings.pinCode
        val (valid, migrate) = SecurityUtils.verifySecret(pinInput, storedPin, "pin")
        val str = currentStrings()
        if (valid) {
            viewModelScope.launch {
                if (migrate) repository.migratePinHashIfNeeded(pinInput)
                repository.setLockoutUntil(0L)
                transient.update {
                    it.copy(
                        isLocked = false,
                        failedPinAttempts = 0,
                        cooldownSecondsLeft = 0,
                        pinError = ""
                    )
                }
            }
        } else {
            val nextFailed = transient.value.failedPinAttempts + 1
            if (nextFailed >= 5) {
                startCooldown()
            } else {
                transient.update {
                    it.copy(
                        failedPinAttempts = nextFailed,
                        pinError = str.wrongPinAttemptsLeft(5 - nextFailed)
                    )
                }
            }
        }
    }

    private fun startCooldown() {
        val lockoutUntil = System.currentTimeMillis() + 30_000L
        viewModelScope.launch { repository.setLockoutUntil(lockoutUntil) }
        runCooldownLoop(30)
    }

    private fun runCooldownLoop(initialSeconds: Int) {
        cooldownJob?.cancel()
        transient.update {
            it.copy(
                failedPinAttempts = 0,
                cooldownSecondsLeft = initialSeconds,
                pinError = currentStrings().tryAfterSeconds(initialSeconds)
            )
        }
        cooldownJob = viewModelScope.launch {
            var left = initialSeconds
            while (left > 0) {
                delay(1000L)
                left--
                transient.update {
                    it.copy(
                        cooldownSecondsLeft = left,
                        pinError = if (left > 0) currentStrings().tryAfterSeconds(left) else ""
                    )
                }
            }
            repository.setLockoutUntil(0L)
        }
    }

    fun verifyRecoveryAndUnlock(answer: String): Boolean {
        val stored = uiState.value.settings.pinRecoveryAnswer
        val (valid, _) = SecurityUtils.verifySecret(answer.trim().lowercase(), stored, "recovery")
        if (valid) {
            viewModelScope.launch {
                repository.removePinProtection()
                transient.update {
                    it.copy(isLocked = false, pinError = "", failedPinAttempts = 0, cooldownSecondsLeft = 0)
                }
                emitToast("تم إلغاء القفل بنجاح.")
            }
        }
        return valid
    }

    fun resetAppFromLock() {
        viewModelScope.launch {
            repository.clearAllData(keepSettings = false)
            transient.update {
                it.copy(isLocked = false, pinError = "", failedPinAttempts = 0, cooldownSecondsLeft = 0)
            }
            emitToast("تم تصفير التطبيق.")
        }
    }

    fun loadSampleData() {
        val str = currentStrings()
        viewModelScope.launch {
            repository.loadSampleData()
            emitToast(str.toastSampleLoaded)
        }
    }

    fun clearAllData() {
        val str = currentStrings()
        viewModelScope.launch {
            repository.clearAllData(keepSettings = true)
            emitToast(str.toastAllCleared)
        }
    }

    fun notifyMessage(message: String, isError: Boolean = false) {
        emitToast(message, isError)
    }

    private fun emitToast(message: String, isError: Boolean = false) {
        viewModelScope.launch {
            _events.emit(UiEvent.Toast(message, isError))
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
