package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.util.AppLanguage
import com.example.data.util.AppStrings
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.DoubleEntryAuditCard
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.MonthlyAnalyticsChart
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HesabTheme
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.roundToInt

private data class DecisionRecommendation(
    val title: String,
    val body: String,
    val isWarning: Boolean,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

@Composable
fun AnalyticsScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onQuickPay: (String) -> Unit,
    onOpenShopStatement: (String) -> Unit,
    onOpenReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val cur = uiState.settings.currency
    val aq = uiState.screenSearchQuery.trim().lowercase()

    val cal = remember { Calendar.getInstance() }
    val elapsedDays = remember(cal) { cal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1) }
    val totalDaysInMonth = remember(cal) { cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(28) }
    val remainingDays = (totalDaysInMonth - elapsedDays).coerceAtLeast(1)

    val dailyAvgSpend = uiState.monthlySpend / elapsedDays.toDouble()
    val projectedMonthSpend = dailyAvgSpend * totalDaysInMonth.toDouble()
    val budget = uiState.settings.monthlyBudget
    val safeDailyLimit = if (budget > 0.0) {
        ((budget - uiState.monthlySpend).coerceAtLeast(0.0)) / remainingDays.toDouble()
    } else 0.0

    val overdueCount = remember(uiState.dueAlerts) { uiState.dueAlerts.count { it.daysRemaining < 0 } }
    val soonDueCount = remember(uiState.dueAlerts) { uiState.dueAlerts.count { it.daysRemaining in 0..3 } }
    val overBudgetCats = remember(uiState.categoryBudgetStatuses) {
        uiState.categoryBudgetStatuses.count { it.isOverBudget }
    }

    val healthScore = remember(
        uiState.repaymentRatioPercent,
        overdueCount,
        soonDueCount,
        uiState.monthlySpend,
        budget,
        overBudgetCats
    ) {
        var score = 100
        if (uiState.repaymentRatioPercent < 80) {
            score -= ((80 - uiState.repaymentRatioPercent) * 0.45).roundToInt().coerceAtMost(28)
        }
        score -= (overdueCount * 12).coerceAtMost(30)
        score -= (soonDueCount * 4).coerceAtMost(10)
        if (budget > 0.0) {
            val pct = (uiState.monthlySpend / budget) * 100.0
            when {
                pct > 100.0 -> score -= 18
                pct > 85.0 -> score -= 8
            }
        }
        score -= (overBudgetCats * 6).coerceAtMost(12)
        score.coerceIn(10, 100)
    }

    val topDebtShops = remember(uiState.shopBalances) {
        uiState.shopBalances.filter { it.balance > 0.009 }.sortedByDescending { it.balance }
    }
    val totalPositiveDebt = remember(topDebtShops) {
        topDebtShops.sumOf { it.balance }.coerceAtLeast(0.0)
    }

    val currentMonthTrend = uiState.monthlyTrends.lastOrNull()
    val prevMonthTrend = uiState.monthlyTrends.getOrNull(uiState.monthlyTrends.size - 2)

    val recommendations = remember(
        uiState.dueAlerts,
        topDebtShops,
        projectedMonthSpend,
        budget,
        uiState.monthlySpend,
        uiState.categoryBudgetStatuses,
        uiState.dueRecurringBills,
        cur,
        str.lang
    ) {
        buildList {
            val urgentDue = uiState.dueAlerts.firstOrNull { it.daysRemaining < 0 }
            if (urgentDue != null) {
                val sb = urgentDue.shopBalance
                val daysLate = abs(urgentDue.daysRemaining)
                add(
                    DecisionRecommendation(
                        title = when (str.lang) {
                            AppLanguage.AR -> "أولوية سداد عاجلة: ${sb.shop.name}"
                            AppLanguage.EN -> "Urgent Overdue Payment: ${sb.shop.name}"
                            AppLanguage.FR -> "Paiement en retard urgent : ${sb.shop.name}"
                        },
                        body = when (str.lang) {
                            AppLanguage.AR -> "تأخر السداد $daysLate يوم بمبلغ ${FormatUtils.money(sb.balance, cur)}. يُنصح بتسديد دفعة الآن لتجنب تراكم الدين."
                            AppLanguage.EN -> "$daysLate days overdue with balance ${FormatUtils.money(sb.balance, cur)}. Paying now prevents debt buildup."
                            AppLanguage.FR -> "$daysLate jours de retard pour ${FormatUtils.money(sb.balance, cur)}. Réglez une tranche maintenant."
                        },
                        isWarning = true,
                        actionLabel = str.quickPay,
                        onAction = { onQuickPay(sb.shop.id) }
                    )
                )
            }

            if (budget > 0.0 && projectedMonthSpend > budget * 1.02) {
                add(
                    DecisionRecommendation(
                        title = when (str.lang) {
                            AppLanguage.AR -> "تنبيه وتيرة الصرف الشهري"
                            AppLanguage.EN -> "Monthly Spending Pace Alert"
                            AppLanguage.FR -> "Alerte rythme de dépenses"
                        },
                        body = when (str.lang) {
                            AppLanguage.AR -> "بالمعدل الحالي (${FormatUtils.money(dailyAvgSpend, cur)}/يوم) قد يصل الصرف إلى ${FormatUtils.money(projectedMonthSpend, cur)} متجاوزاً الميزانية. الحد الآمن لبقية الشهر: ${FormatUtils.money(safeDailyLimit, cur)}/يوم."
                            AppLanguage.EN -> "At ${FormatUtils.money(dailyAvgSpend, cur)}/day, month-end spend projects to ${FormatUtils.money(projectedMonthSpend, cur)} over your budget. Safe daily limit: ${FormatUtils.money(safeDailyLimit, cur)}/day."
                            AppLanguage.FR -> "À ${FormatUtils.money(dailyAvgSpend, cur)}/j, la fin de mois atteindra ${FormatUtils.money(projectedMonthSpend, cur)}. Plafond sûr : ${FormatUtils.money(safeDailyLimit, cur)}/j."
                        },
                        isWarning = true
                    )
                )
            } else if (budget <= 0.0 && uiState.monthlySpend > 0.0) {
                add(
                    DecisionRecommendation(
                        title = when (str.lang) {
                            AppLanguage.AR -> "حدد ميزانية شهرية للتحكم الأفضل"
                            AppLanguage.EN -> "Set a Monthly Budget Target"
                            AppLanguage.FR -> "Définir un budget mensuel"
                        },
                        body = when (str.lang) {
                            AppLanguage.AR -> "تحديد سقف ميزانية شهرية في الإعدادات يمنحك تنبيهاً مبكراً والحد الآمن للصرف اليومي."
                            AppLanguage.EN -> "Setting a monthly budget in Settings unlocks real-time safe daily spending limits."
                            AppLanguage.FR -> "Définir un budget mensuel dans Paramètres active le calcul du plafond quotidien sûr."
                        },
                        isWarning = false,
                        actionLabel = str.setBudgetBtn,
                        onAction = onOpenSettings
                    )
                )
            }

            val topOverCat = uiState.categoryBudgetStatuses.firstOrNull { it.isOverBudget || it.isNearLimit }
            if (topOverCat != null) {
                add(
                    DecisionRecommendation(
                        title = when (str.lang) {
                            AppLanguage.AR -> "ضبط سقف تصنيف: ${topOverCat.category}"
                            AppLanguage.EN -> "Category Cap Alert: ${topOverCat.category}"
                            AppLanguage.FR -> "Plafond catégorie : ${topOverCat.category}"
                        },
                        body = when (str.lang) {
                            AppLanguage.AR -> "وصل الصرف إلى ${topOverCat.percent}% من السقف المحدد (${FormatUtils.money(topOverCat.spentThisMonth, cur)} / ${FormatUtils.money(topOverCat.monthlyLimit, cur)})."
                            AppLanguage.EN -> "Spending reached ${topOverCat.percent}% of its limit (${FormatUtils.money(topOverCat.spentThisMonth, cur)} / ${FormatUtils.money(topOverCat.monthlyLimit, cur)})."
                            AppLanguage.FR -> "Les dépenses atteignent ${topOverCat.percent}% du plafond (${FormatUtils.money(topOverCat.spentThisMonth, cur)} / ${FormatUtils.money(topOverCat.monthlyLimit, cur)})."
                        },
                        isWarning = true
                    )
                )
            }

            if (topDebtShops.isNotEmpty() && totalPositiveDebt > 0.0) {
                val topShop = topDebtShops.first()
                val pct = ((topShop.balance / totalPositiveDebt) * 100.0).roundToInt()
                if (pct >= 45 && topDebtShops.size > 1) {
                    add(
                        DecisionRecommendation(
                            title = when (str.lang) {
                                AppLanguage.AR -> "تركّز الدين في محل واحد ($pct%)"
                                AppLanguage.EN -> "High Debt Concentration ($pct%)"
                                AppLanguage.FR -> "Forte concentration de dette ($pct%)"
                            },
                            body = when (str.lang) {
                                AppLanguage.AR -> "${topShop.shop.name} يستحوذ على $pct% من إجمالي ديونك (${FormatUtils.money(topShop.balance, cur)}). سداد جزء منه يخفض العبء سريعاً."
                                AppLanguage.EN -> "${topShop.shop.name} holds $pct% of your total debt (${FormatUtils.money(topShop.balance, cur)}). Focusing payoff here reduces pressure fastest."
                                AppLanguage.FR -> "${topShop.shop.name} représente $pct% de vos dettes (${FormatUtils.money(topShop.balance, cur)})."
                            },
                            isWarning = false,
                            actionLabel = str.statementBtn,
                            onAction = { onOpenShopStatement(topShop.shop.id) }
                        )
                    )
                }
            }

            if (isEmpty()) {
                add(
                    DecisionRecommendation(
                        title = when (str.lang) {
                            AppLanguage.AR -> "الوضع المالي مستقر ومتوازن"
                            AppLanguage.EN -> "Your Finances Look Healthy & Balanced"
                            AppLanguage.FR -> "Situation financière stable et équilibrée"
                        },
                        body = when (str.lang) {
                            AppLanguage.AR -> "لا توجد ديون متأخرة أو تجاوزات في الميزانية. استمر في متابعة السجلات والنسخ الاحتياطي الأسبوعي."
                            AppLanguage.EN -> "No overdue payments or budget overruns detected. Keep recording daily activity and weekly backups."
                            AppLanguage.FR -> "Aucun retard de paiement ni dépassement budgétaire détecté."
                        },
                        isWarning = false
                    )
                )
            }
        }
    }

    val filteredDebtShops = remember(topDebtShops, aq) {
        if (aq.isEmpty()) topDebtShops.take(5)
        else topDebtShops.filter {
            it.shop.name.lowercase().contains(aq) ||
                it.shop.category.lowercase().contains(aq) ||
                FormatUtils.shopCategoryDisplay(it.shop.category).lowercase().contains(aq)
        }
    }
    val filteredRecs = remember(recommendations, aq) {
        if (aq.isEmpty()) recommendations
        else recommendations.filter {
            it.title.lowercase().contains(aq) || it.body.lowercase().contains(aq)
        }
    }
    val filteredExpensesBreakdown = remember(uiState.monthExpenseBreakdown, aq) {
        if (aq.isEmpty()) uiState.monthExpenseBreakdown
        else uiState.monthExpenseBreakdown.filter {
            it.category.lowercase().contains(aq) ||
                FormatUtils.expenseCategoryDisplay(it.category).lowercase().contains(aq)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "analytics_search_bar") {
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
                    testTagPrefix = "analytics",
                    onDismissSearch = onDismissSearch
                )
            }
        }
        item(key = "analytics_export_and_audit") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerExportActionBar(
                    onPreviewPdf = onPreviewReport,
                    onPrint = onPrintReport,
                    onSharePdf = onSharePdf,
                    onShareText = onShareText,
                    testTagPrefix = "analytics_export"
                )
                if (uiState.settings.showDoubleEntryBalance) {
                    DoubleEntryAuditCard(
                        totalDebit = uiState.trialBalance.totalDebit,
                        totalCredit = uiState.trialBalance.totalCredit,
                        entryCount = uiState.trialBalance.entryCount,
                        isBalanced = uiState.trialBalance.isBalanced,
                        currency = cur,
                        onPreviewReport = onPreviewReport
                    )
                }
            }
        }
        item {
            HealthScoreHeroCard(
                score = healthScore,
                repaymentRatio = uiState.repaymentRatioPercent,
                activeDebtShops = uiState.activeDebtShopsCount,
                overdueCount = overdueCount,
                str = str,
                onOpenReports = onOpenReports
            )
        }

        item {
            ExecutiveSummaryAnalyticsCard(
                uiState = uiState,
                currency = cur,
                str = str
            )
        }

        if (aq.isEmpty() || filteredRecs.isNotEmpty()) {
            item {
                SectionCard(
                    title = str.recommendationsTitle,
                    trailing = {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            tint = hc.gold
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredRecs.forEach { rec ->
                        val bg = if (rec.isWarning) hc.redBadgeBg else hc.greenBadgeBg
                        val border = if (rec.isWarning) hc.redBadgeBorder else hc.greenBadgeBorder
                        val fg = if (rec.isWarning) hc.red else hc.green
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = hc.surfaceElevated,
                            border = BorderStroke(1.dp, border)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = bg
                                    ) {
                                        Icon(
                                            imageVector = if (rec.isWarning) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = fg,
                                            modifier = Modifier.padding(5.dp).size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = rec.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = hc.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = rec.body,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = hc.textSecondary
                                )
                                if (rec.actionLabel != null && rec.onAction != null) {
                                    Button(
                                        onClick = rec.onAction,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = hc.gold,
                                            contentColor = hc.onGold
                                        ),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text(rec.actionLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        if (currentMonthTrend != null && prevMonthTrend != null) {
            item {
                SectionCard(title = str.monthComparisonTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MonthCompareRow(
                            label = str.purchasesWord,
                            currentVal = currentMonthTrend.purchases,
                            prevVal = prevMonthTrend.purchases,
                            currency = cur,
                            vsLabel = prevMonthTrend.label,
                            higherIsBad = true,
                            amountColor = hc.red,
                            str = str
                        )
                        HorizontalDivider(color = hc.cardBorder)
                        MonthCompareRow(
                            label = str.paymentsWord,
                            currentVal = currentMonthTrend.payments,
                            prevVal = prevMonthTrend.payments,
                            currency = cur,
                            vsLabel = prevMonthTrend.label,
                            higherIsBad = false,
                            amountColor = hc.green,
                            str = str
                        )
                        HorizontalDivider(color = hc.cardBorder)
                        MonthCompareRow(
                            label = str.expensesWord,
                            currentVal = currentMonthTrend.expenses,
                            prevVal = prevMonthTrend.expenses,
                            currency = cur,
                            vsLabel = prevMonthTrend.label,
                            higherIsBad = true,
                            amountColor = hc.red,
                            str = str
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = str.spendingPaceTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsMetricBox(
                            label = str.dailyAvgLabel,
                            value = FormatUtils.money(dailyAvgSpend, cur),
                            color = if (dailyAvgSpend > 0.009) hc.red else hc.neutral,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsMetricBox(
                            label = str.projectedMonthLabel,
                            value = FormatUtils.money(projectedMonthSpend, cur),
                            color = if (projectedMonthSpend > 0.009) hc.red else hc.neutral,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (budget > 0.0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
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
                                Text(
                                    text = str.safeDailyLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = hc.textSecondary
                                )
                                Text(
                                    text = FormatUtils.money(safeDailyLimit, cur),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = if (safeDailyLimit <= 0.0) hc.red else hc.green
                                )
                            }
                        }
                    }
                    Text(
                        text = str.paceDisclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = hc.textSecondary
                    )
                }
            }
        }

        item {
            MonthlyAnalyticsChart(
                trends = uiState.monthlyTrends,
                currency = cur
            )
        }

        item {
            SectionCard(title = str.debtPriorityTitle) {
                if (filteredDebtShops.isEmpty()) {
                    EmptyStateBox(
                        icon = if (aq.isNotEmpty()) Icons.Rounded.Search else Icons.Rounded.Payments,
                        message = if (aq.isNotEmpty()) str.noSearchResults else str.statusSettled
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredDebtShops.forEachIndexed { idx, sb ->
                            val sharePct = if (totalPositiveDebt > 0.0) {
                                ((sb.balance / totalPositiveDebt) * 100.0).roundToInt().coerceIn(0, 100)
                            } else 0
                            val daysDiff = FormatUtils.daysDiffFromToday(sb.shop.dueDate)
                            val dueLabel = if (sb.shop.dueDate.isNotBlank()) {
                                val formattedDate = FormatUtils.formatPhoneDate(sb.shop.dueDate, context, str.lang.code)
                                if (daysDiff != null && daysDiff < 0) {
                                    str.daysTiming(daysDiff, formattedDate)
                                } else {
                                    formattedDate
                                }
                            } else FormatUtils.shopCategoryDisplay(sb.shop.category)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${sb.shop.name}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = hc.textPrimary
                                        )
                                        Text(
                                            text = "$dueLabel · ${str.shareOfDebtLabel}: $sharePct%",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = if (daysDiff != null && daysDiff < 0) hc.red else hc.textSecondary
                                        )
                                    }
                                    Text(
                                        text = FormatUtils.money(sb.balance, cur),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = hc.red
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (sharePct / 100f).coerceIn(0.03f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = if (daysDiff != null && daysDiff < 0) hc.red else hc.gold,
                                    trackColor = hc.surfaceElevated
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onQuickPay(sb.shop.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text(str.quickPay, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenShopStatement(sb.shop.id) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text(str.statementBtn, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                            if (idx < filteredDebtShops.lastIndex) {
                                HorizontalDivider(color = hc.cardBorder)
                            }
                        }
                    }
                }
            }
        }

        item {
            val totalPur = uiState.allTimeTotalPurchases
            val cashPaid = uiState.allTimePaidAtPurchase.coerceIn(0.0, totalPur)
            val creditAdded = (totalPur - cashPaid).coerceAtLeast(0.0)
            val cashPct = if (totalPur > 0.0) ((cashPaid / totalPur) * 100.0).roundToInt() else 0
            val creditPct = if (totalPur > 0.0) (100 - cashPct).coerceAtLeast(0) else 0

            SectionCard(title = str.cashVsCreditTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsMetricBox(
                            label = "${str.cashWord} ($cashPct%)",
                            value = FormatUtils.money(cashPaid, cur),
                            color = if (cashPaid > 0.009) hc.red else hc.neutral,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsMetricBox(
                            label = "${str.creditWord} ($creditPct%)",
                            value = FormatUtils.money(creditAdded, cur),
                            color = if (creditAdded > 0.009) hc.red else hc.neutral,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (totalPur > 0.0) (cashPaid / totalPur).toFloat().coerceIn(0f, 1f) else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        color = if (cashPaid > 0.009) hc.red else hc.surfaceElevated,
                        trackColor = if (totalPur > 0.0) hc.red.copy(alpha = 0.25f) else hc.surfaceElevated
                    )
                }
            }
        }

        if (filteredExpensesBreakdown.isNotEmpty() || (aq.isEmpty() && uiState.activeRecurringMonthlyTotal > 0.0)) {
            item {
                SectionCard(
                    title = str.expenseBreakdownTitle,
                    trailing = {
                        if (uiState.activeRecurringMonthlyTotal > 0.0) {
                            StatusBadgePill(
                                text = FormatUtils.money(uiState.activeRecurringMonthlyTotal, cur),
                                containerColor = hc.redBadgeBg,
                                contentColor = hc.red,
                                borderColor = hc.redBadgeBorder
                            )
                        }
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (uiState.activeRecurringMonthlyTotal > 0.0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = hc.red,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        append("${str.recurringLoadTitle}: ")
                                        withStyle(SpanStyle(color = hc.red, fontWeight = FontWeight.Bold)) {
                                            append(FormatUtils.money(uiState.activeRecurringMonthlyTotal, cur))
                                        }
                                        append(" (${uiState.dueRecurringBills.size} ${str.billPendingThisMonth})")
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = hc.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (filteredExpensesBreakdown.isNotEmpty()) {
                                HorizontalDivider(color = hc.cardBorder)
                            }
                        }
                        filteredExpensesBreakdown.forEach { cat ->
                            val barColor = when {
                                cat.percent >= 45 -> hc.red
                                cat.percent >= 25 -> hc.gold
                                else -> hc.red.copy(alpha = 0.65f)
                            }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = FormatUtils.expenseCategoryDisplay(cat.category),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = hc.textPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${FormatUtils.money(cat.total, cur)} (${cat.percent}%)",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = if (cat.total > 0.009) hc.red else hc.neutral
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { (cat.percent.coerceAtLeast(4) / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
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

        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BmSoftBrandText(fontSize = 13.sp)
                    Text(
                        text = str.appName,
                        style = MaterialTheme.typography.labelMedium,
                        color = hc.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthScoreHeroCard(
    score: Int,
    repaymentRatio: Int,
    activeDebtShops: Int,
    overdueCount: Int,
    str: AppStrings,
    onOpenReports: () -> Unit
) {
    val hc = HesabTheme.colors
    val gradeText = when {
        score >= 85 -> when (str.lang) {
            AppLanguage.AR -> "ممتاز"
            AppLanguage.EN -> "Excellent"
            AppLanguage.FR -> "Excellent"
        }
        score >= 65 -> when (str.lang) {
            AppLanguage.AR -> "جيد"
            AppLanguage.EN -> "Good"
            AppLanguage.FR -> "Bon"
        }
        score >= 45 -> when (str.lang) {
            AppLanguage.AR -> "يحتاج متابعة"
            AppLanguage.EN -> "Fair"
            AppLanguage.FR -> "Moyen"
        }
        else -> when (str.lang) {
            AppLanguage.AR -> "حرج"
            AppLanguage.EN -> "Needs Attention"
            AppLanguage.FR -> "Critique"
        }
    }
    val gradeBg = when {
        score >= 80 -> hc.greenBadgeBg
        score >= 55 -> hc.goldBadgeBg
        else -> hc.redBadgeBg
    }
    val gradeFg = when {
        score >= 80 -> hc.green
        score >= 55 -> hc.gold
        else -> hc.red
    }
    val gradeBorder = when {
        score >= 80 -> hc.greenBadgeBorder
        score >= 55 -> hc.goldBadgeBorder
        else -> hc.redBadgeBorder
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analytics_health_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = hc.card),
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0E1A2B),
                            Color(0xFF142030)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str.healthScoreTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFF8FAFC),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${str.healthRepaymentRate}: $repaymentRatio% · ${str.healthActiveShops}: $activeDebtShops" +
                                if (overdueCount > 0) " · !$overdueCount" else "",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = Color(0xFF94A3B8)
                        )
                    }
                    StatusBadgePill(
                        text = "$score / 100 · $gradeText",
                        containerColor = gradeBg,
                        contentColor = gradeFg,
                        borderColor = gradeBorder
                    )
                }

                LinearProgressIndicator(
                    progress = { (score / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = hc.gold,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )

                Button(
                    onClick = onOpenReports,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = hc.gold,
                        contentColor = hc.onGold
                    ),
                    modifier = Modifier
                        .heightIn(min = 46.dp)
                        .testTag("analytics_open_reports_button")
                ) {
                    Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(str.openReportsShortcut, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MonthCompareRow(
    label: String,
    currentVal: Double,
    prevVal: Double,
    currency: String,
    vsLabel: String,
    higherIsBad: Boolean,
    amountColor: Color,
    str: AppStrings
) {
    val hc = HesabTheme.colors
    val hasPrev = prevVal > 0.009
    val isNewThisMonth = !hasPrev && currentVal > 0.009
    val diffPct = if (hasPrev) {
        (((currentVal - prevVal) / prevVal) * 100.0).roundToInt()
    } else 0
    val sign = if (diffPct > 0) "+" else ""
    val isGood = if (higherIsBad) diffPct <= 0 else diffPct >= 0
    val badgeBg = when {
        isNewThisMonth -> hc.goldBadgeBg
        diffPct == 0 -> hc.neutralBadgeBg
        isGood -> hc.greenBadgeBg
        else -> hc.redBadgeBg
    }
    val badgeFg = when {
        isNewThisMonth -> hc.gold
        diffPct == 0 -> hc.neutral
        isGood -> hc.green
        else -> hc.red
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = hc.textPrimary
            )
            Text(
                text = buildAnnotatedString {
                    append("$vsLabel: ")
                    withStyle(
                        SpanStyle(
                            color = if (prevVal > 0.009) amountColor else hc.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(FormatUtils.money(prevVal, currency))
                    }
                },
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = hc.textSecondary
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = FormatUtils.money(currentVal, currency),
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (currentVal > 0.009) amountColor else hc.neutral
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = badgeBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (isNewThisMonth) {
                        Text(
                            text = str.newThisMonthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg
                        )
                    } else {
                        if (diffPct != 0) {
                            Icon(
                                imageVector = if (diffPct > 0) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "$sign$diffPct%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = badgeFg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val hc = HesabTheme.colors
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = hc.surfaceElevated),
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = hc.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun ExecutiveSummaryAnalyticsCard(
    uiState: HesabUiState,
    currency: String,
    str: AppStrings
) {
    val hc = HesabTheme.colors
    val totalPur = uiState.allTimeTotalPurchases
    val paidAtPur = uiState.allTimePaidAtPurchase.coerceIn(0.0, totalPur)
    val creditPur = (totalPur - paidAtPur).coerceAtLeast(0.0)
    val totalPay = uiState.totalPayments
    val totalExp = uiState.totalExpenses
    val netBal = FormatUtils.roundMoney(uiState.netDebt - uiState.userCredit)
    val statusText = when {
        uiState.netDebt > 0.009 -> "${str.statusDebtOwed}: ${FormatUtils.money(uiState.netDebt, currency)}"
        uiState.userCredit > 0.009 -> "${str.statusCreditYours}: ${FormatUtils.money(uiState.userCredit, currency)}"
        else -> str.statusSettled
    }
    val statusColor = when {
        uiState.netDebt > 0.009 -> hc.red
        uiState.userCredit > 0.009 -> hc.green
        else -> hc.neutral
    }
    val spendColor = if (totalPur > 0.009) hc.red else hc.neutral
    val paidAtPurColor = if (paidAtPur > 0.009) hc.red else hc.neutral
    val creditPurColor = if (creditPur > 0.009) hc.red else hc.neutral
    val payColor = if (totalPay > 0.009) hc.green else hc.neutral
    val expColor = if (totalExp > 0.009) hc.red else hc.neutral

    val styledSummary = buildAnnotatedString {
        when (str.lang) {
            AppLanguage.AR -> {
                append("إجمالي المشتريات المسجلة ")
                withStyle(SpanStyle(color = spendColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalPur, currency))
                }
                append(" (مدفوع نقداً ")
                withStyle(SpanStyle(color = paidAtPurColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(paidAtPur, currency))
                }
                append("، وآجل ")
                withStyle(SpanStyle(color = creditPurColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(creditPur, currency))
                }
                append("). تم سداد ")
                withStyle(SpanStyle(color = payColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalPay, currency))
                }
                append(" من الديون بنسبة سداد ${uiState.repaymentRatioPercent}%، وبلغت المصروفات النقدية المباشرة ")
                withStyle(SpanStyle(color = expColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalExp, currency))
                }
                append(". الوضع الحالي للصافي مع المحلات: ")
                withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.Bold)) {
                    append(statusText)
                }
                append(".")
            }
            AppLanguage.EN -> {
                append("All-time recorded purchases total ")
                withStyle(SpanStyle(color = spendColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalPur, currency))
                }
                append(" (")
                withStyle(SpanStyle(color = paidAtPurColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(paidAtPur, currency))
                }
                append(" paid in cash, ")
                withStyle(SpanStyle(color = creditPurColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(creditPur, currency))
                }
                append(" on credit). Total debt payments settled: ")
                withStyle(SpanStyle(color = payColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalPay, currency))
                }
                append(" (${uiState.repaymentRatioPercent}% repayment rate), with direct cash expenses of ")
                withStyle(SpanStyle(color = expColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalExp, currency))
                }
                append(". Current ledger position: ")
                withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.Bold)) {
                    append(statusText)
                }
                append(".")
            }
            AppLanguage.FR -> {
                append("Total des achats enregistrés : ")
                withStyle(SpanStyle(color = spendColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalPur, currency))
                }
                append(" (")
                withStyle(SpanStyle(color = paidAtPurColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(paidAtPur, currency))
                }
                append(" comptant, ")
                withStyle(SpanStyle(color = creditPurColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(creditPur, currency))
                }
                append(" à crédit). Paiements effectués : ")
                withStyle(SpanStyle(color = payColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalPay, currency))
                }
                append(" (taux de remboursement ${uiState.repaymentRatioPercent}%), et dépenses cash de ")
                withStyle(SpanStyle(color = expColor, fontWeight = FontWeight.Bold)) {
                    append(FormatUtils.money(totalExp, currency))
                }
                append(". Situation actuelle : ")
                withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.Bold)) {
                    append(statusText)
                }
                append(".")
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analytics_executive_summary_card"),
        shape = RoundedCornerShape(16.dp),
        color = hc.card,
        border = BorderStroke(1.dp, hc.goldBadgeBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = str.reportSummaryBoxTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = hc.gold
                )
                BmSoftBrandText(fontSize = 11.sp)
            }
            Text(
                text = styledSummary,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = hc.textPrimary
            )
            HorizontalDivider(color = hc.cardBorder)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = str.totalBalanceBottomLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = hc.textSecondary
                )
                Text(
                    text = if (netBal == 0.0) FormatUtils.money(0.0, currency) else statusText,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = when {
                        uiState.netDebt > 0.009 -> hc.red
                        uiState.userCredit > 0.009 -> hc.green
                        else -> hc.gold
                    }
                )
            }
        }
    }
}
