package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ShopEntity
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.ShopBalance
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.StatementRowAction
import com.example.ui.components.StatementSummaryFooter
import com.example.ui.components.StatementTableHeader
import com.example.ui.components.StatementTableRow
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

private enum class ShopFilterMode { ALL, HAS_DEBT, HAS_CREDIT, SETTLED }
private enum class ShopSortMode { HIGHEST_DEBT, NAME, DUE_SOON }

@Composable
fun ShopsScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onOpenAddShop: () -> Unit = {},
    onNewInvoice: (String) -> Unit = {},
    onEditShop: (ShopEntity) -> Unit,
    onDeleteShop: (String) -> Unit,
    onQuickPay: (String) -> Unit,
    onOpenStatement: (String) -> Unit,
    onShareShop: (String) -> Unit = {},
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val cur = uiState.settings.currency
    val context = LocalContext.current

    var filterMode by remember { mutableStateOf(ShopFilterMode.ALL) }
    var sortMode by remember { mutableStateOf(ShopSortMode.HIGHEST_DEBT) }
    var shopPendingDelete by remember { mutableStateOf<ShopEntity?>(null) }

    val shopActivityDates = remember(uiState.pagedOperations, uiState.pagedPurchases, uiState.pagedPayments) {
        val map = mutableMapOf<String, MutableList<String>>()
        uiState.pagedOperations.forEach { op ->
            op.shopId?.let { id -> map.getOrPut(id) { mutableListOf() }.add(op.date) }
        }
        uiState.pagedPurchases.forEach { p ->
            map.getOrPut(p.shopId) { mutableListOf() }.add(p.date)
        }
        uiState.pagedPayments.forEach { p ->
            map.getOrPut(p.shopId) { mutableListOf() }.add(p.date)
        }
        map.mapValues { (_, list) -> list.toList() }
    }

    val latestActivityDateByShop = remember(shopActivityDates) {
        shopActivityDates.mapValues { (_, list) -> list.maxOrNull().orEmpty() }
    }

    val q = uiState.screenSearchQuery.trim().lowercase()
    val preset = uiState.dateFilterPreset
    val specificIso = uiState.specificDateIso

    var visibleLimit by remember(q, preset, specificIso, filterMode, sortMode) { mutableIntStateOf(60) }
    val listState = rememberLazyListState()

    val filtered = remember(
        uiState.shopBalances,
        shopActivityDates,
        q,
        preset,
        specificIso,
        filterMode,
        sortMode,
        cur
    ) {
        val list = uiState.shopBalances.filter { sb ->
            val matchesQuery = q.isEmpty() ||
                sb.shop.name.lowercase().contains(q) ||
                sb.shop.category.lowercase().contains(q) ||
                FormatUtils.shopCategoryDisplay(sb.shop.category).lowercase().contains(q) ||
                sb.shop.phone.lowercase().contains(q) ||
                FormatUtils.money(abs(sb.balance), cur).lowercase().contains(q)
            val matchesFilter = when (filterMode) {
                ShopFilterMode.ALL -> true
                ShopFilterMode.HAS_DEBT -> sb.balance > 0.009
                ShopFilterMode.HAS_CREDIT -> sb.balance < -0.009
                ShopFilterMode.SETTLED -> abs(sb.balance) <= 0.009
            }
            val matchesDate = if (preset == DateFilterPreset.ALL) {
                true
            } else {
                val createdIso = sb.shop.createdAt.take(10)
                val activityDates = shopActivityDates[sb.shop.id].orEmpty()
                activityDates.any { FormatUtils.matchesDatePreset(it, preset, specificIso) } ||
                    (sb.shop.dueDate.isNotBlank() && FormatUtils.matchesDatePreset(sb.shop.dueDate, preset, specificIso)) ||
                    (createdIso.isNotBlank() && FormatUtils.matchesDatePreset(createdIso, preset, specificIso))
            }
            matchesQuery && matchesFilter && matchesDate
        }
        when (sortMode) {
            ShopSortMode.HIGHEST_DEBT -> list.sortedByDescending { it.balance }
            ShopSortMode.NAME -> list.sortedBy { it.shop.name.lowercase() }
            ShopSortMode.DUE_SOON -> list.sortedWith(
                compareBy<ShopBalance> {
                    if (it.shop.dueDate.isNotBlank() && it.balance > 0.009) {
                        FormatUtils.daysDiffFromToday(it.shop.dueDate) ?: Int.MAX_VALUE
                    } else Int.MAX_VALUE
                }.thenByDescending { it.balance }
            )
        }
    }

    val visibleShops = remember(filtered, visibleLimit) { filtered.take(visibleLimit) }
    val totalFilteredBalance = remember(filtered) {
        FormatUtils.roundMoney(filtered.sumOf { it.balance })
    }

    LaunchedEffect(listState, filtered.size, visibleShops.size) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastIdx = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastIdx >= info.totalItemsCount - 5
        }
            .distinctUntilChanged()
            .collect { nearBottom ->
                if (nearBottom && visibleLimit < filtered.size) {
                    visibleLimit += 60
                }
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("shops_ledger_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "shops_header_and_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerActionHeader(
                    title = if (filtered.size == uiState.shops.size) {
                        "${str.tileShops} (${uiState.shops.size})"
                    } else {
                        "${str.tileShops} (${filtered.size} / ${uiState.shops.size})"
                    },
                    actionContent = {
                        OutlinedButton(
                            onClick = onOpenAddShop,
                            border = BorderStroke(1.dp, hc.goldBadgeBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.gold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("open_add_shop_dialog_button")
                        ) {
                            Text(
                                text = str.add,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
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
                            onClearAll = {
                                filterMode = ShopFilterMode.ALL
                                onClearSearchAndDate()
                            },
                            placeholder = str.searchShopsHint,
                            testTagPrefix = "shops",
                            onDismissSearch = onDismissSearch
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                ShopFilterMode.ALL to str.all,
                                ShopFilterMode.HAS_DEBT to str.filterHasDebt,
                                ShopFilterMode.HAS_CREDIT to str.filterHasCredit,
                                ShopFilterMode.SETTLED to str.filterSettled
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = filterMode == mode,
                                    onClick = { filterMode = mode },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = hc.gold,
                                        selectedLabelColor = hc.onGold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    )
                                )
                            }
                            listOf(
                                ShopSortMode.HIGHEST_DEBT to str.sortHighestDebt,
                                ShopSortMode.NAME to str.sortName,
                                ShopSortMode.DUE_SOON to str.sortDueSoon
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = sortMode == mode,
                                    onClick = { sortMode = mode },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = hc.goldBadgeBg,
                                        selectedLabelColor = hc.gold,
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
                    testTagPrefix = "shops_export"
                )
            }
        }

        item(key = "shops_table_header") {
            StatementTableHeader()
        }

        if (filtered.isEmpty()) {
            item(key = "shops_empty") {
                EmptyTableRowMessage(message = str.noMatchingShops)
            }
        } else {
            itemsIndexed(visibleShops, key = { _, sb -> sb.shop.id }) { idx, sb ->
                val rawDate = when {
                    sb.shop.dueDate.isNotBlank() && sb.balance > 0.009 -> sb.shop.dueDate
                    !latestActivityDateByShop[sb.shop.id].isNullOrBlank() -> latestActivityDateByShop[sb.shop.id].orEmpty()
                    else -> sb.shop.createdAt.take(10)
                }
                val dateText = if (rawDate.isNotBlank()) {
                    FormatUtils.formatPhoneDate(rawDate, context, str.lang.code, rawDate)
                } else "—"

                val subtitle = buildString {
                    append(FormatUtils.shopCategoryDisplay(sb.shop.category))
                    if (sb.shop.phone.isNotBlank()) {
                        append(" · ")
                        append(sb.shop.phone)
                    }
                }

                val balColor = when {
                    sb.balance > 0.009 -> hc.red
                    sb.balance < -0.009 -> hc.green
                    else -> hc.neutral
                }
                val statusText = when {
                    sb.balance > 0.009 -> str.statusDebtOwed
                    sb.balance < -0.009 -> str.statusCreditYours
                    else -> str.statusSettled
                }
                val balanceText = FormatUtils.money(abs(sb.balance), cur)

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

                val actions = buildList {
                    add(StatementRowAction(str.newInvoiceBtn, { onNewInvoice(sb.shop.id) }))
                    add(StatementRowAction(str.payBtnLabel, { onQuickPay(sb.shop.id) }))
                    add(StatementRowAction(str.statementBtn, { onOpenStatement(sb.shop.id) }))
                    add(StatementRowAction(str.edit, { onEditShop(sb.shop) }))
                    add(StatementRowAction(str.share, { onShareShop(sb.shop.id) }))
                    if (sb.shop.phone.isNotBlank()) {
                        add(StatementRowAction(str.call, {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", sb.shop.phone.trim(), null))
                                )
                            }
                        }))
                    }
                    if (waUrl != null) {
                        add(StatementRowAction(str.whatsapp, {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                            }
                        }))
                    }
                    add(StatementRowAction(str.delete, { shopPendingDelete = sb.shop }, isDestructive = true))
                }

                StatementTableRow(
                    dateText = dateText,
                    statementTitle = sb.shop.name,
                    statementSubtitle = subtitle,
                    movementText = statusText,
                    movementColor = balColor,
                    balanceText = balanceText,
                    balanceColor = balColor,
                    actions = actions,
                    isOddRow = idx % 2 == 1,
                    onRowClick = { onOpenStatement(sb.shop.id) },
                    modifier = Modifier.testTag("shop_ledger_row_${sb.shop.id}")
                )
            }
        }

        if (visibleShops.size < filtered.size) {
            item(key = "shops_load_more") {
                TextButton(
                    onClick = { visibleLimit += 60 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                ) {
                    Text("${visibleShops.size} / ${filtered.size} · +60", color = hc.gold)
                }
            }
        }

        item(key = "shops_footer") {
            StatementSummaryFooter(
                count = filtered.size,
                totalLabel = str.totalBalanceBottomLabel,
                totalValue = FormatUtils.money(abs(totalFilteredBalance), cur),
                totalColor = when {
                    totalFilteredBalance > 0.009 -> hc.red
                    totalFilteredBalance < -0.009 -> hc.green
                    else -> hc.neutral
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    shopPendingDelete?.let { target ->
        ConfirmDialog(
            title = str.deleteShopTitle,
            message = "${target.name}\n${str.deleteConfirmMsg}",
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
