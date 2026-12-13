package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DebtDirection
import com.example.data.util.AppStrings
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.AppSection
import com.example.ui.DashboardTile
import com.example.ui.HesabUiState
import com.example.ui.QuickEntryKind
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.RealisticTileIcon
import com.example.ui.components.StatementRowAction
import com.example.ui.components.StatementSummaryFooter
import com.example.ui.components.StatementTableHeader
import com.example.ui.components.StatementTableRow
import com.example.ui.theme.HesabTheme
import kotlin.math.abs

private enum class HomeTileGroup {
    QUICK_ACTIONS,
    SHOPS_LEDGERS,
    PERSONAL_DEBTS,
    REPORTS_TOOLS
}

private data class TileVisualSpec(
    val tile: DashboardTile,
    val group: HomeTileGroup,
    val title: String,
    val subtitleValue: String,
    val accentColor: Color,
    val valueColor: Color,
    val onClick: () -> Unit
)

@Composable
fun DashboardScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onNavigateSection: (AppSection) -> Unit,
    onOpenQuickEntry: (QuickEntryKind) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onQuickPay: (String) -> Unit,
    onPostAllDueRecurring: () -> Unit,
    onPreviewDashboardReport: () -> Unit = {},
    onPrintDashboardReport: () -> Unit = {},
    onShareDashboardPdf: () -> Unit = {},
    onShareDashboardText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val hidden = uiState.settings.hiddenSections

    val netPersonal = remember(uiState.personalOwedToMeRemaining, uiState.personalOwedByMeRemaining) {
        FormatUtils.roundMoney(uiState.personalOwedToMeRemaining - uiState.personalOwedByMeRemaining)
    }
    val pendingShoppingCount = remember(uiState.shoppingList) {
        uiState.shoppingList.count { !it.done }
    }

    val q = uiState.screenSearchQuery.trim().lowercase()
    val hasActiveFilter = q.isNotEmpty() || uiState.dateFilterPreset != DateFilterPreset.ALL
    val (fromDate, toDate) = remember(uiState.dateFilterPreset, uiState.specificDateIso) {
        FormatUtils.resolveDateRange(uiState.dateFilterPreset, uiState.specificDateIso)
    }

    val matchingOperations = remember(uiState.pagedOperations, hasActiveFilter) {
        if (!hasActiveFilter) emptyList() else uiState.pagedOperations.take(15)
    }
    val matchingShops = remember(uiState.shopBalances, q, fromDate, toDate, hasActiveFilter) {
        if (!hasActiveFilter) emptyList()
        else uiState.shopBalances.filter { sb ->
            val matchText = q.isEmpty() ||
                sb.shop.name.lowercase().contains(q) ||
                sb.shop.category.lowercase().contains(q)
            val matchDate = (fromDate.isBlank() && toDate.isBlank()) ||
                FormatUtils.matchesDateRange(sb.shop.dueDate.ifBlank { sb.shop.createdAt.take(10) }, fromDate, toDate)
            matchText && matchDate
        }.take(6)
    }
    val matchingDebts = remember(uiState.personalDebtSummaries, q, fromDate, toDate, hasActiveFilter) {
        if (!hasActiveFilter) emptyList()
        else uiState.personalDebtSummaries.filter { s ->
            val matchText = q.isEmpty() ||
                s.debt.personName.lowercase().contains(q) ||
                s.debt.category.lowercase().contains(q) ||
                s.debt.notes.lowercase().contains(q)
            val matchDate = FormatUtils.matchesDateRange(s.debt.date, fromDate, toDate)
            matchText && matchDate
        }.take(6)
    }

    val allTiles = remember(uiState, str, hc) {
        buildTileSpecs(
            uiState = uiState,
            str = str,
            netPersonal = netPersonal,
            pendingShoppingCount = pendingShoppingCount,
            onNavigateSection = onNavigateSection,
            onOpenQuickEntry = onOpenQuickEntry,
            positiveColor = hc.green,
            negativeColor = hc.red,
            goldColor = hc.gold,
            neutralColor = hc.neutral
        )
    }
    val visibleTiles = remember(allTiles, hidden, q) {
        allTiles.filter { spec ->
            val allowedBySettings = !spec.tile.canHide || spec.tile.name !in hidden
            val matchesQuery = q.isEmpty() || spec.title.lowercase().contains(q)
            allowedBySettings && matchesQuery
        }
    }

    val groupedTiles = remember(visibleTiles, str, hc.gold) {
        listOf(
            Triple(HomeTileGroup.QUICK_ACTIONS, str.groupQuickActions, hc.gold),
            Triple(HomeTileGroup.SHOPS_LEDGERS, str.groupShopsLedgers, Color(0xFF0EA5E9)),
            Triple(HomeTileGroup.PERSONAL_DEBTS, str.groupPersonalDebts, Color(0xFF8B5CF6)),
            Triple(HomeTileGroup.REPORTS_TOOLS, str.groupReportsTools, Color(0xFF10B981))
        ).mapNotNull { (grp, title, accent) ->
            val items = visibleTiles.filter { it.group == grp }
            if (items.isEmpty()) null else Triple(title, accent, items)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("dashboard_hub_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "dashboard_search") {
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
                    testTagPrefix = "dashboard",
                    onDismissSearch = onDismissSearch
                )
            }
        }

        if (hasActiveFilter) {
            item(key = "dashboard_filtered_statement") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    StatementTableHeader()
                    var rowIdx = 0
                    matchingShops.forEach { sb ->
                        val dateTxt = FormatUtils.formatPhoneDate(
                            sb.shop.dueDate.ifBlank { sb.shop.createdAt.take(10) },
                            context,
                            str.lang.code
                        )
                        val balColor = when {
                            sb.balance > 0.009 -> hc.red
                            sb.balance < -0.009 -> hc.green
                            else -> hc.neutral
                        }
                        StatementTableRow(
                            dateText = dateTxt,
                            statementTitle = sb.shop.name,
                            statementSubtitle = str.tileShops,
                            movementText = FormatUtils.money(sb.totalPurchases, cur),
                            movementColor = hc.textSecondary,
                            balanceText = FormatUtils.money(abs(sb.balance), cur),
                            balanceColor = balColor,
                            isOddRow = rowIdx++ % 2 == 1,
                            actions = listOf(
                                StatementRowAction(str.statementBtn, { onOpenShopStatement(sb.shop.id) }),
                                StatementRowAction(str.payBtnLabel, { onQuickPay(sb.shop.id) })
                            ),
                            onRowClick = { onOpenShopStatement(sb.shop.id) }
                        )
                    }
                    matchingDebts.forEach { s ->
                        val dateTxt = FormatUtils.formatPhoneDate(s.debt.date, context, str.lang.code)
                        val isToMe = s.debt.direction == DebtDirection.OWED_TO_ME
                        val accent = if (isToMe) hc.green else hc.red
                        StatementTableRow(
                            dateText = dateTxt,
                            statementTitle = s.debt.personName,
                            statementSubtitle = if (isToMe) str.debtOwedToMe else str.debtOwedByMe,
                            movementText = FormatUtils.money(s.debt.amount, cur),
                            movementColor = hc.textSecondary,
                            balanceText = FormatUtils.money(abs(s.remaining), cur),
                            balanceColor = when {
                                s.remaining < -0.009 -> hc.green
                                s.remaining > 0.009 -> accent
                                else -> hc.neutral
                            },
                            isOddRow = rowIdx++ % 2 == 1,
                            actions = listOf(
                                StatementRowAction(str.viewAllBtn, { onNavigateSection(AppSection.PERSONAL_DEBTS) })
                            ),
                            onRowClick = { onNavigateSection(AppSection.PERSONAL_DEBTS) }
                        )
                    }
                    matchingOperations.forEach { op ->
                        val dateTxt = FormatUtils.formatPhoneDate(op.date, context, str.lang.code)
                        val isPayment = op.kind == "PAYMENT"
                        val movColor = if (isPayment) hc.green else hc.red
                        StatementTableRow(
                            dateText = dateTxt,
                            statementTitle = op.title,
                            statementSubtitle = op.subTitle,
                            movementText = "${if (isPayment) "+" else "-"}${FormatUtils.money(op.amount, cur)}",
                            movementColor = movColor,
                            balanceText = op.shopId?.let { id ->
                                uiState.shopBalances.find { it.shop.id == id }?.let {
                                    FormatUtils.money(abs(it.balance), cur)
                                }
                            } ?: "—",
                            balanceColor = hc.textPrimary,
                            isOddRow = rowIdx++ % 2 == 1,
                            actions = listOf(
                                StatementRowAction(str.tileOperations, { onNavigateSection(AppSection.OPERATIONS) })
                            ),
                            onRowClick = { onNavigateSection(AppSection.OPERATIONS) }
                        )
                    }
                    StatementSummaryFooter(
                        count = matchingShops.size + matchingDebts.size + matchingOperations.size,
                        totalLabel = str.totalBalanceBottomLabel,
                        totalValue = FormatUtils.money(abs(uiState.netDebt), cur),
                        totalColor = if (uiState.netDebt > 0.009) hc.red else hc.green
                    )
                }
            }
        }

        item(key = "dashboard_hero_summary") {
            ModernOverviewBanner(
                netShopDebt = uiState.netDebt,
                netPersonalDebt = netPersonal,
                currency = cur,
                str = str
            )
        }

        item(key = "dashboard_export_bar") {
            LedgerExportActionBar(
                onPreviewPdf = onPreviewDashboardReport,
                onPrint = onPrintDashboardReport,
                onSharePdf = onShareDashboardPdf,
                onShareText = onShareDashboardText,
                testTagPrefix = "dashboard"
            )
        }

        if (uiState.dueRecurringBills.isNotEmpty()) {
            item(key = "dashboard_recurring_notice") {
                NoticeBanner(
                    text = "${str.recurringDueTitle} (${uiState.dueRecurringBills.size})",
                    tone = NoticeTone.WARN,
                    actionLabel = str.postAll,
                    onAction = onPostAllDueRecurring
                )
            }
        }

        item(key = "dashboard_hub_groups") {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val cols = when {
                    maxWidth >= 840.dp -> 5
                    maxWidth >= 580.dp -> 4
                    else -> 3
                }
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    groupedTiles.forEach { (groupTitle, accent, items) ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = groupTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = hc.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = accent.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "${items.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            val rows = items.chunked(cols)
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { spec ->
                                        HomeHubTileCard(
                                            spec = spec,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(cols - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "dashboard_footer_brand") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ModernOverviewBanner(
    netShopDebt: Double,
    netPersonalDebt: Double,
    currency: String,
    str: AppStrings
) {
    val hc = HesabTheme.colors
    val shopColor = when {
        netShopDebt > 0.009 -> hc.red
        netShopDebt < -0.009 -> hc.green
        else -> hc.gold
    }
    val personalColor = when {
        netPersonalDebt > 0.009 -> hc.green
        netPersonalDebt < -0.009 -> hc.red
        else -> hc.gold
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = hc.card),
        border = BorderStroke(1.dp, hc.goldBadgeBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            hc.gold.copy(alpha = 0.09f),
                            hc.card,
                            hc.card
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = str.shopDebtSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = hc.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FormatUtils.money(abs(netShopDebt), currency),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = shopColor
                )
                Text(
                    text = when {
                        netShopDebt > 0.009 -> str.statusDebtOwed
                        netShopDebt < -0.009 -> str.statusCreditYours
                        else -> str.statusSettled
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = shopColor.copy(alpha = 0.85f)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 1.dp, height = 40.dp)
                    .background(hc.cardBorder)
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = str.tileDebts,
                    style = MaterialTheme.typography.labelSmall,
                    color = hc.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FormatUtils.money(abs(netPersonalDebt), currency),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = personalColor
                )
                Text(
                    text = when {
                        netPersonalDebt > 0.009 -> str.tileDebtForYou
                        netPersonalDebt < -0.009 -> str.tileDebtOnYou
                        else -> str.statusSettled
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = personalColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun HomeHubTileCard(
    spec: TileVisualSpec,
    modifier: Modifier = Modifier
) {
    val hc = HesabTheme.colors
    Surface(
        modifier = modifier
            .heightIn(min = 116.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = spec.onClick)
            .testTag("home_tile_${spec.tile.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = hc.card,
        border = BorderStroke(1.dp, spec.accentColor.copy(alpha = if (hc.isDark) 0.32f else 0.24f)),
        shadowElevation = if (hc.isDark) 2.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(15.dp),
                        ambientColor = spec.accentColor.copy(alpha = 0.45f),
                        spotColor = spec.accentColor.copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                spec.accentColor.copy(alpha = if (hc.isDark) 0.30f else 0.20f),
                                spec.accentColor.copy(alpha = if (hc.isDark) 0.12f else 0.08f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                RealisticTileIcon(tile = spec.tile, size = 34.dp)
            }

            Text(
                text = spec.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = hc.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 15.sp,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = spec.subtitleValue,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                color = spec.valueColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun buildTileSpecs(
    uiState: HesabUiState,
    str: AppStrings,
    netPersonal: Double,
    pendingShoppingCount: Int,
    onNavigateSection: (AppSection) -> Unit,
    onOpenQuickEntry: (QuickEntryKind) -> Unit,
    positiveColor: Color,
    negativeColor: Color,
    goldColor: Color,
    neutralColor: Color
): List<TileVisualSpec> {
    val cur = uiState.settings.currency
    return listOf(
        TileVisualSpec(
            tile = DashboardTile.NEW_PURCHASE,
            group = HomeTileGroup.QUICK_ACTIONS,
            title = str.tileNewPurchase,
            subtitleValue = FormatUtils.money(uiState.allTimeTotalPurchases, cur),
            accentColor = Color(0xFF6366F1),
            valueColor = goldColor,
            onClick = { onOpenQuickEntry(QuickEntryKind.PURCHASE) }
        ),
        TileVisualSpec(
            tile = DashboardTile.NEW_PAYMENT,
            group = HomeTileGroup.QUICK_ACTIONS,
            title = str.tileNewPayment,
            subtitleValue = FormatUtils.money(uiState.totalPayments, cur),
            accentColor = Color(0xFF10B981),
            valueColor = positiveColor,
            onClick = { onOpenQuickEntry(QuickEntryKind.PAYMENT) }
        ),
        TileVisualSpec(
            tile = DashboardTile.NEW_EXPENSE,
            group = HomeTileGroup.QUICK_ACTIONS,
            title = str.tileNewExpense,
            subtitleValue = FormatUtils.money(uiState.totalExpenses, cur),
            accentColor = Color(0xFFF43F5E),
            valueColor = negativeColor,
            onClick = { onOpenQuickEntry(QuickEntryKind.EXPENSE) }
        ),
        TileVisualSpec(
            tile = DashboardTile.NEW_DEBT,
            group = HomeTileGroup.QUICK_ACTIONS,
            title = str.tileNewDebt,
            subtitleValue = FormatUtils.money(abs(netPersonal), cur),
            accentColor = Color(0xFFA855F7),
            valueColor = if (netPersonal >= 0) positiveColor else negativeColor,
            onClick = { onOpenQuickEntry(QuickEntryKind.DEBT) }
        ),
        TileVisualSpec(
            tile = DashboardTile.SHOPS,
            group = HomeTileGroup.SHOPS_LEDGERS,
            title = str.tileShops,
            subtitleValue = "${uiState.shops.size} · ${FormatUtils.money(abs(uiState.netDebt), cur)}",
            accentColor = Color(0xFFF59E0B),
            valueColor = if (uiState.netDebt > 0.009) negativeColor else positiveColor,
            onClick = { onNavigateSection(AppSection.SHOPS) }
        ),
        TileVisualSpec(
            tile = DashboardTile.OPERATIONS,
            group = HomeTileGroup.SHOPS_LEDGERS,
            title = str.tileOperations,
            subtitleValue = "${uiState.totalOperationsCount}",
            accentColor = Color(0xFF0EA5E9),
            valueColor = goldColor,
            onClick = { onNavigateSection(AppSection.OPERATIONS) }
        ),
        TileVisualSpec(
            tile = DashboardTile.CREDIT_PURCHASES,
            group = HomeTileGroup.SHOPS_LEDGERS,
            title = str.tileCreditPurchases,
            subtitleValue = FormatUtils.money(uiState.totalCreditPurchases, cur),
            accentColor = Color(0xFFFB923C),
            valueColor = negativeColor,
            onClick = { onNavigateSection(AppSection.CREDIT_PURCHASES) }
        ),
        TileVisualSpec(
            tile = DashboardTile.PAYMENTS_LOG,
            group = HomeTileGroup.SHOPS_LEDGERS,
            title = str.tilePaymentsLog,
            subtitleValue = FormatUtils.money(uiState.totalPayments, cur),
            accentColor = Color(0xFF14B8A6),
            valueColor = positiveColor,
            onClick = { onNavigateSection(AppSection.PAYMENTS_LOG) }
        ),
        TileVisualSpec(
            tile = DashboardTile.EXPENSES_LOG,
            group = HomeTileGroup.SHOPS_LEDGERS,
            title = str.tileExpensesLog,
            subtitleValue = FormatUtils.money(uiState.totalExpenses, cur),
            accentColor = Color(0xFFEF4444),
            valueColor = negativeColor,
            onClick = { onNavigateSection(AppSection.EXPENSES_LOG) }
        ),
        TileVisualSpec(
            tile = DashboardTile.PERSONAL_DEBTS,
            group = HomeTileGroup.PERSONAL_DEBTS,
            title = str.tileDebts,
            subtitleValue = FormatUtils.money(
                abs(uiState.personalOwedToMeRemaining - uiState.personalOwedByMeRemaining),
                cur
            ),
            accentColor = Color(0xFF8B5CF6),
            valueColor = goldColor,
            onClick = { onNavigateSection(AppSection.PERSONAL_DEBTS) }
        ),
        TileVisualSpec(
            tile = DashboardTile.DEBTS_OWED_TO_ME,
            group = HomeTileGroup.PERSONAL_DEBTS,
            title = str.tileDebtForYou,
            subtitleValue = FormatUtils.money(uiState.personalOwedToMeRemaining, cur),
            accentColor = Color(0xFF22C55E),
            valueColor = positiveColor,
            onClick = { onNavigateSection(AppSection.DEBTS_OWED_TO_ME) }
        ),
        TileVisualSpec(
            tile = DashboardTile.DEBTS_OWED_BY_ME,
            group = HomeTileGroup.PERSONAL_DEBTS,
            title = str.tileDebtOnYou,
            subtitleValue = FormatUtils.money(uiState.personalOwedByMeRemaining, cur),
            accentColor = Color(0xFFDC2626),
            valueColor = negativeColor,
            onClick = { onNavigateSection(AppSection.DEBTS_OWED_BY_ME) }
        ),
        TileVisualSpec(
            tile = DashboardTile.REPORTS,
            group = HomeTileGroup.REPORTS_TOOLS,
            title = str.tileReports,
            subtitleValue = FormatUtils.money(abs(uiState.netDebt), cur),
            accentColor = Color(0xFFEAB308),
            valueColor = goldColor,
            onClick = { onNavigateSection(AppSection.REPORTS) }
        ),
        TileVisualSpec(
            tile = DashboardTile.SHOPPING_LIST,
            group = HomeTileGroup.REPORTS_TOOLS,
            title = str.tileShopping,
            subtitleValue = "$pendingShoppingCount",
            accentColor = Color(0xFF38BDF8),
            valueColor = goldColor,
            onClick = { onNavigateSection(AppSection.SHOPPING_LIST) }
        ),
        TileVisualSpec(
            tile = DashboardTile.ANALYTICS,
            group = HomeTileGroup.REPORTS_TOOLS,
            title = str.tileAnalytics,
            subtitleValue = FormatUtils.money(uiState.monthlySpend, cur),
            accentColor = Color(0xFFEC4899),
            valueColor = goldColor,
            onClick = { onNavigateSection(AppSection.ANALYTICS) }
        ),
        TileVisualSpec(
            tile = DashboardTile.BACKUP,
            group = HomeTileGroup.REPORTS_TOOLS,
            title = str.tileBackup,
            subtitleValue = "${uiState.backups.size}",
            accentColor = Color(0xFF3B82F6),
            valueColor = neutralColor,
            onClick = { onNavigateSection(AppSection.BACKUP) }
        ),
        TileVisualSpec(
            tile = DashboardTile.SETTINGS,
            group = HomeTileGroup.REPORTS_TOOLS,
            title = str.tileSettings,
            subtitleValue = cur,
            accentColor = Color(0xFF64748B),
            valueColor = neutralColor,
            onClick = { onNavigateSection(AppSection.SETTINGS) }
        ),
        TileVisualSpec(
            tile = DashboardTile.ABOUT,
            group = HomeTileGroup.REPORTS_TOOLS,
            title = str.tileAbout,
            subtitleValue = "BM-SOFT®",
            accentColor = Color(0xFF059669),
            valueColor = positiveColor,
            onClick = { onNavigateSection(AppSection.ABOUT) }
        )
    )
}
