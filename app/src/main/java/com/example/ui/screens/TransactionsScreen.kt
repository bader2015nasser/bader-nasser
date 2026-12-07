package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShopEntity
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.data.util.MediaStorage
import com.example.ui.HesabUiState
import com.example.ui.ReceiptKind
import com.example.ui.TransactionTab
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CategorySelectorWithAdd
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.ReceiptAttachmentBox
import com.example.ui.components.RecurringBillsDialog
import com.example.ui.components.SearchToggleIconButton
import com.example.ui.components.SectionCard
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun TransactionsScreen(
    uiState: HesabUiState,
    mediaStorage: MediaStorage,
    onSelectTab: (TransactionTab) -> Unit,
    onSelectPurchaseShop: (String?) -> Unit,
    onSelectPaymentShop: (String?) -> Unit,
    onQuickPayShop: (String) -> Unit,
    onOpenShopPurchases: (shopId: String, showHistoryFirst: Boolean) -> Unit,
    onSaveShop: (name: String, category: String, phone: String, openingRaw: String, dueDate: String) -> Boolean,
    onEditShop: (ShopEntity) -> Unit,
    onCancelEditShop: () -> Unit,
    onDeleteShop: (String) -> Unit,
    onAddShopCategory: (String) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onShareShop: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit,
    onConsumePrefilledPayShop: () -> Unit,
    onConsumePrefilledPurchaseDesc: () -> Unit,
    onConsumePrefilledExpense: () -> Unit,
    onSavePurchase: (shopId: String, date: String, desc: String, amountRaw: String, paidRaw: String, removeExistingReceipt: Boolean) -> Boolean,
    onEditPurchase: (PurchaseEntity) -> Unit,
    onRepeatPurchase: (PurchaseEntity) -> Unit,
    onCancelEditPurchase: () -> Unit,
    onDeletePurchase: (PurchaseEntity) -> Unit,
    onSavePayment: (shopId: String, date: String, amountRaw: String, note: String, removeExistingReceipt: Boolean) -> Boolean,
    onEditPayment: (PaymentEntity) -> Unit,
    onCancelEditPayment: () -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onSaveExpense: (category: String, date: String, desc: String, amountRaw: String, removeExistingReceipt: Boolean) -> Boolean,
    onEditExpense: (ExpenseEntity) -> Unit,
    onRepeatExpense: (ExpenseEntity) -> Unit,
    onCancelEditExpense: () -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddExpenseCategory: (String) -> Unit,
    onSaveRecurringExpense: (String?, String, String, String, String, Boolean) -> Boolean,
    onToggleRecurringActive: (String, Boolean) -> Unit,
    onDeleteRecurringExpense: (String) -> Unit,
    onPostRecurringExpense: (RecurringExpenseEntity) -> Unit,
    onAttachReceipt: (ReceiptKind, Uri) -> Unit,
    onClearDraftReceipt: (ReceiptKind) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onPurchasesSearchChange: (String) -> Unit,
    onPurchasesFilterChange: (String) -> Unit,
    onPurchasesShopFilterChange: (String) -> Unit,
    onLoadMorePurchases: () -> Unit,
    onPaymentsSearchChange: (String) -> Unit,
    onPaymentsFilterChange: (String) -> Unit,
    onLoadMorePayments: () -> Unit,
    onExpensesSearchChange: (String) -> Unit,
    onExpensesFilterChange: (String) -> Unit,
    onExpensesCategoryFilterChange: (String) -> Unit,
    onLoadMoreExpenses: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            val tabs = listOf(
                TransactionTab.PURCHASES to str.tabPurchases,
                TransactionTab.PAYMENTS to str.tabPayments,
                TransactionTab.EXPENSES to str.tabExpenses
            )
            tabs.forEachIndexed { index, (tab, title) ->
                SegmentedButton(
                    selected = uiState.transactionTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = hc.gold,
                        activeContentColor = hc.onGold,
                        activeBorderColor = hc.gold,
                        inactiveContainerColor = hc.card,
                        inactiveContentColor = hc.textSecondary,
                        inactiveBorderColor = hc.cardBorder
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tx_tab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (uiState.transactionTab == tab) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        when (uiState.transactionTab) {
            TransactionTab.PURCHASES -> ShopFirstPurchasesTab(
                uiState = uiState,
                mediaStorage = mediaStorage,
                onSelectShop = onSelectPurchaseShop,
                onQuickPayShop = onQuickPayShop,
                onSaveShop = onSaveShop,
                onEditShop = onEditShop,
                onCancelEditShop = onCancelEditShop,
                onDeleteShop = onDeleteShop,
                onAddShopCategory = onAddShopCategory,
                onOpenShopStatement = onOpenShopStatement,
                onShareShop = onShareShop,
                onNotify = onNotify,
                onConsumePrefilledPurchaseDesc = onConsumePrefilledPurchaseDesc,
                onSavePurchase = onSavePurchase,
                onEditPurchase = onEditPurchase,
                onRepeatPurchase = onRepeatPurchase,
                onCancelEditPurchase = onCancelEditPurchase,
                onDeletePurchase = onDeletePurchase,
                onAttachReceipt = { onAttachReceipt(ReceiptKind.PURCHASE, it) },
                onClearDraft = { onClearDraftReceipt(ReceiptKind.PURCHASE) },
                onViewReceipt = onViewReceipt,
                onPurchasesSearchChange = onPurchasesSearchChange,
                onPurchasesFilterChange = onPurchasesFilterChange,
                onPurchasesShopFilterChange = onPurchasesShopFilterChange,
                onLoadMorePurchases = onLoadMorePurchases
            )
            TransactionTab.PAYMENTS -> ShopFirstPaymentsTab(
                uiState = uiState,
                mediaStorage = mediaStorage,
                onSelectShop = onSelectPaymentShop,
                onOpenShopPurchases = onOpenShopPurchases,
                onSaveShop = onSaveShop,
                onEditShop = onEditShop,
                onCancelEditShop = onCancelEditShop,
                onDeleteShop = onDeleteShop,
                onAddShopCategory = onAddShopCategory,
                onOpenShopStatement = onOpenShopStatement,
                onShareShop = onShareShop,
                onNotify = onNotify,
                onConsumePrefilledPayShop = onConsumePrefilledPayShop,
                onSavePayment = onSavePayment,
                onEditPayment = onEditPayment,
                onCancelEditPayment = onCancelEditPayment,
                onDeletePayment = onDeletePayment,
                onAttachReceipt = { onAttachReceipt(ReceiptKind.PAYMENT, it) },
                onClearDraft = { onClearDraftReceipt(ReceiptKind.PAYMENT) },
                onViewReceipt = onViewReceipt,
                onPaymentsSearchChange = onPaymentsSearchChange,
                onPaymentsFilterChange = onPaymentsFilterChange,
                onLoadMorePayments = onLoadMorePayments
            )
            TransactionTab.EXPENSES -> ExpensesTab(
                uiState = uiState,
                mediaStorage = mediaStorage,
                onConsumePrefilledExpense = onConsumePrefilledExpense,
                onSaveExpense = onSaveExpense,
                onEditExpense = onEditExpense,
                onRepeatExpense = onRepeatExpense,
                onCancelEditExpense = onCancelEditExpense,
                onDeleteExpense = onDeleteExpense,
                onAddExpenseCategory = onAddExpenseCategory,
                onSaveRecurringExpense = onSaveRecurringExpense,
                onToggleRecurringActive = onToggleRecurringActive,
                onDeleteRecurringExpense = onDeleteRecurringExpense,
                onPostRecurringExpense = onPostRecurringExpense,
                onAttachReceipt = { onAttachReceipt(ReceiptKind.EXPENSE, it) },
                onClearDraft = { onClearDraftReceipt(ReceiptKind.EXPENSE) },
                onViewReceipt = onViewReceipt,
                onSearchChange = onExpensesSearchChange,
                onFilterChange = onExpensesFilterChange,
                onCategoryFilterChange = onExpensesCategoryFilterChange,
                onLoadMore = onLoadMoreExpenses
            )
        }
    }
}

@Composable
private fun CollapsibleFormToggleButton(
    label: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    val hc = HesabTheme.colors
    Button(
        onClick = onToggle,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (expanded) hc.surfaceElevated else hc.gold,
            contentColor = if (expanded) hc.gold else hc.onGold
        ),
        shape = RoundedCornerShape(14.dp),
        border = if (expanded) BorderStroke(1.dp, hc.goldBadgeBorder) else null,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpensesTab(
    uiState: HesabUiState,
    mediaStorage: MediaStorage,
    onConsumePrefilledExpense: () -> Unit,
    onSaveExpense: (String, String, String, String, Boolean) -> Boolean,
    onEditExpense: (ExpenseEntity) -> Unit,
    onRepeatExpense: (ExpenseEntity) -> Unit,
    onCancelEditExpense: () -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddExpenseCategory: (String) -> Unit,
    onSaveRecurringExpense: (String?, String, String, String, String, Boolean) -> Boolean,
    onToggleRecurringActive: (String, Boolean) -> Unit,
    onDeleteRecurringExpense: (String) -> Unit,
    onPostRecurringExpense: (RecurringExpenseEntity) -> Unit,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onLoadMore: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val editing = uiState.editingExpense
    var isFormExpanded by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(uiState.allExpenseCategories.firstOrNull() ?: "طعام") }
    var date by remember { mutableStateOf(FormatUtils.todayISO()) }
    var desc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var removeExistingReceipt by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showRecurringDialog by remember { mutableStateOf(false) }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(editing) {
        if (editing != null) {
            category = editing.category
            date = editing.date
            desc = editing.description
            amount = FormatUtils.formatInputNumber(editing.amount)
            removeExistingReceipt = false
            isFormExpanded = true
        }
    }

    LaunchedEffect(uiState.openQuickTxTick) {
        if (uiState.openQuickTxTick > 0L && uiState.transactionTab == TransactionTab.EXPENSES) {
            isFormExpanded = true
        }
    }

    LaunchedEffect(
        uiState.prefilledExpenseCategory,
        uiState.prefilledExpenseDesc,
        uiState.prefilledExpenseAmount
    ) {
        val preCat = uiState.prefilledExpenseCategory
        val preDesc = uiState.prefilledExpenseDesc
        val preAmt = uiState.prefilledExpenseAmount
        if (!preDesc.isNullOrBlank() || !preAmt.isNullOrBlank()) {
            if (!preCat.isNullOrBlank()) category = preCat
            if (!preDesc.isNullOrBlank()) desc = preDesc
            if (!preAmt.isNullOrBlank()) amount = preAmt
            isFormExpanded = true
            onConsumePrefilledExpense()
        }
    }

    val selectedCatBudget = remember(uiState.categoryBudgetStatuses, category) {
        uiState.categoryBudgetStatuses.find { it.category == category }
    }
    val listState = rememberLazyListState()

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
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(
                title = str.recurringBillsTitle,
                trailing = {
                    FilledTonalButton(
                        onClick = { showRecurringDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = hc.surfaceElevated,
                            contentColor = hc.gold
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("manage_recurring_bills_button")
                    ) {
                        Icon(Icons.Rounded.EventRepeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(str.manageRecurringBtn, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                    }
                }
            ) {
                if (uiState.dueRecurringBills.isEmpty()) {
                    Text(
                        text = if (uiState.recurringExpenses.isEmpty()) str.noRecurringBills else str.billPostedThisMonth,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                } else {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(uiState.dueRecurringBills, key = { it.id }) { bill ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = hc.surfaceElevated,
                                border = BorderStroke(1.dp, hc.goldBadgeBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = bill.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = hc.textPrimary
                                        )
                                        Text(
                                            text = FormatUtils.money(bill.amount, cur),
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = hc.red
                                        )
                                    }
                                    Button(
                                        onClick = { onPostRecurringExpense(bill) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = hc.gold,
                                            contentColor = hc.onGold
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text(str.postNow, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CollapsibleFormToggleButton(
                    label = if (editing != null) str.editExpenseTitle else str.recordExpenseToggle,
                    expanded = isFormExpanded,
                    onToggle = { isFormExpanded = !isFormExpanded },
                    testTag = "toggle_expense_form_button"
                )
                AnimatedVisibility(visible = isFormExpanded) {
                    SectionCard(title = if (editing != null) str.editExpenseTitle else str.recordExpenseTitle) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CategorySelectorWithAdd(
                                label = str.categoryLabel,
                                categories = uiState.allExpenseCategories,
                                selectedCategory = category,
                                onCategorySelected = { category = it },
                                onAddCategory = onAddExpenseCategory,
                                dialogTitle = str.newExpenseCategoryTitle,
                                categoryDisplay = FormatUtils::expenseCategoryDisplay
                            )

                            if (selectedCatBudget != null) {
                                val tone = when {
                                    selectedCatBudget.isOverBudget -> NoticeTone.ERROR
                                    selectedCatBudget.isNearLimit -> NoticeTone.WARN
                                    else -> NoticeTone.OK
                                }
                                NoticeBanner(
                                    text = "${selectedCatBudget.category}: ${FormatUtils.money(selectedCatBudget.spentThisMonth, cur)} / ${FormatUtils.money(selectedCatBudget.monthlyLimit, cur)} (${selectedCatBudget.percent}%)",
                                    tone = tone
                                )
                            }

                            DatePickerField(
                                label = str.dateLabel,
                                value = date,
                                onValueChange = { date = it }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = desc,
                                    onValueChange = { desc = it },
                                    label = { Text(str.expenseDescRequired) },
                                    placeholder = { Text(str.expenseDescPlaceholder) },
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .heightIn(min = 52.dp)
                                        .testTag("expense_desc_input")
                                )
                                OutlinedTextField(
                                    value = amount,
                                    onValueChange = { amount = it },
                                    label = { Text(str.amountRequired) },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .heightIn(min = 52.dp)
                                        .testTag("expense_amount_input")
                                )
                            }

                            if (editing?.receiptId != null && !removeExistingReceipt && uiState.draftExpenseReceipt == null) {
                                NoticeBanner(
                                    text = str.expenseReceiptAttached,
                                    tone = NoticeTone.OK,
                                    actionLabel = str.removeReceiptExp,
                                    onAction = { removeExistingReceipt = true }
                                )
                            }

                            ReceiptAttachmentBox(
                                label = str.receiptExpensePhotoOptional,
                                draftReceipt = uiState.draftExpenseReceipt,
                                mediaStorage = mediaStorage,
                                onImageUriPicked = onAttachReceipt,
                                onClearDraft = onClearDraft
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val saved = onSaveExpense(
                                            category,
                                            date,
                                            desc,
                                            amount,
                                            removeExistingReceipt
                                        )
                                        if (saved) {
                                            desc = ""
                                            amount = ""
                                            date = FormatUtils.todayISO()
                                            removeExistingReceipt = false
                                            isFormExpanded = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = hc.gold,
                                        contentColor = hc.onGold
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("save_expense_button")
                                ) {
                                    Text(
                                        text = if (editing != null) str.saveChanges else str.saveExpenseBtn,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (editing != null) onCancelEditExpense()
                                        desc = ""
                                        amount = ""
                                        date = FormatUtils.todayISO()
                                        removeExistingReceipt = false
                                        isFormExpanded = false
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(str.cancel)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            val hasActiveExpenseFilter = uiState.expensesSearchQuery.isNotBlank() ||
                uiState.expensesFilterMode != "ALL" ||
                uiState.expensesCategoryFilter.isNotEmpty()
            SectionCard(
                title = "${str.expensesLogTitle} (${uiState.expensesFilteredCount} / ${uiState.totalExpensesCount})",
                trailing = {
                    SearchToggleIconButton(
                        expanded = searchExpanded,
                        hasActiveFilter = hasActiveExpenseFilter,
                        onClick = { searchExpanded = !searchExpanded },
                        contentDescription = str.searchBtnLabel,
                        testTag = "expenses_search_toggle_button"
                    )
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedVisibility(visible = searchExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.expensesSearchQuery,
                                onValueChange = onSearchChange,
                                placeholder = { Text(str.searchExpensesHint) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = if (uiState.expensesSearchQuery.isNotBlank()) {
                                    {
                                        IconButton(onClick = { onSearchChange("") }) {
                                            Icon(Icons.Rounded.Close, contentDescription = str.cancel)
                                        }
                                    }
                                } else null,
                                textStyle = MaterialTheme.typography.bodyLarge,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("expenses_search_input")
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val filters = listOf(
                                    "ALL" to str.all,
                                    "RECEIPT" to str.withReceipt,
                                    "MONTH" to str.thisMonth
                                )
                                filters.forEach { (key, label) ->
                                    val selected = uiState.expensesFilterMode == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onFilterChange(key) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = hc.gold,
                                            selectedLabelColor = hc.onGold,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.textSecondary
                                        ),
                                        label = { Text(label, textAlign = TextAlign.Center) }
                                    )
                                }
                            }
                            if (uiState.totalExpensesCount > 0 || uiState.expensesCategoryFilter.isNotEmpty()) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val allSelected = uiState.expensesCategoryFilter.isEmpty()
                                    FilterChip(
                                        selected = allSelected,
                                        onClick = { onCategoryFilterChange("") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = hc.gold,
                                            selectedLabelColor = hc.onGold,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.textSecondary
                                        ),
                                        label = { Text(str.allCategoriesFilter, textAlign = TextAlign.Center) }
                                    )
                                    uiState.allExpenseCategories.forEach { cat ->
                                        val selected = uiState.expensesCategoryFilter == cat
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                onCategoryFilterChange(
                                                    if (uiState.expensesCategoryFilter == cat) "" else cat
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = hc.gold,
                                                selectedLabelColor = hc.onGold,
                                                containerColor = hc.surfaceElevated,
                                                labelColor = hc.textSecondary
                                            ),
                                            label = { Text(FormatUtils.expenseCategoryDisplay(cat), textAlign = TextAlign.Center) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (uiState.expensesFilteredCount > 0) {
                        Text(
                            text = FormatUtils.money(uiState.expensesFilteredTotal, cur),
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = hc.red,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        EmptyStateBox(icon = Icons.Rounded.Receipt, message = str.noMatchingExpenses)
                    }
                }
            }
        }

        items(uiState.pagedExpenses, key = { it.id }) { e ->
            val dateText = FormatUtils.formatPhoneDate(e.date, context, str.lang.code, e.date)
            var showCardMenu by remember(e.id) { mutableStateOf(false) }

            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = FormatUtils.expenseCategoryDisplay(e.category),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        Text(
                            text = "$dateText · ${e.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = FormatUtils.money(e.amount, cur),
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = hc.red
                        )
                        Box {
                            IconButton(
                                onClick = { showCardMenu = true },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = str.delete, tint = hc.textSecondary)
                            }
                            DropdownMenu(
                                expanded = showCardMenu,
                                onDismissRequest = { showCardMenu = false },
                                containerColor = hc.card
                            ) {
                                DropdownMenuItem(
                                    text = { Text(str.delete, color = hc.red, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        showCardMenu = false
                                        pendingDelete = e
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (e.receiptId != null) {
                        FilledTonalButton(
                            onClick = { onViewReceipt(e.receiptId, "${str.expensesWord} · ${e.category}", e.date) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = hc.greenBadgeBg,
                                contentColor = hc.green
                            ),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(str.viewReceipt, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onRepeatExpense(e)
                            isFormExpanded = true
                        },
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(str.repeat, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                    }
                    OutlinedButton(
                        onClick = { onEditExpense(e) },
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text(str.edit, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        if (uiState.pagedExpenses.size < uiState.expensesFilteredCount) {
            item(key = "load_more_expenses") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        onClick = onLoadMore,
                        modifier = Modifier.heightIn(min = 46.dp)
                    ) {
                        Text("+50 (${uiState.pagedExpenses.size} / ${uiState.expensesFilteredCount})", color = hc.gold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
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
