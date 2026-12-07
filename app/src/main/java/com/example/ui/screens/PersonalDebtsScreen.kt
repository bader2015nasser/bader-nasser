package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Attachment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.data.util.MediaStorage
import com.example.ui.DraftReceipt
import com.example.ui.HesabUiState
import com.example.ui.PersonalDebtSummary
import com.example.ui.ReceiptKind
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ReceiptAttachmentBox
import com.example.ui.components.SearchToggleIconButton
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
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

@Composable
fun PersonalDebtsScreen(
    uiState: HesabUiState,
    mediaStorage: MediaStorage,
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
    onNotify: (String, Boolean) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency

    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var directionFilter by rememberSaveable { mutableStateOf("ALL") }
    var showSettled by rememberSaveable { mutableStateOf(true) }
    var selectedPersonKey by rememberSaveable { mutableStateOf<String?>(null) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var createPrefillName by remember { mutableStateOf("") }
    var createPrefillPhone by remember { mutableStateOf("") }

    var settleTarget by remember { mutableStateOf<PersonalDebtSummary?>(null) }
    var voucherTarget by remember { mutableStateOf<Pair<PersonalDebtSummary, PersonalDebtPaymentEntity?>?>(null) }
    var deleteDebtTarget by remember { mutableStateOf<PersonalDebtEntity?>(null) }
    var deletePaymentTarget by remember { mutableStateOf<PersonalDebtPaymentEntity?>(null) }

    val allPersonGroups = remember(uiState.personalDebtSummaries) {
        uiState.personalDebtSummaries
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

    val filteredGroups = remember(allPersonGroups, searchQuery, directionFilter, showSettled) {
        val q = searchQuery.trim().lowercase()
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
                group.summaries.any {
                    it.debt.category.lowercase().contains(q) || it.debt.notes.lowercase().contains(q)
                }
            hasDir && matchesSettled && matchesSearch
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
            onBack = { selectedPersonKey = null },
            onAddDebtForPerson = {
                onCancelEditPersonalDebt()
                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                createPrefillName = selectedPersonGroup.displayName
                createPrefillPhone = selectedPersonGroup.phone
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(hc.bg)
                .testTag("personal_debts_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "personal_debts_hero") {
                SectionCard(
                    title = str.personalDebtsTitle,
                    trailing = {
                        Button(
                            onClick = {
                                onCancelEditPersonalDebt()
                                onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT)
                                createPrefillName = ""
                                createPrefillPhone = ""
                                showCreateDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 46.dp)
                                .testTag("add_personal_debt_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.add, fontWeight = FontWeight.Bold)
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = hc.redBadgeBg,
                                border = BorderStroke(1.dp, hc.redBadgeBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = str.netPersonalDebtOwedByMe,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = hc.red
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = FormatUtils.money(uiState.personalOwedByMeRemaining, cur),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hc.red
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = hc.greenBadgeBg,
                                border = BorderStroke(1.dp, hc.greenBadgeBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = str.netPersonalDebtOwedToMe,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = hc.green
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = FormatUtils.money(uiState.personalOwedToMeRemaining, cur),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hc.green
                                    )
                                }
                            }
                        }

                        if (allPersonGroups.isNotEmpty()) {
                            Text(
                                text = str.tapPersonForReportHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = hc.textSecondary
                            )
                        }
                    }
                }
            }

            item(key = "personal_debts_search_filter") {
                val hasActiveDebtFilters = searchQuery.isNotBlank() || directionFilter != "ALL" || !showSettled
                SectionCard(
                    title = "${str.personalDebtsTitle} (${filteredGroups.size})",
                    trailing = {
                        SearchToggleIconButton(
                            expanded = searchExpanded,
                            hasActiveFilter = hasActiveDebtFilters,
                            onClick = { searchExpanded = !searchExpanded },
                            contentDescription = str.searchBtnLabel,
                            testTag = "personal_debts_search_toggle_button"
                        )
                    }
                ) {
                    AnimatedVisibility(visible = searchExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(str.searchShopsHint) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = if (searchQuery.isNotBlank()) {
                                    {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = str.cancel)
                                        }
                                    }
                                } else null,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("personal_debts_search_input")
                            )

                            val dirOptions = listOf(
                                "ALL" to str.debtAllFilter,
                                DebtDirection.OWED_BY_ME to str.debtOwedByMe,
                                DebtDirection.OWED_TO_ME to str.debtOwedToMe
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                dirOptions.forEachIndexed { idx, (key, label) ->
                                    val selectedColor = when (key) {
                                        DebtDirection.OWED_BY_ME -> hc.red
                                        DebtDirection.OWED_TO_ME -> hc.green
                                        else -> hc.gold
                                    }
                                    val selectedTextColor = if (key == "ALL") hc.onGold else Color.White
                                    SegmentedButton(
                                        selected = directionFilter == key,
                                        onClick = { directionFilter = key },
                                        shape = SegmentedButtonDefaults.itemShape(idx, dirOptions.size),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = selectedColor,
                                            activeContentColor = selectedTextColor,
                                            inactiveContainerColor = hc.surfaceElevated,
                                            inactiveContentColor = hc.textSecondary
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 46.dp)
                                            .testTag(
                                                when (key) {
                                                    DebtDirection.OWED_BY_ME -> "debt_filter_owed_by_me"
                                                    DebtDirection.OWED_TO_ME -> "debt_filter_owed_to_me"
                                                    else -> "debt_filter_all"
                                                }
                                            )
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                FilterChip(
                                    selected = showSettled,
                                    onClick = { showSettled = !showSettled },
                                    label = { Text(str.debtShowSettled, textAlign = TextAlign.Center) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = hc.goldBadgeBg,
                                        selectedLabelColor = hc.gold,
                                        containerColor = hc.surfaceElevated,
                                        labelColor = hc.textSecondary
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("debt_filter_settled_toggle")
                                )
                            }
                        }
                    }
                }
            }

            if (filteredGroups.isEmpty()) {
                item(key = "personal_debts_empty") {
                    SectionCard {
                        EmptyStateBox(
                            icon = Icons.Rounded.RequestQuote,
                            message = str.noPersonalDebtsEmpty
                        )
                    }
                }
            } else {
                items(filteredGroups, key = { it.key }) { group ->
                    SimplePersonDebtCard(
                        group = group,
                        currency = cur,
                        onOpenReport = { selectedPersonKey = group.key },
                        onQuickSettle = { summary ->
                            onClearDraftReceipt(ReceiptKind.PERSONAL_DEBT_PAYMENT)
                            settleTarget = summary
                        }
                    )
                }
            }

            item(key = "personal_debts_footer") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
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
private fun SimplePersonDebtCard(
    group: PersonDebtAccountGroup,
    currency: String,
    onOpenReport: () -> Unit,
    onQuickSettle: (PersonalDebtSummary) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current

    val isOwedToMeNet = group.netSignedRemaining > 0.009
    val isOwedByMeNet = group.netSignedRemaining < -0.009
    val isSettled = !isOwedToMeNet && !isOwedByMeNet &&
        group.owedByMeRemaining <= 0.009 && group.owedToMeRemaining <= 0.009

    val accentColor = when {
        isOwedToMeNet -> hc.green
        isOwedByMeNet -> hc.red
        else -> hc.neutral
    }
    val badgeBg = when {
        isOwedToMeNet -> hc.greenBadgeBg
        isOwedByMeNet -> hc.redBadgeBg
        else -> hc.neutralBadgeBg
    }
    val badgeBorder = when {
        isOwedToMeNet -> hc.greenBadgeBorder
        isOwedByMeNet -> hc.redBadgeBorder
        else -> hc.neutralBadgeBorder
    }
    val badgeLabel = when {
        isSettled -> str.statusSettled
        isOwedToMeNet -> str.debtOwedToMe
        isOwedByMeNet -> str.debtOwedByMe
        else -> str.statusSettled
    }

    val openDebts = remember(group.summaries) {
        group.summaries.filter { it.remaining > 0.009 }
    }
    val singleOpenDebt = if (openDebts.size == 1) openDebts.first() else null
    val formattedDate = remember(group.latestDate, str.lang.code) {
        FormatUtils.formatPhoneDate(group.latestDate, context, str.lang.code, group.latestDate)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenReport)
            .testTag("person_debt_card_${group.key}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = hc.card),
        border = BorderStroke(1.dp, if (isSettled) hc.cardBorder else badgeBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (hc.isDark) 0.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = group.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = hc.textPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StatusBadgePill(
                                text = badgeLabel,
                                containerColor = badgeBg,
                                contentColor = accentColor,
                                borderColor = badgeBorder
                            )
                            Text(
                                text = if (group.summaries.size > 1) {
                                    "${group.summaries.size} ${str.debtRecordsCountLabel}"
                                } else {
                                    "${group.latestCategory} · $formattedDate"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = hc.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.money(abs(group.netSignedRemaining), currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                    )
                    Text(
                        text = str.tapToViewReport,
                        style = MaterialTheme.typography.labelSmall,
                        color = hc.gold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (singleOpenDebt != null) {
                val isToMe = singleOpenDebt.debt.direction == DebtDirection.OWED_TO_ME
                Button(
                    onClick = { onQuickSettle(singleOpenDebt) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isToMe) hc.green else hc.gold,
                        contentColor = if (isToMe) Color.White else hc.onGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .testTag("settle_debt_${singleOpenDebt.debt.id}")
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isToMe) str.collectBtn else str.settlePayBtn,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonDebtAccountReportView(
    group: PersonDebtAccountGroup,
    currency: String,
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

    val isOwedToMeNet = group.netSignedRemaining > 0.009
    val isOwedByMeNet = group.netSignedRemaining < -0.009
    val netColor = when {
        isOwedToMeNet -> hc.green
        isOwedByMeNet -> hc.red
        else -> hc.neutral
    }
    val netBg = when {
        isOwedToMeNet -> hc.greenBadgeBg
        isOwedByMeNet -> hc.redBadgeBg
        else -> hc.neutralBadgeBg
    }
    val netBorder = when {
        isOwedToMeNet -> hc.greenBadgeBorder
        isOwedByMeNet -> hc.redBadgeBorder
        else -> hc.neutralBadgeBorder
    }
    val netTitle = when {
        isOwedToMeNet -> str.netBalanceOwedToMeLabel
        isOwedByMeNet -> str.netBalanceOwedByMeLabel
        else -> str.netAccountBalanceLabel
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("person_debt_report_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "person_report_header") {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(44.dp)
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
                                    text = "${str.personAccountReportTitle}: ${group.displayName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.textPrimary
                                )
                                if (group.phone.isNotBlank()) {
                                    Text(
                                        text = group.phone,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = hc.textSecondary
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onAddDebtForPerson,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.add, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = netBg,
                        border = BorderStroke(1.dp, netBorder)
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = netTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = netColor
                            )
                            Text(
                                text = if (!isOwedToMeNet && !isOwedByMeNet) {
                                    str.statusSettled
                                } else {
                                    FormatUtils.money(abs(group.netSignedRemaining), currency)
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold,
                                color = netColor
                            )
                        }
                    }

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
                                Text(
                                    text = str.voucherOriginalDebtLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = hc.textSecondary
                                )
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
                                Text(
                                    text = str.totalPaidLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = hc.textSecondary
                                )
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
                                .heightIn(min = 44.dp)
                                .testTag("person_report_preview_pdf_button")
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.previewPdfBtn, textAlign = TextAlign.Center)
                        }

                        OutlinedButton(
                            onClick = onShareReportPdf,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("person_report_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.shareAccountReportPdf, textAlign = TextAlign.Center)
                        }

                        OutlinedButton(
                            onClick = onPrintReport,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("person_report_print_button")
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.printAccountReport, textAlign = TextAlign.Center)
                        }

                        OutlinedButton(
                            onClick = onShareReportText,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("person_report_share_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.shareAccountReportText, textAlign = TextAlign.Center)
                        }

                        if (group.phone.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onCall(group.phone) },
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(str.call, textAlign = TextAlign.Center)
                            }
                            FilledTonalButton(
                                onClick = { onWhatsApp(group.phone) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = hc.greenBadgeBg,
                                    contentColor = hc.green
                                ),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(str.whatsapp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        items(group.summaries, key = { it.debt.id }) { summary ->
            val debt = summary.debt
            val isToMe = debt.direction == DebtDirection.OWED_TO_ME
            val accentColor = if (isToMe) hc.green else hc.red
            val badgeBg = if (isToMe) hc.greenBadgeBg else hc.redBadgeBg
            val badgeBorder = if (isToMe) hc.greenBadgeBorder else hc.redBadgeBorder
            val isSettled = summary.remaining <= 0.009
            val formattedDate = remember(debt.date, str.lang.code) {
                FormatUtils.formatPhoneDate(debt.date, context, str.lang.code, debt.date)
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_debt_entry_${debt.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = hc.card),
                border = BorderStroke(1.dp, if (isSettled) hc.cardBorder else badgeBorder)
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusBadgePill(
                                    text = if (isToMe) str.debtOwedToMe else str.debtOwedByMe,
                                    containerColor = badgeBg,
                                    contentColor = accentColor,
                                    borderColor = badgeBorder
                                )
                                if (isSettled) {
                                    StatusBadgePill(
                                        text = str.statusSettled,
                                        containerColor = hc.neutralBadgeBg,
                                        contentColor = hc.neutral,
                                        borderColor = hc.neutralBadgeBorder
                                    )
                                }
                            }
                            Text(
                                text = "${debt.category} · $formattedDate",
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = hc.textPrimary
                            )
                        }

                        Row {
                            IconButton(
                                onClick = { onEditDebt(debt) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = str.edit, tint = hc.gold)
                            }
                            IconButton(
                                onClick = { onDeleteDebt(debt) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = str.delete, tint = hc.red)
                            }
                        }
                    }

                    if (debt.dueDate.isNotBlank() && !isSettled) {
                        val days = FormatUtils.daysDiffFromToday(debt.dueDate) ?: 999
                        val formattedDue = FormatUtils.formatPhoneDate(debt.dueDate, context, str.lang.code, debt.dueDate)
                        Text(
                            text = str.daysTiming(days, formattedDue),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (days < 0) hc.red else hc.gold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (debt.notes.isNotBlank()) {
                        Text(
                            text = debt.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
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
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(str.voucherOriginalDebtLabel, style = MaterialTheme.typography.labelSmall, color = hc.textSecondary)
                                Text(
                                    text = FormatUtils.money(debt.amount, currency),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(str.totalPaidLabel, style = MaterialTheme.typography.labelSmall, color = hc.textSecondary)
                                Text(
                                    text = FormatUtils.money(summary.totalSettled, currency),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = if (summary.totalSettled > 0.009) hc.green else hc.neutral
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(str.remainingLabel, style = MaterialTheme.typography.labelSmall, color = hc.textSecondary)
                                Text(
                                    text = FormatUtils.money(summary.remaining, currency),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSettled) hc.neutral else accentColor
                                )
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isSettled) {
                            Button(
                                onClick = { onSettleClick(summary) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isToMe) hc.green else hc.gold,
                                    contentColor = if (isToMe) Color.White else hc.onGold
                                ),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isToMe) str.collectBtn else str.settlePayBtn, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = { onVoucherClick(summary, null) },
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = hc.gold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.issueVoucherBtn, color = hc.gold)
                        }

                        if (debt.receiptId != null) {
                            OutlinedButton(
                                onClick = { onViewReceipt(debt.receiptId, debt.personName, formattedDate) },
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.Attachment, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(str.viewReceipt)
                            }
                        }
                    }

                    HorizontalDivider(color = hc.cardBorder)

                    Text(
                        text = "${str.settlementHistoryTitle} (${summary.payments.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold
                    )

                    if (summary.payments.isEmpty()) {
                        Text(
                            text = str.noSettlementsYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            summary.payments.forEach { p ->
                                val pDate = FormatUtils.formatPhoneDate(p.date, context, str.lang.code, p.date)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = hc.surfaceElevated,
                                    border = BorderStroke(1.dp, hc.cardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pDate,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                                    color = hc.textPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                if (p.note.isNotBlank()) {
                                                    Text(
                                                        text = p.note,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = hc.textSecondary
                                                    )
                                                }
                                            }
                                            Text(
                                                text = FormatUtils.money(p.amount, currency),
                                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = hc.green
                                            )
                                        }
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilledTonalButton(
                                                onClick = { onVoucherClick(summary, p) },
                                                colors = ButtonDefaults.filledTonalButtonColors(
                                                    containerColor = hc.goldBadgeBg,
                                                    contentColor = hc.gold
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 40.dp)
                                            ) {
                                                Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(str.issueVoucherBtn, style = MaterialTheme.typography.labelSmall)
                                            }
                                            if (p.receiptId != null) {
                                                OutlinedButton(
                                                    onClick = { onViewReceipt(p.receiptId, debt.personName, pDate) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.heightIn(min = 40.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Attachment, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(str.viewReceipt, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            IconButton(
                                                onClick = { onDeletePayment(p) },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = str.delete,
                                                    tint = hc.red,
                                                    modifier = Modifier.size(18.dp)
                                                )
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

        item(key = "person_report_footer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalDebtEditorDialog(
    editing: PersonalDebtEntity?,
    initialPersonName: String,
    initialPhone: String,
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

    var direction by remember(editing) {
        mutableStateOf(editing?.direction ?: DebtDirection.OWED_BY_ME)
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
                        onValueChange = { amountRaw = it },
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
        mutableStateOf(FormatUtils.formatInputNumber(summary.remaining))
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
                        text = "${str.remainingLabel}: ${FormatUtils.money(summary.remaining, currency)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (summary.debt.direction == DebtDirection.OWED_TO_ME) hc.green else hc.red
                    )

                    OutlinedTextField(
                        value = amountRaw,
                        onValueChange = { amountRaw = it },
                        label = { Text(str.paymentAmountRequired) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("settlement_amount_input")
                    )

                    FilterChip(
                        selected = false,
                        onClick = { amountRaw = FormatUtils.formatInputNumber(summary.remaining) },
                        label = { Text("${str.remainingLabel}: ${FormatUtils.money(summary.remaining, currency)}") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = hc.goldBadgeBg,
                            labelColor = hc.gold
                        )
                    )

                    DatePickerField(
                        label = str.paymentDateLabel,
                        value = date,
                        onValueChange = { date = it }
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
