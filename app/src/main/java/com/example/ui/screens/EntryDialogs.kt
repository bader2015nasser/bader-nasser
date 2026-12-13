package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.DebtDirection
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ShopEntity
import com.example.data.util.ContactPickOutcome
import com.example.data.util.ContactPickerUtils
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.HesabViewModel
import com.example.ui.QuickEntryKind
import com.example.ui.ReceiptKind
import com.example.ui.ShopBalance
import com.example.ui.components.CategorySelectorWithAdd
import com.example.ui.components.DatePickerField
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.ReceiptAttachmentBox
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun EntryDialogsHost(
    uiState: HesabUiState,
    viewModel: HesabViewModel
) {
    if (uiState.quickEntryKind == QuickEntryKind.PURCHASE || uiState.editingPurchase != null) {
        PurchaseEditorDialog(
            uiState = uiState,
            editing = uiState.editingPurchase,
            onAttachReceipt = { viewModel.attachReceiptFromUri(ReceiptKind.PURCHASE, it) },
            onClearDraft = { viewModel.clearDraftReceipt(ReceiptKind.PURCHASE) },
            onQuickCreateShop = { name, cat -> viewModel.saveShop(name, cat, "", "0", "") },
            onSave = { shopId, date, desc, amountRaw, paidRaw, removeExisting ->
                val ok = viewModel.savePurchase(shopId, date, desc, amountRaw, paidRaw, removeExisting)
                if (ok) {
                    viewModel.consumePrefilledPurchaseDesc()
                    viewModel.closeQuickEntryDialog()
                }
                ok
            },
            onDismiss = {
                viewModel.consumePrefilledPurchaseDesc()
                viewModel.cancelEditPurchase()
                viewModel.closeQuickEntryDialog()
            }
        )
    }

    if (uiState.quickEntryKind == QuickEntryKind.PAYMENT || uiState.editingPayment != null) {
        PaymentEditorDialog(
            uiState = uiState,
            editing = uiState.editingPayment,
            onAttachReceipt = { viewModel.attachReceiptFromUri(ReceiptKind.PAYMENT, it) },
            onClearDraft = { viewModel.clearDraftReceipt(ReceiptKind.PAYMENT) },
            onSave = { shopId, date, amountRaw, note, removeExisting ->
                val ok = viewModel.savePayment(shopId, date, amountRaw, note, removeExisting)
                if (ok) {
                    viewModel.consumePrefilledPayShopId()
                    viewModel.closeQuickEntryDialog()
                }
                ok
            },
            onDismiss = {
                viewModel.consumePrefilledPayShopId()
                viewModel.cancelEditPayment()
                viewModel.closeQuickEntryDialog()
            }
        )
    }

    if (uiState.quickEntryKind == QuickEntryKind.EXPENSE || uiState.editingExpense != null) {
        ExpenseEditorDialog(
            uiState = uiState,
            editing = uiState.editingExpense,
            onAddCategory = { viewModel.addExpenseCategory(it) },
            onAttachReceipt = { viewModel.attachReceiptFromUri(ReceiptKind.EXPENSE, it) },
            onClearDraft = { viewModel.clearDraftReceipt(ReceiptKind.EXPENSE) },
            onSave = { cat, date, desc, amountRaw, removeExisting ->
                val ok = viewModel.saveExpense(cat, date, desc, amountRaw, removeExisting)
                if (ok) {
                    viewModel.consumePrefilledExpense()
                    viewModel.closeQuickEntryDialog()
                }
                ok
            },
            onDismiss = {
                viewModel.consumePrefilledExpense()
                viewModel.cancelEditExpense()
                viewModel.closeQuickEntryDialog()
            }
        )
    }

    if (uiState.quickEntryKind == QuickEntryKind.SHOP || uiState.editingShop != null) {
        ShopEditorDialog(
            editing = uiState.editingShop,
            categories = uiState.allShopCategories,
            onAddCategory = { viewModel.addShopCategory(it) },
            onSave = { name, category, phone, openingRaw, dueDate ->
                val ok = viewModel.saveShop(name, category, phone, openingRaw, dueDate)
                if (ok) {
                    viewModel.closeQuickEntryDialog()
                }
                ok
            },
            onDismiss = {
                viewModel.cancelEditShop()
                viewModel.closeQuickEntryDialog()
            },
            onNotify = { msg, isErr -> viewModel.notifyMessage(msg, isErr) }
        )
    }

    if (uiState.quickEntryKind == QuickEntryKind.DEBT) {
        PersonalDebtEditorDialog(
            editing = null,
            initialPersonName = "",
            initialPhone = "",
            initialDirection = DebtDirection.OWED_BY_ME,
            draftReceipt = uiState.draftPersonalDebtReceipt,
            mediaStorage = viewModel.repository.mediaStorage,
            onAttachReceipt = { viewModel.attachReceiptFromUri(ReceiptKind.PERSONAL_DEBT, it) },
            onClearDraft = { viewModel.clearDraftReceipt(ReceiptKind.PERSONAL_DEBT) },
            onSave = { name, phone, dir, cat, amtRaw, date, dueDate, notes, removeExisting ->
                val ok = viewModel.savePersonalDebt(
                    name, phone, dir, cat, amtRaw, date, dueDate, notes, removeExisting
                )
                if (ok) viewModel.closeQuickEntryDialog()
                ok
            },
            onDismiss = {
                viewModel.clearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                viewModel.closeQuickEntryDialog()
            },
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) }
        )
    }
}

