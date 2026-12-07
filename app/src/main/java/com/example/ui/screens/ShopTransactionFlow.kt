package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ShopEntity
import com.example.data.util.AppStrings
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.data.util.MediaStorage
import com.example.ui.HesabUiState
import com.example.ui.ShopBalance
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.ReceiptAttachmentBox
import com.example.ui.components.SearchToggleIconButton
import com.example.ui.components.SectionCard
import com.example.ui.theme.HesabSemanticColors
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

private val BrandDarkNavy = Color(0xFF0B131E)
private val BrandDarkNavyInset = Color(0xFF142030)
private val BrandGold = Color(0xFFE5B54B)
private val BrandOnGold = Color(0xFF0B131E)
private val BrandTextLight = Color(0xFFF8FAFC)
private val BrandTextMuted = Color(0xFFCBD5E1)
private val SemanticDebtRed = Color(0xFFEF4444)
private val SemanticCreditGreen = Color(0xFF22C55E)

private sealed interface ShopMovementItem {
    val sortDate: String
    val sortCreatedAt: String

    data class PurchaseMove(val purchase: PurchaseEntity) : ShopMovementItem {
        override val sortDate: String get() = purchase.date
        override val sortCreatedAt: String get() = purchase.createdAt
    }

    data class PaymentMove(val payment: PaymentEntity) : ShopMovementItem {
        override val sortDate: String get() = payment.date
        override val sortCreatedAt: String get() = payment.createdAt
    }
}

@Composable
internal fun ShopFirstPurchasesTab(
    uiState: HesabUiState,
    mediaStorage: MediaStorage,
    onSelectShop: (String?) -> Unit,
    onQuickPayShop: (String) -> Unit,
    onSaveShop: (String, String, String, String, String) -> Boolean,
    onEditShop: (ShopEntity) -> Unit,
    onCancelEditShop: () -> Unit,
    onDeleteShop: (String) -> Unit,
    onAddShopCategory: (String) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onShareShop: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit,
    onConsumePrefilledPurchaseDesc: () -> Unit,
    onSavePurchase: (String, String, String, String, String, Boolean) -> Boolean,
    onEditPurchase: (PurchaseEntity) -> Unit,
    onRepeatPurchase: (PurchaseEntity) -> Unit,
    onCancelEditPurchase: () -> Unit,
    onDeletePurchase: (PurchaseEntity) -> Unit,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onPurchasesSearchChange: (String) -> Unit,
    onPurchasesFilterChange: (String) -> Unit,
    onPurchasesShopFilterChange: (String) -> Unit,
    onLoadMorePurchases: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val activeShopId = uiState.activePurchaseShopId
    val activeShopBal = remember(uiState.shopBalances, activeShopId) {
        activeShopId?.let { id -> uiState.shopBalances.find { it.shop.id == id } }
    }
    var showAllShopsLogView by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.openAddShopTick) {
        if (uiState.openAddShopTick > 0L) {
            showAllShopsLogView = false
        }
    }

    if (activeShopBal == null) {
        if (!showAllShopsLogView) {
            MergedShopsDirectory(
                uiState = uiState,
                modeIsPayment = false,
                onNewInvoice = { shopId -> onSelectShop(shopId) },
                onQuickPay = onQuickPayShop,
                onOpenStatement = onOpenShopStatement,
                onSaveShop = onSaveShop,
                onEditShop = onEditShop,
                onCancelEdit = onCancelEditShop,
                onDeleteShop = onDeleteShop,
                onAddShopCategory = onAddShopCategory,
                onShareShop = onShareShop,
                onNotify = onNotify,
                onCardClick = { shopId -> onSelectShop(shopId) },
                topExtraContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DirectoryOrLogSwitch(
                            showingLog = false,
                            directoryLabel = str.shopsDirectoryViewLabel,
                            logLabel = "${str.purchasesLogTitle} (${uiState.totalPurchasesCount})",
                            onToggle = { showAllShopsLogView = it },
                            directoryTestTag = "purchases_directory_mode_tab",
                            logTestTag = "purchases_all_log_mode_tab"
                        )
                        if (!uiState.prefilledPurchaseDesc.isNullOrBlank()) {
                            NoticeBanner(
                                text = "${str.purchaseDescRequired}: ${uiState.prefilledPurchaseDesc}",
                                tone = NoticeTone.WARN
                            )
                        }
                    }
                }
            )
        } else {
            AllShopsPurchasesScreenView(
                uiState = uiState,
                str = str,
                hc = hc,
                context = context,
                onBackToDirectory = { showAllShopsLogView = false },
                onOpenShopInvoice = { shopId ->
                    showAllShopsLogView = false
                    onSelectShop(shopId)
                },
                onSearchChange = onPurchasesSearchChange,
                onFilterChange = onPurchasesFilterChange,
                onShopFilterChange = onPurchasesShopFilterChange,
                onLoadMore = onLoadMorePurchases,
                onRepeatPurchase = {
                    showAllShopsLogView = false
                    onRepeatPurchase(it)
                },
                onEditPurchase = {
                    showAllShopsLogView = false
                    onEditPurchase(it)
                },
                onDeletePurchase = onDeletePurchase,
                onViewReceipt = onViewReceipt
            )
        }
    } else {
        ShopPurchaseWorkspace(
            uiState = uiState,
            activeShopBal = activeShopBal,
            mediaStorage = mediaStorage,
            onChangeShop = {
                if (uiState.editingPurchase != null) onCancelEditPurchase()
                onSelectShop(null)
            },
            onConsumePrefilledPurchaseDesc = onConsumePrefilledPurchaseDesc,
            onSavePurchase = onSavePurchase,
            onEditPurchase = onEditPurchase,
            onRepeatPurchase = onRepeatPurchase,
            onCancelEditPurchase = onCancelEditPurchase,
            onDeletePurchase = onDeletePurchase,
            onAttachReceipt = onAttachReceipt,
            onClearDraft = onClearDraft,
            onViewReceipt = onViewReceipt,
            onPurchasesSearchChange = onPurchasesSearchChange,
            onPurchasesFilterChange = onPurchasesFilterChange,
            onPurchasesShopFilterChange = onPurchasesShopFilterChange,
            onLoadMorePurchases = onLoadMorePurchases
        )
    }
}

