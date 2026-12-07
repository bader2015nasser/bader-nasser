package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ShopEntity
import com.example.data.util.ContactPickOutcome
import com.example.data.util.ContactPickerUtils
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CategorySelectorWithAdd
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SearchToggleIconButton
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class ShopFilterMode { ALL, HAS_DEBT, HAS_CREDIT, SETTLED }
private enum class ShopSortMode { HIGHEST_DEBT, NAME, DUE_SOON }

@Composable
fun ShopsScreen(
    uiState: HesabUiState,
    onSaveShop: (name: String, category: String, phone: String, openingRaw: String, dueDate: String) -> Boolean,
    onEditShop: (ShopEntity) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteShop: (String) -> Unit,
    onAddShopCategory: (String) -> Unit,
    onQuickPay: (String) -> Unit,
    onOpenStatement: (String) -> Unit,
    onShareShop: (String) -> Unit = {},
    onNotify: (message: String, isError: Boolean) -> Unit = { _, _ -> }
) {
    MergedShopsDirectory(
        uiState = uiState,
        modeIsPayment = false,
        onNewInvoice = null,
        onQuickPay = onQuickPay,
        onOpenStatement = onOpenStatement,
        onSaveShop = onSaveShop,
        onEditShop = onEditShop,
        onCancelEdit = onCancelEdit,
        onDeleteShop = onDeleteShop,
        onAddShopCategory = onAddShopCategory,
        onShareShop = onShareShop,
        onNotify = onNotify,
        onCardClick = null,
        topExtraContent = null
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MergedShopsDirectory(
    uiState: HesabUiState,
    modeIsPayment: Boolean,
    onNewInvoice: ((String) -> Unit)?,
    onQuickPay: (String) -> Unit,
    onOpenStatement: (String) -> Unit,
    onSaveShop: (name: String, category: String, phone: String, openingRaw: String, dueDate: String) -> Boolean,
    onEditShop: (ShopEntity) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteShop: (String) -> Unit,
    onAddShopCategory: (String) -> Unit,
    onShareShop: (String) -> Unit = {},
    onNotify: (message: String, isError: Boolean) -> Unit = { _, _ -> },
    onCardClick: ((String) -> Unit)? = null,
    topExtraContent: (@Composable () -> Unit)? = null
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val cur = uiState.settings.currency
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val editing = uiState.editingShop

    var showShopDialog by remember { mutableStateOf(false) }
    var showExtraOptions by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(uiState.allShopCategories.firstOrNull() ?: "بقالة") }
    var phone by remember { mutableStateOf("") }
    var opening by remember { mutableStateOf("0") }
    var dueDate by remember { mutableStateOf("") }

    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(ShopFilterMode.ALL) }
    var sortMode by remember { mutableStateOf(ShopSortMode.HIGHEST_DEBT) }
    var showSortMenu by remember { mutableStateOf(false) }
    var shopPendingDelete by remember { mutableStateOf<ShopEntity?>(null) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val contactUri = result.data?.data
        if (contactUri == null) {
            onNotify(str.pickFromContacts, true)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            when (val outcome = ContactPickerUtils.extractPickedPhone(context, contactUri)) {
                is ContactPickOutcome.Success -> {
                    phone = outcome.phone
                    val label = if (outcome.displayName.isNotBlank()) {
                        "${outcome.displayName} · ${outcome.phone}"
                    } else {
                        outcome.phone
                    }
                    onNotify(label, false)
                }
                ContactPickOutcome.EmptyPhone -> onNotify(str.phoneLabel, true)
                ContactPickOutcome.PermissionDenied -> onNotify(str.pickFromContacts, true)
                ContactPickOutcome.Failed -> onNotify(str.pickFromContacts, true)
            }
        }
    }

    val launchContactPicker: () -> Unit = {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
        }
        runCatching {
            contactPickerLauncher.launch(intent)
        }.onFailure {
            onNotify(str.pickFromContacts, true)
        }
    }

    LaunchedEffect(editing) {
        if (editing != null) {
            name = editing.name
            category = editing.category
            phone = editing.phone
            opening = FormatUtils.formatInputNumber(editing.openingBalance)
            dueDate = editing.dueDate
            showExtraOptions = editing.phone.isNotBlank() || abs(editing.openingBalance) > 0.001 || editing.dueDate.isNotBlank()
            showShopDialog = true
        } else {
            name = ""
            category = uiState.allShopCategories.firstOrNull() ?: "بقالة"
            phone = ""
            opening = "0"
            dueDate = ""
            showExtraOptions = false
        }
    }

    LaunchedEffect(uiState.openAddShopTick) {
        if (uiState.openAddShopTick > 0L && editing == null) {
            name = ""
            category = uiState.allShopCategories.firstOrNull() ?: "بقالة"
            phone = ""
            opening = "0"
            dueDate = ""
            showExtraOptions = false
            showShopDialog = true
        }
    }

    val q = search.trim().lowercase()
    var visibleLimit by remember(q, filterMode, sortMode) { mutableIntStateOf(50) }
    val listState = rememberLazyListState()
    val filtered = remember(uiState.shopBalances, q, filterMode, sortMode) {
        val list = uiState.shopBalances.filter { sb ->
            val matchesQuery = q.isEmpty() ||
                sb.shop.name.lowercase().contains(q) ||
                sb.shop.category.lowercase().contains(q) ||
                sb.shop.phone.lowercase().contains(q)
            val matchesFilter = when (filterMode) {
                ShopFilterMode.ALL -> true
                ShopFilterMode.HAS_DEBT -> sb.balance > 0.009
                ShopFilterMode.HAS_CREDIT -> sb.balance < -0.009
                ShopFilterMode.SETTLED -> abs(sb.balance) <= 0.009
            }
            matchesQuery && matchesFilter
        }
        when (sortMode) {
            ShopSortMode.HIGHEST_DEBT -> list.sortedByDescending { it.balance }
            ShopSortMode.NAME -> list.sortedBy { it.shop.name.lowercase() }
            ShopSortMode.DUE_SOON -> list.sortedWith(
                compareBy<com.example.ui.ShopBalance> {
                    if (it.shop.dueDate.isNotBlank() && it.balance > 0.009) {
                        FormatUtils.daysDiffFromToday(it.shop.dueDate) ?: Int.MAX_VALUE
                    } else Int.MAX_VALUE
                }.thenByDescending { it.balance }
            )
        }
    }
    val visibleShops = remember(filtered, visibleLimit) { filtered.take(visibleLimit) }

    LaunchedEffect(listState, filtered.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .collect { lastIdx ->
                if (visibleLimit < filtered.size && lastIdx >= visibleShops.size - 5) {
                    visibleLimit += 50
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
        if (topExtraContent != null) {
            item(key = "directory_top_extra") {
                topExtraContent()
            }
        }
        item {
            Button(
                onClick = {
                    if (editing != null) onCancelEdit()
                    name = ""
                    category = uiState.allShopCategories.firstOrNull() ?: "بقالة"
                    phone = ""
                    opening = "0"
                    dueDate = ""
                    showExtraOptions = false
                    showShopDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = hc.gold,
                    contentColor = hc.onGold
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("open_add_shop_dialog_button")
            ) {
                Icon(Icons.Rounded.AddBusiness, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("+ ${str.addNewShop}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }
        }

        item {
            val hasActiveShopFilters = search.isNotBlank() ||
                filterMode != ShopFilterMode.ALL ||
                sortMode != ShopSortMode.HIGHEST_DEBT
            SectionCard(
                title = "${str.navShops} (${filtered.size} / ${uiState.shops.size})",
                trailing = {
                    SearchToggleIconButton(
                        expanded = searchExpanded,
                        hasActiveFilter = hasActiveShopFilters,
                        onClick = { searchExpanded = !searchExpanded },
                        contentDescription = str.searchBtnLabel,
                        testTag = "shop_search_toggle_button"
                    )
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnimatedVisibility(visible = searchExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text(str.searchShopsHint) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = if (search.isNotBlank()) {
                                    {
                                        IconButton(onClick = { search = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = str.cancel)
                                        }
                                    }
                                } else null,
                                textStyle = MaterialTheme.typography.bodyLarge,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("shop_search_input")
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val filters = listOf(
                                    ShopFilterMode.ALL to str.all,
                                    ShopFilterMode.HAS_DEBT to str.filterHasDebt,
                                    ShopFilterMode.HAS_CREDIT to str.filterHasCredit,
                                    ShopFilterMode.SETTLED to str.filterSettled
                                )
                                filters.forEach { (mode, label) ->
                                    val selected = filterMode == mode
                                    val chipColors = when (mode) {
                                        ShopFilterMode.HAS_DEBT -> FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = hc.redBadgeBg,
                                            selectedLabelColor = hc.red,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.red
                                        )
                                        ShopFilterMode.HAS_CREDIT -> FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = hc.greenBadgeBg,
                                            selectedLabelColor = hc.green,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.green
                                        )
                                        else -> FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = hc.gold,
                                            selectedLabelColor = hc.onGold,
                                            containerColor = hc.surfaceElevated,
                                            labelColor = hc.textSecondary
                                        )
                                    }
                                    FilterChip(
                                        selected = selected,
                                        onClick = { filterMode = mode },
                                        colors = chipColors,
                                        label = {
                                            Text(
                                                text = label,
                                                textAlign = TextAlign.Center,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    )
                                }

                                Box {
                                    FilledTonalButton(
                                        onClick = { showSortMenu = true },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = hc.surfaceElevated,
                                            contentColor = hc.gold
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = str.sortLabel, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(str.sortLabel, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                                    }
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false },
                                        containerColor = hc.card
                                    ) {
                                        listOf(
                                            ShopSortMode.HIGHEST_DEBT to str.sortHighestDebt,
                                            ShopSortMode.NAME to str.sortName,
                                            ShopSortMode.DUE_SOON to str.sortDueSoon
                                        ).forEach { (mode, label) ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = label,
                                                        color = if (sortMode == mode) hc.gold else hc.textPrimary,
                                                        fontWeight = if (sortMode == mode) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                onClick = {
                                                    sortMode = mode
                                                    showSortMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        EmptyStateBox(
                            icon = Icons.Rounded.Storefront,
                            message = str.noMatchingShops
                        )
                    }
                }
            }
        }

        items(visibleShops, key = { it.shop.id }) { sb ->
            var showCardMenu by remember(sb.shop.id) { mutableStateOf(false) }
            val balColor = when {
                sb.balance > 0.009 -> hc.red
                sb.balance < -0.009 -> hc.green
                else -> hc.neutral
            }
            val badgeBg = when {
                sb.balance > 0.009 -> hc.redBadgeBg
                sb.balance < -0.009 -> hc.greenBadgeBg
                else -> hc.neutralBadgeBg
            }
            val badgeBorder = when {
                sb.balance > 0.009 -> hc.redBadgeBorder
                sb.balance < -0.009 -> hc.greenBadgeBorder
                else -> hc.neutralBadgeBorder
            }
            val statusLabel = when {
                sb.balance > 0.009 -> str.statusDebtOwed
                sb.balance < -0.009 -> str.statusCreditYours
                else -> str.statusSettled
            }

            Card(
                onClick = {
                    when {
                        onCardClick != null -> onCardClick(sb.shop.id)
                        onNewInvoice != null -> onNewInvoice(sb.shop.id)
                        else -> onOpenStatement(sb.shop.id)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (modeIsPayment) "picker_payment_shop_card_${sb.shop.id}" else "picker_shop_card_${sb.shop.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = hc.card),
                border = BorderStroke(
                    width = if (sb.balance > 0.009) 1.2.dp else 1.dp,
                    color = if (sb.balance > 0.009) hc.red.copy(alpha = 0.35f) else hc.cardBorder
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${FormatUtils.shopCategoryEmoji(sb.shop.category)} ${sb.shop.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = hc.textPrimary
                            )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = buildString {
                                append(sb.shop.category)
                                if (sb.shop.phone.isNotBlank()) append(" · ${sb.shop.phone}")
                                if (sb.shop.dueDate.isNotBlank() && sb.balance > 0.009) {
                                    append(" · ${FormatUtils.formatPhoneDate(sb.shop.dueDate, context, str.lang.code)}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = FormatUtils.money(abs(sb.balance), cur),
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = balColor
                            )
                            StatusBadgePill(
                                text = statusLabel,
                                containerColor = badgeBg,
                                contentColor = balColor,
                                borderColor = badgeBorder
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showCardMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("shop_card_more_menu_${sb.shop.id}")
                            ) {
                                Icon(
                                    Icons.Rounded.MoreVert,
                                    contentDescription = str.edit,
                                    tint = hc.textSecondary
                                )
                            }
                            val waUrl = if (sb.shop.phone.isNotBlank()) {
                                FormatUtils.buildWhatsAppUrl(
                                    sb.shop.phone,
                                    str.whatsAppReminder(
                                        sb.shop.name,
                                        FormatUtils.money(abs(sb.balance), cur),
                                        sb.shop.dueDate
                                    )
                                )
                            } else null
                            DropdownMenu(
                                expanded = showCardMenu,
                                onDismissRequest = { showCardMenu = false },
                                containerColor = hc.card
                            ) {
                                if (waUrl != null) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = hc.green)
                                        },
                                        text = { Text(str.whatsapp, color = hc.green, fontWeight = FontWeight.SemiBold) },
                                        onClick = {
                                            showCardMenu = false
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                            }
                                        }
                                    )
                                }
                                if (sb.shop.phone.isNotBlank()) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = hc.gold)
                                        },
                                        text = { Text(str.call, color = hc.textPrimary) },
                                        onClick = {
                                            showCardMenu = false
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_DIAL,
                                                        Uri.fromParts("tel", sb.shop.phone.trim(), null)
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = hc.textSecondary)
                                    },
                                    text = { Text(str.edit, color = hc.textPrimary) },
                                    onClick = {
                                        showCardMenu = false
                                        onEditShop(sb.shop)
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Share, contentDescription = null, tint = hc.textSecondary)
                                    },
                                    text = { Text(str.share, color = hc.textPrimary) },
                                    onClick = {
                                        showCardMenu = false
                                        onShareShop(sb.shop.id)
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = hc.red)
                                    },
                                    text = { Text(str.delete, color = hc.red, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        showCardMenu = false
                                        shopPendingDelete = sb.shop
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = hc.cardBorder)
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onNewInvoice != null) {
                        if (!modeIsPayment) {
                            Button(
                                onClick = { onNewInvoice(sb.shop.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = hc.gold,
                                    contentColor = hc.onGold
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("shop_card_new_invoice_${sb.shop.id}")
                            ) {
                                Text(
                                    text = str.newInvoiceBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onNewInvoice(sb.shop.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("shop_card_new_invoice_${sb.shop.id}")
                            ) {
                                Text(
                                    text = str.newInvoiceBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    if (modeIsPayment || sb.balance > 0.009) {
                        Button(
                            onClick = { onQuickPay(sb.shop.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("shop_card_pay_${sb.shop.id}")
                        ) {
                            Text(
                                text = str.payBtnLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onQuickPay(sb.shop.id) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("shop_card_pay_${sb.shop.id}")
                        ) {
                            Text(
                                text = str.payBtnLabel,
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onOpenStatement(sb.shop.id) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("shop_card_statement_${sb.shop.id}")
                    ) {
                        Text(
                            text = str.statementBtn,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                }
            }
        }

        if (visibleShops.size < filtered.size) {
            item {
                TextButton(
                    onClick = { visibleLimit += 50 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                ) {
                    Text("${visibleShops.size} / ${filtered.size} · +50", color = hc.gold)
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

    if (showShopDialog) {
        Dialog(
            onDismissRequest = {
                showShopDialog = false
                if (editing != null) onCancelEdit()
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = hc.card),
                border = BorderStroke(1.dp, hc.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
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
                        IconButton(
                            onClick = {
                                showShopDialog = false
                                if (editing != null) onCancelEdit()
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = str.close, tint = hc.textSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(str.shopNameRequired) },
                        placeholder = { Text(str.shopNamePlaceholder) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("shop_name_input")
                    )

                    CategorySelectorWithAdd(
                        label = str.shopCategoryLabel,
                        categories = uiState.allShopCategories,
                        selectedCategory = category,
                        onCategorySelected = { category = it },
                        onAddCategory = onAddShopCategory,
                        dialogTitle = str.newShopCategoryTitle,
                        categoryDisplay = FormatUtils::shopCategoryDisplay
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showExtraOptions = !showExtraOptions }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str.extraShopOptionsLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = hc.gold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (showExtraOptions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = hc.gold
                        )
                    }

                    AnimatedVisibility(visible = showExtraOptions) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text(str.phoneLabel) },
                                    placeholder = { Text(str.optional) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Phone, contentDescription = null)
                                    },
                                    trailingIcon = if (phone.isNotBlank()) {
                                        {
                                            IconButton(
                                                onClick = { phone = "" },
                                                modifier = Modifier.testTag("clear_phone_button")
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = str.clearPhone)
                                            }
                                        }
                                    } else null,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 54.dp)
                                        .testTag("shop_phone_input")
                                )

                                FilledTonalButton(
                                    onClick = launchContactPicker,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = hc.surfaceElevated,
                                        contentColor = hc.gold
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .heightIn(min = 54.dp)
                                        .testTag("pick_contact_button")
                                ) {
                                    Icon(Icons.Rounded.Contacts, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(str.contactsBtn)
                                }
                            }

                            OutlinedTextField(
                                value = opening,
                                onValueChange = { opening = it },
                                label = { Text(str.openingBalanceLabel) },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .testTag("shop_opening_input")
                            )

                            DatePickerField(
                                label = str.nextDueDateLabel,
                                value = dueDate,
                                onValueChange = { dueDate = it },
                                allowClear = true
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val saved = onSaveShop(name, category, phone, opening, dueDate)
                                if (saved) {
                                    showShopDialog = false
                                    if (editing == null) {
                                        name = ""
                                        phone = ""
                                        opening = "0"
                                        dueDate = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("save_shop_button")
                        ) {
                            Text(
                                text = if (editing != null) str.saveChanges else str.saveShopBtn,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                showShopDialog = false
                                if (editing != null) onCancelEdit()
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

    shopPendingDelete?.let { target ->
        ConfirmDialog(
            title = str.deleteShopTitle,
            message = "${str.deleteShopTitle}: \"${target.name}\"\n${str.deleteConfirmMsg}",
            confirmText = str.confirm,
            isDestructive = true,
            onConfirm = {
                onDeleteShop(target.id)
                shopPendingDelete = null
            },
            onDismiss = { shopPendingDelete = null }
        )
    }
}