@Composable
private fun ShopPickerItemRow(
    shopBalance: ShopBalance,
    currency: String,
    actionHint: String,
    testTag: String,
    onClick: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val bal = shopBalance.balance
    val balColor = when {
        bal > 0.009 -> hc.red
        bal < -0.009 -> hc.green
        else -> hc.neutral
    }
    val balBg = when {
        bal > 0.009 -> hc.redBadgeBg
        bal < -0.009 -> hc.greenBadgeBg
        else -> hc.neutralBadgeBg
    }
    val balBorder = when {
        bal > 0.009 -> hc.redBadgeBorder
        bal < -0.009 -> hc.greenBadgeBorder
        else -> hc.cardBorder
    }
    val statusText = when {
        bal > 0.009 -> FormatUtils.money(bal, currency)
        bal < -0.009 -> "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(bal), currency)}"
        else -> str.statusSettled
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = hc.surfaceElevated,
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = hc.goldBadgeBg,
                    border = BorderStroke(1.dp, hc.goldBadgeBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = hc.gold,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shopBalance.shop.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${FormatUtils.shopCategoryDisplay(shopBalance.shop.category)} · $actionHint",
                        style = MaterialTheme.typography.labelSmall,
                        color = hc.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadgePill(
                text = statusText,
                containerColor = balBg,
                contentColor = balColor,
                borderColor = balBorder
            )
        }
    }
}