@Composable
internal fun ShopFirstPaymentsTab(
    uiState: HesabUiState,
    mediaStorage: MediaStorage,
    onSelectShop: (String?) -> Unit,
    onOpenShopPurchases: (shopId: String, showHistoryFirst: Boolean) -> Unit,
    onSaveShop: (String, String, String, String, String) -> Boolean,
    onEditShop: (ShopEntity) -> Unit,
    onCancelEditShop: () -> Unit,
    onDeleteShop: (String) -> Unit,
    onAddShopCategory: (String) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onShareShop: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit,
    onConsumePrefilledPayShop: () -> Unit,
    onSavePayment: (String, String, String, String, Boolean) -> Boolean,
    onEditPayment: (PaymentEntity) -> Unit,
    onCancelEditPayment: () -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onPaymentsSearchChange: (String) -> Unit,
    onPaymentsFilterChange: (String) -> Unit,
    onLoadMorePayments: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val activeShopId = uiState.activePaymentShopId
    val activeShopBal = remember(uiState.shopBalances, activeShopId) {
        activeShopId?.let { id -> uiState.shopBalances.find { it.shop.id == id } }
    }
    var showAllShopsLogView by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.openAddShopTick) {
        if (uiState.openAddShopTick > 0L) {
            showAllShopsLogView = false
        }
    }

    if (activeShopBal == null) {
        if (!showAllShopsLogView) {
            MergedShopsDirectory(
                uiState = uiState,
                modeIsPayment = true,
                onNewInvoice = { shopId -> onOpenShopPurchases(shopId, false) },
                onQuickPay = { shopId -> onSelectShop(shopId) },
                onOpenStatement = onOpenShopStatement,
                onSaveShop = onSaveShop,
                onEditShop = onEditShop,
                onCancelEdit = onCancelEditShop,
                onDeleteShop = onDeleteShop,
                onAddShopCategory = onAddShopCategory,
                onShareShop = onShareShop,
                onNotify = onNotify,
                onCardClick = { shopId -> onSelectShop(shopId) },
                topExtraContent = {
                    DirectoryOrLogSwitch(
                        showingLog = false,
                        directoryLabel = str.shopsDirectoryViewLabel,
                        logLabel = "${str.paymentsLogTitle} (${uiState.totalPaymentsCount})",
                        onToggle = { showAllShopsLogView = it },
                        directoryTestTag = "payments_directory_mode_tab",
                        logTestTag = "payments_all_log_mode_tab"
                    )
                }
            )
        } else {
            AllShopsPaymentsScreenView(
                uiState = uiState,
                str = str,
                hc = hc,
                context = context,
                onBackToDirectory = { showAllShopsLogView = false },
                onSearchChange = onPaymentsSearchChange,
                onFilterChange = onPaymentsFilterChange,
                onLoadMore = onLoadMorePayments,
                onEditPayment = {
                    showAllShopsLogView = false
                    onEditPayment(it)
                },
                onDeletePayment = onDeletePayment,
                onViewReceipt = onViewReceipt
            )
        }
    } else {
        ShopPaymentWorkspace(
            uiState = uiState,
            activeShopBal = activeShopBal,
            mediaStorage = mediaStorage,
            onChangeShop = {
                if (uiState.editingPayment != null) onCancelEditPayment()
                onSelectShop(null)
            },
            onConsumePrefilledPayShop = onConsumePrefilledPayShop,
            onSavePayment = onSavePayment,
            onEditPayment = onEditPayment,
            onCancelEditPayment = onCancelEditPayment,
            onDeletePayment = onDeletePayment,
            onAttachReceipt = onAttachReceipt,
            onClearDraft = onClearDraft,
            onViewReceipt = onViewReceipt,
            onPaymentsSearchChange = onPaymentsSearchChange,
            onPaymentsFilterChange = onPaymentsFilterChange,
            onLoadMorePayments = onLoadMorePayments
        )
    }
}

