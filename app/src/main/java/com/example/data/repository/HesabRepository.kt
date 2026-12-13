package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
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
import com.example.data.local.PersonalDebtAgg
import com.example.data.local.PersonalDebtEntity
import com.example.data.local.PersonalDebtPaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ReceiptEntity
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.SettingsStore
import com.example.data.local.ShopEntity
import com.example.data.local.ShopPaymentAgg
import com.example.data.local.ShopPurchaseAgg
import com.example.data.local.ShoppingItemEntity
import com.example.data.local.UnifiedOperationRow
import com.example.data.util.AppStrings
import com.example.data.util.BackupCrypto
import com.example.data.util.BackupEngine
import com.example.data.util.DoubleEntryEngine
import com.example.data.util.DriveBackupFile
import com.example.data.util.DriveUploadResult
import com.example.data.util.FormatUtils
import com.example.data.util.GoogleDriveBackupClient
import com.example.data.util.MediaStorage
import com.example.data.util.ParsedBackupData
import com.example.data.util.SecurityUtils
import com.example.data.util.StatementShareUtils
import com.example.data.util.TrialBalanceReport
import com.example.data.util.stringsForLanguage
import com.example.ui.ExpenseCategoryBreakdown
import com.example.ui.ReportCalculation
import com.example.ui.ReportRow
import com.example.ui.ReportType
import com.example.ui.ShopBalance
import com.example.ui.ShopReportBreakdown
import com.example.ui.ShopStatement
import com.example.ui.StatementRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

sealed interface PrepareRestoreResult {
    data object NeedsPassword : PrepareRestoreResult
    data class Ready(val data: ParsedBackupData) : PrepareRestoreResult
}

class HesabRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val shopDao = db.shopDao()
    private val purchaseDao = db.purchaseDao()
    private val paymentDao = db.paymentDao()
    private val expenseDao = db.expenseDao()
    private val shoppingListDao = db.shoppingListDao()
    private val receiptDao = db.receiptDao()
    private val backupFolderDao = db.backupFolderDao()
    private val recurringExpenseDao = db.recurringExpenseDao()
    private val categoryBudgetDao = db.categoryBudgetDao()
    private val personalDebtDao = db.personalDebtDao()
    private val personalDebtPaymentDao = db.personalDebtPaymentDao()

    val settingsStore = SettingsStore(context)
    val mediaStorage = MediaStorage(context)
    val backupEngine = BackupEngine(context, mediaStorage)

    // Small reference tables observed directly
    val shopsFlow: Flow<List<ShopEntity>> = shopDao.observeAll()
    val shoppingListFlow: Flow<List<ShoppingItemEntity>> = shoppingListDao.observeAll()
    val recurringExpensesFlow: Flow<List<RecurringExpenseEntity>> = recurringExpenseDao.observeAll()
    val categoryBudgetsFlow: Flow<List<CategoryBudgetEntity>> = categoryBudgetDao.observeAll()
    val personalDebtsFlow: Flow<List<PersonalDebtEntity>> = personalDebtDao.observeAll()
    val personalDebtPaymentsFlow: Flow<List<PersonalDebtPaymentEntity>> = personalDebtPaymentDao.observeAll()
    val personalDebtAggFlow: Flow<List<PersonalDebtAgg>> = personalDebtPaymentDao.observeAggregates()
    val backupsFlow: Flow<List<BackupRecordEntity>> = backupFolderDao.observeAll()
    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow

    // SQL aggregate & bounded flows for unbounded transaction tables
    val purchaseTotalsFlow: Flow<GlobalPurchaseTotals> = purchaseDao.observeGlobalTotals()
    val paymentTotalsFlow: Flow<GlobalPaymentTotals> = paymentDao.observeGlobalTotals()
    val expenseTotalsFlow: Flow<GlobalExpenseTotals> = expenseDao.observeGlobalTotals()
    val shopPurchaseAggFlow: Flow<List<ShopPurchaseAgg>> = purchaseDao.observeShopAggregates()
    val shopPaymentAggFlow: Flow<List<ShopPaymentAgg>> = paymentDao.observeShopAggregates()

    fun recentPurchasesFlow(limit: Int = 8): Flow<List<PurchaseEntity>> = purchaseDao.observeRecent(limit)
    fun recentPaymentsFlow(limit: Int = 8): Flow<List<PaymentEntity>> = paymentDao.observeRecent(limit)
    fun recentExpensesFlow(limit: Int = 8): Flow<List<ExpenseEntity>> = expenseDao.observeRecent(limit)

    fun observeShopPurchases(shopId: String, limit: Int = 250): Flow<List<PurchaseEntity>> =
        if (shopId.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList()) else purchaseDao.observeByShop(shopId, limit)

    fun observeShopPayments(shopId: String, limit: Int = 250): Flow<List<PaymentEntity>> =
        if (shopId.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList()) else paymentDao.observeByShop(shopId, limit)

    suspend fun getPurchaseById(id: String): PurchaseEntity? = purchaseDao.getById(id)
    suspend fun getPaymentById(id: String): PaymentEntity? = paymentDao.getById(id)
    suspend fun getExpenseById(id: String): ExpenseEntity? = expenseDao.getById(id)

    fun monthPurchaseTotalFlow(monthPrefix: String): Flow<Double> = purchaseDao.observeMonthTotal(monthPrefix)
    fun monthExpenseTotalFlow(monthPrefix: String): Flow<Double> = expenseDao.observeMonthTotal(monthPrefix)
    fun monthExpenseByCategoryFlow(monthPrefix: String): Flow<List<CategorySumTuple>> =
        expenseDao.observeCategorySumsForMonth(monthPrefix)

    fun purchaseMonthlySumsFlow(minDate: String): Flow<List<MonthSumTuple>> = purchaseDao.observeMonthlySums(minDate)
    fun paymentMonthlySumsFlow(minDate: String): Flow<List<MonthSumTuple>> = paymentDao.observeMonthlySums(minDate)
    fun expenseMonthlySumsFlow(minDate: String): Flow<List<MonthSumTuple>> = expenseDao.observeMonthlySums(minDate)

    // SQL-filtered & paginated queries for smooth unbounded logs
    fun observeFilteredPurchases(
        query: String,
        creditOnly: Boolean,
        withReceiptOnly: Boolean,
        fromDate: String,
        toDate: String,
        shopId: String,
        limit: Int
    ): Flow<List<PurchaseEntity>> = purchaseDao.observeFiltered(
        query = query.trim(),
        creditOnly = if (creditOnly) 1 else 0,
        withReceiptOnly = if (withReceiptOnly) 1 else 0,
        fromDate = fromDate,
        toDate = toDate,
        shopId = shopId,
        limit = limit
    )

    fun observeFilteredPurchasesSummary(
        query: String,
        creditOnly: Boolean,
        withReceiptOnly: Boolean,
        fromDate: String,
        toDate: String,
        shopId: String
    ): Flow<FilteredSummary> = purchaseDao.observeFilteredSummary(
        query = query.trim(),
        creditOnly = if (creditOnly) 1 else 0,
        withReceiptOnly = if (withReceiptOnly) 1 else 0,
        fromDate = fromDate,
        toDate = toDate,
        shopId = shopId
    )

    fun observeAllOperations(
        query: String,
        fromDate: String,
        toDate: String,
        limit: Int
    ): Flow<List<UnifiedOperationRow>> = purchaseDao.observeAllOperations(
        query = query.trim(),
        fromDate = fromDate,
        toDate = toDate,
        limit = limit
    )

    fun observeAllOperationsCount(
        query: String,
        fromDate: String,
        toDate: String
    ): Flow<Int> = purchaseDao.observeAllOperationsCount(
        query = query.trim(),
        fromDate = fromDate,
        toDate = toDate
    )

    fun observeFilteredPayments(
        query: String,
        withReceiptOnly: Boolean,
        fromDate: String,
        toDate: String,
        limit: Int
    ): Flow<List<PaymentEntity>> = paymentDao.observeFiltered(
        query = query.trim(),
        withReceiptOnly = if (withReceiptOnly) 1 else 0,
        fromDate = fromDate,
        toDate = toDate,
        limit = limit
    )

    fun observeFilteredPaymentsSummary(
        query: String,
        withReceiptOnly: Boolean,
        fromDate: String,
        toDate: String
    ): Flow<FilteredSummary> = paymentDao.observeFilteredSummary(
        query = query.trim(),
        withReceiptOnly = if (withReceiptOnly) 1 else 0,
        fromDate = fromDate,
        toDate = toDate
    )

    fun observeFilteredExpenses(
        query: String,
        withReceiptOnly: Boolean,
        fromDate: String,
        toDate: String,
        category: String,
        limit: Int
    ): Flow<List<ExpenseEntity>> = expenseDao.observeFiltered(
        query = query.trim(),
        withReceiptOnly = if (withReceiptOnly) 1 else 0,
        fromDate = fromDate,
        toDate = toDate,
        category = category,
        limit = limit
    )

    fun observeFilteredExpensesSummary(
        query: String,
        withReceiptOnly: Boolean,
        fromDate: String,
        toDate: String,
        category: String
    ): Flow<FilteredSummary> = expenseDao.observeFilteredSummary(
        query = query.trim(),
        withReceiptOnly = if (withReceiptOnly) 1 else 0,
        fromDate = fromDate,
        toDate = toDate,
        category = category
    )

    suspend fun getRecentShopPurchasesAndPayments(
        shopId: String,
        limit: Int = 3
    ): Pair<List<PurchaseEntity>, List<PaymentEntity>> = withContext(Dispatchers.IO) {
        val pur = purchaseDao.getReportRows("", "", shopId, limit, 0)
        val pay = paymentDao.getReportRows("", "", shopId, limit, 0)
        pur to pay
    }

    suspend fun calculateReportFromDb(
        reportType: ReportType,
        from: String,
        to: String,
        shopId: String,
        expenseCategory: String,
        debtDirection: String = "ALL",
        shopMap: Map<String, ShopBalance>,
        str: AppStrings,
        rowsLimit: Int = 100,
        statementLimit: Int = 100
    ): ReportCalculation = withContext(Dispatchers.IO) {
        if (reportType == ReportType.PERSONAL_DEBTS) {
            val allDebts = personalDebtDao.getReportDebts(from, to, debtDirection)
            val allPayments = personalDebtPaymentDao.getAllOnce().groupBy { it.debtId }
            var owedByMeTotal = 0.0
            var owedByMePaid = 0.0
            var owedByMeRem = 0.0
            var owedToMeTotal = 0.0
            var owedToMeCollected = 0.0
            var owedToMeRem = 0.0

            val debtRows = allDebts.take(rowsLimit).map { d ->
                val debtPayments = (allPayments[d.id] ?: emptyList())
                    .sortedWith(compareBy({ it.date }, { it.createdAt }))
                val paidSum = FormatUtils.roundMoney(debtPayments.sumOf { it.amount })
                val rem = FormatUtils.roundMoney(d.amount - paidSum)
                val isOwedToMe = d.direction == DebtDirection.OWED_TO_ME
                val dirLabel = if (isOwedToMe) str.debtOwedToMe else str.debtOwedByMe
                val remText = if (rem < -0.009) {
                    "${FormatUtils.formatInputNumber(abs(rem))} (${str.overpaymentCreditLabel})"
                } else {
                    FormatUtils.formatInputNumber(rem)
                }
                val detail = "${d.category} · ${str.totalPaidLabel}: ${FormatUtils.formatInputNumber(paidSum)} · ${str.remainingLabel}: $remText"
                val movements = debtPayments.map { p ->
                    StatementShareUtils.DebtMovementDetail(
                        date = p.date,
                        movementTypeLabel = if (isOwedToMe) str.debtMovementReceiveLabel else str.debtMovementPayLabel,
                        amount = p.amount,
                        note = p.note,
                        hasDocument = !p.receiptId.isNullOrBlank(),
                        isReceipt = isOwedToMe
                    )
                }
                ReportRow(
                    date = d.date,
                    createdAt = d.createdAt,
                    type = dirLabel,
                    label = d.personName + if (d.notes.isNotBlank()) " — ${d.notes}" else "",
                    detail = detail,
                    amount = d.amount,
                    receiptId = d.receiptId,
                    paidAmount = paidSum,
                    creditAmount = rem,
                    isPositive = isOwedToMe,
                    movements = movements
                )
            }
            allDebts.forEach { d ->
                val paidSum = FormatUtils.roundMoney((allPayments[d.id] ?: emptyList()).sumOf { it.amount })
                val rem = FormatUtils.roundMoney(d.amount - paidSum)
                if (d.direction == DebtDirection.OWED_TO_ME) {
                    owedToMeTotal += d.amount
                    owedToMeCollected += paidSum
                    owedToMeRem += rem
                } else {
                    owedByMeTotal += d.amount
                    owedByMePaid += paidSum
                    owedByMeRem += rem
                }
            }
            val netPersonalPosition = FormatUtils.roundMoney(owedByMeRem - owedToMeRem)
            return@withContext ReportCalculation(
                reportType = ReportType.PERSONAL_DEBTS,
                from = from,
                to = to,
                selectedShopName = "",
                selectedExpenseCategory = "",
                totalPurchases = 0.0,
                totalPaidAtPurchase = 0.0,
                totalCreditFromPurchases = 0.0,
                totalPayments = 0.0,
                totalExpenses = 0.0,
                netDebtChange = 0.0,
                rows = debtRows,
                expenseBreakdown = emptyList(),
                shopBreakdown = emptyList(),
                statement = null,
                totalRowsCount = allDebts.size,
                currentLedgerBalance = netPersonalPosition,
                personalOwedByMeTotal = FormatUtils.roundMoney(owedByMeTotal),
                personalOwedByMePaid = FormatUtils.roundMoney(owedByMePaid),
                personalOwedByMeRemaining = FormatUtils.roundMoney(owedByMeRem),
                personalOwedToMeTotal = FormatUtils.roundMoney(owedToMeTotal),
                personalOwedToMeCollected = FormatUtils.roundMoney(owedToMeCollected),
                personalOwedToMeRemaining = FormatUtils.roundMoney(owedToMeRem),
                personalDebtsCount = allDebts.size,
                selectedDebtDirection = debtDirection
            )
        }

        val includePur = reportType == ReportType.ALL || reportType == ReportType.PURCHASES
        val includePay = reportType == ReportType.ALL || reportType == ReportType.PAYMENTS
        val includeExp = reportType == ReportType.ALL || reportType == ReportType.EXPENSES
        val expAllowed = includeExp && (reportType == ReportType.EXPENSES || shopId.isBlank())
        val effectiveExpCategory = if (reportType == ReportType.EXPENSES) expenseCategory else ""

        val purTotals = if (includePur) {
            purchaseDao.getReportTotals(from, to, shopId)
        } else GlobalPurchaseTotals(0, 0.0, 0.0, 0.0)

        val payTotals = if (includePay) {
            paymentDao.getReportTotals(from, to, shopId)
        } else GlobalPaymentTotals(0, 0.0)

        val maxPayment = if (reportType == ReportType.PAYMENTS && payTotals.count > 0) {
            paymentDao.getReportMaxAmount(from, to, shopId)
        } else 0.0

        val expTotals = if (expAllowed) {
            expenseDao.getReportTotals(from, to, effectiveExpCategory)
        } else GlobalExpenseTotals(0, 0.0)

        val tp = FormatUtils.roundMoney(purTotals.totalAmount)
        val tPaidAtPur = FormatUtils.roundMoney(purTotals.totalPaid)
        val tCreditPur = FormatUtils.roundMoney(purTotals.totalCredit)
        val tpay = FormatUtils.roundMoney(payTotals.totalAmount)
        val texp = FormatUtils.roundMoney(expTotals.totalAmount)
        val net = FormatUtils.roundMoney((purTotals.totalAmount - purTotals.totalPaid) - payTotals.totalAmount)

        val totalRowsCount = purTotals.count + payTotals.count + expTotals.count

        val sectionPurchaseRows: List<ReportRow> = if (reportType == ReportType.ALL && includePur) {
            purchaseDao.getReportRows(from, to, shopId, rowsLimit, 0).map { p ->
                val rem = FormatUtils.roundMoney(p.amount - p.paid)
                val detail = "${str.cashWord}: ${FormatUtils.formatInputNumber(p.paid)} · ${str.creditWord}: ${FormatUtils.formatInputNumber(rem)}"
                ReportRow(
                    date = p.date,
                    createdAt = p.createdAt,
                    type = str.purchasesWord,
                    label = "${shopMap[p.shopId]?.shop?.name ?: str.deletedShop} — ${p.description}",
                    detail = detail,
                    amount = p.amount,
                    receiptId = p.receiptId,
                    paidAmount = FormatUtils.roundMoney(p.paid),
                    creditAmount = rem
                )
            }
        } else emptyList()

        val sectionPaymentRows: List<ReportRow> = if (reportType == ReportType.ALL && includePay) {
            paymentDao.getReportRows(from, to, shopId, rowsLimit, 0).map { p ->
                val noteSuffix = if (p.note.isNotBlank()) " — ${p.note}" else ""
                ReportRow(
                    date = p.date,
                    createdAt = p.createdAt,
                    type = str.paymentsWord,
                    label = "${shopMap[p.shopId]?.shop?.name ?: str.deletedShop}$noteSuffix",
                    detail = p.note.ifBlank { str.tabPayments },
                    amount = p.amount,
                    receiptId = p.receiptId
                )
            }
        } else emptyList()

        val sectionExpenseRows: List<ReportRow> = if (reportType == ReportType.ALL && expAllowed) {
            expenseDao.getReportRows(from, to, effectiveExpCategory, rowsLimit, 0).map { e ->
                ReportRow(
                    date = e.date,
                    createdAt = e.createdAt,
                    type = "${str.expensesWord} (${e.category})",
                    label = e.description,
                    detail = e.category,
                    amount = e.amount,
                    receiptId = e.receiptId
                )
            }
        } else emptyList()

        val rows: List<ReportRow> = when (reportType) {
            ReportType.PURCHASES -> {
                purchaseDao.getReportRows(from, to, shopId, rowsLimit, 0).map { p ->
                    val rem = FormatUtils.roundMoney(p.amount - p.paid)
                    val detail = "${str.cashWord}: ${FormatUtils.formatInputNumber(p.paid)} · ${str.creditWord}: ${FormatUtils.formatInputNumber(rem)}"
                    ReportRow(
                        date = p.date,
                        createdAt = p.createdAt,
                        type = str.purchasesWord,
                        label = "${shopMap[p.shopId]?.shop?.name ?: str.deletedShop} — ${p.description}",
                        detail = detail,
                        amount = p.amount,
                        receiptId = p.receiptId,
                        paidAmount = FormatUtils.roundMoney(p.paid),
                        creditAmount = rem
                    )
                }
            }
            ReportType.PAYMENTS -> {
                paymentDao.getReportRows(from, to, shopId, rowsLimit, 0).map { p ->
                    val noteSuffix = if (p.note.isNotBlank()) " — ${p.note}" else ""
                    ReportRow(
                        date = p.date,
                        createdAt = p.createdAt,
                        type = str.paymentsWord,
                        label = "${shopMap[p.shopId]?.shop?.name ?: str.deletedShop}$noteSuffix",
                        detail = p.note.ifBlank { str.tabPayments },
                        amount = p.amount,
                        receiptId = p.receiptId
                    )
                }
            }
            ReportType.EXPENSES -> {
                expenseDao.getReportRows(from, to, effectiveExpCategory, rowsLimit, 0).map { e ->
                    ReportRow(
                        date = e.date,
                        createdAt = e.createdAt,
                        type = "${str.expensesWord} (${e.category})",
                        label = e.description,
                        detail = e.category,
                        amount = e.amount,
                        receiptId = e.receiptId
                    )
                }
            }
            ReportType.ALL -> {
                purchaseDao.getReportAllRows(from, to, shopId, rowsLimit, 0).map { r ->
                    when (r.kind) {
                        "PUR" -> {
                            val rem = FormatUtils.roundMoney(r.amount - r.paid)
                            val detail = "${str.cashWord}: ${FormatUtils.formatInputNumber(r.paid)} · ${str.creditWord}: ${FormatUtils.formatInputNumber(rem)}"
                            ReportRow(
                                date = r.date,
                                createdAt = r.createdAt,
                                type = str.purchasesWord,
                                label = "${shopMap[r.shopId]?.shop?.name ?: str.deletedShop} — ${r.title}",
                                detail = detail,
                                amount = r.amount,
                                receiptId = r.receiptId,
                                paidAmount = FormatUtils.roundMoney(r.paid),
                                creditAmount = rem
                            )
                        }
                        "PAY" -> {
                            val noteSuffix = if (r.title.isNotBlank()) " — ${r.title}" else ""
                            ReportRow(
                                date = r.date,
                                createdAt = r.createdAt,
                                type = str.paymentsWord,
                                label = "${shopMap[r.shopId]?.shop?.name ?: str.deletedShop}$noteSuffix",
                                detail = r.title.ifBlank { str.tabPayments },
                                amount = r.amount,
                                receiptId = r.receiptId
                            )
                        }
                        else -> {
                            ReportRow(
                                date = r.date,
                                createdAt = r.createdAt,
                                type = "${str.expensesWord} (${r.category})",
                                label = r.title,
                                detail = r.category,
                                amount = r.amount,
                                receiptId = r.receiptId
                            )
                        }
                    }
                }
            }
            ReportType.PERSONAL_DEBTS -> emptyList()
        }

        val breakdown = if (expAllowed && texp > 0.0) {
            expenseDao.getReportCategoryBreakdown(from, to, effectiveExpCategory).map { tuple ->
                val tot = FormatUtils.roundMoney(tuple.total)
                ExpenseCategoryBreakdown(
                    category = tuple.category,
                    total = tot,
                    percent = if (texp > 0.0) ((tot / texp) * 100.0).roundToInt() else 0
                )
            }
        } else emptyList()

        val shopBreakdown = when (reportType) {
            ReportType.PAYMENTS -> {
                if (tpay > 0.0) {
                    paymentDao.getReportShopBreakdown(from, to, shopId).map { agg ->
                        val tot = FormatUtils.roundMoney(agg.totalAmount)
                        ShopReportBreakdown(
                            shopName = shopMap[agg.shopId]?.shop?.name ?: str.deletedShop,
                            count = agg.count,
                            total = tot,
                            paid = tot,
                            credit = 0.0,
                            percent = ((tot / tpay) * 100.0).roundToInt()
                        )
                    }
                } else emptyList()
            }
            ReportType.PURCHASES, ReportType.ALL -> {
                if (tp > 0.0) {
                    purchaseDao.getReportShopBreakdown(from, to, shopId).map { agg ->
                        val tot = FormatUtils.roundMoney(agg.totalAmount)
                        ShopReportBreakdown(
                            shopName = shopMap[agg.shopId]?.shop?.name ?: str.deletedShop,
                            count = agg.count,
                            total = tot,
                            paid = FormatUtils.roundMoney(agg.totalPaid),
                            credit = FormatUtils.roundMoney(agg.totalCredit),
                            percent = ((tot / tp) * 100.0).roundToInt()
                        )
                    }
                } else emptyList()
            }
            ReportType.EXPENSES, ReportType.PERSONAL_DEBTS -> emptyList()
        }

        val statement = if (reportType == ReportType.ALL && shopId.isNotBlank() && shopMap.containsKey(shopId)) {
            val sb = shopMap.getValue(shopId)
            val creditBefore = if (from.isNotBlank()) purchaseDao.getShopCreditBeforeDate(shopId, from) else 0.0
            val paidBefore = if (from.isNotBlank()) paymentDao.getShopPaidBeforeDate(shopId, from) else 0.0
            val openPeriod = FormatUtils.roundMoney(sb.shop.openingBalance + creditBefore - paidBefore)

            val stmtSqlRows = purchaseDao.getShopStatementRowsAsc(shopId, from, to, statementLimit, 0)
            var running = openPeriod
            val stmtRows = stmtSqlRows.map { r ->
                val debit: Double
                val credit: Double
                val title: String
                if (r.kind == "PUR") {
                    val addDebt = FormatUtils.roundMoney(r.amount - r.paid)
                    debit = if (addDebt > 0) addDebt else 0.0
                    credit = if (addDebt < 0) abs(addDebt) else 0.0
                    title = "${str.quickPurchase}: ${r.title}"
                } else {
                    debit = 0.0
                    credit = r.amount
                    title = str.quickPay + if (r.title.isNotBlank()) ": ${r.title}" else ""
                }
                running = FormatUtils.roundMoney(running + debit - credit)
                StatementRow(
                    date = r.date,
                    title = title,
                    debit = debit,
                    credit = credit,
                    balance = running,
                    receiptId = r.receiptId
                )
            }
            ShopStatement(
                shopBalance = sb,
                openingForPeriod = openPeriod,
                rows = stmtRows,
                totalRowsCount = purTotals.count + payTotals.count
            )
        } else null

        val selectedShopName = if (reportType != ReportType.EXPENSES && shopId.isNotBlank()) {
            shopMap[shopId]?.shop?.name ?: ""
        } else ""
        val selectedExpCat = if (reportType == ReportType.EXPENSES) expenseCategory else ""
        val currentLedgerBal = when {
            reportType == ReportType.EXPENSES -> texp
            shopId.isNotBlank() && shopMap.containsKey(shopId) -> FormatUtils.roundMoney(shopMap.getValue(shopId).balance)
            else -> FormatUtils.roundMoney(shopMap.values.sumOf { it.balance })
        }

        ReportCalculation(
            reportType = reportType,
            from = from,
            to = to,
            selectedShopName = selectedShopName,
            selectedExpenseCategory = selectedExpCat,
            totalPurchases = tp,
            totalPaidAtPurchase = tPaidAtPur,
            totalCreditFromPurchases = tCreditPur,
            totalPayments = tpay,
            totalExpenses = texp,
            netDebtChange = net,
            purchaseCount = purTotals.count,
            paymentCount = payTotals.count,
            expenseCount = expTotals.count,
            rows = rows,
            purchaseRows = if (reportType == ReportType.PURCHASES) rows else sectionPurchaseRows,
            paymentRows = if (reportType == ReportType.PAYMENTS) rows else sectionPaymentRows,
            expenseRows = if (reportType == ReportType.EXPENSES) rows else sectionExpenseRows,
            expenseBreakdown = breakdown,
            shopBreakdown = shopBreakdown,
            statement = statement,
            totalRowsCount = totalRowsCount,
            maxPaymentAmount = FormatUtils.roundMoney(maxPayment),
            currentLedgerBalance = currentLedgerBal
        )
    }

    suspend fun streamReportCsvToFile(
        reportType: ReportType,
        from: String,
        to: String,
        shopId: String,
        expenseCategory: String,
        shopNameMap: Map<String, String>,
        str: AppStrings
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val fileName = SecurityUtils.sanitizeSafeFileName(
            "hesab-albayt-${reportType.fileSlug}-${FormatUtils.todayISO()}.csv",
            "report.csv"
        )
        val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)
        val batchSize = 500
        val effectiveExpCategory = if (reportType == ReportType.EXPENSES) expenseCategory else ""

        BufferedWriter(OutputStreamWriter(FileOutputStream(outFile), Charsets.UTF_8), 65536).use { bw ->
            bw.write("\uFEFF")
            val header = listOf(
                str.dateLabel,
                str.navTransactions,
                str.notesLabel,
                str.categoryLabel,
                str.amountRequired.trimEnd(' ', '*')
            ).joinToString(",") { FormatUtils.csvCell(it) }
            bw.write(header)
            bw.newLine()

            var offset = 0
            while (true) {
                val lines: List<String> = when (reportType) {
                    ReportType.PURCHASES -> {
                        purchaseDao.getReportRows(from, to, shopId, batchSize, offset).map { p ->
                            val rem = FormatUtils.roundMoney(p.amount - p.paid)
                            val detail = "${str.cashWord}: ${FormatUtils.formatInputNumber(p.paid)} · ${str.creditWord}: ${FormatUtils.formatInputNumber(rem)}"
                            val label = "${shopNameMap[p.shopId] ?: str.deletedShop} — ${p.description}"
                            listOf(p.date, str.purchasesWord, label, detail, p.amount)
                                .joinToString(",") { FormatUtils.csvCell(it) }
                        }
                    }
                    ReportType.PAYMENTS -> {
                        paymentDao.getReportRows(from, to, shopId, batchSize, offset).map { p ->
                            val noteSuffix = if (p.note.isNotBlank()) " — ${p.note}" else ""
                            val label = "${shopNameMap[p.shopId] ?: str.deletedShop}$noteSuffix"
                            val detail = p.note.ifBlank { str.tabPayments }
                            listOf(p.date, str.paymentsWord, label, detail, p.amount)
                                .joinToString(",") { FormatUtils.csvCell(it) }
                        }
                    }
                    ReportType.EXPENSES -> {
                        expenseDao.getReportRows(from, to, effectiveExpCategory, batchSize, offset).map { e ->
                            listOf(e.date, "${str.expensesWord} (${e.category})", e.description, e.category, e.amount)
                                .joinToString(",") { FormatUtils.csvCell(it) }
                        }
                    }
                    ReportType.ALL -> {
                        purchaseDao.getReportAllRows(from, to, shopId, batchSize, offset).map { r ->
                            when (r.kind) {
                                "PUR" -> {
                                    val rem = FormatUtils.roundMoney(r.amount - r.paid)
                                    val detail = "${str.cashWord}: ${FormatUtils.formatInputNumber(r.paid)} · ${str.creditWord}: ${FormatUtils.formatInputNumber(rem)}"
                                    val label = "${shopNameMap[r.shopId] ?: str.deletedShop} — ${r.title}"
                                    listOf(r.date, str.purchasesWord, label, detail, r.amount)
                                }
                                "PAY" -> {
                                    val noteSuffix = if (r.title.isNotBlank()) " — ${r.title}" else ""
                                    val label = "${shopNameMap[r.shopId] ?: str.deletedShop}$noteSuffix"
                                    val detail = r.title.ifBlank { str.tabPayments }
                                    listOf(r.date, str.paymentsWord, label, detail, r.amount)
                                }
                                else -> listOf(
                                    r.date,
                                    "${str.expensesWord} (${r.category})",
                                    r.title,
                                    r.category,
                                    r.amount
                                )
                            }.joinToString(",") { FormatUtils.csvCell(it) }
                        }
                    }
                    ReportType.PERSONAL_DEBTS -> {
                        if (offset > 0) emptyList()
                        else {
                            val allDebts = personalDebtDao.getReportDebts(from, to, "ALL")
                            val allPays = personalDebtPaymentDao.getAllOnce().groupBy { it.debtId }
                            allDebts.flatMap { d ->
                                val isOwedToMe = d.direction == DebtDirection.OWED_TO_ME
                                val dirLabel = if (isOwedToMe) str.debtOwedToMe else str.debtOwedByMe
                                val debtPays = (allPays[d.id] ?: emptyList())
                                    .sortedWith(compareBy({ it.date }, { it.createdAt }))
                                val paidSum = FormatUtils.roundMoney(debtPays.sumOf { it.amount })
                                val rem = FormatUtils.roundMoney(d.amount - paidSum)
                                val noteInfo = "${d.personName} (${str.remainingLabel}: ${FormatUtils.formatInputNumber(rem)})"
                                val mainRow = listOf(d.date, dirLabel, noteInfo, d.category, d.amount)
                                    .joinToString(",") { FormatUtils.csvCell(it) }
                                val moveLabel = if (isOwedToMe) str.debtMovementReceiveLabel else str.debtMovementPayLabel
                                val moveRows = debtPays.map { p ->
                                    listOf(
                                        p.date,
                                        "↳ $moveLabel",
                                        "${d.personName}${if (p.note.isNotBlank()) " — ${p.note}" else ""}",
                                        d.category,
                                        p.amount
                                    ).joinToString(",") { FormatUtils.csvCell(it) }
                                }
                                listOf(mainRow) + moveRows
                            }
                        }
                    }
                }
                if (lines.isEmpty()) break
                lines.forEach { line ->
                    bw.write(line)
                    bw.newLine()
                }
                if (lines.size < batchSize) break
                offset += lines.size
            }
        }
        outFile
    }

    suspend fun streamStatementCsvToFile(
        shopBalance: ShopBalance,
        from: String,
        to: String,
        str: AppStrings
    ): File = withContext(Dispatchers.IO) {
        val shopId = shopBalance.shop.id
        val creditBefore = if (from.isNotBlank()) purchaseDao.getShopCreditBeforeDate(shopId, from) else 0.0
        val paidBefore = if (from.isNotBlank()) paymentDao.getShopPaidBeforeDate(shopId, from) else 0.0
        var running = FormatUtils.roundMoney(shopBalance.shop.openingBalance + creditBefore - paidBefore)

        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val safeShopName = SecurityUtils.sanitizeSafeFileName(shopBalance.shop.name, "shop")
        val fileName = SecurityUtils.sanitizeSafeFileName(
            "statement-$safeShopName-${FormatUtils.todayISO()}.csv",
            "statement.csv"
        )
        val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)
        val batchSize = 500

        BufferedWriter(OutputStreamWriter(FileOutputStream(outFile), Charsets.UTF_8), 65536).use { bw ->
            bw.write("\uFEFF")
            val header = listOf(
                str.dateLabel,
                str.notesLabel,
                "${str.creditWord} (+)",
                "${str.paymentsWord} (-)",
                str.openingBalanceLabel
            ).joinToString(",") { FormatUtils.csvCell(it) }
            bw.write(header)
            bw.newLine()

            val openRow = listOf(from.ifBlank { "-" }, str.openingBalanceLabel, 0, 0, running)
                .joinToString(",") { FormatUtils.csvCell(it) }
            bw.write(openRow)
            bw.newLine()

            var offset = 0
            while (true) {
                val batch = purchaseDao.getShopStatementRowsAsc(shopId, from, to, batchSize, offset)
                if (batch.isEmpty()) break
                batch.forEach { r ->
                    val debit: Double
                    val credit: Double
                    val title: String
                    if (r.kind == "PUR") {
                        val addDebt = FormatUtils.roundMoney(r.amount - r.paid)
                        debit = if (addDebt > 0) addDebt else 0.0
                        credit = if (addDebt < 0) abs(addDebt) else 0.0
                        title = "${str.quickPurchase}: ${r.title}"
                    } else {
                        debit = 0.0
                        credit = r.amount
                        title = str.quickPay + if (r.title.isNotBlank()) ": ${r.title}" else ""
                    }
                    running = FormatUtils.roundMoney(running + debit - credit)
                    val csvLine = listOf(r.date, title, debit, credit, running)
                        .joinToString(",") { FormatUtils.csvCell(it) }
                    bw.write(csvLine)
                    bw.newLine()
                }
                if (batch.size < batchSize) break
                offset += batch.size
            }
        }
        outFile
    }

    suspend fun saveShop(shop: ShopEntity) {
        shopDao.upsert(shop)
    }

    suspend fun deleteShopAndRecords(shopId: String) {
        val receiptIds = mutableListOf<String>()
        db.withTransaction {
            receiptIds.addAll(purchaseDao.getReceiptIdsByShopId(shopId))
            receiptIds.addAll(paymentDao.getReceiptIdsByShopId(shopId))
            purchaseDao.deleteByShopId(shopId)
            paymentDao.deleteByShopId(shopId)
            shopDao.deleteById(shopId)
        }
        receiptIds.distinct().forEach { deleteReceiptById(it) }
    }

    suspend fun savePurchase(
        purchase: PurchaseEntity,
        draftImageFile: File?,
        draftFileName: String?,
        removeExistingReceipt: Boolean = false
    ) {
        var finalReceiptId = purchase.receiptId
        if (removeExistingReceipt && finalReceiptId != null) {
            deleteReceiptById(finalReceiptId)
            finalReceiptId = null
        }
        if (draftImageFile != null && draftImageFile.exists()) {
            if (finalReceiptId != null) deleteReceiptById(finalReceiptId)
            val rcptId = SecurityUtils.uid("rcpt")
            val dest = mediaStorage.persistReceiptFile(draftImageFile, rcptId)
            receiptDao.upsert(
                ReceiptEntity(
                    id = rcptId,
                    filePath = dest.absolutePath,
                    fileName = SecurityUtils.sanitizeSafeFileName(
                        draftFileName ?: "سند-${FormatUtils.todayISO()}.jpg",
                        "سند.jpg"
                    ),
                    createdAt = FormatUtils.nowISO()
                )
            )
            finalReceiptId = rcptId
        }
        purchaseDao.upsert(purchase.copy(receiptId = finalReceiptId))
    }

    suspend fun deletePurchase(purchase: PurchaseEntity) {
        db.withTransaction {
            purchaseDao.deleteById(purchase.id)
        }
        purchase.receiptId?.let { deleteReceiptById(it) }
    }

    suspend fun savePayment(
        payment: PaymentEntity,
        draftImageFile: File?,
        draftFileName: String?,
        removeExistingReceipt: Boolean = false
    ) {
        var finalReceiptId = payment.receiptId
        if (removeExistingReceipt && finalReceiptId != null) {
            deleteReceiptById(finalReceiptId)
            finalReceiptId = null
        }
        if (draftImageFile != null && draftImageFile.exists()) {
            if (finalReceiptId != null) deleteReceiptById(finalReceiptId)
            val rcptId = SecurityUtils.uid("rcpt")
            val dest = mediaStorage.persistReceiptFile(draftImageFile, rcptId)
            receiptDao.upsert(
                ReceiptEntity(
                    id = rcptId,
                    filePath = dest.absolutePath,
                    fileName = SecurityUtils.sanitizeSafeFileName(
                        draftFileName ?: "سند-${FormatUtils.todayISO()}.jpg",
                        "سند.jpg"
                    ),
                    createdAt = FormatUtils.nowISO()
                )
            )
            finalReceiptId = rcptId
        }
        paymentDao.upsert(payment.copy(receiptId = finalReceiptId))
    }

    suspend fun deletePayment(payment: PaymentEntity) {
        db.withTransaction {
            paymentDao.deleteById(payment.id)
        }
        payment.receiptId?.let { deleteReceiptById(it) }
    }

    suspend fun saveExpense(
        expense: ExpenseEntity,
        draftImageFile: File?,
        draftFileName: String?,
        removeExistingReceipt: Boolean = false
    ) {
        var finalReceiptId = expense.receiptId
        if (removeExistingReceipt && finalReceiptId != null) {
            deleteReceiptById(finalReceiptId)
            finalReceiptId = null
        }
        if (draftImageFile != null && draftImageFile.exists()) {
            if (finalReceiptId != null) deleteReceiptById(finalReceiptId)
            val rcptId = SecurityUtils.uid("rcpt")
            val dest = mediaStorage.persistReceiptFile(draftImageFile, rcptId)
            receiptDao.upsert(
                ReceiptEntity(
                    id = rcptId,
                    filePath = dest.absolutePath,
                    fileName = SecurityUtils.sanitizeSafeFileName(
                        draftFileName ?: "سند-${FormatUtils.todayISO()}.jpg",
                        "سند.jpg"
                    ),
                    createdAt = FormatUtils.nowISO()
                )
            )
            finalReceiptId = rcptId
        }
        expenseDao.upsert(expense.copy(receiptId = finalReceiptId))
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        db.withTransaction {
            expenseDao.deleteById(expense.id)
        }
        expense.receiptId?.let { deleteReceiptById(it) }
    }

    suspend fun savePersonalDebt(
        debt: PersonalDebtEntity,
        draftImageFile: File?,
        draftFileName: String?,
        removeExistingReceipt: Boolean = false
    ) {
        var finalReceiptId = debt.receiptId
        if (removeExistingReceipt && finalReceiptId != null) {
            deleteReceiptById(finalReceiptId)
            finalReceiptId = null
        }
        if (draftImageFile != null && draftImageFile.exists()) {
            if (finalReceiptId != null) deleteReceiptById(finalReceiptId)
            val rcptId = SecurityUtils.uid("rcpt")
            val dest = mediaStorage.persistReceiptFile(draftImageFile, rcptId)
            receiptDao.upsert(
                ReceiptEntity(
                    id = rcptId,
                    filePath = dest.absolutePath,
                    fileName = SecurityUtils.sanitizeSafeFileName(
                        draftFileName ?: "مستند-${FormatUtils.todayISO()}.jpg",
                        "مستند.jpg"
                    ),
                    createdAt = FormatUtils.nowISO()
                )
            )
            finalReceiptId = rcptId
        }
        personalDebtDao.upsert(debt.copy(receiptId = finalReceiptId))
    }

    suspend fun deletePersonalDebt(debtId: String) {
        val receiptIds = mutableListOf<String>()
        db.withTransaction {
            receiptIds.addAll(personalDebtDao.getReceiptIdsByDebtId(debtId))
            receiptIds.addAll(personalDebtPaymentDao.getReceiptIdsByDebtId(debtId))
            personalDebtPaymentDao.deleteByDebtId(debtId)
            personalDebtDao.deleteById(debtId)
        }
        receiptIds.distinct().forEach { deleteReceiptById(it) }
    }

    suspend fun savePersonalDebtPayment(
        payment: PersonalDebtPaymentEntity,
        draftImageFile: File?,
        draftFileName: String?,
        removeExistingReceipt: Boolean = false
    ) {
        var finalReceiptId = payment.receiptId
        if (removeExistingReceipt && finalReceiptId != null) {
            deleteReceiptById(finalReceiptId)
            finalReceiptId = null
        }
        if (draftImageFile != null && draftImageFile.exists()) {
            if (finalReceiptId != null) deleteReceiptById(finalReceiptId)
            val rcptId = SecurityUtils.uid("rcpt")
            val dest = mediaStorage.persistReceiptFile(draftImageFile, rcptId)
            receiptDao.upsert(
                ReceiptEntity(
                    id = rcptId,
                    filePath = dest.absolutePath,
                    fileName = SecurityUtils.sanitizeSafeFileName(
                        draftFileName ?: "سند-${FormatUtils.todayISO()}.jpg",
                        "سند.jpg"
                    ),
                    createdAt = FormatUtils.nowISO()
                )
            )
            finalReceiptId = rcptId
        }
        personalDebtPaymentDao.upsert(payment.copy(receiptId = finalReceiptId))
    }

    suspend fun deletePersonalDebtPayment(payment: PersonalDebtPaymentEntity) {
        db.withTransaction {
            personalDebtPaymentDao.deleteById(payment.id)
        }
        payment.receiptId?.let { deleteReceiptById(it) }
    }

    suspend fun getReceiptById(id: String): ReceiptEntity? {
        val rec = receiptDao.getById(id) ?: return null
        return if (mediaStorage.isReceiptPathSafe(rec.filePath)) rec else null
    }

    private suspend fun deleteReceiptById(id: String) {
        val existing = receiptDao.getById(id)
        if (existing != null) {
            mediaStorage.deleteFileQuietly(existing.filePath)
            receiptDao.deleteById(id)
        }
    }

    suspend fun addShoppingItem(name: String, qty: String, estimatedPrice: Double = 0.0) {
        shoppingListDao.upsert(
            ShoppingItemEntity(
                id = SecurityUtils.uid("item"),
                name = SecurityUtils.sanitizeText(name, 120),
                qty = SecurityUtils.sanitizeText(qty, 60),
                estimatedPrice = SecurityUtils.sanitizeNumber(estimatedPrice, 0.0),
                done = false,
                createdAt = FormatUtils.nowISO()
            )
        )
    }

    suspend fun toggleShoppingItem(id: String, done: Boolean) {
        shoppingListDao.setDone(id, done)
    }

    suspend fun deleteShoppingItem(id: String) {
        shoppingListDao.deleteById(id)
    }

    suspend fun clearDoneShoppingItems() {
        shoppingListDao.deleteDone()
    }

    suspend fun saveRecurringExpense(item: RecurringExpenseEntity) {
        recurringExpenseDao.upsert(item)
    }

    suspend fun toggleRecurringActive(id: String, active: Boolean) {
        recurringExpenseDao.setActive(id, active)
    }

    suspend fun deleteRecurringExpense(id: String) {
        recurringExpenseDao.deleteById(id)
    }

    suspend fun postRecurringExpense(item: RecurringExpenseEntity, date: String) {
        val monthKey = date.take(7)
        db.withTransaction {
            expenseDao.upsert(
                ExpenseEntity(
                    id = SecurityUtils.uid("exp"),
                    category = item.category,
                    date = date,
                    description = item.title,
                    amount = item.amount,
                    receiptId = null,
                    createdAt = FormatUtils.nowISO()
                )
            )
            recurringExpenseDao.markPosted(item.id, monthKey)
        }
    }

    suspend fun saveCategoryBudget(category: String, monthlyLimit: Double) {
        val cleanCat = SecurityUtils.sanitizeText(category, 60)
        if (cleanCat.isEmpty()) return
        categoryBudgetDao.upsert(
            CategoryBudgetEntity(
                category = cleanCat,
                monthlyLimit = SecurityUtils.sanitizeNumber(monthlyLimit, 0.01),
                updatedAt = FormatUtils.nowISO()
            )
        )
    }

    suspend fun deleteCategoryBudget(category: String) {
        categoryBudgetDao.deleteByCategory(category)
    }

    suspend fun addCustomShopCategory(name: String) {
        val clean = SecurityUtils.sanitizeText(name, 60)
        if (clean.isEmpty()) return
        settingsStore.update { cur ->
            if (FormatUtils.DEFAULT_SHOP_CATEGORIES.contains(clean) || cur.customShopCategories.contains(clean)) {
                cur
            } else {
                cur.copy(customShopCategories = cur.customShopCategories + clean)
            }
        }
    }

    suspend fun removeCustomShopCategory(name: String) {
        settingsStore.update { cur ->
            cur.copy(customShopCategories = cur.customShopCategories.filter { it != name })
        }
    }

    suspend fun addCustomExpenseCategory(name: String) {
        val clean = SecurityUtils.sanitizeText(name, 60)
        if (clean.isEmpty()) return
        settingsStore.update { cur ->
            if (FormatUtils.DEFAULT_EXPENSE_CATEGORIES.contains(clean) || cur.customExpenseCategories.contains(clean)) {
                cur
            } else {
                cur.copy(customExpenseCategories = cur.customExpenseCategories + clean)
            }
        }
    }

    suspend fun removeCustomExpenseCategory(name: String) {
        settingsStore.update { cur ->
            cur.copy(customExpenseCategories = cur.customExpenseCategories.filter { it != name })
        }
    }

    suspend fun updateCurrencyAndBudget(currency: String, monthlyBudget: Double) {
        settingsStore.update { cur ->
            cur.copy(
                currency = SecurityUtils.sanitizeText(currency, 12).ifEmpty { "ر.ي" },
                monthlyBudget = SecurityUtils.sanitizeNumber(monthlyBudget, 0.0)
            )
        }
    }

    suspend fun savePinProtection(rawPin: String, rawRecovery: String) {
        settingsStore.update { cur ->
            val nextPin = if (rawPin.isNotBlank()) SecurityUtils.hashSecret(rawPin, "pin") else cur.pinCode
            val nextRec = if (rawRecovery.isNotBlank()) {
                SecurityUtils.hashSecret(rawRecovery.trim().lowercase(), "recovery")
            } else cur.pinRecoveryAnswer
            cur.copy(pinCode = nextPin, pinRecoveryAnswer = nextRec, lockoutUntilEpochMs = 0L)
        }
    }

    suspend fun setLockoutUntil(epochMs: Long) {
        settingsStore.update { it.copy(lockoutUntilEpochMs = epochMs) }
    }

    suspend fun removePinProtection() {
        settingsStore.update { cur ->
            cur.copy(
                pinCode = "",
                pinRecoveryAnswer = "",
                lockoutUntilEpochMs = 0L,
                biometricEnabled = false
            )
        }
    }

    suspend fun setThemeMode(themeMode: String) {
        val safe = if (themeMode in setOf("SYSTEM", "LIGHT", "DARK")) themeMode else "SYSTEM"
        settingsStore.update { it.copy(themeMode = safe) }
    }

    suspend fun setColorTheme(colorTheme: String) {
        val safe = com.example.ui.theme.AppThemePalette.fromKey(colorTheme).name
        settingsStore.update { it.copy(colorTheme = safe) }
    }

    suspend fun setPdfColorTheme(pdfColorTheme: String) {
        val safe = com.example.ui.theme.PdfColorTheme.fromKey(pdfColorTheme).name
        settingsStore.update { it.copy(pdfColorTheme = safe) }
    }

    suspend fun setLanguageCode(languageCode: String) {
        val safe = if (languageCode in setOf("ar", "en", "fr")) languageCode else "ar"
        settingsStore.update { it.copy(languageCode = safe) }
    }

    suspend fun setFontScale(scale: Float) {
        val safe = if (scale <= 0f) 0f else scale.coerceIn(0.85f, 1.40f)
        settingsStore.update { it.copy(fontScale = safe) }
    }

    suspend fun setFontStyleMode(mode: String) {
        val safe = if (mode in setOf("MODERN", "SYSTEM")) mode else "MODERN"
        settingsStore.update { it.copy(fontStyleMode = safe) }
    }

    suspend fun setShowExtraReportDetails(enabled: Boolean) {
        settingsStore.update { it.copy(showExtraReportDetails = enabled) }
    }

    suspend fun setShowDoubleEntryBalance(enabled: Boolean) {
        settingsStore.update { it.copy(showDoubleEntryBalance = enabled) }
    }

    suspend fun setSectionVisible(sectionName: String, visible: Boolean) {
        if (sectionName == "DASHBOARD" || sectionName == "SETTINGS") return
        settingsStore.update { cur ->
            val updated = if (visible) {
                cur.hiddenSections - sectionName
            } else {
                cur.hiddenSections + sectionName
            }
            cur.copy(hiddenSections = updated)
        }
    }

    suspend fun showAllSections() {
        settingsStore.update { it.copy(hiddenSections = emptySet()) }
    }

    suspend fun setBottomNavSectionVisible(sectionName: String, visible: Boolean) {
        if (sectionName == "DASHBOARD" || sectionName == "SHOPS") return
        settingsStore.update { cur ->
            val currentList = AppSettings.sanitizeBottomNavSections(cur.bottomNavSections)
            val nextList = if (visible) {
                AppSettings.sanitizeBottomNavSections(currentList + sectionName)
            } else {
                AppSettings.sanitizeBottomNavSections(currentList.filterNot { it == sectionName })
            }
            val nextHidden = if (visible) {
                cur.hiddenSections - sectionName
            } else {
                cur.hiddenSections
            }
            cur.copy(
                bottomNavSections = nextList,
                hiddenSections = nextHidden
            )
        }
    }

    suspend fun resetBottomNavSections() {
        settingsStore.update { cur ->
            cur.copy(
                bottomNavSections = AppSettings.DEFAULT_BOTTOM_NAV_SECTIONS,
                hiddenSections = cur.hiddenSections - AppSettings.DEFAULT_BOTTOM_NAV_SECTIONS.toSet()
            )
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        settingsStore.update { cur ->
            cur.copy(biometricEnabled = enabled && cur.pinCode.isNotEmpty())
        }
    }

    suspend fun setDueNotificationsEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(dueNotificationsEnabled = enabled) }
    }

    suspend fun setAutoDailyBackupEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(autoDailyBackupEnabled = enabled) }
    }

    suspend fun setGoogleDriveBackupEnabled(enabled: Boolean) {
        settingsStore.update { cur ->
            cur.copy(
                googleDriveBackupEnabled = enabled,
                lastDriveSyncStatus = if (!enabled) "" else cur.lastDriveSyncStatus
            )
        }
    }

    suspend fun setGoogleDriveDeleteOldEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(googleDriveDeleteOldEnabled = enabled) }
    }

    suspend fun saveGoogleDriveConnection(
        email: String,
        folderId: String = "",
        enableAutoUpload: Boolean? = null
    ) {
        val cleanEmail = SecurityUtils.sanitizeText(email.trim(), 120)
        val cleanFolder = folderId.trim().takeIf { GoogleDriveBackupClient.isValidDriveId(it) }.orEmpty()
        settingsStore.update { cur ->
            val switchedAccount = cleanEmail.isNotBlank() &&
                cur.googleDriveEmail.isNotBlank() &&
                !cur.googleDriveEmail.equals(cleanEmail, ignoreCase = true)
            cur.copy(
                googleDriveEmail = cleanEmail.ifBlank { cur.googleDriveEmail },
                googleDriveFolderId = when {
                    cleanFolder.isNotBlank() -> cleanFolder
                    switchedAccount -> ""
                    else -> cur.googleDriveFolderId
                },
                googleDriveBackupEnabled = enableAutoUpload ?: cur.googleDriveBackupEnabled,
                lastDriveSyncStatus = ""
            )
        }
    }

    suspend fun clearGoogleDriveConnection() {
        GoogleDriveBackupClient.clearCredentialSession(context)
        settingsStore.update { cur ->
            cur.copy(
                googleDriveBackupEnabled = false,
                googleDriveEmail = "",
                googleDriveFolderId = "",
                lastDriveSyncStatus = ""
            )
        }
    }

    suspend fun setGoogleDriveSyncStatus(status: String) {
        settingsStore.update {
            it.copy(lastDriveSyncStatus = SecurityUtils.sanitizeText(status, 200))
        }
    }

    suspend fun updateBackupEmail(email: String) {
        val clean = SecurityUtils.sanitizeText(email.trim(), 120)
        settingsStore.update { it.copy(backupEmail = clean) }
    }

    suspend fun updateStartupDhikrSettings(
        enabled: Boolean,
        line1: String,
        line2: String,
        line3: String
    ) {
        settingsStore.update { cur ->
            cur.copy(
                startupDhikrEnabled = enabled,
                startupDhikrLine1 = SecurityUtils.sanitizeText(line1, 140),
                startupDhikrLine2 = SecurityUtils.sanitizeText(line2, 140),
                startupDhikrLine3 = SecurityUtils.sanitizeText(line3, 140)
            )
        }
    }

    suspend fun resetStartupDhikrDefaults() {
        settingsStore.update { cur ->
            cur.copy(
                startupDhikrEnabled = true,
                startupDhikrLine1 = AppSettings.DEFAULT_DHIKR_LINE1,
                startupDhikrLine2 = AppSettings.DEFAULT_DHIKR_LINE2,
                startupDhikrLine3 = AppSettings.DEFAULT_DHIKR_LINE3
            )
        }
    }

    suspend fun getDueShopsForNotification(): List<Pair<ShopEntity, Double>> = withContext(Dispatchers.IO) {
        val shops = shopDao.getAllOnce()
        val purAggMap = purchaseDao.getShopAggregatesOnce().associateBy { it.shopId }
        val payAggMap = paymentDao.getShopAggregatesOnce().associateBy { it.shopId }
        shops.mapNotNull { shop ->
            if (shop.dueDate.isBlank()) return@mapNotNull null
            val pa = purAggMap[shop.id]
            val py = payAggMap[shop.id]
            val tp = pa?.totalAmount ?: 0.0
            val tpd = pa?.totalPaid ?: 0.0
            val tpay = py?.totalPayments ?: 0.0
            val bal = FormatUtils.roundMoney(shop.openingBalance + (tp - tpd) - tpay)
            val diff = FormatUtils.daysDiffFromToday(shop.dueDate)
            if (bal > 0.009 && diff != null && diff <= 1) {
                shop to bal
            } else {
                null
            }
        }
    }

    suspend fun hasAnyRecordsOnce(): Boolean = withContext(Dispatchers.IO) {
        shopDao.hasAny() || purchaseDao.hasAny() || paymentDao.hasAny() || expenseDao.hasAny() || personalDebtDao.hasAny()
    }

    suspend fun migratePinHashIfNeeded(rawPin: String) {
        settingsStore.update { cur ->
            cur.copy(pinCode = SecurityUtils.hashSecret(rawPin, "pin"))
        }
    }

    suspend fun createBackup(
        replaceOlderLocalCopies: Boolean = false,
        markAsAutoDaily: Boolean = false
    ): BackupRecordEntity = withContext(Dispatchers.IO) {
        val now = FormatUtils.nowISO()
        val today = FormatUtils.todayISO()
        settingsStore.update { cur ->
            cur.copy(
                lastBackupAt = now,
                lastAutoBackupDate = if (markAsAutoDaily) today else cur.lastAutoBackupDate
            )
        }
        val settings = settingsStore.getOnce()
        val timePart = SimpleDateFormat("HH-mm", Locale.US).format(Date())
        val prefix = if (markAsAutoDaily) "hesab-albayt-daily" else "hesab-albayt"
        val fileName = "$prefix-${today}_$timePart.json"

        val (file, stats) = backupEngine.streamBackupToFile(
            fileName = fileName,
            settings = settings,
            fetchShopsBatch = { limit, offset -> shopDao.getBatch(limit, offset) },
            fetchPurchasesBatch = { limit, offset -> purchaseDao.getBatch(limit, offset) },
            fetchPaymentsBatch = { limit, offset -> paymentDao.getBatch(limit, offset) },
            fetchExpensesBatch = { limit, offset -> expenseDao.getBatch(limit, offset) },
            fetchShoppingBatch = { limit, offset -> shoppingListDao.getBatch(limit, offset) },
            fetchRecurringAll = { recurringExpenseDao.getAllOnce() },
            fetchBudgetsAll = { categoryBudgetDao.getAllOnce() },
            fetchPersonalDebtsBatch = { limit, offset -> personalDebtDao.getBatch(limit, offset) },
            fetchPersonalDebtPaymentsBatch = { limit, offset -> personalDebtPaymentDao.getBatch(limit, offset) },
            fetchReceiptsBatch = { limit, offset -> receiptDao.getBatch(limit, offset) }
        )

        val record = BackupRecordEntity(
            id = SecurityUtils.uid("bk"),
            fileName = fileName,
            filePath = file.absolutePath,
            createdAt = now,
            sizeBytes = file.length(),
            shopsCount = stats.shopsCount,
            transactionsCount = stats.transactionsCount,
            receiptsCount = stats.receiptsCount
        )

        if (replaceOlderLocalCopies && file.exists() && file.length() > 0L) {
            BackupEngine.pruneOlderBackupFiles(backupEngine.backupDir, file)
            db.withTransaction {
                backupFolderDao.deleteAll()
                backupFolderDao.upsert(record)
            }
        } else {
            backupFolderDao.upsert(record)
        }
        record
    }

    suspend fun createAutoDailyBackupAndPruneOlder(): BackupRecordEntity? = withContext(Dispatchers.IO) {
        if (!hasAnyRecordsOnce()) return@withContext null
        createBackup(replaceOlderLocalCopies = true, markAsAutoDaily = true)
    }

    suspend fun uploadBackupToGoogleDrive(
        accessToken: String,
        deleteOlderBackups: Boolean,
        markAsDaily: Boolean
    ): DriveUploadResult = withContext(Dispatchers.IO) {
        val initialSettings = settingsStore.getOnce()
        val userInfo = runCatching { GoogleDriveBackupClient.fetchUserInfo(accessToken) }.getOrNull()

        var tempStageFile: File? = null
        val uploadFile: File = if (markAsDaily && !initialSettings.autoDailyBackupEnabled) {
            val today = FormatUtils.todayISO()
            val timePart = SimpleDateFormat("HH-mm", Locale.US).format(Date())
            val stageDir = File(context.cacheDir, "drive_stage").apply { if (!exists()) mkdirs() }
            val fileName = "hesab-albayt-daily-${today}_$timePart.json"
            val target = SecurityUtils.resolveConfinedFile(stageDir, fileName)
            val (streamed, _) = backupEngine.streamBackupToFile(
                fileName = fileName,
                settings = initialSettings,
                fetchShopsBatch = { limit, offset -> shopDao.getBatch(limit, offset) },
                fetchPurchasesBatch = { limit, offset -> purchaseDao.getBatch(limit, offset) },
                fetchPaymentsBatch = { limit, offset -> paymentDao.getBatch(limit, offset) },
                fetchExpensesBatch = { limit, offset -> expenseDao.getBatch(limit, offset) },
                fetchShoppingBatch = { limit, offset -> shoppingListDao.getBatch(limit, offset) },
                fetchRecurringAll = { recurringExpenseDao.getAllOnce() },
                fetchBudgetsAll = { categoryBudgetDao.getAllOnce() },
                fetchPersonalDebtsBatch = { limit, offset -> personalDebtDao.getBatch(limit, offset) },
                fetchPersonalDebtPaymentsBatch = { limit, offset -> personalDebtPaymentDao.getBatch(limit, offset) },
                fetchReceiptsBatch = { limit, offset -> receiptDao.getBatch(limit, offset) }
            )
            // Move into drive_stage so no unindexed local copy lingers in backupDir
            streamed.copyTo(target, overwrite = true)
            runCatching { streamed.delete() }
            tempStageFile = target
            target
        } else {
            val record = createBackup(
                replaceOlderLocalCopies = markAsDaily,
                markAsAutoDaily = markAsDaily
            )
            File(record.filePath)
        }

        try {
            val result = GoogleDriveBackupClient.uploadBackupFile(
                accessToken = accessToken,
                cachedFolderId = initialSettings.googleDriveFolderId,
                localFile = uploadFile,
                deleteOlderBackups = deleteOlderBackups
            )
            val now = FormatUtils.nowISO()
            val today = FormatUtils.todayISO()
            settingsStore.update { cur ->
                cur.copy(
                    googleDriveEmail = userInfo?.email?.ifBlank { cur.googleDriveEmail } ?: cur.googleDriveEmail,
                    googleDriveFolderId = result.folderId,
                    lastDriveBackupAt = now,
                    lastDriveBackupDate = today,
                    lastDriveSyncStatus = ""
                )
            }
            result
        } finally {
            runCatching { tempStageFile?.delete() }
        }
    }

    suspend fun listGoogleDriveBackups(accessToken: String): List<DriveBackupFile> = withContext(Dispatchers.IO) {
        val currentSettings = settingsStore.getOnce()
        val userInfo = runCatching { GoogleDriveBackupClient.fetchUserInfo(accessToken) }.getOrNull()
        val folderId = GoogleDriveBackupClient.ensureBackupFolder(accessToken, currentSettings.googleDriveFolderId)
        val files = GoogleDriveBackupClient.listBackupFiles(accessToken, folderId)
        settingsStore.update { cur ->
            cur.copy(
                googleDriveEmail = userInfo?.email?.ifBlank { cur.googleDriveEmail } ?: cur.googleDriveEmail,
                googleDriveFolderId = folderId,
                lastDriveSyncStatus = ""
            )
        }
        files
    }

    suspend fun downloadDriveBackupToTempFile(accessToken: String, driveFile: DriveBackupFile): File =
        withContext(Dispatchers.IO) {
            val tempDir = File(context.cacheDir, "restore_stage").apply { if (!exists()) mkdirs() }
            val safeFileName = "drive_${SecurityUtils.sanitizeSafeFileName(driveFile.name, "backup.json")}"
            val tempFile = SecurityUtils.resolveConfinedFile(tempDir, safeFileName)
            GoogleDriveBackupClient.downloadBackupFile(accessToken, driveFile.id, tempFile)
            tempFile
        }

    suspend fun deleteGoogleDriveBackup(accessToken: String, fileId: String) = withContext(Dispatchers.IO) {
        GoogleDriveBackupClient.deleteBackupFile(accessToken, fileId)
    }

    suspend fun performDailyGoogleDriveBackupIfDue(forceTodayCheck: Boolean = true): Boolean = withContext(Dispatchers.IO) {
        val settings = settingsStore.getOnce()
        if (!settings.googleDriveBackupEnabled || settings.googleDriveEmail.isBlank()) {
            return@withContext false
        }
        if (!hasAnyRecordsOnce()) return@withContext false
        val today = FormatUtils.todayISO()
        if (forceTodayCheck && settings.lastDriveBackupDate == today) {
            return@withContext false
        }
        val token = GoogleDriveBackupClient.getSilentAccessToken(context, settings.googleDriveEmail)
        if (token.isNullOrBlank()) {
            val str = stringsForLanguage(settings.languageCode)
            settingsStore.update { it.copy(lastDriveSyncStatus = str.driveAuthFailedMsg) }
            return@withContext false
        }
        return@withContext try {
            uploadBackupToGoogleDrive(
                accessToken = token,
                deleteOlderBackups = settings.googleDriveDeleteOldEnabled,
                markAsDaily = true
            )
            true
        } catch (err: Exception) {
            settingsStore.update {
                it.copy(lastDriveSyncStatus = SecurityUtils.sanitizeText(err.localizedMessage ?: "Drive sync failed", 180))
            }
            false
        }
    }

    suspend fun copyUriToTempBackupFile(uri: Uri): File = withContext(Dispatchers.IO) {
        val tempDir = File(context.cacheDir, "restore_stage").apply { if (!exists()) mkdirs() }
        val tempFile = SecurityUtils.resolveConfinedFile(tempDir, "incoming_backup.json")
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("تعذر قراءة الملف المحدد.")
        stream.use { input ->
            FileOutputStream(tempFile).use { output ->
                val buffer = ByteArray(16384)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                }
            }
        }
        tempFile
    }

    suspend fun prepareRestoreFromBackupFile(
        file: File,
        password: String? = null
    ): PrepareRestoreResult = withContext(Dispatchers.IO) {
        if (!file.exists()) throw IllegalArgumentException("تعذر العثور على الملف.")
        if (BackupCrypto.isEncryptedFile(file)) {
            if (password == null) {
                return@withContext PrepareRestoreResult.NeedsPassword
            }
            val tempDir = File(context.cacheDir, "restore_stage").apply { if (!exists()) mkdirs() }
            val decryptedFile = SecurityUtils.resolveConfinedFile(tempDir, "decrypted_backup.json")
            try {
                BackupCrypto.decryptFileToFile(file, decryptedFile, password)
                val parsed = backupEngine.parseBackupFromFile(decryptedFile)
                PrepareRestoreResult.Ready(parsed)
            } finally {
                runCatching { decryptedFile.delete() }
            }
        } else {
            val parsed = backupEngine.parseBackupFromFile(file)
            PrepareRestoreResult.Ready(parsed)
        }
    }

    suspend fun createEncryptedExportCopy(plainFilePath: String, fileName: String, password: String): File =
        withContext(Dispatchers.IO) {
            require(backupEngine.isBackupPathSafe(plainFilePath)) {
                "مسار النسخة الاحتياطية غير صالح."
            }
            val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
            val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)
            BackupCrypto.encryptFileToFile(File(plainFilePath).canonicalFile, outFile, password)
            outFile
        }

    suspend fun copyFileToContentUri(sourceFile: File, targetUri: Uri) = withContext(Dispatchers.IO) {
        val out = context.contentResolver.openOutputStream(targetUri)
            ?: error("File open error")
        sourceFile.inputStream().use { input ->
            out.use { output ->
                val buffer = ByteArray(16384)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                }
            }
        }
    }

    suspend fun deleteBackupRecord(record: BackupRecordEntity) {
        backupEngine.deleteBackupFile(record.filePath)
        backupFolderDao.deleteById(record.id)
    }

    suspend fun restoreBackup(parsed: ParsedBackupData) = withContext(Dispatchers.IO) {
        mediaStorage.clearAllReceiptFiles()
        val restoredReceipts = mutableListOf<ReceiptEntity>()
        for ((id, rec) in parsed.receipts) {
            val savedFile = if (!rec.tempFilePath.isNullOrBlank()) {
                mediaStorage.promoteTempReceiptFile(File(rec.tempFilePath), id)
            } else {
                mediaStorage.saveBase64DataUrl(id, rec.dataUrl)
            }
            if (savedFile != null) {
                restoredReceipts.add(
                    ReceiptEntity(
                        id = id,
                        filePath = savedFile.absolutePath,
                        fileName = rec.fileName,
                        createdAt = rec.createdAt
                    )
                )
            }
        }
        mediaStorage.clearRestoreTempFiles()

        db.withTransaction {
            receiptDao.deleteAll()
            shopDao.deleteAll()
            purchaseDao.deleteAll()
            paymentDao.deleteAll()
            expenseDao.deleteAll()
            shoppingListDao.deleteAll()
            recurringExpenseDao.deleteAll()
            categoryBudgetDao.deleteAll()
            personalDebtPaymentDao.deleteAll()
            personalDebtDao.deleteAll()

            restoredReceipts.chunked(500).forEach { receiptDao.insertAll(it) }
            parsed.shops.chunked(500).forEach { shopDao.insertAll(it) }
            parsed.purchases.chunked(500).forEach { purchaseDao.insertAll(it) }
            parsed.payments.chunked(500).forEach { paymentDao.insertAll(it) }
            parsed.expenses.chunked(500).forEach { expenseDao.insertAll(it) }
            parsed.shoppingList.chunked(500).forEach { shoppingListDao.insertAll(it) }
            parsed.recurringExpenses.chunked(500).forEach { recurringExpenseDao.insertAll(it) }
            parsed.categoryBudgets.chunked(500).forEach { categoryBudgetDao.insertAll(it) }
            parsed.personalDebts.chunked(500).forEach { personalDebtDao.insertAll(it) }
            parsed.personalDebtPayments.chunked(500).forEach { personalDebtPaymentDao.insertAll(it) }
        }

        settingsStore.update { cur ->
            parsed.settings.copy(
                biometricEnabled = cur.biometricEnabled && parsed.settings.pinCode.isNotEmpty(),
                dueNotificationsEnabled = cur.dueNotificationsEnabled,
                autoDailyBackupEnabled = cur.autoDailyBackupEnabled,
                googleDriveBackupEnabled = cur.googleDriveBackupEnabled,
                googleDriveDeleteOldEnabled = cur.googleDriveDeleteOldEnabled,
                googleDriveEmail = cur.googleDriveEmail.ifBlank { parsed.settings.googleDriveEmail },
                googleDriveFolderId = cur.googleDriveFolderId,
                lastDriveBackupAt = cur.lastDriveBackupAt.ifBlank { parsed.settings.lastDriveBackupAt },
                lastDriveBackupDate = cur.lastDriveBackupDate.ifBlank { parsed.settings.lastDriveBackupDate },
                lastDriveSyncStatus = "",
                backupEmail = parsed.settings.backupEmail.ifBlank { cur.backupEmail },
                lastAutoBackupDate = cur.lastAutoBackupDate
            )
        }
    }

    suspend fun loadSampleData() {
        val today = FormatUtils.todayISO()
        val now = FormatUtils.nowISO()
        val s1 = ShopEntity(
            id = "sh1",
            name = "بقالة الخير",
            category = "بقالة",
            phone = "771234567",
            openingBalance = 12000.0,
            dueDate = today,
            createdAt = now
        )
        val s2 = ShopEntity(
            id = "sh2",
            name = "مخبز البركة",
            category = "مخبز",
            phone = "777888999",
            openingBalance = 0.0,
            dueDate = "",
            createdAt = now
        )
        mediaStorage.clearAllReceiptFiles()
        db.withTransaction {
            receiptDao.deleteAll()
            shopDao.deleteAll()
            purchaseDao.deleteAll()
            paymentDao.deleteAll()
            expenseDao.deleteAll()
            shoppingListDao.deleteAll()
            recurringExpenseDao.deleteAll()
            categoryBudgetDao.deleteAll()
            personalDebtPaymentDao.deleteAll()
            personalDebtDao.deleteAll()

            shopDao.insertAll(listOf(s1, s2))
            purchaseDao.upsert(
                PurchaseEntity(
                    id = SecurityUtils.uid("pur"),
                    shopId = "sh1",
                    date = today,
                    description = "أرز، سكر، زيت",
                    amount = 18500.0,
                    paid = 5000.0,
                    createdAt = now
                )
            )
            paymentDao.upsert(
                PaymentEntity(
                    id = SecurityUtils.uid("pay"),
                    shopId = "sh1",
                    date = today,
                    amount = 10000.0,
                    note = "دفعة",
                    createdAt = now
                )
            )
            expenseDao.upsert(
                ExpenseEntity(
                    id = SecurityUtils.uid("exp"),
                    category = "خضار وفواكه",
                    date = today,
                    description = "خضار طازجة",
                    amount = 3500.0,
                    createdAt = now
                )
            )
            shoppingListDao.upsert(
                ShoppingItemEntity(
                    id = SecurityUtils.uid("item"),
                    name = "حليب مجفف",
                    qty = "علبة",
                    estimatedPrice = 2500.0,
                    done = false,
                    createdAt = now
                )
            )
            personalDebtDao.insertAll(
                listOf(
                    PersonalDebtEntity(
                        id = "pd_sample_1",
                        personName = "عبدالله صالح",
                        phone = "773334455",
                        direction = DebtDirection.OWED_TO_ME,
                        category = "سلفة",
                        amount = 25000.0,
                        date = today,
                        notes = "سلفة مؤقتة",
                        createdAt = now
                    ),
                    PersonalDebtEntity(
                        id = "pd_sample_2",
                        personName = "أحمد ناصر",
                        phone = "774445566",
                        direction = DebtDirection.OWED_BY_ME,
                        category = "قرض",
                        amount = 15000.0,
                        date = today,
                        notes = "قرض شخصي",
                        createdAt = now
                    )
                )
            )
            personalDebtPaymentDao.upsert(
                PersonalDebtPaymentEntity(
                    id = "pdp_sample_1",
                    debtId = "pd_sample_1",
                    amount = 10000.0,
                    date = today,
                    note = "استلام الدفعة الأولى",
                    createdAt = now
                )
            )
            recurringExpenseDao.insertAll(
                listOf(
                    RecurringExpenseEntity(
                        id = "rec_internet",
                        title = "اشتراك الإنترنت المنزلي",
                        category = "اتصالات",
                        amount = 6000.0,
                        dayOfMonth = 1,
                        lastPostedMonth = "",
                        isActive = true,
                        createdAt = now
                    ),
                    RecurringExpenseEntity(
                        id = "rec_electric",
                        title = "فاتورة الكهرباء",
                        category = "كهرباء",
                        amount = 12000.0,
                        dayOfMonth = 5,
                        lastPostedMonth = "",
                        isActive = true,
                        createdAt = now
                    )
                )
            )
            categoryBudgetDao.insertAll(
                listOf(
                    CategoryBudgetEntity(
                        category = "خضار وفواكه",
                        monthlyLimit = 15000.0,
                        updatedAt = now
                    ),
                    CategoryBudgetEntity(
                        category = "طعام",
                        monthlyLimit = 45000.0,
                        updatedAt = now
                    )
                )
            )
        }
        settingsStore.update { it.copy(monthlyBudget = 120000.0, lastBackupAt = "") }
    }

    suspend fun clearAllData(keepSettings: Boolean = true) {
        mediaStorage.clearAllReceiptFiles()
        db.withTransaction {
            receiptDao.deleteAll()
            shopDao.deleteAll()
            purchaseDao.deleteAll()
            paymentDao.deleteAll()
            expenseDao.deleteAll()
            shoppingListDao.deleteAll()
            recurringExpenseDao.deleteAll()
            categoryBudgetDao.deleteAll()
            personalDebtPaymentDao.deleteAll()
            personalDebtDao.deleteAll()
        }
        if (keepSettings) {
            settingsStore.update { it.copy(lastBackupAt = "") }
        } else {
            settingsStore.update { AppSettings() }
        }
    }

    suspend fun buildCurrentTrialBalance(): TrialBalanceReport = withContext(Dispatchers.IO) {
        val shops = shopDao.getAllOnce()
        val purchases = purchaseDao.getAllOnce()
        val payments = paymentDao.getAllOnce()
        val expenses = expenseDao.getAllOnce()
        val debts = personalDebtDao.getAllOnce()
        val debtPayments = personalDebtPaymentDao.getAllOnce()
        DoubleEntryEngine.buildTrialBalance(
            shops = shops,
            purchases = purchases,
            payments = payments,
            expenses = expenses,
            personalDebts = debts,
            personalDebtPayments = debtPayments
        )
    }
}