@Composable
private fun SelectedShopHeaderCard(
    shopBalance: ShopBalance,
    currency: String,
    canChangeShop: Boolean,
    changeShopTestTag: String,
    onChangeShop: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val bal = shopBalance.balance
    val balColor = when {
        bal > 0.009 -> hc.red
        bal < -0.009 -> hc.green
        else -> hc.neutral
    }
    val balLabel = when {
        bal > 0.009 -> "${str.shopPreviousBalanceLabel}: ${FormatUtils.money(bal, currency)} (${str.statusDebtOwed})"
        bal < -0.009 -> "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(bal), currency)}"
        else -> "${str.shopPreviousBalanceLabel}: ${str.statusSettled}"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = hc.surfaceElevated,
        border = BorderStroke(1.dp, hc.goldBadgeBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shopBalance.shop.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = balLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = balColor
                )
            }
            if (canChangeShop) {
                TextButton(
                    onClick = onChangeShop,
                    modifier = Modifier
                        .heightIn(min = 42.dp)
                        .testTag(changeShopTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = hc.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = str.changeShopBtn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchaseEditorDialog(
    uiState: HesabUiState,
    editing: PurchaseEntity?,
    onAttachReceipt: (android.net.Uri) -> Unit,
    onClearDraft: () -> Unit,
    onQuickCreateShop: (String, String) -> Boolean,
    onSave: (shopId: String, date: String, desc: String, amountRaw: String, paidRaw: String, removeExistingReceipt: Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val cur = uiState.settings.currency
    val initialPreselectedId = editing?.shopId
        ?: uiState.prefilledPurchaseShopId
        ?: uiState.activePurchaseShopId

    var selectedShopId by remember(editing, uiState.prefilledPurchaseShopId, uiState.activePurchaseShopId) {
        mutableStateOf(initialPreselectedId)
    }
    var showShopPickerStep by remember(editing, uiState.prefilledPurchaseShopId, uiState.activePurchaseShopId) {
        mutableStateOf(initialPreselectedId.isNullOrBlank())
    }
    var shopQuery by remember { mutableStateOf("") }
    var pendingCreatedShopName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.shops, pendingCreatedShopName) {
        val targetName = pendingCreatedShopName ?: return@LaunchedEffect
        val created = uiState.shops.find { it.name.trim().equals(targetName.trim(), ignoreCase = true) }
        if (created != null) {
            selectedShopId = created.id
            showShopPickerStep = false
            pendingCreatedShopName = null
        }
    }

    var date by remember(editing) { mutableStateOf(editing?.date ?: FormatUtils.todayISO()) }
    var desc by remember(editing, uiState.prefilledPurchaseDesc) {
        mutableStateOf(editing?.description ?: uiState.prefilledPurchaseDesc.orEmpty())
    }
    var amountRaw by remember(editing, uiState.prefilledPurchaseAmount) {
        mutableStateOf(
            editing?.let { FormatUtils.formatInputNumber(it.amount) }
                ?: uiState.prefilledPurchaseAmount.orEmpty()
        )
    }
    var paidRaw by remember(editing) {
        mutableStateOf(
            editing?.let { FormatUtils.formatInputNumber(it.paid) } ?: "0"
        )
    }
    var removeExistingReceipt by remember(editing) { mutableStateOf(false) }
    var showInlineAddShop by remember { mutableStateOf(false) }
    var inlineShopName by remember { mutableStateOf("") }

    val selectedShopBalance = remember(uiState.shopBalances, selectedShopId) {
        uiState.shopBalances.find { it.shop.id == selectedShopId }
    }
    val filteredShopBalances = remember(uiState.shopBalances, shopQuery) {
        val q = shopQuery.trim().lowercase()
        val sorted = uiState.shopBalances.sortedBy { it.shop.name.lowercase() }
        if (q.isEmpty()) sorted
        else sorted.filter { sb ->
            sb.shop.name.lowercase().contains(q) ||
                sb.shop.category.lowercase().contains(q) ||
                FormatUtils.shopCategoryDisplay(sb.shop.category).lowercase().contains(q) ||
                sb.shop.phone.lowercase().contains(q)
        }
    }

    val parsedAmt = FormatUtils.parseStrictPositiveNumber(amountRaw) ?: 0.0
    val parsedPaid = FormatUtils.parseStrictNonNegativeNumber(paidRaw) ?: 0.0
    val creditPortion = (parsedAmt - parsedPaid).coerceAtLeast(0.0)
    val surplusPortion = (parsedPaid - parsedAmt).coerceAtLeast(0.0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(20.dp),
            color = hc.card,
            border = BorderStroke(1.dp, hc.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            editing != null -> str.editPurchaseTitle
                            showShopPickerStep -> str.pickShopPurchaseTitle
                            else -> str.newInvoiceBtn
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = str.close, tint = hc.textSecondary)
                    }
                }

                if (showShopPickerStep) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = shopQuery,
                            onValueChange = { shopQuery = it },
                            placeholder = { Text(str.searchShopsHint, style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = hc.gold) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("picker_purchase_shop_search")
                        )
                        OutlinedButton(
                            onClick = {
                                inlineShopName = ""
                                showInlineAddShop = true
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("picker_purchase_add_shop_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = str.addNewShop, modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(
                        text = str.pickShopScrollHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = hc.textSecondary
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (filteredShopBalances.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = hc.surfaceElevated,
                                border = BorderStroke(1.dp, hc.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (uiState.shopBalances.isEmpty()) str.noShopsEmpty else str.noMatchingShops,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = hc.textSecondary
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            inlineShopName = shopQuery.trim()
                                            showInlineAddShop = true
                                        },
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(str.addNewShop)
                                    }
                                }
                            }
                        } else {
                            filteredShopBalances.forEach { sb ->
                                ShopPickerItemRow(
                                    shopBalance = sb,
                                    currency = cur,
                                    actionHint = str.tapToOpenInvoice,
                                    testTag = "picker_shop_purchase_${sb.shop.id}",
                                    onClick = {
                                        selectedShopId = sb.shop.id
                                        showShopPickerStep = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        selectedShopBalance?.let { sb ->
                            SelectedShopHeaderCard(
                                shopBalance = sb,
                                currency = cur,
                                canChangeShop = editing == null,
                                changeShopTestTag = "purchase_change_shop_button",
                                onChangeShop = { showShopPickerStep = true }
                            )
                        } ?: OutlinedButton(
                            onClick = { showShopPickerStep = true },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(str.pickShopPurchaseTitle)
                        }

                        DatePickerField(
                            label = str.dateLabel,
                            value = date,
                            onValueChange = { date = it },
                            allowClear = false
                        )

                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            label = { Text(str.purchaseDescRequired) },
                            placeholder = { Text(str.purchaseDescPlaceholder) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("dialog_purchase_desc_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = amountRaw,
                                onValueChange = { amountRaw = it.filterNot { ch -> ch == '-' || ch == '−' } },
                                label = { Text(str.invoiceTotalRequired) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("dialog_purchase_amount_input")
                            )
                            OutlinedTextField(
                                value = paidRaw,
                                onValueChange = { paidRaw = it.filterNot { ch -> ch == '-' || ch == '−' } },
                                label = { Text(str.paidCashLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("dialog_purchase_paid_input")
                            )
                        }

                        if (parsedAmt > 0.0) {
                            if (surplusPortion > 0.009) {
                                NoticeBanner(
                                    text = "${str.overpaymentCreditLabel}: ${FormatUtils.money(surplusPortion, cur)}",
                                    tone = NoticeTone.OK
                                )
                            } else {
                                NoticeBanner(
                                    text = "${str.creditWord}: ${FormatUtils.money(creditPortion, cur)}",
                                    tone = if (creditPortion > 0.009) NoticeTone.WARN else NoticeTone.OK
                                )
                            }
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
                            mediaStorage = com.example.data.util.MediaStorage(LocalContext.current),
                            onImageUriPicked = onAttachReceipt,
                            onClearDraft = onClearDraft
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val targetShopId = selectedShopBalance?.shop?.id ?: selectedShopId.orEmpty()
                                onSave(targetShopId, date, desc, amountRaw, paidRaw, removeExistingReceipt)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dialog_save_purchase_button")
                        ) {
                            Text(if (editing != null) str.saveChanges else str.saveInvoiceBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(str.cancel)
                        }
                    }
                }
            }
        }
    }

    if (showInlineAddShop) {
        AlertDialog(
            onDismissRequest = { showInlineAddShop = false },
            containerColor = hc.card,
            title = { Text(str.addNewShop, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inlineShopName,
                    onValueChange = { inlineShopName = it },
                    label = { Text(str.shopNameRequired) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val defCat = uiState.allShopCategories.firstOrNull() ?: "بقالة"
                        val candidateName = inlineShopName.trim()
                        if (onQuickCreateShop(candidateName, defCat)) {
                            pendingCreatedShopName = candidateName
                            showInlineAddShop = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.add, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showInlineAddShop = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.cancel)
                }
            }
        )
    }
}

@Composable
private fun PaymentEditorDialog(
    uiState: HesabUiState,
    editing: PaymentEntity?,
    onAttachReceipt: (android.net.Uri) -> Unit,
    onClearDraft: () -> Unit,
    onSave: (shopId: String, date: String, amountRaw: String, note: String, removeExistingReceipt: Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val cur = uiState.settings.currency
    val initialPreselectedId = editing?.shopId
        ?: uiState.prefilledPayShopId
        ?: uiState.activePaymentShopId

    var selectedShopId by remember(editing, uiState.prefilledPayShopId, uiState.activePaymentShopId) {
        mutableStateOf(initialPreselectedId)
    }
    var showShopPickerStep by remember(editing, uiState.prefilledPayShopId, uiState.activePaymentShopId) {
        mutableStateOf(initialPreselectedId.isNullOrBlank())
    }
    var shopQuery by remember { mutableStateOf("") }
    var owedOnly by remember { mutableStateOf(false) }

    var date by remember(editing) { mutableStateOf(editing?.date ?: FormatUtils.todayISO()) }
    var amountRaw by remember(editing) {
        mutableStateOf(editing?.let { FormatUtils.formatInputNumber(it.amount) }.orEmpty())
    }
    var note by remember(editing) { mutableStateOf(editing?.note.orEmpty()) }
    var removeExistingReceipt by remember(editing) { mutableStateOf(false) }

    val selectedShopBalance = remember(uiState.shopBalances, selectedShopId) {
        uiState.shopBalances.find { it.shop.id == selectedShopId }
    }
    val filteredShopBalances = remember(uiState.shopBalances, shopQuery, owedOnly) {
        val q = shopQuery.trim().lowercase()
        uiState.shopBalances
            .sortedByDescending { it.balance }
            .filter { sb ->
                val matchesOwed = !owedOnly || sb.balance > 0.009
                val matchesQ = q.isEmpty() ||
                    sb.shop.name.lowercase().contains(q) ||
                    sb.shop.category.lowercase().contains(q) ||
                    FormatUtils.shopCategoryDisplay(sb.shop.category).lowercase().contains(q) ||
                    sb.shop.phone.lowercase().contains(q)
                matchesOwed && matchesQ
            }
    }
    val parsedPayAmount = FormatUtils.parseStrictPositiveNumber(amountRaw) ?: 0.0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(20.dp),
            color = hc.card,
            border = BorderStroke(1.dp, hc.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            editing != null -> str.editPaymentTitle
                            showShopPickerStep -> str.pickShopPaymentTitle
                            else -> str.tileNewPayment
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = str.close, tint = hc.textSecondary)
                    }
                }

                if (showShopPickerStep) {
                    OutlinedTextField(
                        value = shopQuery,
                        onValueChange = { shopQuery = it },
                        placeholder = { Text(str.searchShopsHint, style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = hc.gold) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("picker_payment_shop_search")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str.pickShopScrollHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = hc.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = owedOnly,
                            onClick = { owedOnly = !owedOnly },
                            label = { Text(str.owedOnlyFilter, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = hc.gold,
                                selectedLabelColor = hc.onGold,
                                containerColor = hc.surfaceElevated,
                                labelColor = hc.textSecondary
                            ),
                            modifier = Modifier.testTag("picker_payment_owed_only_chip")
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (filteredShopBalances.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = hc.surfaceElevated,
                                border = BorderStroke(1.dp, hc.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (uiState.shopBalances.isEmpty()) str.noShopsEmpty else str.noMatchingShops,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = hc.textSecondary,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        } else {
                            filteredShopBalances.forEach { sb ->
                                ShopPickerItemRow(
                                    shopBalance = sb,
                                    currency = cur,
                                    actionHint = str.tapToOpenPayment,
                                    testTag = "picker_shop_payment_${sb.shop.id}",
                                    onClick = {
                                        selectedShopId = sb.shop.id
                                        showShopPickerStep = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        selectedShopBalance?.let { sb ->
                            SelectedShopHeaderCard(
                                shopBalance = sb,
                                currency = cur,
                                canChangeShop = editing == null,
                                changeShopTestTag = "payment_change_shop_button",
                                onChangeShop = { showShopPickerStep = true }
                            )
                            val rem = sb.balance
                            NoticeBanner(
                                text = when {
                                    rem < -0.009 -> "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(rem), cur)}"
                                    else -> "${str.remainingLabel}: ${FormatUtils.money(abs(rem), cur)}"
                                },
                                tone = if (rem > 0.009) NoticeTone.WARN else NoticeTone.OK,
                                actionLabel = if (rem > 0.009) str.payFullDebtBtn else null,
                                onAction = if (rem > 0.009) {
                                    { amountRaw = FormatUtils.formatInputNumber(rem) }
                                } else null
                            )
                            if (parsedPayAmount > rem.coerceAtLeast(0.0) + 0.009 && editing == null) {
                                val afterBal = FormatUtils.roundMoney(parsedPayAmount - rem)
                                NoticeBanner(
                                    text = "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(afterBal), cur)}",
                                    tone = NoticeTone.OK
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DatePickerField(
                                label = str.dateLabel,
                                value = date,
                                onValueChange = { date = it },
                                allowClear = false,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = amountRaw,
                                onValueChange = { amountRaw = it.filterNot { ch -> ch == '-' || ch == '−' } },
                                label = { Text(str.paymentAmountRequired) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("dialog_payment_amount_input")
                            )
                        }

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text(str.notesLabel) },
                            placeholder = { Text(str.optional) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("dialog_payment_note_input")
                        )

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
                            mediaStorage = com.example.data.util.MediaStorage(LocalContext.current),
                            onImageUriPicked = onAttachReceipt,
                            onClearDraft = onClearDraft
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val targetShopId = selectedShopBalance?.shop?.id ?: selectedShopId.orEmpty()
                                onSave(targetShopId, date, amountRaw, note, removeExistingReceipt)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dialog_save_payment_button")
                        ) {
                            Text(if (editing != null) str.saveChanges else str.savePaymentBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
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

@Composable
private fun ExpenseEditorDialog(
    uiState: HesabUiState,
    editing: ExpenseEntity?,
    onAddCategory: (String) -> Unit,
    onAttachReceipt: (android.net.Uri) -> Unit,
    onClearDraft: () -> Unit,
    onSave: (category: String, date: String, desc: String, amountRaw: String, removeExistingReceipt: Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    var category by remember(editing, uiState.prefilledExpenseCategory, uiState.allExpenseCategories) {
        mutableStateOf(
            editing?.category
                ?: uiState.prefilledExpenseCategory
                ?: uiState.allExpenseCategories.firstOrNull()
                ?: "طعام"
        )
    }
    var date by remember(editing) { mutableStateOf(editing?.date ?: FormatUtils.todayISO()) }
    var desc by remember(editing, uiState.prefilledExpenseDesc) {
        mutableStateOf(editing?.description ?: uiState.prefilledExpenseDesc.orEmpty())
    }
    var amountRaw by remember(editing, uiState.prefilledExpenseAmount) {
        mutableStateOf(
            editing?.let { FormatUtils.formatInputNumber(it.amount) }
                ?: uiState.prefilledExpenseAmount.orEmpty()
        )
    }
    var removeExistingReceipt by remember(editing) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(20.dp),
            color = hc.card,
            border = BorderStroke(1.dp, hc.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editing != null) str.editExpenseTitle else str.recordExpenseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = str.close, tint = hc.textSecondary)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategorySelectorWithAdd(
                        label = str.categoryLabel,
                        categories = uiState.allExpenseCategories,
                        selectedCategory = category,
                        onCategorySelected = { category = it },
                        onAddCategory = onAddCategory,
                        dialogTitle = str.newExpenseCategoryTitle,
                        categoryDisplay = FormatUtils::expenseCategoryDisplay
                    )

                    DatePickerField(
                        label = str.dateLabel,
                        value = date,
                        onValueChange = { date = it },
                        allowClear = false
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(str.expenseDescRequired) },
                        placeholder = { Text(str.expenseDescPlaceholder) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("dialog_expense_desc_input")
                    )

                    OutlinedTextField(
                        value = amountRaw,
                        onValueChange = { amountRaw = it.filterNot { ch -> ch == '-' || ch == '−' } },
                        label = { Text(str.amountRequired) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("dialog_expense_amount_input")
                    )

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
                        mediaStorage = com.example.data.util.MediaStorage(LocalContext.current),
                        onImageUriPicked = onAttachReceipt,
                        onClearDraft = onClearDraft
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSave(category, date, desc, amountRaw, removeExistingReceipt) },
                        colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dialog_save_expense_button")
                    ) {
                        Text(if (editing != null) str.saveChanges else str.saveExpenseBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopEditorDialog(
    editing: ShopEntity?,
    categories: List<String>,
    onAddCategory: (String) -> Unit,
    onSave: (name: String, category: String, phone: String, openingRaw: String, dueDate: String) -> Boolean,
    onDismiss: () -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
    var category by remember(editing, categories) {
        mutableStateOf(editing?.category ?: categories.firstOrNull() ?: "بقالة")
    }
    var phone by remember(editing) { mutableStateOf(editing?.phone.orEmpty()) }
    var opening by remember(editing) {
        mutableStateOf(editing?.let { FormatUtils.formatInputNumber(it.openingBalance) } ?: "0")
    }
    var dueDate by remember(editing) { mutableStateOf(editing?.dueDate.orEmpty()) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val contactUri = result.data?.data ?: return@rememberLauncherForActivityResult
        scope.launch {
            when (val outcome = ContactPickerUtils.extractPickedPhone(context, contactUri)) {
                is ContactPickOutcome.Success -> {
                    phone = outcome.phone
                    if (name.isBlank() && outcome.displayName.isNotBlank()) {
                        name = outcome.displayName
                    }
                    onNotify(outcome.phone, false)
                }
                else -> onNotify(str.pickFromContacts, true)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(20.dp),
            color = hc.card,
            border = BorderStroke(1.dp, hc.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editing != null) str.editShop else str.addNewShop,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = str.close, tint = hc.textSecondary)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(str.shopNameRequired) },
                        placeholder = { Text(str.shopNamePlaceholder) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("shop_name_input")
                    )

                    CategorySelectorWithAdd(
                        label = str.shopCategoryLabel,
                        categories = categories,
                        selectedCategory = category,
                        onCategorySelected = { category = it },
                        onAddCategory = onAddCategory,
                        dialogTitle = str.newShopCategoryTitle,
                        categoryDisplay = FormatUtils::shopCategoryDisplay
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(str.phoneLabel) },
                        placeholder = { Text(str.optional) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_PICK).apply {
                                        type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
                                    }
                                    runCatching { contactPickerLauncher.launch(intent) }
                                        .onFailure { onNotify(str.pickFromContacts, true) }
                                }
                            ) {
                                Icon(Icons.Rounded.Contacts, contentDescription = str.contactsBtn, tint = hc.gold)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = opening,
                            onValueChange = { opening = it.filterNot { ch -> ch == '-' || ch == '−' } },
                            label = { Text(str.openingBalanceLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                        )
                        DatePickerField(
                            label = str.nextDueDateLabel,
                            value = dueDate,
                            onValueChange = { dueDate = it },
                            allowClear = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSave(name, category, phone, opening, dueDate) },
                        colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_shop_button")
                    ) {
                        Text(if (editing != null) str.saveChanges else str.saveShopBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel)
                    }
                }
            }
        }
    }
}