@Composable
private fun DirectoryOrLogSwitch(
    showingLog: Boolean,
    directoryLabel: String,
    logLabel: String,
    onToggle: (Boolean) -> Unit,
    directoryTestTag: String,
    logTestTag: String
) {
    val hc = HesabTheme.colors
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        val options = listOf(
            (false to directoryLabel) to directoryTestTag,
            (true to logLabel) to logTestTag
        )
        options.forEachIndexed { index, (pair, tag) ->
            val (isLog, label) = pair
            val selected = showingLog == isLog
            SegmentedButton(
                selected = selected,
                onClick = { onToggle(isLog) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = BrandGold,
                    activeContentColor = BrandOnGold,
                    activeBorderColor = BrandGold,
                    inactiveContainerColor = hc.card,
                    inactiveContentColor = hc.textSecondary,
                    inactiveBorderColor = hc.cardBorder
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(tag)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopPurchaseWorkspace(
    uiState: HesabUiState,
    activeShopBal: ShopBalance,
    mediaStorage: MediaStorage,
    onChangeShop: () -> Unit,
    onConsumePrefilledPurchaseDesc: () -> Unit,
    onSavePurchase: (String, String, String, String, String, Boolean) -> Boolean,
    onEditPurchase: (PurchaseEntity) -> Unit,
    onRepeatPurchase: (PurchaseEntity) -> Unit,
    onCancelEditPurchase: () -> Unit,
    onDeletePurchase: (PurchaseEntity) -> Unit,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onPurchasesSearchChange: (String) -> Unit,
    onPurchasesFilterChange: (String) -> Unit,
    onPurchasesShopFilterChange: (String) -> Unit,
    onLoadMorePurchases: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val editing = uiState.editingPurchase
    val activeShopId = activeShopBal.shop.id

    var innerTab by remember(activeShopId) { mutableIntStateOf(0) }
    var logScope by remember(activeShopId) { mutableStateOf("THIS_SHOP") }
    var thisShopFilterExpanded by rememberSaveable(activeShopId) { mutableStateOf(false) }
    var historyFilter by remember(activeShopId) { mutableStateOf("ALL") }
    var date by remember(activeShopId) { mutableStateOf(FormatUtils.todayISO()) }
    var desc by remember(activeShopId) { mutableStateOf("") }
    var amount by remember(activeShopId) { mutableStateOf("") }
    var paid by remember(activeShopId) { mutableStateOf("0") }
    var removeExistingReceipt by remember(activeShopId) { mutableStateOf(false) }
    var justSavedInvoice by remember(activeShopId) { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PurchaseEntity?>(null) }

    BackHandler {
        onChangeShop()
    }

    LaunchedEffect(uiState.purchaseInnerHistoryTick) {
        if (uiState.purchaseInnerHistoryTick > 0L) {
            innerTab = 1
        }
    }

    LaunchedEffect(editing) {
        if (editing != null && editing.shopId == activeShopId) {
            date = editing.date
            desc = editing.description
            amount = FormatUtils.formatInputNumber(editing.amount)
            paid = FormatUtils.formatInputNumber(editing.paid)
            removeExistingReceipt = false
            justSavedInvoice = false
            innerTab = 0
        }
    }

    LaunchedEffect(
        activeShopId,
        uiState.prefilledPurchaseShopId,
        uiState.prefilledPurchaseDesc,
        uiState.prefilledPurchaseAmount
    ) {
        val preShop = uiState.prefilledPurchaseShopId
        val preDesc = uiState.prefilledPurchaseDesc
        val preAmt = uiState.prefilledPurchaseAmount
        if ((!preDesc.isNullOrBlank() || !preAmt.isNullOrBlank()) && (preShop.isNullOrBlank() || preShop == activeShopId)) {
            if (!preDesc.isNullOrBlank()) desc = preDesc
            if (!preAmt.isNullOrBlank()) amount = preAmt
            paid = "0"
            justSavedInvoice = false
            innerTab = 0
            onConsumePrefilledPurchaseDesc()
        }
    }

    val resetPurchaseForm = {
        if (editing != null) onCancelEditPurchase()
        onClearDraft()
        date = FormatUtils.todayISO()
        desc = ""
        amount = ""
        paid = "0"
        removeExistingReceipt = false
        justSavedInvoice = false
        innerTab = 0
    }

    val amtVal = FormatUtils.parseLocalizedNumber(amount) ?: 0.0
    val paidVal = FormatUtils.parseLocalizedNumber(paid) ?: 0.0
    val addedDebt = FormatUtils.roundMoney(amtVal - paidVal)

    val combinedMovements = remember(uiState.activePurchaseShopPurchases, uiState.activePurchaseShopPayments, historyFilter) {
        val list = buildList {
            if (historyFilter == "ALL" || historyFilter == "PURCHASES" || historyFilter == "CREDIT") {
                uiState.activePurchaseShopPurchases.forEach { p ->
                    val creditRem = p.amount - p.paid
                    if (historyFilter != "CREDIT" || creditRem > 0.009) {
                        add(ShopMovementItem.PurchaseMove(p))
                    }
                }
            }
            if (historyFilter == "ALL" || historyFilter == "PAYMENTS") {
                uiState.activePurchaseShopPayments.forEach { pay ->
                    add(ShopMovementItem.PaymentMove(pay))
                }
            }
        }
        list.sortedWith(
            compareByDescending<ShopMovementItem> { it.sortDate }
                .thenByDescending { it.sortCreatedAt }
        )
    }

    val listState = rememberLazyListState()
    LaunchedEffect(listState, innerTab, logScope, uiState.pagedPurchases.size, uiState.purchasesFilteredCount) {
        if (innerTab == 1 && logScope == "ALL_SHOPS") {
            snapshotFlow {
                val info = listState.layoutInfo
                val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
                info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 5
            }
                .distinctUntilChanged()
                .collect { nearBottom ->
                    if (nearBottom && uiState.pagedPurchases.size < uiState.purchasesFilteredCount) {
                        onLoadMorePurchases()
                    }
                }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ShopNamedHeroHeader(
                prefix = if (editing != null) str.editPurchaseTitle else str.purchaseInvoicePrefix,
                shopBal = activeShopBal,
                currency = cur,
                balanceLabel = str.shopPreviousBalanceLabel,
                changeShopLabel = str.changeShopBtn,
                changeShopTestTag = "change_purchase_shop_button",
                onChangeShop = onChangeShop
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    (if (editing != null) str.editPurchaseTitle else str.newInvoiceTabLabel) to "invoice_new_tab",
                    str.purchasesLogTitle to "invoice_shop_purchases_tab"
                )
                tabs.forEachIndexed { index, (label, tag) ->
                    SegmentedButton(
                        selected = innerTab == index,
                        onClick = { innerTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BrandGold,
                            activeContentColor = BrandOnGold,
                            activeBorderColor = BrandGold,
                            inactiveContainerColor = hc.card,
                            inactiveContentColor = hc.textSecondary,
                            inactiveBorderColor = hc.cardBorder
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (innerTab == index) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        if (innerTab == 0) {
            if (justSavedInvoice) {
                item {
                    NoticeBanner(
                        text = str.invoiceSavedSuccessMsg,
                        tone = NoticeTone.OK
                    )
                }
            }

            item {
                SectionCard(
                    title = if (editing != null) {
                        "${str.editPurchaseTitle}: ${activeShopBal.shop.name}"
                    } else {
                        "${str.purchaseInvoicePrefix}: ${activeShopBal.shop.name}"
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DatePickerField(
                            label = str.dateLabel,
                            value = date,
                            onValueChange = { date = it }
                        )

                        OutlinedTextField(
                            value = desc,
                            onValueChange = {
                                desc = it
                                if (justSavedInvoice) justSavedInvoice = false
                            },
                            label = { Text(str.purchaseDescRequired) },
                            placeholder = { Text(str.purchaseDescPlaceholder) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("purchase_desc_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = amount,
                                onValueChange = {
                                    amount = it
                                    if (justSavedInvoice) justSavedInvoice = false
                                },
                                label = { Text(str.invoiceTotalRequired) },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("purchase_amount_input")
                            )
                            OutlinedTextField(
                                value = paid,
                                onValueChange = { paid = it },
                                label = { Text(str.paidCashLabel) },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            )
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val isFullCredit = paidVal <= 0.001
                            val isFullCash = amtVal > 0.001 && abs(amtVal - paidVal) <= 0.009
                            FilterChip(
                                selected = isFullCredit,
                                onClick = { paid = "0" },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.redBadgeBg,
                                    selectedLabelColor = SemanticDebtRed,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                ),
                                label = { Text(str.fullCreditChip, textAlign = TextAlign.Center) }
                            )
                            FilterChip(
                                selected = isFullCash,
                                onClick = { paid = amount.ifBlank { "0" } },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.greenBadgeBg,
                                    selectedLabelColor = SemanticCreditGreen,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                ),
                                label = { Text(str.fullCashChip, textAlign = TextAlign.Center) }
                            )
                        }

                        if (editing?.receiptId != null && !removeExistingReceipt && uiState.draftPurchaseReceipt == null) {
                            NoticeBanner(
                                text = str.purchaseReceiptAttached,
                                tone = NoticeTone.OK,
                                actionLabel = str.removeReceipt,
                                onAction = { removeExistingReceipt = true }
                            )
                        }

                        ReceiptAttachmentBox(
                            label = str.receiptPhotoOptional,
                            draftReceipt = uiState.draftPurchaseReceipt,
                            mediaStorage = mediaStorage,
                            onImageUriPicked = onAttachReceipt,
                            onClearDraft = onClearDraft
                        )

                        val (hintText, hintTone) = when {
                            addedDebt > 0.009 -> "${str.statusDebtOwed}: ${FormatUtils.money(addedDebt, cur)}" to NoticeTone.ERROR
                            addedDebt < -0.009 -> "${str.statusCreditYours}: ${FormatUtils.money(abs(addedDebt), cur)}" to NoticeTone.OK
                            else -> str.statusSettled to NoticeTone.OK
                        }
                        NoticeBanner(text = hintText, tone = hintTone)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val saved = onSavePurchase(
                                        activeShopId,
                                        date,
                                        desc,
                                        amount,
                                        paid,
                                        removeExistingReceipt
                                    )
                                    if (saved) {
                                        desc = ""
                                        amount = ""
                                        paid = "0"
                                        date = FormatUtils.todayISO()
                                        removeExistingReceipt = false
                                        justSavedInvoice = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandGold,
                                    contentColor = BrandOnGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_purchase_button")
                            ) {
                                Text(
                                    text = if (editing != null) str.saveChanges else str.saveInvoiceBtn,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { resetPurchaseForm() },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(str.cancel)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                SectionCard(
                    title = if (logScope == "THIS_SHOP") {
                        "${str.purchasesLogTitle} · ${activeShopBal.shop.name}"
                    } else {
                        str.allShopsLogViewLabel
                    },
                    trailing = if (logScope == "THIS_SHOP") {
                        {
                            SearchToggleIconButton(
                                expanded = thisShopFilterExpanded,
                                hasActiveFilter = historyFilter != "ALL",
                                onClick = { thisShopFilterExpanded = !thisShopFilterExpanded },
                                contentDescription = str.searchBtnLabel,
                                testTag = "purchases_this_shop_search_toggle_button"
                            )
                        }
                    } else null
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LogScopeSelectorRow(
                            scope = logScope,
                            thisShopLabel = "${str.thisShopOnlyFilter} (${uiState.activePurchaseShopPurchases.size})",
                            allShopsLabel = "${str.allShopsFilter} (${uiState.totalPurchasesCount})",
                            onScopeChange = { logScope = it },
                            thisShopTag = "purchases_scope_this_shop",
                            allShopsTag = "purchases_scope_all_shops"
                        )

                        AnimatedVisibility(visible = logScope == "THIS_SHOP" && thisShopFilterExpanded) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val filters = listOf(
                                    "ALL" to str.all,
                                    "PURCHASES" to str.purchasesWord,
                                    "CREDIT" to str.creditOnlyFilter,
                                    "PAYMENTS" to str.paymentsWord
                                )
                                filters.forEach { (key, label) ->
                                    val selected = historyFilter == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { historyFilter = key },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrandGold,
                                            selectedLabelColor = BrandOnGold,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.textSecondary
                                        ),
                                        label = { Text(label, textAlign = TextAlign.Center) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (logScope == "THIS_SHOP") {
                if (combinedMovements.isEmpty()) {
                    item {
                        SectionCard {
                            EmptyStateBox(
                                icon = Icons.Rounded.ReceiptLong,
                                message = str.noShopMovementsYet
                            )
                        }
                    }
                } else {
                    items(
                        items = combinedMovements,
                        key = { move ->
                            when (move) {
                                is ShopMovementItem.PurchaseMove -> "sp_pur_${move.purchase.id}"
                                is ShopMovementItem.PaymentMove -> "sp_pay_${move.payment.id}"
                            }
                        }
                    ) { move ->
                        when (move) {
                            is ShopMovementItem.PurchaseMove -> PurchaseLogEntryCard(
                                purchase = move.purchase,
                                shopTitle = null,
                                cur = cur,
                                str = str,
                                hc = hc,
                                context = context,
                                onRepeat = {
                                    onRepeatPurchase(move.purchase)
                                    innerTab = 0
                                },
                                onEdit = {
                                    onEditPurchase(move.purchase)
                                    innerTab = 0
                                },
                                onRequestDelete = { pendingDelete = move.purchase },
                                onViewReceipt = onViewReceipt
                            )

                            is ShopMovementItem.PaymentMove -> {
                                val pay = move.payment
                                val dateText = FormatUtils.formatPhoneDate(pay.date, context, str.lang.code, pay.date)
                                SectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${str.paymentsWord} · $dateText",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SemanticCreditGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (pay.note.isNotBlank()) {
                                                Text(
                                                    text = pay.note,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = hc.textSecondary
                                                )
                                            }
                                        }
                                        Text(
                                            text = "+${FormatUtils.money(pay.amount, cur)}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = SemanticCreditGreen
                                        )
                                    }
                                    if (pay.receiptId != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FilledTonalButton(
                                            onClick = { onViewReceipt(pay.receiptId, str.paymentsWord, pay.date) },
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = hc.greenBadgeBg,
                                                contentColor = SemanticCreditGreen
                                            ),
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text(str.viewReceipt, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                allShopsPurchasesFilterAndItems(
                    uiState = uiState,
                    cur = cur,
                    str = str,
                    hc = hc,
                    context = context,
                    onSearchChange = onPurchasesSearchChange,
                    onFilterChange = onPurchasesFilterChange,
                    onShopFilterChange = onPurchasesShopFilterChange,
                    onLoadMore = onLoadMorePurchases,
                    onRepeat = {
                        onRepeatPurchase(it)
                        if (it.shopId == activeShopId) innerTab = 0
                    },
                    onEdit = {
                        onEditPurchase(it)
                        if (it.shopId == activeShopId) innerTab = 0
                    },
                    onRequestDelete = { pendingDelete = it },
                    onViewReceipt = onViewReceipt
                )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopPaymentWorkspace(
    uiState: HesabUiState,
    activeShopBal: ShopBalance,
    mediaStorage: MediaStorage,
    onChangeShop: () -> Unit,
    onConsumePrefilledPayShop: () -> Unit,
    onSavePayment: (String, String, String, String, Boolean) -> Boolean,
    onEditPayment: (PaymentEntity) -> Unit,
    onCancelEditPayment: () -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onPaymentsSearchChange: (String) -> Unit,
    onPaymentsFilterChange: (String) -> Unit,
    onLoadMorePayments: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val editing = uiState.editingPayment
    val activeShopId = activeShopBal.shop.id

    var innerTab by remember(activeShopId) { mutableIntStateOf(0) }
    var logScope by remember(activeShopId) { mutableStateOf("THIS_SHOP") }
    var thisShopFilterExpanded by rememberSaveable(activeShopId) { mutableStateOf(false) }
    var historyFilter by remember(activeShopId) { mutableStateOf("ALL") }
    var date by remember(activeShopId) { mutableStateOf(FormatUtils.todayISO()) }
    var amount by remember(activeShopId) { mutableStateOf("") }
    var note by remember(activeShopId) { mutableStateOf("") }
    var removeExistingReceipt by remember(activeShopId) { mutableStateOf(false) }
    var justSavedPayment by remember(activeShopId) { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PaymentEntity?>(null) }

    BackHandler {
        onChangeShop()
    }

    LaunchedEffect(editing) {
        if (editing != null && editing.shopId == activeShopId) {
            date = editing.date
            amount = FormatUtils.formatInputNumber(editing.amount)
            note = editing.note
            removeExistingReceipt = false
            justSavedPayment = false
            innerTab = 0
        }
    }

    LaunchedEffect(uiState.prefilledPayShopId) {
        if (!uiState.prefilledPayShopId.isNullOrBlank()) {
            justSavedPayment = false
            innerTab = 0
            onConsumePrefilledPayShop()
        }
    }

    val resetPaymentForm = {
        if (editing != null) onCancelEditPayment()
        onClearDraft()
        date = FormatUtils.todayISO()
        amount = ""
        note = ""
        removeExistingReceipt = false
        justSavedPayment = false
        innerTab = 0
    }

    val combinedMovements = remember(uiState.activePaymentShopPayments, uiState.activePaymentShopPurchases, historyFilter) {
        val list = buildList {
            if (historyFilter == "ALL" || historyFilter == "PAYMENTS") {
                uiState.activePaymentShopPayments.forEach { pay ->
                    add(ShopMovementItem.PaymentMove(pay))
                }
            }
            if (historyFilter == "ALL" || historyFilter == "PURCHASES") {
                uiState.activePaymentShopPurchases.forEach { pur ->
                    add(ShopMovementItem.PurchaseMove(pur))
                }
            }
        }
        list.sortedWith(
            compareByDescending<ShopMovementItem> { it.sortDate }
                .thenByDescending { it.sortCreatedAt }
        )
    }

    val listState = rememberLazyListState()
    LaunchedEffect(listState, innerTab, logScope, uiState.pagedPayments.size, uiState.paymentsFilteredCount) {
        if (innerTab == 1 && logScope == "ALL_SHOPS") {
            snapshotFlow {
                val info = listState.layoutInfo
                val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
                info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 5
            }
                .distinctUntilChanged()
                .collect { nearBottom ->
                    if (nearBottom && uiState.pagedPayments.size < uiState.paymentsFilteredCount) {
                        onLoadMorePayments()
                    }
                }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ShopNamedHeroHeader(
                prefix = if (editing != null) str.editPaymentTitle else str.paymentVoucherPrefix,
                shopBal = activeShopBal,
                currency = cur,
                balanceLabel = str.shopPreviousBalanceLabel,
                changeShopLabel = str.changeShopBtn,
                changeShopTestTag = "change_payment_shop_button",
                onChangeShop = onChangeShop
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    (if (editing != null) str.editPaymentTitle else str.newPaymentTabLabel) to "payment_new_tab",
                    str.shopMovementsTabLabel to "payment_shop_history_tab"
                )
                tabs.forEachIndexed { index, (label, tag) ->
                    SegmentedButton(
                        selected = innerTab == index,
                        onClick = { innerTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BrandGold,
                            activeContentColor = BrandOnGold,
                            activeBorderColor = BrandGold,
                            inactiveContainerColor = hc.card,
                            inactiveContentColor = hc.textSecondary,
                            inactiveBorderColor = hc.cardBorder
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (innerTab == index) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        if (innerTab == 0) {
            if (justSavedPayment) {
                item {
                    NoticeBanner(
                        text = str.paymentSavedSuccessMsg,
                        tone = NoticeTone.OK
                    )
                }
            }

            item {
                SectionCard(
                    title = if (editing != null) {
                        "${str.editPaymentTitle}: ${activeShopBal.shop.name}"
                    } else {
                        "${str.paymentVoucherPrefix}: ${activeShopBal.shop.name}"
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (activeShopBal.balance > 0.009) {
                            FilledTonalButton(
                                onClick = {
                                    amount = FormatUtils.formatInputNumber(activeShopBal.balance)
                                    justSavedPayment = false
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = hc.greenBadgeBg,
                                    contentColor = SemanticCreditGreen
                                ),
                                border = BorderStroke(1.dp, hc.greenBadgeBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "${str.payFullDebtBtn}: ${FormatUtils.money(activeShopBal.balance, cur)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        DatePickerField(
                            label = str.paymentDateLabel,
                            value = date,
                            onValueChange = { date = it }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = amount,
                                onValueChange = {
                                    amount = it
                                    if (justSavedPayment) justSavedPayment = false
                                },
                                label = { Text(str.paymentAmountRequired) },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("payment_amount_input")
                            )
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text(str.notesLabel) },
                                placeholder = { Text(str.optional) },
                                textStyle = MaterialTheme.typography.bodyLarge,
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            )
                        }

                        if (editing?.receiptId != null && !removeExistingReceipt && uiState.draftPaymentReceipt == null) {
                            NoticeBanner(
                                text = str.paymentReceiptAttached,
                                tone = NoticeTone.OK,
                                actionLabel = str.removeReceipt,
                                onAction = { removeExistingReceipt = true }
                            )
                        }

                        ReceiptAttachmentBox(
                            label = str.paymentPhotoOptional,
                            draftReceipt = uiState.draftPaymentReceipt,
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
                                    val saved = onSavePayment(
                                        activeShopId,
                                        date,
                                        amount,
                                        note,
                                        removeExistingReceipt
                                    )
                                    if (saved) {
                                        amount = ""
                                        note = ""
                                        date = FormatUtils.todayISO()
                                        removeExistingReceipt = false
                                        justSavedPayment = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandGold,
                                    contentColor = BrandOnGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_payment_button")
                            ) {
                                Text(
                                    text = if (editing != null) str.saveChanges else str.savePaymentBtn,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { resetPaymentForm() },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(str.cancel)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                SectionCard(
                    title = if (logScope == "THIS_SHOP") {
                        "${str.shopMovementsTabLabel} · ${activeShopBal.shop.name}"
                    } else {
                        str.allShopsPaymentsViewLabel
                    },
                    trailing = if (logScope == "THIS_SHOP") {
                        {
                            SearchToggleIconButton(
                                expanded = thisShopFilterExpanded,
                                hasActiveFilter = historyFilter != "ALL",
                                onClick = { thisShopFilterExpanded = !thisShopFilterExpanded },
                                contentDescription = str.searchBtnLabel,
                                testTag = "payments_this_shop_search_toggle_button"
                            )
                        }
                    } else null
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val shopTotalMoves = uiState.activePaymentShopPayments.size + uiState.activePaymentShopPurchases.size
                        LogScopeSelectorRow(
                            scope = logScope,
                            thisShopLabel = "${str.thisShopOnlyFilter} ($shopTotalMoves)",
                            allShopsLabel = "${str.allShopsFilter} (${uiState.totalPaymentsCount})",
                            onScopeChange = { logScope = it },
                            thisShopTag = "payments_scope_this_shop",
                            allShopsTag = "payments_scope_all_shops"
                        )

                        AnimatedVisibility(visible = logScope == "THIS_SHOP" && thisShopFilterExpanded) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val filters = listOf(
                                    "ALL" to str.all,
                                    "PAYMENTS" to str.paymentsWord,
                                    "PURCHASES" to str.purchasesWord
                                )
                                filters.forEach { (key, label) ->
                                    val selected = historyFilter == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { historyFilter = key },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrandGold,
                                            selectedLabelColor = BrandOnGold,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.textSecondary
                                        ),
                                        label = { Text(label, textAlign = TextAlign.Center) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (logScope == "THIS_SHOP") {
                if (combinedMovements.isEmpty()) {
                    item {
                        SectionCard {
                            EmptyStateBox(
                                icon = Icons.Rounded.Payments,
                                message = str.noShopMovementsYet
                            )
                        }
                    }
                } else {
                    items(
                        items = combinedMovements,
                        key = { move ->
                            when (move) {
                                is ShopMovementItem.PurchaseMove -> "pm_pur_${move.purchase.id}"
                                is ShopMovementItem.PaymentMove -> "pm_pay_${move.payment.id}"
                            }
                        }
                    ) { move ->
                        when (move) {
                            is ShopMovementItem.PaymentMove -> PaymentLogEntryCard(
                                payment = move.payment,
                                shopTitle = null,
                                cur = cur,
                                str = str,
                                hc = hc,
                                context = context,
                                onEdit = {
                                    onEditPayment(move.payment)
                                    innerTab = 0
                                },
                                onRequestDelete = { pendingDelete = move.payment },
                                onViewReceipt = onViewReceipt
                            )

                            is ShopMovementItem.PurchaseMove -> {
                                val pur = move.purchase
                                val dateText = FormatUtils.formatPhoneDate(pur.date, context, str.lang.code, pur.date)
                                val creditRem = pur.amount - pur.paid
                                SectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${str.purchasesWord} · $dateText",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BrandGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = pur.description,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = hc.textPrimary
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = FormatUtils.money(pur.amount, cur),
                                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = if (pur.amount > 0.009) SemanticDebtRed else hc.neutral
                                            )
                                            Text(
                                                text = "${str.creditWord}: ${FormatUtils.money(creditRem, cur)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                color = if (creditRem > 0.009) SemanticDebtRed else hc.textSecondary
                                            )
                                        }
                                    }
                                    if (pur.receiptId != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FilledTonalButton(
                                            onClick = { onViewReceipt(pur.receiptId, str.purchasesWord, "${pur.date} · ${pur.description}") },
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = hc.greenBadgeBg,
                                                contentColor = SemanticCreditGreen
                                            ),
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text(str.viewReceipt, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                allShopsPaymentsFilterAndItems(
                    uiState = uiState,
                    cur = cur,
                    str = str,
                    hc = hc,
                    context = context,
                    onSearchChange = onPaymentsSearchChange,
                    onFilterChange = onPaymentsFilterChange,
                    onLoadMore = onLoadMorePayments,
                    onEdit = {
                        onEditPayment(it)
                        if (it.shopId == activeShopId) innerTab = 0
                    },
                    onRequestDelete = { pendingDelete = it },
                    onViewReceipt = onViewReceipt
                )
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
private fun AllShopsPurchasesScreenView(
    uiState: HesabUiState,
    str: AppStrings,
    hc: HesabSemanticColors,
    context: Context,
    onBackToDirectory: () -> Unit,
    onOpenShopInvoice: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onShopFilterChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRepeatPurchase: (PurchaseEntity) -> Unit,
    onEditPurchase: (PurchaseEntity) -> Unit,
    onDeletePurchase: (PurchaseEntity) -> Unit,
    onViewReceipt: (String, String, String) -> Unit
) {
    val cur = uiState.settings.currency
    var pendingDelete by remember { mutableStateOf<PurchaseEntity?>(null) }
    val listState = rememberLazyListState()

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
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DirectoryOrLogSwitch(
                showingLog = true,
                directoryLabel = str.shopsDirectoryViewLabel,
                logLabel = "${str.purchasesLogTitle} (${uiState.totalPurchasesCount})",
                onToggle = { if (!it) onBackToDirectory() },
                directoryTestTag = "purchases_directory_mode_tab",
                logTestTag = "purchases_all_log_mode_tab"
            )
        }

        allShopsPurchasesFilterAndItems(
            uiState = uiState,
            cur = cur,
            str = str,
            hc = hc,
            context = context,
            onSearchChange = onSearchChange,
            onFilterChange = onFilterChange,
            onShopFilterChange = onShopFilterChange,
            onLoadMore = onLoadMore,
            onRepeat = { onRepeatPurchase(it) },
            onEdit = { onEditPurchase(it) },
            onRequestDelete = { pendingDelete = it },
            onViewReceipt = onViewReceipt,
            onShopBadgeClick = onOpenShopInvoice
        )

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
private fun AllShopsPaymentsScreenView(
    uiState: HesabUiState,
    str: AppStrings,
    hc: HesabSemanticColors,
    context: Context,
    onBackToDirectory: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onEditPayment: (PaymentEntity) -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onViewReceipt: (String, String, String) -> Unit
) {
    val cur = uiState.settings.currency
    var pendingDelete by remember { mutableStateOf<PaymentEntity?>(null) }
    val listState = rememberLazyListState()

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
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DirectoryOrLogSwitch(
                showingLog = true,
                directoryLabel = str.shopsDirectoryViewLabel,
                logLabel = "${str.paymentsLogTitle} (${uiState.totalPaymentsCount})",
                onToggle = { if (!it) onBackToDirectory() },
                directoryTestTag = "payments_directory_mode_tab",
                logTestTag = "payments_all_log_mode_tab"
            )
        }

        allShopsPaymentsFilterAndItems(
            uiState = uiState,
            cur = cur,
            str = str,
            hc = hc,
            context = context,
            onSearchChange = onSearchChange,
            onFilterChange = onFilterChange,
            onLoadMore = onLoadMore,
            onEdit = onEditPayment,
            onRequestDelete = { pendingDelete = it },
            onViewReceipt = onViewReceipt
        )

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
private fun LogScopeSelectorRow(
    scope: String,
    thisShopLabel: String,
    allShopsLabel: String,
    onScopeChange: (String) -> Unit,
    thisShopTag: String,
    allShopsTag: String
) {
    val hc = HesabTheme.colors
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        val options = listOf(
            ("THIS_SHOP" to thisShopLabel) to thisShopTag,
            ("ALL_SHOPS" to allShopsLabel) to allShopsTag
        )
        options.forEachIndexed { index, (pair, tag) ->
            val (key, label) = pair
            val selected = scope == key
            SegmentedButton(
                selected = selected,
                onClick = { onScopeChange(key) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = BrandGold,
                    activeContentColor = BrandOnGold,
                    activeBorderColor = BrandGold,
                    inactiveContainerColor = hc.surfaceElevated,
                    inactiveContentColor = hc.textSecondary,
                    inactiveBorderColor = hc.cardBorder
                ),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag(tag)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.allShopsPurchasesFilterAndItems(
    uiState: HesabUiState,
    cur: String,
    str: AppStrings,
    hc: HesabSemanticColors,
    context: Context,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onShopFilterChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRepeat: (PurchaseEntity) -> Unit,
    onEdit: (PurchaseEntity) -> Unit,
    onRequestDelete: (PurchaseEntity) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onShopBadgeClick: ((String) -> Unit)? = null
) {
    item(key = "all_purchases_filter_card") {
        var searchExpanded by rememberSaveable { mutableStateOf(false) }
        val hasActiveFilter = uiState.purchasesSearchQuery.isNotBlank() ||
            uiState.purchasesFilterMode != "ALL" ||
            uiState.purchasesShopFilterId.isNotEmpty()
        SectionCard(
            title = "${str.purchasesLogTitle} (${uiState.purchasesFilteredCount} / ${uiState.totalPurchasesCount})",
            trailing = {
                SearchToggleIconButton(
                    expanded = searchExpanded,
                    hasActiveFilter = hasActiveFilter,
                    onClick = { searchExpanded = !searchExpanded },
                    contentDescription = str.searchBtnLabel,
                    testTag = "purchases_search_toggle_button"
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedVisibility(visible = searchExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.purchasesSearchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text(str.searchPurchasesHint) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = if (uiState.purchasesSearchQuery.isNotBlank()) {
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
                                .testTag("purchases_search_input")
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val filters = listOf(
                                "ALL" to str.all,
                                "CREDIT" to str.creditOnlyFilter,
                                "RECEIPT" to str.withReceipt,
                                "MONTH" to str.thisMonth
                            )
                            filters.forEach { (key, label) ->
                                val selected = uiState.purchasesFilterMode == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { onFilterChange(key) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandGold,
                                        selectedLabelColor = BrandOnGold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    ),
                                    label = { Text(label, textAlign = TextAlign.Center) }
                                )
                            }
                        }

                        if (uiState.shops.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val allSelected = uiState.purchasesShopFilterId.isEmpty()
                                FilterChip(
                                    selected = allSelected,
                                    onClick = { onShopFilterChange("") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandGold,
                                        selectedLabelColor = BrandOnGold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    ),
                                    label = { Text(str.allShopsFilter, textAlign = TextAlign.Center) }
                                )
                                uiState.shops.forEach { shop ->
                                    val selected = uiState.purchasesShopFilterId == shop.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onShopFilterChange(if (uiState.purchasesShopFilterId == shop.id) "" else shop.id)
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrandGold,
                                            selectedLabelColor = BrandOnGold,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.textSecondary
                                        ),
                                        label = { Text(shop.name, textAlign = TextAlign.Center) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.purchasesFilteredCount > 0) {
                    Text(
                        text = FormatUtils.money(uiState.purchasesFilteredTotal, cur),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = hc.gold,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    EmptyStateBox(
                        icon = Icons.Rounded.ReceiptLong,
                        message = str.noMatchingPurchases
                    )
                }
            }
        }
    }

    val shopNames = uiState.shops.associate { it.id to it.name }
    items(uiState.pagedPurchases, key = { "all_pur_${it.id}" }) { p ->
        val shopName = shopNames[p.shopId] ?: str.deletedShop
        PurchaseLogEntryCard(
            purchase = p,
            shopTitle = shopName,
            cur = cur,
            str = str,
            hc = hc,
            context = context,
            onRepeat = { onRepeat(p) },
            onEdit = { onEdit(p) },
            onRequestDelete = { onRequestDelete(p) },
            onViewReceipt = onViewReceipt,
            onShopBadgeClick = onShopBadgeClick?.let { cb -> { cb(p.shopId) } }
        )
    }

    if (uiState.pagedPurchases.size < uiState.purchasesFilteredCount) {
        item(key = "load_more_all_purchases") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = onLoadMore,
                    modifier = Modifier.heightIn(min = 46.dp)
                ) {
                    Text("+50 (${uiState.pagedPurchases.size} / ${uiState.purchasesFilteredCount})", color = hc.gold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.allShopsPaymentsFilterAndItems(
    uiState: HesabUiState,
    cur: String,
    str: AppStrings,
    hc: HesabSemanticColors,
    context: Context,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onEdit: (PaymentEntity) -> Unit,
    onRequestDelete: (PaymentEntity) -> Unit,
    onViewReceipt: (String, String, String) -> Unit
) {
    item(key = "all_payments_filter_card") {
        var searchExpanded by rememberSaveable { mutableStateOf(false) }
        val hasActiveFilter = uiState.paymentsSearchQuery.isNotBlank() ||
            uiState.paymentsFilterMode != "ALL"
        SectionCard(
            title = "${str.paymentsLogTitle} (${uiState.paymentsFilteredCount} / ${uiState.totalPaymentsCount})",
            trailing = {
                SearchToggleIconButton(
                    expanded = searchExpanded,
                    hasActiveFilter = hasActiveFilter,
                    onClick = { searchExpanded = !searchExpanded },
                    contentDescription = str.searchBtnLabel,
                    testTag = "payments_search_toggle_button"
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedVisibility(visible = searchExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.paymentsSearchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text(str.searchPaymentsHint) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = if (uiState.paymentsSearchQuery.isNotBlank()) {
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
                                .testTag("payments_search_input")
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
                                val selected = uiState.paymentsFilterMode == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { onFilterChange(key) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandGold,
                                        selectedLabelColor = BrandOnGold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    ),
                                    label = { Text(label, textAlign = TextAlign.Center) }
                                )
                            }
                        }
                    }
                }

                if (uiState.paymentsFilteredCount > 0) {
                    Text(
                        text = FormatUtils.money(uiState.paymentsFilteredTotal, cur),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = SemanticCreditGreen,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    EmptyStateBox(
                        icon = Icons.Rounded.Payments,
                        message = str.noMatchingPayments
                    )
                }
            }
        }
    }

    val shopNames = uiState.shops.associate { it.id to it.name }
    items(uiState.pagedPayments, key = { "all_pay_${it.id}" }) { pay ->
        val shopName = shopNames[pay.shopId] ?: str.deletedShop
        PaymentLogEntryCard(
            payment = pay,
            shopTitle = shopName,
            cur = cur,
            str = str,
            hc = hc,
            context = context,
            onEdit = { onEdit(pay) },
            onRequestDelete = { onRequestDelete(pay) },
            onViewReceipt = onViewReceipt
        )
    }

    if (uiState.pagedPayments.size < uiState.paymentsFilteredCount) {
        item(key = "load_more_all_payments") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = onLoadMore,
                    modifier = Modifier.heightIn(min = 46.dp)
                ) {
                    Text("+50 (${uiState.pagedPayments.size} / ${uiState.paymentsFilteredCount})", color = hc.gold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PurchaseLogEntryCard(
    purchase: PurchaseEntity,
    shopTitle: String?,
    cur: String,
    str: AppStrings,
    hc: HesabSemanticColors,
    context: Context,
    onRepeat: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onShopBadgeClick: (() -> Unit)? = null
) {
    val dateText = FormatUtils.formatPhoneDate(purchase.date, context, str.lang.code, purchase.date)
    val creditRem = purchase.amount - purchase.paid
    var showCardMenu by remember(purchase.id) { mutableStateOf(false) }

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!shopTitle.isNullOrBlank()) {
                    Text(
                        text = "$shopTitle · $dateText",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandGold,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "${str.purchasesWord} · $dateText",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = purchase.description,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary
                )
            }
            Row(verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.money(purchase.amount, cur),
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (purchase.amount > 0.009) SemanticDebtRed else hc.neutral
                    )
                    Text(
                        text = buildAnnotatedString {
                            append("${str.cashWord}: ${FormatUtils.money(purchase.paid, cur)} · ${str.creditWord}: ")
                            withStyle(
                                SpanStyle(
                                    color = if (creditRem > 0.009) SemanticDebtRed else hc.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append(FormatUtils.money(creditRem, cur))
                            }
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = hc.textSecondary
                    )
                }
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
                            text = { Text(str.delete, color = SemanticDebtRed, fontWeight = FontWeight.Bold) },
                            onClick = {
                                showCardMenu = false
                                onRequestDelete()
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
            if (onShopBadgeClick != null && !shopTitle.isNullOrBlank()) {
                FilledTonalButton(
                    onClick = onShopBadgeClick,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = hc.surfaceElevated,
                        contentColor = hc.gold
                    ),
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(str.newInvoiceBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
            if (purchase.receiptId != null) {
                FilledTonalButton(
                    onClick = {
                        onViewReceipt(
                            purchase.receiptId,
                            shopTitle ?: str.purchasesWord,
                            "${purchase.date} · ${purchase.description}"
                        )
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = hc.greenBadgeBg,
                        contentColor = SemanticCreditGreen
                    ),
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text(str.viewReceipt, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                }
            }
            OutlinedButton(
                onClick = onRepeat,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(str.repeat, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Text(str.edit, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentLogEntryCard(
    payment: PaymentEntity,
    shopTitle: String?,
    cur: String,
    str: AppStrings,
    hc: HesabSemanticColors,
    context: Context,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit
) {
    val dateText = FormatUtils.formatPhoneDate(payment.date, context, str.lang.code, payment.date)
    var showCardMenu by remember(payment.id) { mutableStateOf(false) }

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (!shopTitle.isNullOrBlank()) "$shopTitle · $dateText" else "${str.paymentsWord} · $dateText",
                    style = MaterialTheme.typography.labelMedium,
                    color = SemanticCreditGreen,
                    fontWeight = FontWeight.Bold
                )
                if (payment.note.isNotBlank()) {
                    Text(
                        text = payment.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "+${FormatUtils.money(payment.amount, cur)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = SemanticCreditGreen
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
                            text = { Text(str.delete, color = SemanticDebtRed, fontWeight = FontWeight.Bold) },
                            onClick = {
                                showCardMenu = false
                                onRequestDelete()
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
            if (payment.receiptId != null) {
                FilledTonalButton(
                    onClick = { onViewReceipt(payment.receiptId, shopTitle ?: str.paymentsWord, payment.date) },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = hc.greenBadgeBg,
                        contentColor = SemanticCreditGreen
                    ),
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text(str.viewReceipt, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                }
            }
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Text(str.edit, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopNamedHeroHeader(
    prefix: String,
    shopBal: ShopBalance,
    currency: String,
    balanceLabel: String,
    changeShopLabel: String,
    changeShopTestTag: String,
    onChangeShop: () -> Unit
) {
    val str = LocalAppStrings.current
    val isOwed = shopBal.balance > 0.009
    val isCredit = shopBal.balance < -0.009
    val balanceColor = when {
        isOwed -> SemanticDebtRed
        isCredit -> SemanticCreditGreen
        else -> BrandTextMuted
    }
    val statusText = when {
        isOwed -> "${str.statusDebtOwed}: ${FormatUtils.money(shopBal.balance, currency)}"
        isCredit -> "${str.statusCreditYours}: ${FormatUtils.money(abs(shopBal.balance), currency)}"
        else -> str.statusSettled
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BrandDarkNavy,
        border = BorderStroke(1.2.dp, BrandGold.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = FormatUtils.shopCategoryEmoji(shopBal.shop.category),
                            fontSize = 20.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "$prefix: ${shopBal.shop.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandTextLight
                        )
                        Text(
                            text = FormatUtils.shopCategoryDisplay(shopBal.shop.category),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandGold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                OutlinedButton(
                    onClick = onChangeShop,
                    border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(changeShopTestTag)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = changeShopLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandDarkNavyInset,
                border = BorderStroke(1.dp, balanceColor.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = balanceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandTextMuted
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = balanceColor
                    )
                }
            }
        }
    }
}
