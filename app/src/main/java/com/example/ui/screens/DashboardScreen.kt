package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.local.RecurringExpenseEntity
import com.example.data.util.AppStrings
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.AppSection
import com.example.ui.HesabUiState
import com.example.ui.TransactionTab
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HesabTheme
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    uiState: HesabUiState,
    onOpenBackup: () -> Unit,
    onOpenAddShop: () -> Unit,
    onOpenShops: () -> Unit = onOpenAddShop,
    onOpenQuickTransaction: (TransactionTab) -> Unit,
    onOpenAnalytics: () -> Unit = {},
    onOpenShopStatement: (String) -> Unit,
    onQuickPay: (String) -> Unit,
    onPostRecurring: (RecurringExpenseEntity) -> Unit,
    onPostAllDueRecurring: () -> Unit,
    onViewReceipt: (String, String, String) -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenTransactions: () -> Unit = {},
    onOpenPersonalDebts: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val hidden = uiState.settings.hiddenSections
    val owedShopsCount = remember(uiState.shopBalances) {
        uiState.shopBalances.count { it.balance > 0.009 }
    }
    val creditShopsCount = remember(uiState.shopBalances) {
        uiState.shopBalances.count { it.balance < -0.009 }
    }
    val topShopBalances = remember(uiState.shopBalances) {
        uiState.shopBalances.sortedByDescending { it.balance }.take(3)
    }
    val topDueAlerts = remember(uiState.dueAlerts) {
        uiState.dueAlerts.take(6)
    }
    val recentOps = remember(uiState.recentOperations) {
        uiState.recentOperations.take(5)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.showBackupWarning && AppSection.BACKUP.name !in hidden) {
            item {
                val warnText = if (uiState.settings.lastBackupAt.isNotBlank()) {
                    str.backupWarnOverdue
                } else {
                    str.backupWarnNone
                }
                NoticeBanner(
                    text = warnText,
                    tone = NoticeTone.ERROR,
                    actionLabel = str.navBackup,
                    onAction = onOpenBackup
                )
            }
        }

        item {
            HeroDebtCard(
                netDebt = uiState.netDebt,
                currency = cur,
                owedShopsCount = owedShopsCount,
                creditShopsCount = creditShopsCount,
                str = str
            )
        }

        val hasAnyQuickAction = AppSection.TRANSACTIONS.name !in hidden ||
            AppSection.PERSONAL_DEBTS.name !in hidden ||
            AppSection.SHOPS.name !in hidden ||
            AppSection.ANALYTICS.name !in hidden
        if (hasAnyQuickAction) {
            item {
                QuickActionsStrip(
                    str = str,
                    hiddenSections = hidden,
                    onOpenAddShop = onOpenAddShop,
                    onOpenQuickTransaction = onOpenQuickTransaction,
                    onOpenPersonalDebts = onOpenPersonalDebts,
                    onOpenAnalytics = onOpenAnalytics
                )
            }
        }

        item {
            StatsGrid(
                str = str,
                creditPurchases = FormatUtils.money(uiState.totalCreditPurchases, cur),
                totalPayments = FormatUtils.money(uiState.totalPayments, cur),
                totalExpenses = FormatUtils.money(uiState.totalExpenses, cur),
                shopsSummary = "${uiState.shops.size} · ${FormatUtils.money(uiState.userCredit, cur)}",
                userCreditPositive = uiState.userCredit > 0.009
            )
        }

        if (AppSection.PERSONAL_DEBTS.name !in hidden) {
            item {
                SectionCard(
                    title = str.personalDebtsTitle,
                    trailing = {
                        TextButton(
                            onClick = onOpenPersonalDebts,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("dashboard_open_personal_debts")
                        ) {
                        Text(
                            text = str.viewAllBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = hc.gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPersonalDebts),
                        shape = RoundedCornerShape(12.dp),
                        color = hc.redBadgeBg,
                        border = BorderStroke(1.dp, hc.redBadgeBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = str.netPersonalDebtOwedByMe,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.red
                            )
                            Text(
                                text = FormatUtils.money(uiState.personalOwedByMeRemaining, cur),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = hc.red
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPersonalDebts),
                        shape = RoundedCornerShape(12.dp),
                        color = hc.greenBadgeBg,
                        border = BorderStroke(1.dp, hc.greenBadgeBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = str.netPersonalDebtOwedToMe,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.green
                            )
                            Text(
                                text = FormatUtils.money(uiState.personalOwedToMeRemaining, cur),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = hc.green
                            )
                        }
                    }
                }
            }
        }
        }

        if (uiState.dueRecurringBills.isNotEmpty()) {
            item {
                SectionCard(
                    title = "${str.recurringDueTitle} (${uiState.dueRecurringBills.size})",
                    trailing = {
                        if (uiState.dueRecurringBills.size > 1) {
                            FilledTonalButton(
                                onClick = onPostAllDueRecurring,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = hc.greenBadgeBg,
                                    contentColor = hc.green
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text(str.postAll, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.dueRecurringBills.forEach { bill ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.EventRepeat,
                                            contentDescription = null,
                                            tint = hc.gold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = bill.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = hc.textPrimary
                                            )
                                            Text(
                                                text = buildAnnotatedString {
                                                    append("${FormatUtils.expenseCategoryDisplay(bill.category)} · ")
                                                    withStyle(SpanStyle(color = hc.red, fontWeight = FontWeight.Bold)) {
                                                        append(FormatUtils.money(bill.amount, cur))
                                                    }
                                                    append(" · #${bill.dayOfMonth}")
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                                color = hc.textSecondary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onPostRecurring(bill) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = hc.gold,
                                            contentColor = hc.onGold
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text(str.postNow, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.categoryBudgetStatuses.isNotEmpty()) {
            item {
                SectionCard(title = str.categoryBudgetsTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.categoryBudgetStatuses.forEach { st ->
                            val barColor = when {
                                st.isOverBudget -> hc.red
                                st.isNearLimit -> hc.gold
                                else -> hc.green
                            }
                            val badgeBg = when {
                                st.isOverBudget -> hc.redBadgeBg
                                st.isNearLimit -> hc.goldBadgeBg
                                else -> hc.greenBadgeBg
                            }
                            val badgeBorder = when {
                                st.isOverBudget -> hc.redBadgeBorder
                                st.isNearLimit -> hc.goldBadgeBorder
                                else -> hc.greenBadgeBorder
                            }
                            val badgeFg = when {
                                st.isOverBudget -> hc.red
                                st.isNearLimit -> hc.gold
                                else -> hc.green
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = FormatUtils.expenseCategoryDisplay(st.category),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = hc.textPrimary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        color = if (st.spentThisMonth > 0.009) hc.red else hc.textSecondary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                ) {
                                                    append(FormatUtils.money(st.spentThisMonth, cur))
                                                }
                                                append(" / ${FormatUtils.money(st.monthlyLimit, cur)}")
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = hc.textSecondary
                                        )
                                        StatusBadgePill(
                                            text = "${st.percent}%",
                                            containerColor = badgeBg,
                                            contentColor = badgeFg,
                                            borderColor = badgeBorder
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (st.percent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = barColor,
                                    trackColor = hc.surfaceElevated
                                )
                            }
                        }
                    }
                }
            }
        }

        if (AppSection.TRANSACTIONS.name !in hidden) {
            item {
                SectionCard(
                    title = str.shopDebtSummary,
                trailing = {
                    if (uiState.shopBalances.isNotEmpty()) {
                        TextButton(
                            onClick = onOpenShops,
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(
                                text = "${str.viewAllBtn} (${uiState.shopBalances.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = hc.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            ) {
                if (uiState.shopBalances.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Rounded.Storefront,
                        message = str.noShopsEmpty
                    )
                } else {
                    topShopBalances.forEachIndexed { index, sb ->
                        val balColor = when {
                            sb.balance > 0.009 -> hc.red
                            sb.balance < -0.009 -> hc.green
                            else -> hc.neutral
                        }
                        val statusLabel = when {
                            sb.balance > 0.009 -> str.statusDebtOwed
                            sb.balance < -0.009 -> str.statusCreditYours
                            else -> str.statusSettled
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenShopStatement(sb.shop.id) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${FormatUtils.shopCategoryEmoji(sb.shop.category)} ${sb.shop.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = hc.textPrimary
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = hc.textSecondary)) {
                                            append("${sb.shop.category} · ")
                                        }
                                        withStyle(SpanStyle(color = balColor, fontWeight = FontWeight.SemiBold)) {
                                            append(statusLabel)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = FormatUtils.money(abs(sb.balance), cur),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = balColor
                            )
                        }
                        if (index < topShopBalances.lastIndex) {
                            HorizontalDivider(color = hc.cardBorder)
                        }
                    }
                }
            }
        }
        }

        item {
            val budget = uiState.settings.monthlyBudget
            val overBudget = budget > 0.0 && uiState.monthlySpend > budget
            SectionCard(
                title = str.monthlyBudgetTitle,
                trailing = if (budget <= 0.0) {
                    {
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(str.setBudgetBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                } else null
            ) {
                if (budget > 0.0) {
                    val pct = ((uiState.monthlySpend / budget) * 100.0).roundToInt()
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = if (uiState.monthlySpend > 0.009) hc.red else hc.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(FormatUtils.money(uiState.monthlySpend, cur))
                            }
                            append(" / ${FormatUtils.money(budget, cur)} ($pct%)")
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = hc.textSecondary
                    )
                } else {
                    Text(
                        text = str.noMonthlyBudgetHint,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = hc.textSecondary
                    )
                }
                if (budget > 0.0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (uiState.budgetPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        color = if (overBudget) hc.red else hc.green,
                        trackColor = hc.surfaceElevated
                    )
                }
            }
        }

        if (AppSection.TRANSACTIONS.name !in hidden) {
            item {
                SectionCard(
                    title = if (uiState.dueAlerts.size > 6) "${str.dueAlertsTitle} (6 / ${uiState.dueAlerts.size})" else str.dueAlertsTitle
            ) {
                if (uiState.dueAlerts.isEmpty()) {
                    Text(
                        text = str.noDueAlerts,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topDueAlerts.forEach { alert ->
                            val sb = alert.shopBalance
                            val d = alert.daysRemaining
                            val timingText = str.daysTiming(d, FormatUtils.formatPhoneDate(sb.shop.dueDate, context, str.lang.code))
                            val isOverdue = d < 0
                            val bg = if (isOverdue) hc.redBadgeBg else hc.goldBadgeBg
                            val border = if (isOverdue) hc.redBadgeBorder else hc.goldBadgeBorder
                            val fg = if (isOverdue) hc.red else hc.gold

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, border)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sb.shop.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = hc.textPrimary
                                            )
                                            Text(
                                                text = timingText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = fg
                                            )
                                        }
                                        Text(
                                            text = FormatUtils.money(sb.balance, cur),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = hc.red
                                        )
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onQuickPay(sb.shop.id) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = hc.gold,
                                                contentColor = hc.onGold
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text(str.quickPay, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                        if (sb.shop.phone.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    runCatching {
                                                        context.startActivity(
                                                            Intent(
                                                                Intent.ACTION_DIAL,
                                                                Uri.fromParts("tel", sb.shop.phone.trim(), null)
                                                            )
                                                        )
                                                    }
                                                },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.heightIn(min = 44.dp)
                                            ) {
                                                Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(str.call, style = MaterialTheme.typography.labelMedium)
                                            }
                                            val waUrl = FormatUtils.buildWhatsAppUrl(
                                                sb.shop.phone,
                                                str.whatsAppReminder(
                                                    sb.shop.name,
                                                    FormatUtils.money(sb.balance, cur),
                                                    sb.shop.dueDate
                                                )
                                            )
                                            if (waUrl != null) {
                                                FilledTonalButton(
                                                    onClick = {
                                                        runCatching {
                                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                                        }
                                                    },
                                                    colors = ButtonDefaults.filledTonalButtonColors(
                                                        containerColor = hc.greenBadgeBg,
                                                        contentColor = hc.green
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier.heightIn(min = 44.dp)
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(str.whatsapp, style = MaterialTheme.typography.labelMedium)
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

        if (AppSection.TRANSACTIONS.name !in hidden) {
            item {
                SectionCard(
                    title = str.recentOpsTitle,
                trailing = {
                    if (uiState.recentOperations.isNotEmpty()) {
                        TextButton(
                            onClick = onOpenTransactions,
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(
                                text = str.viewAllOpsBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = hc.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            ) {
                if (recentOps.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        message = str.noRecentOps
                    )
                } else {
                    recentOps.forEachIndexed { index, op ->
                        val dateText = FormatUtils.formatPhoneDate(op.date, context, str.lang.code, op.date)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = op.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = hc.textPrimary
                                )
                                Text(
                                    text = "$dateText · ${op.subtitle}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = hc.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (op.receiptId != null) {
                                    FilledTonalButton(
                                        onClick = { onViewReceipt(op.receiptId, op.title, op.date) },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = hc.greenBadgeBg,
                                            contentColor = hc.green
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text(str.receiptShort, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(
                                    text = "${op.sign}${FormatUtils.money(op.amount, cur)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = if (op.isPositive) hc.green else hc.red
                                )
                            }
                        }
                        if (index < recentOps.lastIndex) {
                            HorizontalDivider(color = hc.cardBorder)
                        }
                    }
                }
            }
        }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BmSoftBrandText(
                    prefix = "${str.appName} · ",
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun QuickActionsStrip(
    str: AppStrings,
    hiddenSections: Set<String>,
    onOpenAddShop: () -> Unit,
    onOpenQuickTransaction: (TransactionTab) -> Unit,
    onOpenPersonalDebts: () -> Unit,
    onOpenAnalytics: () -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (AppSection.TRANSACTIONS.name !in hiddenSections) {
            item {
                QuickActionChip(
                    label = str.quickPurchase,
                    icon = Icons.Rounded.ShoppingBag,
                    onClick = { onOpenQuickTransaction(TransactionTab.PURCHASES) },
                    isPrimary = true,
                    testTag = "quick_add_purchase"
                )
            }
            item {
                QuickActionChip(
                    label = str.quickPayment,
                    icon = Icons.Rounded.Payments,
                    onClick = { onOpenQuickTransaction(TransactionTab.PAYMENTS) },
                    isPrimary = false,
                    testTag = "quick_add_payment"
                )
            }
            item {
                QuickActionChip(
                    label = str.quickExpense,
                    icon = Icons.Rounded.Receipt,
                    onClick = { onOpenQuickTransaction(TransactionTab.EXPENSES) },
                    isPrimary = false,
                    testTag = "quick_add_expense"
                )
            }
        }
        if (AppSection.PERSONAL_DEBTS.name !in hiddenSections) {
            item {
                QuickActionChip(
                    label = str.navPersonalDebtsShort,
                    icon = Icons.Rounded.RequestQuote,
                    onClick = onOpenPersonalDebts,
                    isPrimary = false,
                    testTag = "quick_open_personal_debts"
                )
            }
        }
        if (AppSection.TRANSACTIONS.name !in hiddenSections) {
            item {
                QuickActionChip(
                    label = str.quickShop,
                    icon = Icons.Rounded.AddBusiness,
                    onClick = onOpenAddShop,
                    isPrimary = false,
                    testTag = "quick_add_shop"
                )
            }
        }
        if (AppSection.ANALYTICS.name !in hiddenSections) {
            item {
                QuickActionChip(
                    label = str.navAnalyticsShort,
                    icon = Icons.Rounded.Insights,
                    onClick = onOpenAnalytics,
                    isPrimary = false,
                    testTag = "quick_open_analytics"
                )
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    isPrimary: Boolean,
    testTag: String
) {
    val hc = HesabTheme.colors
    if (isPrimary) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hc.gold,
                contentColor = hc.onGold
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag(testTag)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    } else {
        FilledTonalButton(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = hc.card,
                contentColor = hc.textPrimary
            ),
            border = BorderStroke(1.dp, hc.cardBorder),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag(testTag)
        ) {
            Icon(icon, contentDescription = null, tint = hc.gold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroDebtCard(
    netDebt: Double,
    currency: String,
    owedShopsCount: Int,
    creditShopsCount: Int,
    str: AppStrings
) {
    val hc = HesabTheme.colors
    val statusText = when {
        netDebt > 0.009 -> str.statusDebtOwed
        netDebt < -0.009 -> str.statusCreditYours
        else -> str.statusSettled
    }
    val statusBg = when {
        netDebt > 0.009 -> if (hc.isDark) Color(0x26EF4444) else hc.redBadgeBg
        netDebt < -0.009 -> hc.greenBadgeBg
        else -> hc.neutralBadgeBg
    }
    val statusBorder = when {
        netDebt > 0.009 -> if (hc.isDark) Color(0x4DEF4444) else hc.redBadgeBorder
        netDebt < -0.009 -> hc.greenBadgeBorder
        else -> hc.neutralBadgeBorder
    }
    val statusFg = when {
        netDebt > 0.009 -> if (hc.isDark) Color(0xFFFCA5A5) else hc.red
        netDebt < -0.009 -> hc.green
        else -> hc.neutral
    }

    val cardBgBrush = if (hc.isDark) {
        Brush.linearGradient(colors = listOf(Color(0xFF132238), Color(0xFF1E293B)))
    } else {
        Brush.linearGradient(colors = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
    }
    val cardBorderColor = if (hc.isDark) Color(0x59E5B54B) else Color(0xFFE5B54B)
    val titleColor = if (hc.isDark) Color(0xFFF8FAFC) else Color(0xFF1E293B)
    val amountColor = when {
        netDebt < -0.009 -> hc.green
        netDebt > 0.009 -> hc.red
        else -> if (hc.isDark) Color(0xFFFFFFFF) else Color(0xFF1E293B)
    }
    val subTextColor = if (hc.isDark) hc.gold else Color(0xFF92400E)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_debt_card"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, cardBorderColor),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
                .drawBehind {
                    val center = Offset(size.width * 0.08f, size.height * 0.1f)
                    drawCircle(
                        color = hc.gold.copy(alpha = if (hc.isDark) 0.10f else 0.16f),
                        radius = 85.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = hc.gold.copy(alpha = if (hc.isDark) 0.04f else 0.07f),
                        radius = 120.dp.toPx(),
                        center = center,
                        style = Stroke(width = 18.dp.toPx())
                    )
                }
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str.heroDebtTitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = titleColor,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadgePill(
                        text = statusText,
                        containerColor = statusBg,
                        contentColor = statusFg,
                        borderColor = statusBorder
                    )
                }

                Text(
                    text = FormatUtils.money(abs(netDebt), currency),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 30.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )

                Text(
                    text = str.heroDebtSub,
                    fontSize = 12.sp,
                    color = subTextColor
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeroPill(
                        label = "${str.owedShopsCountLabel}: ",
                        countText = "$owedShopsCount",
                        countColor = if (owedShopsCount > 0) hc.red else null
                    )
                    HeroPill(
                        label = "${str.creditShopsCountLabel}: ",
                        countText = "$creditShopsCount",
                        countColor = if (creditShopsCount > 0) hc.green else null
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPill(label: String, countText: String, countColor: Color? = null) {
    val hc = HesabTheme.colors
    val baseColor = if (hc.isDark) Color(0xFFF8FAFC) else Color(0xFF1E293B)
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (hc.isDark) Color(0xFF1A2A3E) else Color(0xFFFFFFFF),
        border = BorderStroke(1.dp, if (hc.isDark) Color(0xFF2B3F56) else Color(0xFFE5B54B))
    ) {
        Text(
            text = buildAnnotatedString {
                append(label)
                withStyle(
                    SpanStyle(
                        color = countColor ?: baseColor,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(countText)
                }
            },
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = baseColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun StatsGrid(
    str: AppStrings,
    creditPurchases: String,
    totalPayments: String,
    totalExpenses: String,
    shopsSummary: String,
    userCreditPositive: Boolean
) {
    val hc = HesabTheme.colors
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(str.statCreditPurchases, creditPurchases, valueColor = hc.red, modifier = Modifier.weight(1f))
                StatTile(str.statPayments, totalPayments, valueColor = hc.green, modifier = Modifier.weight(1f))
                StatTile(str.statCashExpenses, totalExpenses, valueColor = hc.red, modifier = Modifier.weight(1f))
                StatTile(str.statShopsCredit, shopsSummary, valueColor = if (userCreditPositive) hc.green else hc.textPrimary, modifier = Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(str.statCreditPurchases, creditPurchases, valueColor = hc.red, modifier = Modifier.weight(1f))
                    StatTile(str.statPayments, totalPayments, valueColor = hc.green, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(str.statCashExpenses, totalExpenses, valueColor = hc.red, modifier = Modifier.weight(1f))
                    StatTile(str.statShopsCredit, shopsSummary, valueColor = if (userCreditPositive) hc.green else hc.textPrimary, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = HesabTheme.colors.textPrimary
) {
    val hc = HesabTheme.colors
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = hc.card),
        border = BorderStroke(1.dp, hc.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (hc.isDark) 0.dp else 1.dp)
    ) {
        val str = LocalAppStrings.current
        Column(modifier = Modifier.padding(14.dp)) {
            val styledLabel = buildAnnotatedString {
                val creditIdx = label.indexOf(str.statusCreditYours)
                if (creditIdx >= 0) {
                    append(label.substring(0, creditIdx))
                    withStyle(SpanStyle(color = hc.green, fontWeight = FontWeight.SemiBold)) {
                        append(str.statusCreditYours)
                    }
                    append(label.substring(creditIdx + str.statusCreditYours.length))
                } else {
                    append(label)
                }
            }
            Text(
                text = styledLabel,
                style = MaterialTheme.typography.bodySmall,
                color = hc.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}
