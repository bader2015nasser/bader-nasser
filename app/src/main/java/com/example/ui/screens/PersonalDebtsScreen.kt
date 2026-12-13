package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.DebtDirection
import com.example.data.local.PersonalDebtEntity
import com.example.data.local.PersonalDebtPaymentEntity
import com.example.data.util.AppLanguage
import com.example.data.util.ContactPickOutcome
import com.example.data.util.ContactPickerUtils
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.data.util.MediaStorage
import com.example.ui.DraftReceipt
import com.example.ui.HesabUiState
import com.example.ui.PersonalDebtSummary
import com.example.ui.ReceiptKind
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.ReceiptAttachmentBox
import com.example.ui.components.SectionCard
import com.example.ui.components.StatementRowAction
import com.example.ui.components.StatementSummaryFooter
import com.example.ui.components.StatementTableHeader
import com.example.ui.components.StatementTableRow
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

private data class PersonDebtAccountGroup(
    val key: String,
    val displayName: String,
    val phone: String,
    val summaries: List<PersonalDebtSummary>,
    val owedByMeRemaining: Double,
    val owedToMeRemaining: Double,
    val netSignedRemaining: Double,
    val totalOriginal: Double,
    val totalSettled: Double,
    val latestDate: String,
    val latestCategory: String
)

private sealed interface PersonLedgerRow {
    val key: String
    val date: String

    data class DebtEntry(
        val summary: PersonalDebtSummary,
        val runningRemaining: Double
    ) : PersonLedgerRow {
        override val key: String get() = "debt_${summary.debt.id}"
        override val date: String get() = summary.debt.date
    }

    data class SettlementEntry(
        val summary: PersonalDebtSummary,
        val payment: PersonalDebtPaymentEntity,
        val remainingAfter: Double
    ) : PersonLedgerRow {
        override val key: String get() = "pay_${payment.id}"
        override val date: String get() = payment.date
    }
}

