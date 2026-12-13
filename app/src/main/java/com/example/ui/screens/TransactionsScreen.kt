package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.UnifiedOperationRow
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.QuickEntryKind
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.RecurringBillsDialog
import com.example.ui.components.StatementRowAction
import com.example.ui.components.StatementSummaryFooter
import com.example.ui.components.StatementTableHeader
import com.example.ui.components.StatementTableRow
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

@Composable
fun OperationsLedgerScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean,
    onDismissSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDatePresetChange: (DateFilterPreset, String) -> Unit,
    onClearSearchAndDate: () -> Unit,
    onOpenQuickEntry: (QuickEntryKind) -> Unit,
    onEditOperation: (String, String) -> Unit,
    onPayPurchase: (String) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onDeleteOperation: (String, String) -> Unit,
    onLoadMore: () -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val listState = rememberLazyListState()
    var addMenuExpanded by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<UnifiedOperationRow?>(null) }

    val shopBalanceMap = remember(uiState.shopBalances) {
        uiState.shopBalances.associateBy { it.shop.id }
    }
    val signedSum = remember(uiState.pagedOperations) {
        FormatUtils.roundMoney(
            uiState.pagedOperations.sumOf { op ->
                if (op.kind == "PAYMENT") op.amount else -op.amount
            }
        )
    }

    LaunchedEffect(listState, uiState.pagedOperations.size, uiState.operationsFilteredCount) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 5
        }
            .distinctUntilChanged()
            .collect { nearBottom ->
                if (nearBottom && uiState.pagedOperations.size < uiState.operationsFilteredCount) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("operations_ledger_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "ops_header_and_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerActionHeader(
                    title = "${str.tileOperations} (${uiState.operationsFilteredCount})",
                    actionContent = {
                        Box {
                            OutlinedButton(
                                onClick = { addMenuExpanded = true },
                                border = BorderStroke(1.dp, hc.goldBadgeBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.gold),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .testTag("ops_add_menu_button")
                            ) {
                                Text(str.add, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            DropdownMenu(
                                expanded = addMenuExpanded,
                                onDismissRequest = { addMenuExpanded = false },
                                containerColor = hc.card
                            ) {
                                DropdownMenuItem(
                                    text = { Text(str.tileNewPurchase, color = hc.textPrimary) },
                                    onClick = {
                                        addMenuExpanded = false
                                        onOpenQuickEntry(QuickEntryKind.PURCHASE)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(str.tileNewPayment, color = hc.green) },
                                    onClick = {
                                        addMenuExpanded = false
                                        onOpenQuickEntry(QuickEntryKind.PAYMENT)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(str.tileNewExpense, color = hc.red) },
                                    onClick = {
                                        addMenuExpanded = false
                                        onOpenQuickEntry(QuickEntryKind.EXPENSE)
                                    }
                                )
                            }
                        }
                    }
                )

                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    CompactDateSearchBar(
                        query = uiState.screenSearchQuery,
                        onQueryChange = onSearchQueryChange,
                        datePreset = uiState.dateFilterPreset,
                        specificDateIso = uiState.specificDateIso,
                        onPresetChange = onDatePresetChange,
                        onClearAll = onClearSearchAndDate,
                        placeholder = str.searchScreenHint,
                        testTagPrefix = "operations",
                        onDismissSearch = onDismissSearch
                    )
                }

                LedgerExportActionBar(
                    onPreviewPdf = onPreviewReport,
                    onPrint = onPrintReport,
                    onSharePdf = onSharePdf,
                    onShareText = onShareText,
                    testTagPrefix = "operations_export"
                )
            }
        }

        item(key = "ops_table_header") {
            StatementTableHeader()
        }

        if (uiState.pagedOperations.isEmpty()) {
            item(key = "ops_empty") {
                EmptyTableRowMessage(message = str.noRecentOps)
            }
        } else {
            itemsIndexed(uiState.pagedOperations, key = { _, row -> "${row.kind}_${row.entityId}" }) { idx, row ->
                val dateText = FormatUtils.formatPhoneDate(row.date, context, str.lang.code, row.date)
                val isPayment = row.kind == "PAYMENT"
                val isPurchase = row.kind == "PURCHASE"
                val kindPrefix = when (row.kind) {
                    "PAYMENT" -> str.paymentsWord
                    "EXPENSE" -> str.expensesWord
                    else -> str.purchasesWord
                }
                val titleText = "$kindPrefix · ${row.title}"
                val movText = "${if (isPayment) "+" else "-"}${FormatUtils.money(row.amount, cur)}"
                val movColor = if (isPayment) hc.green else hc.red
                val shopBal = row.shopId?.let { shopBalanceMap[it]?.balance }
                val balText = shopBal?.let { FormatUtils.money(abs(it), cur) } ?: "—"
                val balColor = when {
                    shopBal == null -> hc.neutral
                    shopBal > 0.009 -> hc.red
                    shopBal < -0.009 -> hc.green
                    else -> hc.neutral
                }
                val actions = buildList {
                    if (isPurchase && (row.amount - row.paid) > 0.009) {
                        add(StatementRowAction(str.payBtnLabel, { onPayPurchase(row.entityId) }))
                    }
                    add(StatementRowAction(str.edit, { onEditOperation(row.kind, row.entityId) }))
                    row.shopId?.takeIf { it.isNotBlank() }?.let { sId ->
                        add(StatementRowAction(str.statementBtn, { onOpenShopStatement(sId) }))
                    }
                    row.receiptId?.let { rId ->
                        add(StatementRowAction(str.viewReceipt, { onViewReceipt(rId, titleText, dateText) }))
                    }
                    add(StatementRowAction(str.delete, { pendingDelete = row }, isDestructive = true))
                }
                StatementTableRow(
                    dateText = dateText,
                    statementTitle = titleText,
                    statementSubtitle = row.subTitle,
                    movementText = movText,
                    movementColor = movColor,
                    balanceText = balText,
                    balanceColor = balColor,
                    actions = actions,
                    isOddRow = idx % 2 == 1
                )
            }
        }

        if (uiState.pagedOperations.size < uiState.operationsFilteredCount) {
            item(key = "ops_load_more") {
                TextButton(
                    onClick = onLoadMore,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) {
                    Text("+60 (${uiState.pagedOperations.size} / ${uiState.operationsFilteredCount})", color = hc.gold)
                }
            }
        }

        item(key = "ops_footer") {
            StatementSummaryFooter(
                count = uiState.operationsFilteredCount,
                totalLabel = str.netMovementLabel,
                totalValue = FormatUtils.money(abs(signedSum), cur),
                totalColor = if (signedSum >= 0.0) hc.green else hc.red
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    pendingDelete?.let { row ->
        ConfirmDialog(
            title = str.delete,
            message = "${row.title} — ${FormatUtils.money(row.amount, cur)}\n${str.deleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeleteOperation(row.kind, row.entityId)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
fun CreditPurchasesLedgerScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean,
    onDismissSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDatePresetChange: (DateFilterPreset, String) -> Unit,
    onClearSearchAndDate: () -> Unit,
    onOpenAddPurchase: () -> Unit,
    onQuickPayShop: (String) -> Unit,
    onEditPurchase: (PurchaseEntity) -> Unit,
    onRepeatPurchase: (PurchaseEntity) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onDeletePurchase: (PurchaseEntity) -> Unit,
    onLoadMore: () -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val listState = rememberLazyListState()
    var pendingDelete by remember { mutableStateOf<PurchaseEntity?>(null) }

    val shopBalanceMap = remember(uiState.shopBalances) {
        uiState.shopBalances.associateBy { it.shop.id }
    }

    LaunchedEffect(listState, uiState.pagedPurchases.size, uiState.purchasesFilteredCount) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 5
        }
            .distinctUntilChanged()
            .collect { nearBottom ->
                if (nearBottom && uiState.pagedPurchases.size < uiState.purchasesFilteredCount) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("credit_purchases_ledger_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "credit_header_and_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerActionHeader(
                    title = "${str.tileCreditPurchases} (${uiState.purchasesFilteredCount})",
                    actionContent = {
                        OutlinedButton(
                            onClick = onOpenAddPurchase,
                            border = BorderStroke(1.dp, hc.goldBadgeBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.gold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("credit_add_purchase_button")
                        ) {
                            Text(str.newInvoiceBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    CompactDateSearchBar(
                        query = uiState.screenSearchQuery,
                        onQueryChange = onSearchQueryChange,
                        datePreset = uiState.dateFilterPreset,
                        specificDateIso = uiState.specificDateIso,
                        onPresetChange = onDatePresetChange,
                        onClearAll = onClearSearchAndDate,
                        placeholder = str.searchPurchasesHint,
                        testTagPrefix = "credit_purchases",
                        onDismissSearch = onDismissSearch
                    )
                }

                LedgerExportActionBar(
                    onPreviewPdf = onPreviewReport,
                    onPrint = onPrintReport,
                    onSharePdf = onSharePdf,
                    onShareText = onShareText,
                    testTagPrefix = "credit_purchases_export"
                )
            }
        }

        item(key = "credit_table_header") {
            StatementTableHeader()
        }

        if (uiState.pagedPurchases.isEmpty()) {
            item(key = "credit_empty") {
                EmptyTableRowMessage(message = str.noMatchingPurchases)
            }
        } else {
            itemsIndexed(uiState.pagedPurchases, key = { _, p -> p.id }) { idx, p ->
                val dateText = FormatUtils.formatPhoneDate(p.date, context, str.lang.code, p.date)
                val sb = shopBalanceMap[p.shopId]
                val shopName = sb?.shop?.name ?: str.deletedShop
                val remainingOnInvoice = FormatUtils.roundMoney((p.amount - p.paid).coerceAtLeast(0.0))
                val shopBal = sb?.balance ?: remainingOnInvoice
                val actions = buildList {
                    add(StatementRowAction(str.payBtnLabel, { onQuickPayShop(p.shopId) }))
                    add(StatementRowAction(str.statementBtn, { onOpenShopStatement(p.shopId) }))
                    add(StatementRowAction(str.edit, { onEditPurchase(p) }))
                    add(StatementRowAction(str.repeat, { onRepeatPurchase(p) }))
                    p.receiptId?.let { rId ->
                        add(StatementRowAction(str.viewReceipt, { onViewReceipt(rId, shopName, p.description) }))
                    }
                    add(StatementRowAction(str.delete, { pendingDelete = p }, isDestructive = true))
                }
                StatementTableRow(
                    dateText = dateText,
                    statementTitle = shopName,
                    statementSubtitle = p.description,
                    movementText = FormatUtils.money(remainingOnInvoice, cur),
                    movementColor = hc.red,
                    balanceText = FormatUtils.money(abs(shopBal), cur),
                    balanceColor = if (shopBal > 0.009) hc.red else hc.neutral,
                    actions = actions,
                    isOddRow = idx % 2 == 1
                )
            }
        }

        if (uiState.pagedPurchases.size < uiState.purchasesFilteredCount) {
            item(key = "credit_load_more") {
                TextButton(
                    onClick = onLoadMore,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) {
                    Text("+50 (${uiState.pagedPurchases.size} / ${uiState.purchasesFilteredCount})", color = hc.gold)
                }
            }
        }

        item(key = "credit_footer") {
            StatementSummaryFooter(
                count = uiState.purchasesFilteredCount,
                totalLabel = str.statCreditPurchases,
                totalValue = FormatUtils.money(uiState.purchasesFilteredTotal, cur),
                totalColor = hc.red
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = str.deletePurchaseTitle,
            message = "${target.description} — ${FormatUtils.money(target.amount, cur)}\n${str.deleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeletePurchase(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
fun PaymentsLedgerScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean,
    onDismissSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDatePresetChange: (DateFilterPreset, String) -> Unit,
    onClearSearchAndDate: () -> Unit,
    onOpenAddPayment: () -> Unit,
    onEditPayment: (PaymentEntity) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onLoadMore: () -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val listState = rememberLazyListState()
    var pendingDelete by remember { mutableStateOf<PaymentEntity?>(null) }

    val shopBalanceMap = remember(uiState.shopBalances) {
        uiState.shopBalances.associateBy { it.shop.id }
    }

    LaunchedEffect(listState, uiState.pagedPayments.size, uiState.paymentsFilteredCount) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 5
        }
            .distinctUntilChanged()
            .collect { nearBottom ->
                if (nearBottom && uiState.pagedPayments.size < uiState.paymentsFilteredCount) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("payments_ledger_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "payments_header_and_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerActionHeader(
                    title = "${str.tilePaymentsLog} (${uiState.paymentsFilteredCount})",
                    actionContent = {
                        OutlinedButton(
                            onClick = onOpenAddPayment,
                            border = BorderStroke(1.dp, hc.greenBadgeBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.green),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("payments_add_button")
                        ) {
                            Text(str.tileNewPayment, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    CompactDateSearchBar(
                        query = uiState.screenSearchQuery,
                        onQueryChange = onSearchQueryChange,
                        datePreset = uiState.dateFilterPreset,
                        specificDateIso = uiState.specificDateIso,
                        onPresetChange = onDatePresetChange,
                        onClearAll = onClearSearchAndDate,
                        placeholder = str.searchPaymentsHint,
                        testTagPrefix = "payments",
                        onDismissSearch = onDismissSearch
                    )
                }

                LedgerExportActionBar(
                    onPreviewPdf = onPreviewReport,
                    onPrint = onPrintReport,
                    onSharePdf = onSharePdf,
                    onShareText = onShareText,
                    testTagPrefix = "payments_export"
                )
            }
        }

        item(key = "payments_table_header") {
            StatementTableHeader()
        }

        if (uiState.pagedPayments.isEmpty()) {
            item(key = "payments_empty") {
                EmptyTableRowMessage(message = str.noMatchingPayments)
            }
        } else {
            itemsIndexed(uiState.pagedPayments, key = { _, p -> p.id }) { idx, p ->
                val dateText = FormatUtils.formatPhoneDate(p.date, context, str.lang.code, p.date)
                val sb = shopBalanceMap[p.shopId]
                val shopName = sb?.shop?.name ?: str.deletedShop
                val shopBal = sb?.balance ?: 0.0
                val actions = buildList {
                    add(StatementRowAction(str.edit, { onEditPayment(p) }))
                    add(StatementRowAction(str.statementBtn, { onOpenShopStatement(p.shopId) }))
                    p.receiptId?.let { rId ->
                        add(StatementRowAction(str.viewReceipt, { onViewReceipt(rId, shopName, p.note) }))
                    }
                    add(StatementRowAction(str.delete, { pendingDelete = p }, isDestructive = true))
                }
                StatementTableRow(
                    dateText = dateText,
                    statementTitle = shopName,
                    statementSubtitle = p.note.ifBlank { str.tabPayments },
                    movementText = "+${FormatUtils.money(p.amount, cur)}",
                    movementColor = hc.green,
                    balanceText = FormatUtils.money(abs(shopBal), cur),
                    balanceColor = when {
                        shopBal > 0.009 -> hc.red
                        shopBal < -0.009 -> hc.green
                        else -> hc.neutral
                    },
                    actions = actions,
                    isOddRow = idx % 2 == 1
                )
            }
        }

        if (uiState.pagedPayments.size < uiState.paymentsFilteredCount) {
            item(key = "payments_load_more") {
                TextButton(
                    onClick = onLoadMore,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) {
                    Text("+50 (${uiState.pagedPayments.size} / ${uiState.paymentsFilteredCount})", color = hc.gold)
                }
            }
        }

        item(key = "payments_footer") {
            StatementSummaryFooter(
                count = uiState.paymentsFilteredCount,
                totalLabel = str.paymentsWord,
                totalValue = FormatUtils.money(uiState.paymentsFilteredTotal, cur),
                totalColor = hc.green
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = str.deletePaymentTitle,
            message = "${FormatUtils.money(target.amount, cur)}\n${str.deleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeletePayment(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
fun ExpensesLedgerScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean,
    onDismissSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDatePresetChange: (DateFilterPreset, String) -> Unit,
    onClearSearchAndDate: () -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onOpenAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onRepeatExpense: (ExpenseEntity) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onSaveRecurringExpense: (String?, String, String, String, String, Boolean) -> Boolean,
    onToggleRecurringActive: (String, Boolean) -> Unit,
    onDeleteRecurringExpense: (String) -> Unit,
    onPostRecurringExpense: (RecurringExpenseEntity) -> Unit,
    onLoadMore: () -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val listState = rememberLazyListState()
    var showRecurringDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    val runningTotals = remember(uiState.pagedExpenses) {
        var acc = 0.0
        val out = MutableList(uiState.pagedExpenses.size) { 0.0 }
        for (i in uiState.pagedExpenses.indices.reversed()) {
            acc = FormatUtils.roundMoney(acc + uiState.pagedExpenses[i].amount)
            out[i] = acc
        }
        out
    }

    LaunchedEffect(listState, uiState.pagedExpenses.size, uiState.expensesFilteredCount) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 5
        }
            .distinctUntilChanged()
            .collect { nearBottom ->
                if (nearBottom && uiState.pagedExpenses.size < uiState.expensesFilteredCount) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("expenses_ledger_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "expenses_header_and_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerActionHeader(
                    title = "${str.tileExpensesLog} (${uiState.expensesFilteredCount})",
                    actionContent = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { showRecurringDialog = true },
                                border = BorderStroke(1.dp, hc.cardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.textSecondary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 42.dp)
                            ) {
                                Text(str.manageRecurringBtn, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onOpenAddExpense,
                                border = BorderStroke(1.dp, hc.goldBadgeBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.gold),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .testTag("expenses_add_button")
                            ) {
                                Text(str.tileNewExpense, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )

                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompactDateSearchBar(
                            query = uiState.screenSearchQuery,
                            onQueryChange = onSearchQueryChange,
                            datePreset = uiState.dateFilterPreset,
                            specificDateIso = uiState.specificDateIso,
                            onPresetChange = onDatePresetChange,
                            onClearAll = onClearSearchAndDate,
                            placeholder = str.searchExpensesHint,
                            testTagPrefix = "expenses",
                            onDismissSearch = onDismissSearch
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = uiState.expensesCategoryFilter.isEmpty(),
                                onClick = { onCategoryFilterChange("") },
                                label = { Text(str.allCategoriesFilter, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.gold,
                                    selectedLabelColor = hc.onGold,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                )
                            )
                            uiState.allExpenseCategories.forEach { cat ->
                                val selected = uiState.expensesCategoryFilter == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { onCategoryFilterChange(if (selected) "" else cat) },
                                    label = {
                                        Text(
                                            FormatUtils.expenseCategoryDisplay(cat),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = hc.gold,
                                        selectedLabelColor = hc.onGold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                LedgerExportActionBar(
                    onPreviewPdf = onPreviewReport,
                    onPrint = onPrintReport,
                    onSharePdf = onSharePdf,
                    onShareText = onShareText,
                    testTagPrefix = "expenses_export"
                )
            }
        }

        item(key = "expenses_table_header") {
            StatementTableHeader()
        }

        if (uiState.pagedExpenses.isEmpty()) {
            item(key = "expenses_empty") {
                EmptyTableRowMessage(message = str.noMatchingExpenses)
            }
        } else {
            itemsIndexed(uiState.pagedExpenses, key = { _, e -> e.id }) { idx, e ->
                val dateText = FormatUtils.formatPhoneDate(e.date, context, str.lang.code, e.date)
                val catLabel = FormatUtils.expenseCategoryDisplay(e.category)
                val runBal = runningTotals.getOrNull(idx) ?: e.amount
                val actions = buildList {
                    add(StatementRowAction(str.edit, { onEditExpense(e) }))
                    add(StatementRowAction(str.repeat, { onRepeatExpense(e) }))
                    e.receiptId?.let { rId ->
                        add(StatementRowAction(str.viewReceipt, { onViewReceipt(rId, catLabel, e.description) }))
                    }
                    add(StatementRowAction(str.delete, { pendingDelete = e }, isDestructive = true))
                }
                StatementTableRow(
                    dateText = dateText,
                    statementTitle = e.description,
                    statementSubtitle = catLabel,
                    movementText = FormatUtils.money(e.amount, cur),
                    movementColor = hc.red,
                    balanceText = FormatUtils.money(runBal, cur),
                    balanceColor = hc.textPrimary,
                    actions = actions,
                    isOddRow = idx % 2 == 1
                )
            }
        }

        if (uiState.pagedExpenses.size < uiState.expensesFilteredCount) {
            item(key = "expenses_load_more") {
                TextButton(
                    onClick = onLoadMore,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) {
                    Text("+50 (${uiState.pagedExpenses.size} / ${uiState.expensesFilteredCount})", color = hc.gold)
                }
            }
        }

        item(key = "expenses_footer") {
            StatementSummaryFooter(
                count = uiState.expensesFilteredCount,
                totalLabel = str.expensesWord,
                totalValue = FormatUtils.money(uiState.expensesFilteredTotal, cur),
                totalColor = hc.red
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    if (showRecurringDialog) {
        RecurringBillsDialog(
            recurringExpenses = uiState.recurringExpenses,
            expenseCategories = uiState.allExpenseCategories,
            currency = cur,
            onSaveRecurring = onSaveRecurringExpense,
            onToggleActive = onToggleRecurringActive,
            onDeleteRecurring = onDeleteRecurringExpense,
            onPostNow = onPostRecurringExpense,
            onDismiss = { showRecurringDialog = false }
        )
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = str.deleteExpenseTitle,
            message = "${target.description} — ${FormatUtils.money(target.amount, cur)}\n${str.deleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeleteExpense(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
internal fun LedgerActionHeader(
    title: String,
    actionContent: @Composable () -> Unit
) {
    val hc = HesabTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = hc.textPrimary,
            modifier = Modifier.weight(1f)
        )
        actionContent()
    }
}

@Composable
internal fun EmptyTableRowMessage(message: String) {
    val hc = HesabTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(hc.card, RoundedCornerShape(8.dp))
            .padding(vertical = 28.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = hc.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}
