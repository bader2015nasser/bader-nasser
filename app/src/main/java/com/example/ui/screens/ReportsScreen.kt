package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.util.AppLanguage
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.ReportRow
import com.example.ui.ReportType
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.DatePickerField
import com.example.ui.components.DoubleEntryAuditCard
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.formatBmSoftAnnotated
import com.example.ui.theme.HesabTheme
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onReportTypeChange: (ReportType) -> Unit,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onShopChange: (String) -> Unit,
    onExpenseCategoryChange: (String) -> Unit,
    onDebtDirectionChange: (String) -> Unit = {},
    onApplyPreset: (String) -> Unit,
    onPrintReport: () -> Unit,
    onExportReportCsv: () -> Unit,
    onExportStatementCsv: () -> Unit,
    onShareStatementText: () -> Unit,
    onShareReportPdf: () -> Unit,
    onPreviewReportPdf: () -> Unit = {},
    onOpenAnalytics: () -> Unit,
    onLoadMoreStatementRows: () -> Unit,
    onLoadMoreReportRows: () -> Unit = {},
    onToggleDoubleEntryBalance: (Boolean) -> Unit = {},
    onViewReceipt: (String, String, String) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val rep = uiState.reportCalculation
    val showExtra = uiState.settings.showExtraReportDetails

    LaunchedEffect(showExtra, uiState.shops, uiState.reportShopId, uiState.reportType) {
        if (!showExtra && uiState.reportType != ReportType.PERSONAL_DEBTS && uiState.shops.isNotEmpty() &&
            (uiState.reportShopId.isBlank() || uiState.shops.none { it.id == uiState.reportShopId })
        ) {
            val defaultShopId = uiState.shopBalances.firstOrNull()?.shop?.id ?: uiState.shops.first().id
            onShopChange(defaultShopId)
        }
    }

    // Top controls section + all accordions start closed (false) by default so only the statement/table and footer show clearly
    var reportControlsExpanded by rememberSaveable { mutableStateOf(false) }
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    var purchasesExpanded by rememberSaveable { mutableStateOf(false) }
    var paymentsExpanded by rememberSaveable { mutableStateOf(false) }
    var expensesExpanded by rememberSaveable { mutableStateOf(false) }
    var netMovementExpanded by rememberSaveable { mutableStateOf(false) }
    var statementExpanded by rememberSaveable { mutableStateOf(false) }

    val shopChoices = remember(uiState.shops, str.allShopsFilter) {
        listOf("" to str.allShopsFilter) + uiState.shops.map { it.id to it.name }
    }
    val selectedShopPair = remember(shopChoices, uiState.reportShopId) {
        shopChoices.find { it.first == uiState.reportShopId } ?: shopChoices.first()
    }
    val selectedShopBalance = remember(uiState.shopBalances, uiState.reportShopId) {
        uiState.shopBalances.find { it.shop.id == uiState.reportShopId }
    }
    val expenseCatChoices = remember(uiState.allExpenseCategories, str.allCategoriesFilter) {
        listOf("" to str.allCategoriesFilter) + uiState.allExpenseCategories.map { it to FormatUtils.expenseCategoryDisplay(it) }
    }
    val selectedExpenseCatPair = remember(expenseCatChoices, uiState.reportExpenseCategory) {
        expenseCatChoices.find { it.first == uiState.reportExpenseCategory } ?: expenseCatChoices.first()
    }

    val startWord = when (str.lang) {
        AppLanguage.AR -> "البداية"
        AppLanguage.EN -> "Start"
        AppLanguage.FR -> "Début"
    }
    val nowWord = when (str.lang) {
        AppLanguage.AR -> "الآن"
        AppLanguage.EN -> "Now"
        AppLanguage.FR -> "Aujourd'hui"
    }
    val toWord = when (str.lang) {
        AppLanguage.AR -> "إلى"
        AppLanguage.EN -> "to"
        AppLanguage.FR -> "au"
    }
    val formattedPeriod = remember(rep.from, rep.to, str.lang.code) {
        FormatUtils.formatPhoneDateRange(
            from = rep.from,
            to = rep.to,
            context = context,
            startWord = startWord,
            nowWord = nowWord,
            toWord = toWord,
            langCode = str.lang.code
        )
    }

    val purchaseSectionRows = remember(rep.purchaseRows, rep.rows, rep.reportType, str.purchasesWord) {
        when {
            rep.purchaseRows.isNotEmpty() -> rep.purchaseRows
            rep.reportType == ReportType.PURCHASES -> rep.rows
            else -> rep.rows.filter { it.type == str.purchasesWord }
        }
    }
    val paymentSectionRows = remember(rep.paymentRows, rep.rows, rep.reportType, str.paymentsWord) {
        when {
            rep.paymentRows.isNotEmpty() -> rep.paymentRows
            rep.reportType == ReportType.PAYMENTS -> rep.rows
            else -> rep.rows.filter { it.type == str.paymentsWord }
        }
    }
    val expenseSectionRows = remember(rep.expenseRows, rep.rows, rep.reportType, str.expensesWord) {
        when {
            rep.expenseRows.isNotEmpty() -> rep.expenseRows
            rep.reportType == ReportType.EXPENSES -> rep.rows
            else -> rep.rows.filter { it.type.startsWith(str.expensesWord) }
        }
    }

    val invalidRange = rep.from.isNotBlank() && rep.to.isNotBlank() && rep.from > rep.to
    val stmt = rep.statement
    val q = uiState.screenSearchQuery.trim().lowercase()
    val filteredStmt = remember(stmt, q, cur) {
        if (stmt == null || q.isEmpty()) stmt
        else {
            val matchingRows = stmt.rows.filter { r ->
                r.title.lowercase().contains(q) ||
                    r.date.lowercase().contains(q) ||
                    FormatUtils.money(r.debit, cur).lowercase().contains(q) ||
                    FormatUtils.money(r.credit, cur).lowercase().contains(q) ||
                    FormatUtils.money(r.balance, cur).lowercase().contains(q)
            }
            stmt.copy(rows = matchingRows, totalRowsCount = matchingRows.size)
        }
    }
    val matchesReportRow: (ReportRow) -> Boolean = remember(q, cur) {
        { r ->
            r.label.lowercase().contains(q) ||
                r.detail.lowercase().contains(q) ||
                r.type.lowercase().contains(q) ||
                r.date.lowercase().contains(q) ||
                FormatUtils.money(r.amount, cur).lowercase().contains(q) ||
                r.movements.any { m -> m.note.lowercase().contains(q) || m.date.lowercase().contains(q) || m.movementTypeLabel.lowercase().contains(q) }
        }
    }
    val filteredPurchaseRows = remember(purchaseSectionRows, q, matchesReportRow) {
        if (q.isEmpty()) purchaseSectionRows else purchaseSectionRows.filter(matchesReportRow)
    }
    val filteredPaymentRows = remember(paymentSectionRows, q, matchesReportRow) {
        if (q.isEmpty()) paymentSectionRows else paymentSectionRows.filter(matchesReportRow)
    }
    val filteredExpenseRows = remember(expenseSectionRows, q, matchesReportRow) {
        if (q.isEmpty()) expenseSectionRows else expenseSectionRows.filter(matchesReportRow)
    }
    val filteredPersonalDebtRows = remember(rep.rows, q, matchesReportRow) {
        if (q.isEmpty()) rep.rows else rep.rows.filter(matchesReportRow)
    }
    val isPersonalDebtsSimple = uiState.reportType == ReportType.PERSONAL_DEBTS
    val topSectionChevronRotation by animateFloatAsState(
        targetValue = if (reportControlsExpanded) 180f else 0f,
        animationSpec = spring(),
        label = "report_top_section_chevron"
    )
    val collapsedHeaderTitle = when {
        !showExtra && isPersonalDebtsSimple -> str.personalDebtsReportTableTitle
        !showExtra && selectedShopBalance != null -> "${str.accountStatementTitle}: ${selectedShopBalance.shop.name}"
        !showExtra -> str.accountStatementTitle
        else -> str.reportTitle(rep.reportType)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "reports_search_bar") {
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
                    testTagPrefix = "reports",
                    onDismissSearch = onDismissSearch
                )
            }
        }

        item(key = "reports_collapsible_top_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { reportControlsExpanded = !reportControlsExpanded }
                        .heightIn(min = 46.dp)
                        .testTag("toggle_report_top_section_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = hc.card,
                    border = BorderStroke(1.dp, if (reportControlsExpanded) hc.gold else hc.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = hc.gold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = collapsedHeaderTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = hc.textPrimary,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = collapsedHeaderTitle,
                            tint = hc.gold,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(topSectionChevronRotation)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = reportControlsExpanded,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!showExtra) {
                            // Simple Mode: Shop Statement OR Personal Debts Report
                            val simpleModes = listOf(
                                ReportType.ALL to str.accountStatementTitle,
                                ReportType.PERSONAL_DEBTS to str.reportPersonalDebts
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                simpleModes.forEachIndexed { idx, (type, label) ->
                                    SegmentedButton(
                                        selected = if (type == ReportType.PERSONAL_DEBTS) isPersonalDebtsSimple else !isPersonalDebtsSimple,
                                        onClick = { onReportTypeChange(type) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, simpleModes.size),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = hc.gold,
                                            activeContentColor = hc.onGold,
                                            inactiveContainerColor = hc.surfaceElevated,
                                            inactiveContentColor = hc.textSecondary
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 46.dp)
                                            .testTag("simple_report_mode_${type.fileSlug}")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                SectionCard(
                    title = if (isPersonalDebtsSimple) str.personalDebtsReportTableTitle else str.accountStatementTitle,
                    modifier = Modifier.testTag("statement_only_header_card"),
                    trailing = {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = hc.goldBadgeBg,
                            border = BorderStroke(1.dp, hc.goldBadgeBorder)
                        ) {
                            Text(
                                text = if (isPersonalDebtsSimple) "${rep.personalDebtsCount}" else "${uiState.shops.size}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = hc.gold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (isPersonalDebtsSimple || uiState.shopBalances.isNotEmpty()) {
                            if (isPersonalDebtsSimple) {
                                val dirOptions = listOf(
                                    "ALL" to str.debtAllFilter,
                                    "OWED_BY_ME" to str.debtOwedByMe,
                                    "OWED_TO_ME" to str.debtOwedToMe
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    dirOptions.forEach { (key, label) ->
                                        FilterChip(
                                            selected = uiState.reportDebtDirection == key,
                                            onClick = { onDebtDirectionChange(key) },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = hc.gold,
                                                selectedLabelColor = hc.onGold,
                                                containerColor = hc.surfaceElevated,
                                                labelColor = hc.textSecondary
                                            )
                                        )
                                    }
                                }
                            } else {
                            DropdownSelector(
                                label = str.shopLabel,
                                items = uiState.shopBalances,
                                selectedItem = selectedShopBalance,
                                itemLabel = { sb ->
                                    val balStr = FormatUtils.money(abs(sb.balance), cur)
                                    val status = when {
                                        sb.balance > 0.009 -> "${str.statusDebtOwed} $balStr"
                                        sb.balance < -0.009 -> "${str.statusCreditYours} $balStr"
                                        else -> str.statusSettled
                                    }
                                    "${FormatUtils.shopCategoryEmoji(sb.shop.category)} ${sb.shop.name} ($status)"
                                },
                                onItemSelected = { onShopChange(it.shop.id) },
                                emptyLabel = str.noShopsEmpty
                            )
                            }

                            if (!isPersonalDebtsSimple && uiState.shopBalances.size > 1) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.shopBalances.forEach { sb ->
                                        val selected = uiState.reportShopId == sb.shop.id
                                        val balColor = when {
                                            sb.balance > 0.009 -> hc.red
                                            sb.balance < -0.009 -> hc.green
                                            else -> hc.neutral
                                        }
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onShopChange(sb.shop.id) },
                                            label = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = sb.shop.name,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                    if (abs(sb.balance) > 0.009) {
                                                        Text(
                                                            text = FormatUtils.money(abs(sb.balance), cur),
                                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (selected) hc.onGold else balColor
                                                        )
                                                    }
                                                }
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = hc.gold,
                                                selectedLabelColor = hc.onGold,
                                                containerColor = hc.surfaceElevated,
                                                labelColor = hc.textSecondary
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 44.dp)
                                                .testTag("statement_shop_chip_${sb.shop.id}")
                                        )
                                    }
                                }
                            }

                            val filterChevronRotation by animateFloatAsState(
                                targetValue = if (filtersExpanded) 180f else 0f,
                                animationSpec = spring(),
                                label = "simple_filter_chevron"
                            )
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { filtersExpanded = !filtersExpanded }
                                    .heightIn(min = 48.dp)
                                    .testTag("statement_period_toggle"),
                                shape = RoundedCornerShape(12.dp),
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
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = null,
                                            tint = hc.gold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = str.selectedPeriodLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = hc.textSecondary
                                            )
                                            Text(
                                                text = formattedPeriod,
                                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = hc.gold
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ExpandMore,
                                        contentDescription = str.selectedPeriodLabel,
                                        tint = hc.gold,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .rotate(filterChevronRotation)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = filtersExpanded,
                                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                        val stackVertically = maxWidth < 380.dp
                                        if (stackVertically) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                DatePickerField(
                                                    label = str.fromDate,
                                                    value = uiState.reportFrom,
                                                    onValueChange = onFromChange,
                                                    allowClear = true,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    testTag = "report_from_date_picker"
                                                )
                                                DatePickerField(
                                                    label = str.toDate,
                                                    value = uiState.reportTo,
                                                    onValueChange = onToChange,
                                                    allowClear = true,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    testTag = "report_to_date_picker"
                                                )
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                DatePickerField(
                                                    label = str.fromDate,
                                                    value = uiState.reportFrom,
                                                    onValueChange = onFromChange,
                                                    allowClear = true,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "report_from_date_picker"
                                                )
                                                DatePickerField(
                                                    label = str.toDate,
                                                    value = uiState.reportTo,
                                                    onValueChange = onToChange,
                                                    allowClear = true,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "report_to_date_picker"
                                                )
                                            }
                                        }
                                    }

                                    val presets = listOf(
                                        "month" to str.presetThisMonth,
                                        "lastMonth" to str.presetLastMonth,
                                        "30" to str.presetLast30,
                                        "all" to str.presetAllTime
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        presets.forEach { (key, label) ->
                                            FilterChip(
                                                selected = false,
                                                onClick = { onApplyPreset(key) },
                                                label = {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = hc.surfaceElevated,
                                                    labelColor = hc.textSecondary
                                                ),
                                                modifier = Modifier.heightIn(min = 42.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (!uiState.settings.showDoubleEntryBalance) {
                                OutlinedButton(
                                    onClick = { onToggleDoubleEntryBalance(true) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .testTag("restore_trial_balance_button")
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(str.showTrialBalanceBtn, fontWeight = FontWeight.Medium)
                                }
                            }

                            if ((stmt != null || isPersonalDebtsSimple) && !invalidRange) {
                                Button(
                                    onClick = onPreviewReportPdf,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = hc.gold,
                                        contentColor = hc.onGold
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("preview_report_pdf_button")
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(str.previewPdfBtn, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onShareReportPdf,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("share_report_pdf_button")
                                    ) {
                                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.sharePdfBtn, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onPrintReport,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("print_report_button")
                                    ) {
                                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.printPdfBtn, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onShareStatementText,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("share_statement_text_button")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.whatsappTextBtn, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                    OutlinedButton(
                                        onClick = if (isPersonalDebtsSimple) onExportReportCsv else onExportStatementCsv,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("export_statement_csv_button")
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("CSV", textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }
        } else {
            // 1. Top Header Bar & Report Type Tabs (Full Report Mode)
            SectionCard(
                title = str.reportTitle(rep.reportType),
                trailing = {
                    Button(
                        onClick = onOpenAnalytics,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.gold,
                            contentColor = hc.onGold
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("reports_open_analytics_button")
                    ) {
                        Icon(Icons.Rounded.Insights, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(str.navAnalyticsShort, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            ) {
                val types = listOf(
                    ReportType.ALL to str.reportAll,
                    ReportType.PURCHASES to str.reportPurchases,
                    ReportType.PAYMENTS to str.reportPayments,
                    ReportType.EXPENSES to str.reportExpenses,
                    ReportType.PERSONAL_DEBTS to str.reportPersonalDebts
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { (type, label) ->
                        val selected = uiState.reportType == type
                        FilterChip(
                            selected = selected,
                            onClick = { onReportTypeChange(type) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = hc.gold,
                                selectedLabelColor = hc.onGold,
                                containerColor = hc.surfaceElevated,
                                labelColor = hc.textSecondary
                            ),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("report_type_${type.fileSlug}")
                        )
                    }
                }
            }
        }

        // 2. Collapsible Accordion: Filter & Export Options (Extra mode only)
        if (showExtra) {
            val filterChevronRotation by animateFloatAsState(
                targetValue = if (filtersExpanded) 180f else 0f,
                animationSpec = spring(),
                label = "filter_chevron"
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_filters_accordion"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = hc.card),
                elevation = CardDefaults.cardElevation(defaultElevation = if (hc.isDark) 0.dp else 2.dp),
                border = BorderStroke(1.dp, hc.cardBorder)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { filtersExpanded = !filtersExpanded }
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("toggle_report_filters_button"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = hc.goldBadgeBg,
                                border = BorderStroke(1.dp, hc.goldBadgeBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = hc.gold,
                                    modifier = Modifier
                                        .padding(7.dp)
                                        .size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = str.filterAndExportOptionsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.textPrimary
                                )
                                Text(
                                    text = formattedPeriod,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = hc.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = str.filterAndExportOptionsTitle,
                            tint = hc.gold,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(filterChevronRotation)
                        )
                    }

                    AnimatedVisibility(
                        visible = filtersExpanded,
                        enter = expandVertically(animationSpec = spring()) + fadeIn(),
                        exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                    ) {
                        Column {
                            HorizontalDivider(color = hc.cardBorder)
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val stackVertically = maxWidth < 380.dp
                                    if (stackVertically) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            DatePickerField(
                                                label = str.fromDate,
                                                value = uiState.reportFrom,
                                                onValueChange = onFromChange,
                                                allowClear = true,
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "report_from_date_picker"
                                            )
                                            DatePickerField(
                                                label = str.toDate,
                                                value = uiState.reportTo,
                                                onValueChange = onToChange,
                                                allowClear = true,
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "report_to_date_picker"
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            DatePickerField(
                                                label = str.fromDate,
                                                value = uiState.reportFrom,
                                                onValueChange = onFromChange,
                                                allowClear = true,
                                                modifier = Modifier.weight(1f),
                                                testTag = "report_from_date_picker"
                                            )
                                            DatePickerField(
                                                label = str.toDate,
                                                value = uiState.reportTo,
                                                onValueChange = onToChange,
                                                allowClear = true,
                                                modifier = Modifier.weight(1f),
                                                testTag = "report_to_date_picker"
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = hc.surfaceElevated,
                                    border = BorderStroke(1.dp, hc.cardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = str.selectedPeriodLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = hc.textSecondary
                                        )
                                        Text(
                                            text = formattedPeriod,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = hc.gold
                                        )
                                    }
                                }

                                if (uiState.reportType == ReportType.EXPENSES) {
                                    DropdownSelector(
                                        label = str.categoryOptional,
                                        items = expenseCatChoices,
                                        selectedItem = selectedExpenseCatPair,
                                        itemLabel = { it.second },
                                        onItemSelected = { onExpenseCategoryChange(it.first) }
                                    )
                                } else if (uiState.reportType == ReportType.PERSONAL_DEBTS) {
                                    val dirChoices = listOf(
                                        "ALL" to str.debtAllFilter,
                                        "OWED_BY_ME" to str.debtOwedByMe,
                                        "OWED_TO_ME" to str.debtOwedToMe
                                    )
                                    DropdownSelector(
                                        label = str.voucherTypeLabel,
                                        items = dirChoices,
                                        selectedItem = dirChoices.find { it.first == uiState.reportDebtDirection } ?: dirChoices.first(),
                                        itemLabel = { it.second },
                                        onItemSelected = { onDebtDirectionChange(it.first) }
                                    )
                                } else {
                                    DropdownSelector(
                                        label = str.shopOptional,
                                        items = shopChoices,
                                        selectedItem = selectedShopPair,
                                        itemLabel = { it.second },
                                        onItemSelected = { onShopChange(it.first) }
                                    )
                                }

                                val presets = listOf(
                                    "month" to str.presetThisMonth,
                                    "lastMonth" to str.presetLastMonth,
                                    "30" to str.presetLast30,
                                    "all" to str.presetAllTime
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    presets.forEach { (key, label) ->
                                        FilterChip(
                                            selected = false,
                                            onClick = { onApplyPreset(key) },
                                            label = {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = hc.surfaceElevated,
                                                labelColor = hc.textSecondary
                                            ),
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = onPreviewReportPdf,
                                    enabled = !invalidRange,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = hc.gold,
                                        contentColor = hc.onGold
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("preview_report_pdf_button")
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(str.previewPdfBtn, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onShareReportPdf,
                                        enabled = !invalidRange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("share_report_pdf_button")
                                    ) {
                                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.sharePdfBtn, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onPrintReport,
                                        enabled = !invalidRange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("print_report_button")
                                    ) {
                                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.printPdfBtn, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onExportReportCsv,
                                        enabled = !invalidRange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("export_report_csv_button")
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.exportCsvBtn, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onShareStatementText,
                                        enabled = !invalidRange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("share_statement_text_button")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str.shareTextBtn, textAlign = TextAlign.Center, lineHeight = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
        }
        }
        }

        if ((stmt != null || isPersonalDebtsSimple || showExtra) && !invalidRange) {
            item(key = "reports_quick_export_bar") {
                LedgerExportActionBar(
                    onPreviewPdf = onPreviewReportPdf,
                    onPrint = onPrintReport,
                    onSharePdf = onShareReportPdf,
                    onShareText = onShareStatementText,
                    testTagPrefix = "reports_quick"
                )
            }
        }

        if (invalidRange) {
            item(key = "invalid_date_banner") {
                NoticeBanner(
                    text = str.invalidDateRange,
                    tone = NoticeTone.ERROR
                )
            }
        }

        if (!showExtra && uiState.reportType != ReportType.PERSONAL_DEBTS && uiState.shops.isEmpty()) {
            item(key = "statement_empty_no_shops") {
                SectionCard {
                    EmptyStateBox(
                        icon = Icons.Rounded.Storefront,
                        message = str.noShopsEmpty
                    )
                }
            }
        } else if (!showExtra && uiState.reportType != ReportType.PERSONAL_DEBTS && stmt == null) {
            item(key = "statement_empty_pick_account") {
                SectionCard {
                    EmptyStateBox(
                        icon = Icons.Rounded.Assessment,
                        message = str.selectAccountHint
                    )
                }
            }
        }

        // Shop Account Statement (expanded directly in simple mode; collapsible accordion in extra mode)
        if (filteredStmt != null && stmt != null) {
            item(key = "unified_statement_accordion") {
                val closingBal = stmt.rows.lastOrNull()?.balance ?: stmt.openingForPeriod
                val closingColor = when {
                    closingBal > 0.009 -> hc.red
                    closingBal < -0.009 -> hc.green
                    else -> hc.neutral
                }

                if (!showExtra) {
                    SectionCard(
                        title = "${str.statementBtn}: ${stmt.shopBalance.shop.name}",
                        modifier = Modifier.testTag("statement_direct_card")
                    ) {
                        StatementContentBody(
                            stmt = filteredStmt,
                            fromIso = rep.from,
                            currency = cur,
                            showInlineExportRow = false,
                            onShareStatementText = onShareStatementText,
                            onExportStatementCsv = onExportStatementCsv,
                            onLoadMoreStatementRows = onLoadMoreStatementRows,
                            onViewReceipt = onViewReceipt
                        )
                    }
                } else {
                    ReportAccordionCard(
                        title = "${str.statementBtn}: ${stmt.shopBalance.shop.name}",
                        summaryValue = "${filteredStmt.totalRowsCount}",
                        summaryValueColor = hc.gold,
                        countBadge = "${filteredStmt.totalRowsCount}",
                        accentColor = closingColor,
                        expanded = statementExpanded,
                        onToggle = { statementExpanded = !statementExpanded },
                        testTag = "statement_accordion_card"
                    ) {
                        StatementContentBody(
                            stmt = filteredStmt,
                            fromIso = rep.from,
                            currency = cur,
                            showInlineExportRow = true,
                            onShareStatementText = onShareStatementText,
                            onExportStatementCsv = onExportStatementCsv,
                            onLoadMoreStatementRows = onLoadMoreStatementRows,
                            onViewReceipt = onViewReceipt
                        )
                    }
                }
            }
        }

        // 3. Report Display Section: 4 Independent Collapsible Accordions (Extra mode only)
        if (showExtra && (rep.reportType == ReportType.ALL || rep.reportType == ReportType.PURCHASES)) {
            item(key = "accordion_period_purchases") {
                ReportAccordionCard(
                    title = str.periodPurchasesLabel,
                    summaryValue = FormatUtils.money(rep.totalPurchases, cur),
                    summaryValueColor = if (rep.totalPurchases > 0.009) hc.red else hc.neutral,
                    countBadge = "${rep.purchaseCount}",
                    accentColor = hc.red,
                    expanded = purchasesExpanded,
                    onToggle = { purchasesExpanded = !purchasesExpanded },
                    testTag = "accordion_period_purchases"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniBreakdownChip(
                                label = str.cashWord,
                                value = FormatUtils.money(rep.totalPaidAtPurchase, cur),
                                valueColor = if (rep.totalPaidAtPurchase > 0.009) hc.red else hc.neutral,
                                modifier = Modifier.weight(1f)
                            )
                            MiniBreakdownChip(
                                label = str.creditWord,
                                value = FormatUtils.money(rep.totalCreditFromPurchases, cur),
                                valueColor = if (rep.totalCreditFromPurchases > 0.009) hc.red else hc.neutral,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SpecializedRowsAccordionTable(
                            reportType = ReportType.PURCHASES,
                            rows = filteredPurchaseRows,
                            totalCount = if (q.isEmpty()) rep.purchaseCount else filteredPurchaseRows.size,
                            currency = cur,
                            onLoadMore = onLoadMoreReportRows,
                            onViewReceipt = onViewReceipt
                        )
                    }
                }
            }
        }

        if (showExtra && (rep.reportType == ReportType.ALL || rep.reportType == ReportType.PAYMENTS)) {
            item(key = "accordion_period_payments") {
                ReportAccordionCard(
                    title = str.periodPaymentsLabel,
                    summaryValue = FormatUtils.money(rep.totalPayments, cur),
                    summaryValueColor = if (rep.totalPayments > 0.009) hc.green else hc.neutral,
                    countBadge = "${filteredPaymentRows.size}",
                    accentColor = hc.green,
                    expanded = paymentsExpanded,
                    onToggle = { paymentsExpanded = !paymentsExpanded },
                    testTag = "accordion_period_payments"
                ) {
                    SpecializedRowsAccordionTable(
                        reportType = ReportType.PAYMENTS,
                        rows = filteredPaymentRows,
                        totalCount = if (q.isEmpty()) rep.paymentCount else filteredPaymentRows.size,
                        currency = cur,
                        onLoadMore = onLoadMoreReportRows,
                        onViewReceipt = onViewReceipt
                    )
                }
            }
        }

        if (showExtra && ((rep.reportType == ReportType.ALL && uiState.reportShopId.isBlank()) || rep.reportType == ReportType.EXPENSES)) {
            item(key = "accordion_period_expenses") {
                ReportAccordionCard(
                    title = str.periodExpensesLabel,
                    summaryValue = FormatUtils.money(rep.totalExpenses, cur),
                    summaryValueColor = if (rep.totalExpenses > 0.009) hc.red else hc.neutral,
                    countBadge = "${filteredExpenseRows.size}",
                    accentColor = hc.red,
                    expanded = expensesExpanded,
                    onToggle = { expensesExpanded = !expensesExpanded },
                    testTag = "accordion_period_expenses"
                ) {
                    SpecializedRowsAccordionTable(
                        reportType = ReportType.EXPENSES,
                        rows = filteredExpenseRows,
                        totalCount = if (q.isEmpty()) rep.expenseCount else filteredExpenseRows.size,
                        currency = cur,
                        onLoadMore = onLoadMoreReportRows,
                        onViewReceipt = onViewReceipt
                    )
                }
            }
        }

        if (showExtra && rep.reportType == ReportType.ALL) {
            item(key = "accordion_net_movement") {
                val netColor = when {
                    rep.netDebtChange > 0.009 -> hc.red
                    rep.netDebtChange < -0.009 -> hc.green
                    else -> hc.neutral
                }
                val netPrefix = if (rep.netDebtChange > 0.009) "+" else ""
                val cashOutTotal = FormatUtils.roundMoney(rep.totalPaidAtPurchase + rep.totalPayments + rep.totalExpenses)

                ReportAccordionCard(
                    title = str.netMovementLabel,
                    summaryValue = "$netPrefix${FormatUtils.money(rep.netDebtChange, cur)}",
                    summaryValueColor = netColor,
                    countBadge = null,
                    accentColor = hc.gold,
                    expanded = netMovementExpanded,
                    onToggle = { netMovementExpanded = !netMovementExpanded },
                    testTag = "accordion_net_movement"
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = hc.surfaceElevated,
                        border = BorderStroke(1.dp, hc.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NetFormulaRow(
                                label = "${str.periodPurchasesLabel} (${str.creditWord})",
                                value = "+${FormatUtils.money(rep.totalCreditFromPurchases, cur)}",
                                valueColor = if (rep.totalCreditFromPurchases > 0.009) hc.red else hc.neutral
                            )
                            NetFormulaRow(
                                label = "${str.periodPaymentsLabel} (-)",
                                value = "-${FormatUtils.money(rep.totalPayments, cur)}",
                                valueColor = if (rep.totalPayments > 0.009) hc.green else hc.neutral
                            )
                            NetFormulaRow(
                                label = str.periodExpensesLabel,
                                value = FormatUtils.money(rep.totalExpenses, cur),
                                valueColor = if (rep.totalExpenses > 0.009) hc.red else hc.neutral
                            )
                            HorizontalDivider(color = hc.cardBorder)
                            NetFormulaRow(
                                label = str.netMovementLabel,
                                value = "$netPrefix${FormatUtils.money(rep.netDebtChange, cur)}",
                                valueColor = netColor,
                                bold = true
                            )
                            NetFormulaRow(
                                label = str.totalCashOutflowLabel,
                                value = FormatUtils.money(cashOutTotal, cur),
                                valueColor = if (cashOutTotal > 0.009) hc.red else hc.neutral,
                                bold = true
                            )
                        }
                    }
                }
            }
        }

        if (rep.reportType == ReportType.PERSONAL_DEBTS) {
            item(key = "personal_debts_report_card") {
                SectionCard(
                    title = str.personalDebtsReportTableTitle,
                    modifier = Modifier.testTag("personal_debts_report_card")
                ) {
                    SpecializedRowsAccordionTable(
                        reportType = ReportType.PERSONAL_DEBTS,
                        rows = filteredPersonalDebtRows,
                        totalCount = if (q.isEmpty()) rep.totalRowsCount else filteredPersonalDebtRows.size,
                        currency = cur,
                        onLoadMore = onLoadMoreReportRows,
                        onViewReceipt = onViewReceipt
                    )
                }
            }
        }

        if (uiState.settings.showDoubleEntryBalance) {
            item(key = "reports_double_entry_audit") {
                DoubleEntryAuditCard(
                    totalDebit = uiState.trialBalance.totalDebit,
                    totalCredit = uiState.trialBalance.totalCredit,
                    entryCount = uiState.trialBalance.entryCount,
                    isBalanced = uiState.trialBalance.isBalanced,
                    currency = cur,
                    onPreviewReport = onPreviewReportPdf,
                    onHideClick = { onToggleDoubleEntryBalance(false) }
                )
            }
        }

        // Single Unified Net Balance Banner (one clear balance with عليك دين / رصيد لك)
        if (showExtra || stmt != null || rep.reportType == ReportType.PERSONAL_DEBTS) {
            item(key = "report_bottom_total_balance") {
                val netRaw = when {
                    stmt != null -> stmt.rows.lastOrNull()?.balance ?: stmt.openingForPeriod
                    rep.reportType == ReportType.EXPENSES -> rep.totalExpenses
                    else -> rep.currentLedgerBalance
                }
                val bannerRed = Color(0xFFEF4444)
                val bannerGreen = Color(0xFF22C55E)
                val bannerNeutral = Color(0xFFF8FAFC)
                val isExpenseOnly = stmt == null && rep.reportType == ReportType.EXPENSES
                val bottomPrimaryColor = when {
                    isExpenseOnly -> if (netRaw > 0.009) bannerRed else bannerNeutral
                    netRaw > 0.009 -> bannerRed
                    netRaw < -0.009 -> bannerGreen
                    else -> bannerNeutral
                }
                val statusLabel = when {
                    isExpenseOnly -> if (netRaw > 0.009) str.reportExpenses else str.statusSettled
                    netRaw > 0.009 -> str.statusDebtOwed
                    netRaw < -0.009 -> str.statusCreditYours
                    else -> str.statusSettled
                }
                val statusBg = when {
                    isExpenseOnly -> if (netRaw > 0.009) bannerRed.copy(alpha = 0.16f) else Color(0x2494A3B8)
                    netRaw > 0.009 -> bannerRed.copy(alpha = 0.16f)
                    netRaw < -0.009 -> bannerGreen.copy(alpha = 0.16f)
                    else -> Color(0x2494A3B8)
                }
                val statusBorder = when {
                    isExpenseOnly -> if (netRaw > 0.009) bannerRed.copy(alpha = 0.45f) else Color(0x4794A3B8)
                    netRaw > 0.009 -> bannerRed.copy(alpha = 0.45f)
                    netRaw < -0.009 -> bannerGreen.copy(alpha = 0.45f)
                    else -> Color(0x4794A3B8)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_bottom_total_balance"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B131E)),
                    border = BorderStroke(1.5.dp, hc.gold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = str.totalBalanceBottomLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF8FAFC)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = statusBg,
                                border = BorderStroke(1.dp, statusBorder)
                            ) {
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = bottomPrimaryColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = FormatUtils.money(abs(netRaw), cur),
                            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = bottomPrimaryColor
                        )
                    }
                }
            }
        }

        // Official Developer Footer Card (BM-SOFT®)
        item(key = "report_developer_footer") {
            SectionCard(title = str.devFooterTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BmSoftBrandText(
                        prefix = "${str.appName} · ",
                        fontSize = 14.sp
                    )
                    Text(
                        text = formatBmSoftAnnotated(
                            text = str.devFooterLine,
                            brandColor = hc.gold,
                            baseFontSize = 12.sp,
                            highlightBrandColor = true
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textPrimary
                    )
                    Text(
                        text = "Email: bm.2026.soft@gmail.com · WhatsApp: +967717806060 · Telegram: @BM_2026_SOFT",
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatementContentBody(
    stmt: com.example.ui.ShopStatement,
    fromIso: String,
    currency: String,
    showInlineExportRow: Boolean,
    onShareStatementText: () -> Unit,
    onExportStatementCsv: () -> Unit,
    onLoadMoreStatementRows: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val openBalColor = when {
        stmt.openingForPeriod > 0.009 -> hc.red
        stmt.openingForPeriod < -0.009 -> hc.green
        else -> hc.neutral
    }
    val openDateFormatted = remember(fromIso, str.lang.code) {
        FormatUtils.formatPhoneDate(fromIso, context, str.lang.code, "—")
    }
    val colDesc = when (str.lang) {
        AppLanguage.AR -> "البيان والتاريخ"
        AppLanguage.EN -> "Date & Entry"
        AppLanguage.FR -> "Date & Libellé"
    }
    val colMov = when (str.lang) {
        AppLanguage.AR -> "الحركة (+/-)"
        AppLanguage.EN -> "Change (+/-)"
        AppLanguage.FR -> "Mouvement"
    }
    val colBal = when (str.lang) {
        AppLanguage.AR -> "الرصيد"
        AppLanguage.EN -> "Balance"
        AppLanguage.FR -> "Solde"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showInlineExportRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onShareStatementText,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                ) {
                    Text(str.whatsappTextBtn, style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = onExportStatementCsv,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                ) {
                    Text("CSV", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = hc.card,
            border = BorderStroke(1.dp, hc.cardBorder)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(hc.surfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = colDesc,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold,
                        modifier = Modifier.weight(1.4f)
                    )
                    Text(
                        text = colMov,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold,
                        modifier = Modifier.weight(0.9f)
                    )
                    Text(
                        text = colBal,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                HorizontalDivider(color = hc.cardBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(hc.goldBadgeBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(
                            text = str.openingBalanceLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.gold
                        )
                        Text(
                            text = openDateFormatted,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                    }
                    Text(
                        text = "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary,
                        modifier = Modifier.weight(0.9f)
                    )
                    Text(
                        text = FormatUtils.money(stmt.openingForPeriod, currency),
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = openBalColor,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                HorizontalDivider(color = hc.cardBorder)

                if (stmt.rows.isEmpty()) {
                    Text(
                        text = str.noMovementsPeriod,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                } else {
                    stmt.rows.forEachIndexed { idx, row ->
                        val rowDateFormatted = remember(row.date, str.lang.code) {
                            FormatUtils.formatPhoneDate(row.date, context, str.lang.code)
                        }
                        val rowBg = if (idx % 2 == 1) hc.surfaceElevated.copy(alpha = 0.45f) else hc.card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.4f)) {
                                    Text(
                                        text = row.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = hc.textPrimary
                                    )
                                    Text(
                                        text = rowDateFormatted,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = hc.textSecondary
                                    )
                                }
                                Column(modifier = Modifier.weight(0.9f)) {
                                    if (row.debit > 0) {
                                        Text(
                                            text = "+${FormatUtils.money(row.debit, currency)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            color = hc.red
                                        )
                                    }
                                    if (row.credit > 0) {
                                        Text(
                                            text = "-${FormatUtils.money(row.credit, currency)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            color = hc.green
                                        )
                                    }
                                }
                                Text(
                                    text = FormatUtils.money(row.balance, currency),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        row.balance > 0.009 -> hc.red
                                        row.balance < -0.009 -> hc.green
                                        else -> hc.textPrimary
                                    },
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            if (row.receiptId != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = { onViewReceipt(row.receiptId, str.statementBtn, rowDateFormatted) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(str.viewReceipt, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        HorizontalDivider(color = hc.cardBorder)
                    }
                }
            }
        }

        if (stmt.rows.size < stmt.totalRowsCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = onLoadMoreStatementRows,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("+80 (${stmt.rows.size} / ${stmt.totalRowsCount})", color = hc.gold)
                }
            }
        }
    }
}

@Composable
private fun ReportAccordionCard(
    title: String,
    summaryValue: String,
    summaryValueColor: Color,
    countBadge: String?,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    val hc = HesabTheme.colors
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(),
        label = "accordion_chevron_$testTag"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = hc.card),
        elevation = CardDefaults.cardElevation(defaultElevation = if (hc.isDark) 0.dp else 2.dp),
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!countBadge.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadgePill(
                            text = countBadge,
                            containerColor = hc.goldBadgeBg,
                            contentColor = hc.gold,
                            borderColor = hc.goldBadgeBorder
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = summaryValue,
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = summaryValueColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = title,
                        tint = hc.gold,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
            ) {
                Column {
                    HorizontalDivider(color = hc.cardBorder)
                    Box(modifier = Modifier.padding(14.dp)) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecializedRowsAccordionTable(
    reportType: ReportType,
    rows: List<ReportRow>,
    totalCount: Int,
    currency: String,
    onLoadMore: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (rows.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Rounded.Assessment,
                message = str.noOpsPeriod
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = hc.card,
                border = BorderStroke(1.dp, hc.cardBorder)
            ) {
                Column {
                    SpecializedReportHeaderRow(reportType = reportType)
                    HorizontalDivider(color = hc.cardBorder)

                    rows.forEachIndexed { idx, row ->
                        val rowDate = remember(row.date, str.lang.code) {
                            FormatUtils.formatPhoneDate(row.date, context, str.lang.code)
                        }
                        val rowBg = if (idx % 2 == 1) hc.surfaceElevated.copy(alpha = 0.45f) else hc.card
                        SpecializedReportItemRow(
                            reportType = reportType,
                            row = row,
                            formattedDate = rowDate,
                            currency = currency,
                            backgroundColor = rowBg,
                            onViewReceipt = onViewReceipt
                        )
                        if (idx < rows.lastIndex) {
                            HorizontalDivider(color = hc.cardBorder)
                        }
                    }
                }
            }

            if (rows.size < totalCount) {
                OutlinedButton(
                    onClick = onLoadMore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = "${str.loadMoreRowsBtn} (${rows.size} / $totalCount)",
                        color = hc.gold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniBreakdownChip(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val hc = HesabTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = hc.surfaceElevated,
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = hc.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun NetFormulaRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    val hc = HesabTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (bold) hc.textPrimary else hc.textSecondary,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun SpecializedReportHeaderRow(reportType: ReportType) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(hc.surfaceElevated)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (reportType) {
            ReportType.PURCHASES -> {
                Text(
                    text = "${str.dateLabel} · ${str.shopLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(1.4f)
                )
                Text(
                    text = "${str.cashWord} / ${str.creditWord}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = str.invoiceTotalRequired.replace("*", "").trim(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.8f)
                )
            }
            ReportType.PAYMENTS -> {
                Text(
                    text = "${str.dateLabel} · ${str.shopLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = str.paymentAmountRequired.replace("*", "").trim(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.9f)
                )
            }
            ReportType.EXPENSES -> {
                Text(
                    text = "${str.dateLabel} · ${str.categoryLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = str.amountRequired.replace("*", "").trim(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.9f)
                )
            }
            ReportType.PERSONAL_DEBTS -> {
                Text(
                    text = "${str.dateLabel} · ${str.voucherPartyLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(1.4f)
                )
                Text(
                    text = str.voucherTypeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.75f)
                )
                Text(
                    text = str.remainingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.85f)
                )
            }
            ReportType.ALL -> {
                Text(
                    text = "${str.dateLabel} · ${str.detailsColWord}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(1.4f)
                )
                Text(
                    text = str.typeColWord,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.75f)
                )
                Text(
                    text = str.amountRequired.replace("*", "").trim(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun SpecializedReportItemRow(
    reportType: ReportType,
    row: ReportRow,
    formattedDate: String,
    currency: String,
    backgroundColor: Color,
    onViewReceipt: (String, String, String) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (reportType) {
                ReportType.PURCHASES -> {
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        if (row.detail.isNotBlank()) {
                            Text(
                                text = row.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textSecondary
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${str.cashWord}: ${FormatUtils.money(row.paidAmount, currency)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = if (row.paidAmount > 0.009) hc.red else hc.neutral
                        )
                        Text(
                            text = "${str.creditWord}: ${FormatUtils.money(row.creditAmount, currency)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = if (row.creditAmount > 0.009) hc.red else hc.neutral
                        )
                    }
                    Text(
                        text = FormatUtils.money(row.amount, currency),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (row.amount > 0.009) hc.red else hc.neutral,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                ReportType.PAYMENTS -> {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        if (row.detail.isNotBlank() && row.detail != "—" && row.detail != str.tabPayments) {
                            Text(
                                text = row.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textSecondary
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                    }
                    Text(
                        text = FormatUtils.money(row.amount, currency),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = hc.green,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                ReportType.EXPENSES -> {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = FormatUtils.expenseCategoryDisplay(row.detail),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        if (row.label.isNotBlank()) {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textSecondary
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                    }
                    Text(
                        text = FormatUtils.money(row.amount, currency),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = hc.red,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                ReportType.PERSONAL_DEBTS -> {
                    val accentColor = if (row.isPositive) hc.green else hc.red
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        if (row.detail.isNotBlank()) {
                            Text(
                                text = row.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textSecondary
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                    }
                    Text(
                        text = row.type,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = FormatUtils.money(row.creditAmount, currency),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (row.creditAmount > 0.009) accentColor else hc.neutral,
                        modifier = Modifier.weight(0.85f)
                    )
                }

                ReportType.ALL -> {
                    val isPayment = row.type == str.paymentsWord || row.type == str.tabPayments
                    val amtColor = if (isPayment) hc.green else hc.red
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        if (row.detail.isNotBlank() && row.detail != "—") {
                            Text(
                                text = row.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textSecondary
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                    }
                    Text(
                        text = row.type,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPayment) hc.green else hc.gold,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = FormatUtils.money(row.amount, currency),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = amtColor,
                        modifier = Modifier.weight(0.85f)
                    )
                }
            }
        }

        if (reportType == ReportType.PERSONAL_DEBTS && row.movements.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = hc.greenBadgeBg.copy(alpha = 0.5f),
                border = BorderStroke(0.5.dp, hc.greenBadgeBorder.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${str.debtMovementsSectionLabel} (${row.movements.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = hc.textSecondary
                    )
                    row.movements.forEach { m ->
                        val mDate = FormatUtils.formatPhoneDate(m.date, context, str.lang.code)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "↳ $mDate · ${m.movementTypeLabel}" +
                                    if (m.note.isNotBlank()) " (${m.note})" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = FormatUtils.money(m.amount, currency),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = hc.green
                            )
                        }
                    }
                }
            }
        }

        if (row.receiptId != null) {
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { onViewReceipt(row.receiptId, row.label, formattedDate) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.heightIn(min = 38.dp)
            ) {
                Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(str.viewReceipt, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