@Composable
fun PersonalDebtsScreen(
    uiState: HesabUiState,
    mediaStorage: MediaStorage,
    forcedDirection: String? = null,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onSavePersonalDebt: (
        personName: String,
        phone: String,
        direction: String,
        category: String,
        amountRaw: String,
        date: String,
        dueDate: String,
        notes: String,
        removeExistingReceipt: Boolean
    ) -> Boolean,
    onEditPersonalDebt: (PersonalDebtEntity) -> Unit,
    onCancelEditPersonalDebt: () -> Unit,
    onDeletePersonalDebt: (String) -> Unit,
    onSavePayment: (
        summary: PersonalDebtSummary,
        amountRaw: String,
        date: String,
        note: String,
        issueVoucherAfter: String
    ) -> Boolean,
    onDeletePayment: (PersonalDebtPaymentEntity) -> Unit,
    onIssueVoucherPdf: (PersonalDebtSummary, PersonalDebtPaymentEntity?) -> Unit,
    onPreviewVoucherPdf: (PersonalDebtSummary, PersonalDebtPaymentEntity?) -> Unit = { _, _ -> },
    onPrintVoucher: (PersonalDebtSummary, PersonalDebtPaymentEntity?) -> Unit,
    onIssueVoucherText: (PersonalDebtSummary, PersonalDebtPaymentEntity?) -> Unit,
    onSharePersonReportText: (String, List<PersonalDebtSummary>) -> Unit,
    onPrintPersonReport: (String, List<PersonalDebtSummary>) -> Unit,
    onSharePersonReportPdf: (String, List<PersonalDebtSummary>) -> Unit,
    onPreviewPersonReportPdf: (String, List<PersonalDebtSummary>) -> Unit = { _, _ -> },
    onAttachReceipt: (ReceiptKind, Uri) -> Unit,
    onClearDraftReceipt: (ReceiptKind) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onNotify: (String, Boolean) -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency

    var directionFilter by rememberSaveable(forcedDirection) {
        mutableStateOf(forcedDirection ?: "ALL")
    }
    LaunchedEffect(forcedDirection) {
        directionFilter = forcedDirection ?: "ALL"
    }
    var showSettled by rememberSaveable { mutableStateOf(true) }
    var selectedPersonKey by rememberSaveable(forcedDirection) { mutableStateOf<String?>(null) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var createPrefillName by remember { mutableStateOf("") }
    var createPrefillPhone by remember { mutableStateOf("") }
    var createPrefillDirection by remember {
        mutableStateOf(forcedDirection ?: DebtDirection.OWED_BY_ME)
    }

    var settleTarget by remember { mutableStateOf<PersonalDebtSummary?>(null) }
    var voucherTarget by remember { mutableStateOf<Pair<PersonalDebtSummary, PersonalDebtPaymentEntity?>?>(null) }
    var deleteDebtTarget by remember { mutableStateOf<PersonalDebtEntity?>(null) }
    var deletePaymentTarget by remember { mutableStateOf<PersonalDebtPaymentEntity?>(null) }

    val allPersonGroups = remember(uiState.personalDebtSummaries, forcedDirection) {
        val baseSummaries = if (forcedDirection != null) {
            uiState.personalDebtSummaries.filter { it.debt.direction == forcedDirection }
        } else {
            uiState.personalDebtSummaries
        }
        baseSummaries
            .groupBy { it.debt.personName.trim().lowercase() }
            .map { (key, list) ->
                val sorted = list.sortedWith(
                    compareByDescending<PersonalDebtSummary> { it.remaining > 0.009 }
                        .thenByDescending { it.debt.date }
                        .thenByDescending { it.debt.createdAt }
                )
                val first = sorted.first()
                val owedByMeRem = FormatUtils.roundMoney(
                    sorted.filter { it.debt.direction == DebtDirection.OWED_BY_ME }.sumOf { it.remaining }
                )
                val owedToMeRem = FormatUtils.roundMoney(
                    sorted.filter { it.debt.direction == DebtDirection.OWED_TO_ME }.sumOf { it.remaining }
                )
                PersonDebtAccountGroup(
                    key = key,
                    displayName = first.debt.personName.trim(),
                    phone = sorted.firstOrNull { it.debt.phone.isNotBlank() }?.debt?.phone.orEmpty(),
                    summaries = sorted,
                    owedByMeRemaining = owedByMeRem,
                    owedToMeRemaining = owedToMeRem,
                    netSignedRemaining = FormatUtils.roundMoney(owedToMeRem - owedByMeRem),
                    totalOriginal = FormatUtils.roundMoney(sorted.sumOf { it.debt.amount }),
                    totalSettled = FormatUtils.roundMoney(sorted.sumOf { it.totalSettled }),
                    latestDate = sorted.maxOfOrNull { it.debt.date }.orEmpty(),
                    latestCategory = first.debt.category
                )
            }
            .sortedWith(
                compareByDescending<PersonDebtAccountGroup> {
                    abs(it.netSignedRemaining) > 0.009 || it.owedByMeRemaining > 0.009 || it.owedToMeRemaining > 0.009
                }.thenByDescending { it.latestDate }
            )
    }

    val q = uiState.screenSearchQuery.trim().lowercase()
    val preset = uiState.dateFilterPreset
    val specificIso = uiState.specificDateIso

    val filteredGroups = remember(
        allPersonGroups,
        q,
        preset,
        specificIso,
        directionFilter,
        showSettled,
        cur
    ) {
        allPersonGroups.filter { group ->
            val hasDir = when (directionFilter) {
                DebtDirection.OWED_BY_ME -> group.summaries.any { it.debt.direction == DebtDirection.OWED_BY_ME }
                DebtDirection.OWED_TO_ME -> group.summaries.any { it.debt.direction == DebtDirection.OWED_TO_ME }
                else -> true
            }
            val hasOpen = group.owedByMeRemaining > 0.009 || group.owedToMeRemaining > 0.009
            val matchesSettled = showSettled || hasOpen
            val matchesSearch = q.isEmpty() ||
                group.displayName.lowercase().contains(q) ||
                group.phone.lowercase().contains(q) ||
                FormatUtils.money(abs(group.netSignedRemaining), cur).lowercase().contains(q) ||
                group.summaries.any {
                    it.debt.category.lowercase().contains(q) || it.debt.notes.lowercase().contains(q)
                }
            val matchesDate = if (preset == DateFilterPreset.ALL) {
                true
            } else {
                group.summaries.any { s ->
                    FormatUtils.matchesDatePreset(s.debt.date, preset, specificIso) ||
                        s.payments.any { p -> FormatUtils.matchesDatePreset(p.date, preset, specificIso) }
                }
            }
            hasDir && matchesSettled && matchesSearch && matchesDate
        }
    }

    val selectedPersonGroup = remember(allPersonGroups, selectedPersonKey) {
        selectedPersonKey?.let { key -> allPersonGroups.find { it.key == key } }
    }

    if (selectedPersonGroup != null) {
        BackHandler {
            selectedPersonKey = null
        }
        PersonDebtAccountReportView(
            group = selectedPersonGroup,
            currency = cur,
            searchQuery = uiState.screenSearchQuery,
            datePreset = uiState.dateFilterPreset,
            specificDateIso = uiState.specificDateIso,
            searchExpanded = searchExpanded,
            onSearchQueryChange = onSearchQueryChange,
            onDatePresetChange = onDatePresetChange,
            onClearSearchAndDate = onClearSearchAndDate,
            onDismissSearch = onDismissSearch,
            onBack = { selectedPersonKey = null },
            onAddDebtForPerson = {
                onCancelEditPersonalDebt()
                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                createPrefillName = selectedPersonGroup.displayName
                createPrefillPhone = selectedPersonGroup.phone
                createPrefillDirection = forcedDirection
                    ?: selectedPersonGroup.summaries.firstOrNull()?.debt?.direction
                    ?: DebtDirection.OWED_BY_ME
                showCreateDialog = true
            },
            onShareReportText = {
                onSharePersonReportText(selectedPersonGroup.displayName, selectedPersonGroup.summaries)
            },
            onPrintReport = {
                onPrintPersonReport(selectedPersonGroup.displayName, selectedPersonGroup.summaries)
            },
            onShareReportPdf = {
                onSharePersonReportPdf(selectedPersonGroup.displayName, selectedPersonGroup.summaries)
            },
            onPreviewReportPdf = {
                onPreviewPersonReportPdf(selectedPersonGroup.displayName, selectedPersonGroup.summaries)
            },
            onSettleClick = { summary ->
                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT_PAYMENT)
                settleTarget = summary
            },
            onVoucherClick = { summary, payment ->
                voucherTarget = summary to payment
            },
            onEditDebt = { debt ->
                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                onEditPersonalDebt(debt)
            },
            onDeleteDebt = { debt -> deleteDebtTarget = debt },
            onDeletePayment = { payment -> deletePaymentTarget = payment },
            onViewReceipt = onViewReceipt,
            onCall = { phone ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone.trim(), null)))
                }
            },
            onWhatsApp = { phone ->
                val netAbs = abs(selectedPersonGroup.netSignedRemaining)
                val msg = str.whatsAppReminder(
                    selectedPersonGroup.displayName,
                    FormatUtils.money(netAbs, cur),
                    ""
                )
                val url = FormatUtils.buildWhatsAppUrl(phone, msg)
                if (url != null) {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                }
            }
        )
    } else {
        val screenTitle = when (forcedDirection) {
            DebtDirection.OWED_TO_ME -> str.tileDebtForYou
            DebtDirection.OWED_BY_ME -> str.tileDebtOnYou
            else -> str.personalDebtsTitle
        }
        val footerNet = remember(filteredGroups, forcedDirection) {
            when (forcedDirection) {
                DebtDirection.OWED_TO_ME -> FormatUtils.roundMoney(filteredGroups.sumOf { it.owedToMeRemaining })
                DebtDirection.OWED_BY_ME -> FormatUtils.roundMoney(filteredGroups.sumOf { -it.owedByMeRemaining })
                else -> FormatUtils.roundMoney(filteredGroups.sumOf { it.netSignedRemaining })
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(hc.bg)
                .testTag("personal_debts_list"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "personal_debts_header_and_search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LedgerActionHeader(
                        title = if (filteredGroups.size == allPersonGroups.size) {
                            "$screenTitle (${allPersonGroups.size})"
                        } else {
                            "$screenTitle (${filteredGroups.size} / ${allPersonGroups.size})"
                        },
                        actionContent = {
                            OutlinedButton(
                                onClick = {
                                    onCancelEditPersonalDebt()
                                    onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                                    createPrefillName = ""
                                    createPrefillPhone = ""
                                    createPrefillDirection = forcedDirection ?: DebtDirection.OWED_BY_ME
                                    showCreateDialog = true
                                },
                                border = BorderStroke(1.dp, hc.goldBadgeBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.gold),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .testTag("add_personal_debt_button")
                            ) {
                                Text(
                                    text = str.add,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    )

                    if (forcedDirection == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = hc.redBadgeBg,
                                border = BorderStroke(1.dp, hc.redBadgeBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = str.netPersonalDebtOwedByMe,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = hc.red,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = FormatUtils.money(uiState.personalOwedByMeRemaining, cur),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hc.red
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = hc.greenBadgeBg,
                                border = BorderStroke(1.dp, hc.greenBadgeBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = str.netPersonalDebtOwedToMe,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = hc.green,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = FormatUtils.money(uiState.personalOwedToMeRemaining, cur),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hc.green
                                    )
                                }
                            }
                        }
                    }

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
                                placeholder = str.searchScreenHint,
                                testTagPrefix = "personal_debts",
                                onDismissSearch = onDismissSearch
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (forcedDirection == null) {
                                    listOf(
                                        "ALL" to str.debtAllFilter,
                                        DebtDirection.OWED_BY_ME to str.debtOwedByMe,
                                        DebtDirection.OWED_TO_ME to str.debtOwedToMe
                                    ).forEach { (key, label) ->
                                        FilterChip(
                                            selected = directionFilter == key,
                                            onClick = { directionFilter = key },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = when (key) {
                                                    DebtDirection.OWED_BY_ME -> hc.red
                                                    DebtDirection.OWED_TO_ME -> hc.green
                                                    else -> hc.gold
                                                },
                                                selectedLabelColor = if (key == "ALL") hc.onGold else Color.White,
                                                containerColor = hc.surfaceElevated,
                                                labelColor = hc.textSecondary
                                            )
                                        )
                                    }
                                }
                                FilterChip(
                                    selected = showSettled,
                                    onClick = { showSettled = !showSettled },
                                    label = { Text(str.debtShowSettled, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = hc.goldBadgeBg,
                                        selectedLabelColor = hc.gold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    ),
                                    modifier = Modifier.testTag("debt_filter_settled_toggle")
                                )
                            }
                        }
                    }

                    LedgerExportActionBar(
                        onPreviewPdf = onPreviewReport,
                        onPrint = onPrintReport,
                        onSharePdf = onSharePdf,
                        onShareText = onShareText,
                        testTagPrefix = "personal_debts_export"
                    )
                }
            }

            item(key = "personal_debts_table_header") {
                StatementTableHeader()
            }

            if (filteredGroups.isEmpty()) {
                item(key = "personal_debts_empty") {
                    EmptyTableRowMessage(
                        message = if ((q.isNotEmpty() || preset != DateFilterPreset.ALL) && allPersonGroups.isNotEmpty()) {
                            str.noSearchResults
                        } else {
                            str.noPersonalDebtsEmpty
                        }
                    )
                }
            } else {
                itemsIndexed(filteredGroups, key = { _, g -> g.key }) { idx, group ->
                    val isOwedToMeNet = group.netSignedRemaining > 0.009
                    val isOwedByMeNet = group.netSignedRemaining < -0.009
                    val isSettled = !isOwedToMeNet && !isOwedByMeNet &&
                        group.owedByMeRemaining <= 0.009 && group.owedToMeRemaining <= 0.009

                    val accentColor = when {
                        isOwedToMeNet -> hc.green
                        isOwedByMeNet -> hc.red
                        else -> hc.neutral
                    }
                    val statusText = when {
                        isSettled -> str.statusSettled
                        isOwedToMeNet -> str.debtOwedToMe
                        isOwedByMeNet -> str.debtOwedByMe
                        else -> str.statusSettled
                    }
                    val dateText = if (group.latestDate.isNotBlank()) {
                        FormatUtils.formatPhoneDate(group.latestDate, context, str.lang.code, group.latestDate)
                    } else "—"

                    val subtitle = buildString {
                        if (group.summaries.size > 1) {
                            append("${group.summaries.size} ${str.debtRecordsCountLabel}")
                        } else {
                            append(group.latestCategory)
                        }
                        if (group.phone.isNotBlank()) {
                            append(" · ")
                            append(group.phone)
                        }
                    }

                    val latestOpenSummary = group.summaries.firstOrNull { it.remaining > 0.009 }
                    val latestSummary = group.summaries.firstOrNull()

                    val actions = buildList {
                        add(StatementRowAction(str.statementBtn, { selectedPersonKey = group.key }))
                        if (latestOpenSummary != null) {
                            val settleLabel = if (latestOpenSummary.debt.direction == DebtDirection.OWED_TO_ME) {
                                str.collectBtn
                            } else {
                                str.settlePayBtn
                            }
                            add(StatementRowAction(settleLabel, {
                                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT_PAYMENT)
                                settleTarget = latestOpenSummary
                            }))
                        }
                        add(StatementRowAction(str.add, {
                            onCancelEditPersonalDebt()
                            onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                            createPrefillName = group.displayName
                            createPrefillPhone = group.phone
                            createPrefillDirection = forcedDirection
                                ?: latestSummary?.debt?.direction
                                ?: DebtDirection.OWED_BY_ME
                            showCreateDialog = true
                        }))
                        if (latestSummary != null) {
                            add(StatementRowAction(str.edit, {
                                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                                onEditPersonalDebt(latestSummary.debt)
                            }))
                            add(StatementRowAction(str.issueVoucherBtn, {
                                voucherTarget = latestSummary to null
                            }))
                        }
                        if (group.phone.isNotBlank()) {
                            add(StatementRowAction(str.call, {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", group.phone.trim(), null))
                                    )
                                }
                            }))
                            val url = FormatUtils.buildWhatsAppUrl(
                                group.phone,
                                str.whatsAppReminder(
                                    group.displayName,
                                    FormatUtils.money(abs(group.netSignedRemaining), cur),
                                    ""
                                )
                            )
                            if (url != null) {
                                add(StatementRowAction(str.whatsapp, {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                }))
                            }
                        }
                        if (group.summaries.size == 1 && latestSummary != null) {
                            add(StatementRowAction(str.delete, { deleteDebtTarget = latestSummary.debt }, isDestructive = true))
                        }
                    }

                    StatementTableRow(
                        dateText = dateText,
                        statementTitle = group.displayName,
                        statementSubtitle = subtitle,
                        movementText = statusText,
                        movementColor = accentColor,
                        balanceText = FormatUtils.money(abs(group.netSignedRemaining), cur),
                        balanceColor = accentColor,
                        actions = actions,
                        isOddRow = idx % 2 == 1,
                        onRowClick = { selectedPersonKey = group.key },
                        modifier = Modifier.testTag("person_debt_card_${group.key}")
                    )
                }
            }

            item(key = "personal_debts_footer") {
                StatementSummaryFooter(
                    count = filteredGroups.size,
                    totalLabel = str.totalBalanceBottomLabel,
                    totalValue = FormatUtils.money(abs(footerNet), cur),
                    totalColor = when {
                        footerNet > 0.009 -> hc.green
                        footerNet < -0.009 -> hc.red
                        else -> hc.neutral
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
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
    }

    if (showCreateDialog || uiState.editingPersonalDebt != null) {
        PersonalDebtEditorDialog(
            editing = uiState.editingPersonalDebt,
            initialPersonName = createPrefillName,
            initialPhone = createPrefillPhone,
            initialDirection = createPrefillDirection,
            draftReceipt = uiState.draftPersonalDebtReceipt,
            mediaStorage = mediaStorage,
            onAttachReceipt = { uri -> onAttachReceipt(ReceiptKind.PERSONAL_DEBT, uri) },
            onClearDraft = { onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT) },
            onSave = { name, phone, dir, cat, amt, date, due, notes, removeExisting ->
                val ok = onSavePersonalDebt(name, phone, dir, cat, amt, date, due, notes, removeExisting)
                if (ok) showCreateDialog = false
                ok
            },
            onDismiss = {
                showCreateDialog = false
                onCancelEditPersonalDebt()
            },
            onNotify = onNotify
        )
    }

    settleTarget?.let { target ->
        PersonalDebtSettlementDialog(
            summary = target,
            currency = cur,
            draftReceipt = uiState.draftPersonalDebtPaymentReceipt,
            mediaStorage = mediaStorage,
            onAttachReceipt = { uri -> onAttachReceipt(ReceiptKind.PERSONAL_DEBT_PAYMENT, uri) },
            onClearDraft = { onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT_PAYMENT) },
            onSave = { amtRaw, date, note, issueAfter ->
                val ok = onSavePayment(target, amtRaw, date, note, issueAfter)
                if (ok) settleTarget = null
                ok
            },
            onDismiss = {
                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT_PAYMENT)
                settleTarget = null
            }
        )
    }

    voucherTarget?.let { (summary, payment) ->
        DebtVoucherActionDialog(
            summary = summary,
            payment = payment,
            currency = cur,
            onPreviewPdf = {
                onPreviewVoucherPdf(summary, payment)
                voucherTarget = null
            },
            onSharePdf = {
                onIssueVoucherPdf(summary, payment)
                voucherTarget = null
            },
            onPrint = {
                onPrintVoucher(summary, payment)
                voucherTarget = null
            },
            onShareText = {
                onIssueVoucherText(summary, payment)
                voucherTarget = null
            },
            onDismiss = { voucherTarget = null }
        )
    }

    deleteDebtTarget?.let { debt ->
        ConfirmDialog(
            title = str.deletePersonalDebtTitle,
            message = "${debt.personName} · ${str.deleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeletePersonalDebt(debt.id)
                deleteDebtTarget = null
            },
            onDismiss = { deleteDebtTarget = null }
        )
    }

    deletePaymentTarget?.let { payment ->
        ConfirmDialog(
            title = str.deleteSettlementTitle,
            message = str.deleteConfirmMsg,
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeletePayment(payment)
                deletePaymentTarget = null
            },
            onDismiss = { deletePaymentTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonDebtAccountReportView(
    group: PersonDebtAccountGroup,
    currency: String,
    searchQuery: String,
    datePreset: DateFilterPreset,
    specificDateIso: String,
    searchExpanded: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onDatePresetChange: (DateFilterPreset, String) -> Unit,
    onClearSearchAndDate: () -> Unit,
    onDismissSearch: () -> Unit,
    onBack: () -> Unit,
    onAddDebtForPerson: () -> Unit,
    onShareReportText: () -> Unit,
    onPrintReport: () -> Unit,
    onShareReportPdf: () -> Unit,
    onPreviewReportPdf: () -> Unit,
    onSettleClick: (PersonalDebtSummary) -> Unit,
    onVoucherClick: (PersonalDebtSummary, PersonalDebtPaymentEntity?) -> Unit,
    onEditDebt: (PersonalDebtEntity) -> Unit,
    onDeleteDebt: (PersonalDebtEntity) -> Unit,
    onDeletePayment: (PersonalDebtPaymentEntity) -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onCall: (String) -> Unit,
    onWhatsApp: (String) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current

    var topSummaryExpanded by rememberSaveable(group.key) { mutableStateOf(false) }
    val chevronRot by animateFloatAsState(
        targetValue = if (topSummaryExpanded) 180f else 0f,
        animationSpec = spring(),
        label = "person_report_chevron"
    )

    val ledgerRows = remember(group.summaries, searchQuery, datePreset, specificDateIso, currency) {
        val q = searchQuery.trim().lowercase()
        val combined = mutableListOf<PersonLedgerRow>()
        group.summaries.forEach { s ->
            combined.add(PersonLedgerRow.DebtEntry(s, s.remaining))
            var runningAfter = s.debt.amount
            s.payments.sortedBy { it.date }.forEach { p ->
                runningAfter = FormatUtils.roundMoney(runningAfter - p.amount)
                combined.add(PersonLedgerRow.SettlementEntry(s, p, runningAfter))
            }
        }
        combined
            .sortedByDescending { it.date }
            .filter { row ->
                val matchesDate = datePreset == DateFilterPreset.ALL ||
                    FormatUtils.matchesDatePreset(row.date, datePreset, specificDateIso)
                val matchesText = q.isEmpty() || when (row) {
                    is PersonLedgerRow.DebtEntry -> {
                        row.summary.debt.category.lowercase().contains(q) ||
                            row.summary.debt.notes.lowercase().contains(q) ||
                            FormatUtils.money(row.summary.debt.amount, currency).lowercase().contains(q)
                    }
                    is PersonLedgerRow.SettlementEntry -> {
                        row.payment.note.lowercase().contains(q) ||
                            row.summary.debt.category.lowercase().contains(q) ||
                            FormatUtils.money(row.payment.amount, currency).lowercase().contains(q)
                    }
                }
                matchesDate && matchesText
            }
    }

    val isOwedToMeNet = group.netSignedRemaining > 0.009
    val isOwedByMeNet = group.netSignedRemaining < -0.009
    val netColor = when {
        isOwedToMeNet -> hc.green
        isOwedByMeNet -> hc.red
        else -> hc.neutral
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("person_debt_report_view"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "person_report_top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("person_report_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = str.backToHome,
                            tint = hc.gold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = group.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        Text(
                            text = if (!isOwedToMeNet && !isOwedByMeNet) {
                                str.statusSettled
                            } else {
                                val dirWord = if (isOwedToMeNet) str.debtOwedToMe else str.debtOwedByMe
                                "$dirWord · ${FormatUtils.money(abs(group.netSignedRemaining), currency)}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = netColor
                        )
                    }
                }

                OutlinedButton(
                    onClick = onAddDebtForPerson,
                    border = BorderStroke(1.dp, hc.goldBadgeBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.gold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 38.dp)
                ) {
                    Text(str.add, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        item(key = "person_report_search_bar") {
            AnimatedVisibility(
                visible = searchExpanded,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
            ) {
                CompactDateSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    datePreset = datePreset,
                    specificDateIso = specificDateIso,
                    onPresetChange = onDatePresetChange,
                    onClearAll = onClearSearchAndDate,
                    placeholder = str.searchScreenHint,
                    testTagPrefix = "person_report",
                    onDismissSearch = onDismissSearch
                )
            }
        }

        item(key = "person_report_collapsible_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { topSummaryExpanded = !topSummaryExpanded }
                        .heightIn(min = 42.dp)
                        .testTag("toggle_person_report_options_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = hc.card,
                    border = BorderStroke(1.dp, if (topSummaryExpanded) hc.gold else hc.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = hc.gold, modifier = Modifier.size(16.dp))
                            Text(
                                text = str.personAccountReportTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = hc.textPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = hc.gold,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(chevronRot)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = topSummaryExpanded,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    SectionCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = hc.surfaceElevated,
                                    border = BorderStroke(1.dp, hc.cardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(str.voucherOriginalDebtLabel, style = MaterialTheme.typography.labelSmall, color = hc.textSecondary)
                                        Text(
                                            text = FormatUtils.money(group.totalOriginal, currency),
                                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = hc.textPrimary
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = hc.surfaceElevated,
                                    border = BorderStroke(1.dp, hc.cardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(str.totalPaidLabel, style = MaterialTheme.typography.labelSmall, color = hc.textSecondary)
                                        Text(
                                            text = FormatUtils.money(group.totalSettled, currency),
                                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = hc.green
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onPreviewReportPdf,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = hc.goldBadgeBg,
                                        contentColor = hc.gold
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("person_report_preview_pdf_button")
                                ) {
                                    Text(str.previewPdfBtn)
                                }
                                OutlinedButton(
                                    onClick = onShareReportPdf,
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("person_report_pdf_button")
                                ) {
                                    Text(str.shareAccountReportPdf)
                                }
                                OutlinedButton(
                                    onClick = onPrintReport,
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("person_report_print_button")
                                ) {
                                    Text(str.printAccountReport)
                                }
                                OutlinedButton(
                                    onClick = onShareReportText,
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("person_report_share_button")
                                ) {
                                    Text(str.shareAccountReportText)
                                }
                                if (group.phone.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { onCall(group.phone) },
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Text(str.call)
                                    }
                                    FilledTonalButton(
                                        onClick = { onWhatsApp(group.phone) },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = hc.greenBadgeBg,
                                            contentColor = hc.green
                                        ),
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Text(str.whatsapp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "person_report_table_header") {
            StatementTableHeader()
        }

        if (ledgerRows.isEmpty()) {
            item(key = "person_report_empty") {
                EmptyTableRowMessage(message = str.noSearchResults)
            }
        } else {
            itemsIndexed(ledgerRows, key = { _, row -> row.key }) { idx, row ->
                val dateText = FormatUtils.formatPhoneDate(row.date, context, str.lang.code, row.date)
                when (row) {
                    is PersonLedgerRow.DebtEntry -> {
                        val s = row.summary
                        val d = s.debt
                        val isToMe = d.direction == DebtDirection.OWED_TO_ME
                        val accentColor = if (isToMe) hc.green else hc.red
                        val isSettled = abs(s.remaining) <= 0.009
                        val hasSurplus = s.remaining < -0.009
                        val dirWord = if (isToMe) str.debtOwedToMe else str.debtOwedByMe
                        val title = "$dirWord · ${d.category}"
                        val actions = buildList {
                            if (s.remaining > 0.009) {
                                add(StatementRowAction(if (isToMe) str.collectBtn else str.settlePayBtn, { onSettleClick(s) }))
                            }
                            add(StatementRowAction(str.issueVoucherBtn, { onVoucherClick(s, null) }))
                            add(StatementRowAction(str.edit, { onEditDebt(d) }))
                            d.receiptId?.let { rId ->
                                add(StatementRowAction(str.viewReceipt, { onViewReceipt(rId, d.personName, dateText) }))
                            }
                            add(StatementRowAction(str.delete, { onDeleteDebt(d) }, isDestructive = true))
                        }
                        StatementTableRow(
                            dateText = dateText,
                            statementTitle = title,
                            statementSubtitle = if (hasSurplus) {
                                listOf(d.notes, str.overpaymentCreditLabel).filter { it.isNotBlank() }.joinToString(" · ")
                            } else d.notes,
                            movementText = FormatUtils.money(d.amount, currency),
                            movementColor = accentColor,
                            balanceText = when {
                                isSettled -> str.statusSettled
                                hasSurplus -> "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(s.remaining), currency)}"
                                else -> FormatUtils.money(s.remaining, currency)
                            },
                            balanceColor = when {
                                isSettled -> hc.neutral
                                hasSurplus -> hc.green
                                else -> accentColor
                            },
                            actions = actions,
                            isOddRow = idx % 2 == 1,
                            modifier = Modifier.testTag("report_debt_entry_${d.id}")
                        )
                    }

                    is PersonLedgerRow.SettlementEntry -> {
                        val s = row.summary
                        val p = row.payment
                        val actions = buildList {
                            add(StatementRowAction(str.issueVoucherBtn, { onVoucherClick(s, p) }))
                            p.receiptId?.let { rId ->
                                add(StatementRowAction(str.viewReceipt, { onViewReceipt(rId, s.debt.personName, dateText) }))
                            }
                            add(StatementRowAction(str.delete, { onDeletePayment(p) }, isDestructive = true))
                        }
                        val balSurplus = row.remainingAfter < -0.009
                        StatementTableRow(
                            dateText = dateText,
                            statementTitle = "${str.settlementHistoryTitle} · ${s.debt.category}",
                            statementSubtitle = p.note,
                            movementText = "-${FormatUtils.money(p.amount, currency)}",
                            movementColor = hc.green,
                            balanceText = if (balSurplus) {
                                "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(row.remainingAfter), currency)}"
                            } else {
                                FormatUtils.money(abs(row.remainingAfter), currency)
                            },
                            balanceColor = when {
                                balSurplus -> hc.green
                                abs(row.remainingAfter) <= 0.009 -> hc.neutral
                                else -> hc.textPrimary
                            },
                            actions = actions,
                            isOddRow = idx % 2 == 1
                        )
                    }
                }
            }
        }

        item(key = "person_report_footer") {
            StatementSummaryFooter(
                count = ledgerRows.size,
                totalLabel = str.netAccountBalanceLabel,
                totalValue = if (!isOwedToMeNet && !isOwedByMeNet) {
                    str.statusSettled
                } else {
                    FormatUtils.money(abs(group.netSignedRemaining), currency)
                },
                totalColor = netColor
            )
            Spacer(modifier = Modifier.height(6.dp))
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
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PersonalDebtEditorDialog(
    editing: PersonalDebtEntity?,
    initialPersonName: String,
    initialPhone: String,
    initialDirection: String = DebtDirection.OWED_BY_ME,
    draftReceipt: DraftReceipt?,
    mediaStorage: MediaStorage,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onSave: (
        personName: String,
        phone: String,
        direction: String,
        category: String,
        amountRaw: String,
        date: String,
        dueDate: String,
        notes: String,
        removeExistingReceipt: Boolean
    ) -> Boolean,
    onDismiss: () -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var direction by remember(editing, initialDirection) {
        mutableStateOf(editing?.direction ?: initialDirection)
    }
    var personName by remember(editing, initialPersonName) {
        mutableStateOf(editing?.personName ?: initialPersonName)
    }
    var phone by remember(editing, initialPhone) {
        mutableStateOf(editing?.phone ?: initialPhone)
    }
    var category by remember(editing) { mutableStateOf(editing?.category?.ifBlank { "سلفة" } ?: "سلفة") }
    var amountRaw by remember(editing) {
        mutableStateOf(editing?.let { FormatUtils.formatInputNumber(it.amount) }.orEmpty())
    }
    var date by remember(editing) { mutableStateOf(editing?.date ?: FormatUtils.todayISO()) }
    var dueDate by remember(editing) { mutableStateOf(editing?.dueDate.orEmpty()) }
    var notes by remember(editing) { mutableStateOf(editing?.notes.orEmpty()) }
    var removeExistingReceipt by remember(editing) { mutableStateOf(false) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val contactUri = result.data?.data ?: return@rememberLauncherForActivityResult
        scope.launch {
            when (val outcome = ContactPickerUtils.extractPickedPhone(context, contactUri)) {
                is ContactPickOutcome.Success -> {
                    phone = outcome.phone
                    if (personName.isBlank() && outcome.displayName.isNotBlank()) {
                        personName = outcome.displayName
                    }
                    onNotify(outcome.phone, false)
                }
                else -> onNotify(str.pickFromContacts, true)
            }
        }
    }

    val categoryPresets = remember(str.lang.code) {
        when (str.lang) {
            AppLanguage.EN -> listOf("Advance", "Loan", "Trust", "Work", "Personal", "Other")
            AppLanguage.FR -> listOf("Avance", "Prêt", "Dépôt", "Travail", "Personnel", "Autre")
            AppLanguage.AR -> listOf("سلفة", "قرض", "أمانة", "عمل", "شخصي", "أخرى")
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
                Text(
                    text = if (editing == null) str.addPersonalDebt else str.editPersonalDebt,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val dirs = listOf(
                        DebtDirection.OWED_BY_ME to str.debtOwedByMe,
                        DebtDirection.OWED_TO_ME to str.debtOwedToMe
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        dirs.forEachIndexed { idx, (dirKey, dirLabel) ->
                            val isToMe = dirKey == DebtDirection.OWED_TO_ME
                            SegmentedButton(
                                selected = direction == dirKey,
                                onClick = { direction = dirKey },
                                shape = SegmentedButtonDefaults.itemShape(idx, dirs.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = if (isToMe) hc.green else hc.red,
                                    activeContentColor = Color.White,
                                    inactiveContainerColor = hc.surfaceElevated,
                                    inactiveContentColor = hc.textSecondary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("debt_dir_${dirKey.lowercase()}")
                            ) {
                                Text(dirLabel, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, lineHeight = 15.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = personName,
                        onValueChange = { personName = it },
                        label = { Text(str.personNameRequired) },
                        placeholder = { Text(str.personNameHint) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("debt_person_name_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(str.phoneLabel) },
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
                                Icon(
                                    imageVector = Icons.Rounded.Contacts,
                                    contentDescription = str.contactsBtn,
                                    tint = hc.gold
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryPresets.forEach { preset ->
                            FilterChip(
                                selected = category == preset,
                                onClick = { category = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.gold,
                                    selectedLabelColor = hc.onGold,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text(str.debtCategoryLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    )

                    OutlinedTextField(
                        value = amountRaw,
                        onValueChange = { amountRaw = it.filter { ch -> ch != '-' && ch != '−' } },
                        label = { Text(str.amountRequired) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("debt_amount_input")
                    )

                    DatePickerField(
                        label = str.dateLabel,
                        value = date,
                        onValueChange = { date = it },
                        allowClear = false
                    )

                    DatePickerField(
                        label = str.debtDueDateOptional,
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        allowClear = true
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(str.notesLabel) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (editing?.receiptId != null && !removeExistingReceipt && draftReceipt == null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = hc.greenBadgeBg,
                            border = BorderStroke(1.dp, hc.greenBadgeBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = str.debtDocAttached,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = hc.green,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { removeExistingReceipt = true }) {
                                    Text(str.removeReceipt, color = hc.red)
                                }
                            }
                        }
                    }

                    ReceiptAttachmentBox(
                        label = str.debtDocOptional,
                        draftReceipt = draftReceipt,
                        mediaStorage = mediaStorage,
                        onImageUriPicked = onAttachReceipt,
                        onClearDraft = onClearDraft
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel, color = hc.textSecondary)
                    }
                    Button(
                        onClick = {
                            onSave(personName, phone, direction, category, amountRaw, date, dueDate, notes, removeExistingReceipt)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_personal_debt_button")
                    ) {
                        Text(if (editing == null) str.save else str.saveChanges, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalDebtSettlementDialog(
    summary: PersonalDebtSummary,
    currency: String,
    draftReceipt: DraftReceipt?,
    mediaStorage: MediaStorage,
    onAttachReceipt: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    onSave: (amountRaw: String, date: String, note: String, issueVoucherAfter: String) -> Boolean,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    var amountRaw by remember(summary.debt.id) {
        mutableStateOf(if (summary.remaining > 0.009) FormatUtils.formatInputNumber(summary.remaining) else "")
    }
    var date by remember { mutableStateOf(FormatUtils.todayISO()) }
    var note by remember { mutableStateOf("") }
    var issueAfter by remember { mutableStateOf("") } // "", "PDF", "PRINT", "TEXT"

    val voucherModes = listOf(
        "" to str.save,
        "PDF" to str.shareVoucherPdf,
        "PRINT" to str.printVoucherBtn,
        "TEXT" to str.shareVoucherText
    )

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
                Text(
                    text = "${str.recordSettlementTitle} · ${summary.debt.personName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (summary.remaining < -0.009) {
                            "${str.overpaymentCreditLabel}: ${FormatUtils.money(abs(summary.remaining), currency)}"
                        } else {
                            "${str.remainingLabel}: ${FormatUtils.money(summary.remaining, currency)}"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (summary.remaining < -0.009 || summary.debt.direction == DebtDirection.OWED_TO_ME) hc.green else hc.red
                    )

                    OutlinedTextField(
                        value = amountRaw,
                        onValueChange = { amountRaw = it.filter { ch -> ch != '-' && ch != '−' } },
                        label = { Text(str.paymentAmountRequired) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("settlement_amount_input")
                    )

                    val enteredSettlement = FormatUtils.parseStrictNonNegativeNumber(amountRaw) ?: 0.0
                    if (enteredSettlement > summary.remaining + 0.009 && summary.remaining >= -0.009) {
                        val surplus = FormatUtils.roundMoney(enteredSettlement - summary.remaining)
                        Text(
                            text = "${str.overpaymentCreditLabel}: ${FormatUtils.money(surplus, currency)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.green,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (summary.remaining > 0.009) {
                        FilterChip(
                            selected = false,
                            onClick = { amountRaw = FormatUtils.formatInputNumber(summary.remaining) },
                            label = { Text("${str.remainingLabel}: ${FormatUtils.money(summary.remaining, currency)}") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = hc.goldBadgeBg,
                                labelColor = hc.gold
                            )
                        )
                    }

                    DatePickerField(
                        label = str.paymentDateLabel,
                        value = date,
                        onValueChange = { date = it },
                        allowClear = false
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(str.notesLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    )

                    ReceiptAttachmentBox(
                        label = str.settlementDocOptional,
                        draftReceipt = draftReceipt,
                        mediaStorage = mediaStorage,
                        onImageUriPicked = onAttachReceipt,
                        onClearDraft = onClearDraft
                    )

                    Text(
                        text = str.issueVoucherBtn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        voucherModes.forEach { (mode, label) ->
                            FilterChip(
                                selected = issueAfter == mode,
                                onClick = { issueAfter = mode },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel, color = hc.textSecondary)
                    }
                    Button(
                        onClick = { onSave(amountRaw, date, note, issueAfter) },
                        colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_debt_settlement_button")
                    ) {
                        Text(str.savePaymentBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtVoucherActionDialog(
    summary: PersonalDebtSummary,
    payment: PersonalDebtPaymentEntity?,
    currency: String,
    onPreviewPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onPrint: () -> Unit,
    onShareText: () -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val debt = summary.debt
    val voucherTitle = when {
        payment == null -> str.voucherPromissoryTitle
        debt.direction == DebtDirection.OWED_TO_ME -> str.voucherReceiptTitle
        else -> str.voucherPaymentTitle
    }
    val voucherAmt = payment?.amount ?: debt.amount
    val voucherNo = (payment?.id ?: debt.id).takeLast(8).uppercase()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = hc.card,
        title = {
            Text(
                text = "$voucherTitle · #$voucherNo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = hc.gold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = hc.surfaceElevated,
                    border = BorderStroke(1.dp, hc.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${str.voucherPartyLabel}: ${debt.personName}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        Text(
                            text = "${str.voucherPaidAmountLabel}: ${FormatUtils.money(voucherAmt, currency)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = if (debt.direction == DebtDirection.OWED_TO_ME) hc.green else hc.red
                        )
                        Text(
                            text = "${str.voucherRemainingLabel}: ${FormatUtils.money(summary.remaining, currency)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = hc.textSecondary
                        )
                        if (payment?.receiptId != null || debt.receiptId != null) {
                            Text(
                                text = str.voucherDocAttachedNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.green
                            )
                        }
                    }
                }

                Button(
                    onClick = onPreviewPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("voucher_preview_pdf_button")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(str.previewPdfBtn, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSharePdf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("voucher_share_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(str.shareVoucherPdf)
                }

                OutlinedButton(
                    onClick = onPrint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("voucher_print_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(str.printVoucherBtn)
                }

                OutlinedButton(
                    onClick = onShareText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("voucher_share_text_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(str.shareVoucherText)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(str.close, color = hc.textSecondary)
            }
        }
    )
}
