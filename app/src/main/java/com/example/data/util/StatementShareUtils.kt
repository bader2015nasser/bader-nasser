package com.example.data.util

import android.content.Context
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.style.RelativeSizeSpan
import android.text.style.SuperscriptSpan
import com.example.data.local.DebtDirection
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ShoppingItemEntity
import com.example.ui.ReportCalculation
import com.example.ui.ReportType
import com.example.ui.ShopBalance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object StatementShareUtils {
    private const val DEVELOPER_NAME = "BM-SOFT®"
    private const val DEVELOPER_EMAIL = "bm.2026.soft@gmail.com"
    private const val DEVELOPER_WHATSAPP = "+967717806060"
    private const val DEVELOPER_TELEGRAM = "@BM_2026_SOFT"

    data class PdfPaletteSpec(
        val key: String,
        val primaryHex: String,
        val primaryDarkHex: String,
        val primaryMidHex: String,
        val accentHex: String,
        val accentLightHex: String,
        val tableHeaderBgHex: String,
        val zebraBgHex: String,
        val badgeBgHex: String,
        val primaryColorInt: Int,
        val primaryDarkInt: Int,
        val accentColorInt: Int,
        val accentLightInt: Int,
        val tableHeaderBgInt: Int,
        val zebraBgInt: Int,
        val subHeaderInt: Int
    )

    private fun rgbInt(r: Int, g: Int, b: Int): Int =
        (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

    fun resolvePdfPalette(
        pdfColorTheme: String = "MATCH_APP",
        appColorTheme: String = "ROYAL_NAVY"
    ): PdfPaletteSpec {
        val effectiveKey = if (pdfColorTheme.equals("MATCH_APP", ignoreCase = true) || pdfColorTheme.isBlank()) {
            when (appColorTheme.trim().uppercase()) {
                "EMERALD_LUXE" -> "EMERALD_FINANCE"
                "SAPPHIRE_TECH" -> "ROYAL_SAPPHIRE"
                "INDIGO_AMETHYST" -> "PURPLE_LUXURY"
                "COPPER_BRONZE" -> "WARM_BURGUNDY"
                "SLATE_TEAL" -> "MODERN_SLATE"
                else -> "CLASSIC_NAVY"
            }
        } else {
            pdfColorTheme.trim().uppercase()
        }

        return when (effectiveKey) {
            "EMERALD_FINANCE" -> PdfPaletteSpec(
                key = "EMERALD_FINANCE",
                primaryHex = "#065F46",
                primaryDarkHex = "#04382B",
                primaryMidHex = "#047857",
                accentHex = "#10B981",
                accentLightHex = "#6EE7B7",
                tableHeaderBgHex = "#ECFDF5",
                zebraBgHex = "#F4FBF8",
                badgeBgHex = "#D1FAE5",
                primaryColorInt = rgbInt(6, 95, 70),
                primaryDarkInt = rgbInt(4, 56, 43),
                accentColorInt = rgbInt(16, 185, 129),
                accentLightInt = rgbInt(110, 231, 183),
                tableHeaderBgInt = rgbInt(236, 253, 245),
                zebraBgInt = rgbInt(244, 251, 248),
                subHeaderInt = rgbInt(209, 250, 229)
            )
            "ROYAL_SAPPHIRE" -> PdfPaletteSpec(
                key = "ROYAL_SAPPHIRE",
                primaryHex = "#0369A1",
                primaryDarkHex = "#0C4A6E",
                primaryMidHex = "#0284C7",
                accentHex = "#38BDF8",
                accentLightHex = "#BAE6FD",
                tableHeaderBgHex = "#EFF6FF",
                zebraBgHex = "#F5F9FF",
                badgeBgHex = "#DBEAFE",
                primaryColorInt = rgbInt(3, 105, 161),
                primaryDarkInt = rgbInt(12, 74, 110),
                accentColorInt = rgbInt(56, 189, 248),
                accentLightInt = rgbInt(186, 230, 253),
                tableHeaderBgInt = rgbInt(239, 246, 255),
                zebraBgInt = rgbInt(245, 249, 255),
                subHeaderInt = rgbInt(219, 234, 254)
            )
            "PURPLE_LUXURY" -> PdfPaletteSpec(
                key = "PURPLE_LUXURY",
                primaryHex = "#5B21B6",
                primaryDarkHex = "#3B0764",
                primaryMidHex = "#6D28D9",
                accentHex = "#A78BFA",
                accentLightHex = "#DDD6FE",
                tableHeaderBgHex = "#F5F3FF",
                zebraBgHex = "#FAF8FF",
                badgeBgHex = "#EDE9FE",
                primaryColorInt = rgbInt(91, 33, 182),
                primaryDarkInt = rgbInt(59, 7, 100),
                accentColorInt = rgbInt(167, 139, 250),
                accentLightInt = rgbInt(221, 214, 254),
                tableHeaderBgInt = rgbInt(245, 243, 255),
                zebraBgInt = rgbInt(250, 248, 255),
                subHeaderInt = rgbInt(237, 233, 254)
            )
            "WARM_BURGUNDY" -> PdfPaletteSpec(
                key = "WARM_BURGUNDY",
                primaryHex = "#78350F",
                primaryDarkHex = "#451A03",
                primaryMidHex = "#B45309",
                accentHex = "#F59E0B",
                accentLightHex = "#FDE68A",
                tableHeaderBgHex = "#FFFBEB",
                zebraBgHex = "#FDF8F3",
                badgeBgHex = "#FEF3C7",
                primaryColorInt = rgbInt(120, 53, 15),
                primaryDarkInt = rgbInt(69, 26, 3),
                accentColorInt = rgbInt(245, 158, 11),
                accentLightInt = rgbInt(253, 230, 138),
                tableHeaderBgInt = rgbInt(255, 251, 235),
                zebraBgInt = rgbInt(253, 248, 243),
                subHeaderInt = rgbInt(254, 243, 199)
            )
            "MODERN_SLATE" -> PdfPaletteSpec(
                key = "MODERN_SLATE",
                primaryHex = "#1E293B",
                primaryDarkHex = "#0F172A",
                primaryMidHex = "#334155",
                accentHex = "#2DD4BF",
                accentLightHex = "#99F6E4",
                tableHeaderBgHex = "#F0FDFA",
                zebraBgHex = "#F8FAFC",
                badgeBgHex = "#CCFBF1",
                primaryColorInt = rgbInt(30, 41, 59),
                primaryDarkInt = rgbInt(15, 23, 42),
                accentColorInt = rgbInt(45, 212, 191),
                accentLightInt = rgbInt(153, 246, 228),
                tableHeaderBgInt = rgbInt(240, 253, 250),
                zebraBgInt = rgbInt(248, 250, 252),
                subHeaderInt = rgbInt(204, 251, 241)
            )
            else -> PdfPaletteSpec(
                key = "CLASSIC_NAVY",
                primaryHex = "#153956",
                primaryDarkHex = "#102A43",
                primaryMidHex = "#1D4E78",
                accentHex = "#D4A017",
                accentLightHex = "#F6D56E",
                tableHeaderBgHex = "#EEF2F6",
                zebraBgHex = "#F8FAFC",
                badgeBgHex = "#E2E8F0",
                primaryColorInt = rgbInt(21, 57, 86),
                primaryDarkInt = rgbInt(16, 42, 67),
                accentColorInt = rgbInt(212, 160, 23),
                accentLightInt = rgbInt(246, 213, 110),
                tableHeaderBgInt = rgbInt(238, 242, 246),
                zebraBgInt = rgbInt(248, 250, 252),
                subHeaderInt = rgbInt(219, 234, 254)
            )
        }
    }

    private fun formatBmSoftHtml(escapedText: String): String {
        val styled = "<span dir=\"ltr\" style=\"unicode-bidi:isolate;display:inline-block;\">BM-SOFT<sup style=\"font-size:0.54em;line-height:0;vertical-align:super;font-weight:700;margin-left:1px;\">®</sup></span>"
        return escapedText
            .replace("BM-SOFT®", styled)
            .replace(Regex("BM-SOFT(?!<)"), styled)
    }

    private fun formatBmSoftPdfText(text: CharSequence): CharSequence {
        val raw = text.toString()
        if (!raw.contains("BM-SOFT")) return text
        val ssb = SpannableStringBuilder()
        var cursor = 0
        while (true) {
            val idx = raw.indexOf("BM-SOFT", startIndex = cursor)
            if (idx < 0) {
                ssb.append(raw.substring(cursor))
                break
            }
            if (idx > cursor) ssb.append(raw.substring(cursor, idx))
            val afterBrand = idx + "BM-SOFT".length
            val hasReg = afterBrand < raw.length && raw[afterBrand] == '®'
            ssb.append("\u2066BM-SOFT")
            val regStart = ssb.length
            ssb.append("®")
            val regEnd = ssb.length
            ssb.setSpan(RelativeSizeSpan(0.54f), regStart, regEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.setSpan(SuperscriptSpan(), regStart, regEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.append('\u2069')
            cursor = if (hasReg) afterBrand + 1 else afterBrand
        }
        return ssb
    }

    fun buildShopSummaryText(
        shopBalance: ShopBalance,
        currency: String,
        purchases: List<PurchaseEntity>,
        payments: List<PaymentEntity>,
        strings: AppStrings = ArabicStrings
    ): String {
        val shop = shopBalance.shop
        val statusText = when {
            shopBalance.balance > 0.009 -> "${strings.statusDebtOwed}: ${FormatUtils.money(shopBalance.balance, currency)}"
            shopBalance.balance < -0.009 -> "${strings.statusCreditYours}: ${FormatUtils.money(abs(shopBalance.balance), currency)}"
            else -> "${strings.statusSettled} (0)"
        }
        return buildString {
            appendLine("📒 *${strings.appName} — ${shop.name}*")
            appendLine("${strings.categoryLabel}: ${shop.category}")
            appendLine(statusText)
            if (shop.dueDate.isNotBlank() && shopBalance.balance > 0.009) {
                appendLine("${strings.nextDueDateLabel}: ${shop.dueDate}")
            }
            val recentPurchases = purchases.filter { it.shopId == shop.id }.take(3)
            val recentPayments = payments.filter { it.shopId == shop.id }.take(3)
            if (recentPurchases.isNotEmpty()) {
                appendLine()
                appendLine("🛒 ${strings.purchasesWord}:")
                recentPurchases.forEach { p ->
                    appendLine("• ${p.date}: ${p.description} (${FormatUtils.money(p.amount, currency)})")
                }
            }
            if (recentPayments.isNotEmpty()) {
                appendLine()
                appendLine("💵 ${strings.paymentsWord}:")
                recentPayments.forEach { py ->
                    val note = if (py.note.isNotBlank()) " - ${py.note}" else ""
                    appendLine("• ${py.date}: ${FormatUtils.money(py.amount, currency)}$note")
                }
            }
            appendLine()
            append("${strings.appName} · $DEVELOPER_NAME")
        }
    }

    fun buildShoppingListText(
        items: List<ShoppingItemEntity>,
        currency: String,
        strings: AppStrings = ArabicStrings
    ): String {
        val pending = items.filter { !it.done }
        val done = items.filter { it.done }
        return buildString {
            appendLine("🛒 *${strings.shoppingListTitle}*")
            if (pending.isNotEmpty()) {
                pending.forEachIndexed { idx, item ->
                    val qty = if (item.qty.isNotBlank()) " (${item.qty})" else ""
                    val est = if (item.estimatedPrice > 0.0) " — ~${FormatUtils.money(item.estimatedPrice, currency)}" else ""
                    appendLine("${idx + 1}. ${item.name}$qty$est")
                }
                val estTotal = FormatUtils.roundMoney(pending.sumOf { it.estimatedPrice })
                if (estTotal > 0.0) {
                    appendLine()
                    appendLine("${strings.estimatedPriceLabel}: ${FormatUtils.money(estTotal, currency)}")
                }
            }
            if (done.isNotEmpty() && pending.isEmpty()) {
                done.forEachIndexed { idx, item ->
                    val qty = if (item.qty.isNotBlank()) " (${item.qty})" else ""
                    appendLine("✓ ${idx + 1}. ${item.name}$qty")
                }
            }
            appendLine()
            append("${strings.appName} · $DEVELOPER_NAME")
        }
    }

    fun buildStatementText(
        reportCalc: ReportCalculation,
        currency: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null
    ): String {
        val stmt = reportCalc.statement
        val startWord = when (strings.lang) {
            AppLanguage.AR -> "البداية"
            AppLanguage.EN -> "Start"
            AppLanguage.FR -> "Début"
        }
        val nowWord = when (strings.lang) {
            AppLanguage.AR -> "الآن"
            AppLanguage.EN -> "Now"
            AppLanguage.FR -> "Aujourd'hui"
        }
        val toConnector = when (strings.lang) {
            AppLanguage.AR -> "إلى"
            AppLanguage.EN -> "to"
            AppLanguage.FR -> "au"
        }
        val periodLabel = FormatUtils.formatPhoneDateRange(
            from = reportCalc.from,
            to = reportCalc.to,
            context = context,
            startWord = startWord,
            nowWord = nowWord,
            toWord = toConnector,
            langCode = strings.lang.code
        )
        val reportTitle = strings.reportTitle(reportCalc.reportType)

        return if (stmt != null) {
            val closingBal = stmt.rows.lastOrNull()?.balance ?: stmt.openingForPeriod
            val closingStatus = when {
                closingBal > 0.009 -> strings.statusDebtOwed
                closingBal < -0.009 -> strings.statusCreditYours
                else -> strings.statusSettled
            }
            buildString {
                appendLine("📄 *${strings.statementBtn}: ${stmt.shopBalance.shop.name}*")
                appendLine(periodLabel)
                appendLine("${strings.openingBalanceLabel}: ${FormatUtils.money(stmt.openingForPeriod, currency)}")
                if (stmt.rows.isNotEmpty()) {
                    appendLine()
                    stmt.rows.take(25).forEach { r ->
                        val change = buildString {
                            if (r.debit > 0) append("+${FormatUtils.money(r.debit, currency)} ")
                            if (r.credit > 0) append("-${FormatUtils.money(r.credit, currency)} ")
                        }.trim()
                        val dTxt = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                        appendLine("• $dTxt | ${r.title} ($change) → ${FormatUtils.money(r.balance, currency)}")
                    }
                    if (stmt.rows.size > 25) {
                        appendLine("... (+${stmt.rows.size - 25})")
                    }
                } else {
                    appendLine(strings.noMovementsPeriod)
                }
                appendLine()
                appendLine("*${strings.totalBalanceBottomLabel}: ${FormatUtils.money(abs(closingBal), currency)} ($closingStatus)*")
                append("${strings.appName} · $DEVELOPER_NAME")
            }
        } else {
            buildString {
                appendLine("📊 *$reportTitle*")
                appendLine(periodLabel)
                if (reportCalc.selectedShopName.isNotBlank()) {
                    appendLine("${strings.shopLabel}: ${reportCalc.selectedShopName}")
                }
                if (reportCalc.selectedExpenseCategory.isNotBlank()) {
                    appendLine("${strings.categoryLabel}: ${reportCalc.selectedExpenseCategory}")
                }
                appendLine()
                buildKpis(reportCalc, currency, strings).forEach { (k, v) ->
                    appendLine("• $k: $v")
                }
                if (reportCalc.rows.isNotEmpty()) {
                    appendLine()
                    reportCalc.rows.take(25).forEach { r ->
                        val dTxt = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                        val line = when (reportCalc.reportType) {
                            ReportType.PURCHASES -> "• $dTxt | ${r.label} (${strings.cashWord}: ${FormatUtils.money(r.paidAmount, currency)}, ${strings.creditWord}: ${FormatUtils.money(r.creditAmount, currency)}) = ${FormatUtils.money(r.amount, currency)}"
                            ReportType.PAYMENTS -> "• $dTxt | ${r.label} — ${FormatUtils.money(r.amount, currency)}"
                            ReportType.EXPENSES -> "• $dTxt | [${r.detail}] ${r.label} — ${FormatUtils.money(r.amount, currency)}"
                            ReportType.ALL -> "• $dTxt | [${r.type}] ${r.label} — ${FormatUtils.money(r.amount, currency)}"
                            ReportType.PERSONAL_DEBTS -> "• $dTxt | [${r.type}] ${r.label} — ${FormatUtils.money(r.amount, currency)} (${strings.remainingLabel}: ${FormatUtils.money(r.creditAmount, currency)})"
                        }
                        appendLine(line)
                        if (reportCalc.reportType == ReportType.PERSONAL_DEBTS) {
                            if (r.movements.isEmpty()) {
                                appendLine("   ↳ ${strings.debtNoMovementsYet}")
                            } else {
                                r.movements.forEach { m ->
                                    val mDate = FormatUtils.formatPhoneDate(m.date, context, strings.lang.code)
                                    val mNote = if (m.note.isNotBlank()) " · ${m.note}" else ""
                                    val docTag = if (m.hasDocument) " 📎" else ""
                                    appendLine("   ↳ $mDate | ${m.movementTypeLabel}: ${FormatUtils.money(m.amount, currency)}$mNote$docTag")
                                }
                            }
                        }
                    }
                    if (reportCalc.rows.size > 25) {
                        appendLine("... (+${reportCalc.rows.size - 25})")
                    }
                }
                if ((reportCalc.reportType == ReportType.EXPENSES || reportCalc.reportType == ReportType.ALL) && reportCalc.expenseBreakdown.isNotEmpty()) {
                    appendLine()
                    appendLine("${strings.expenseBreakdownTitle}:")
                    reportCalc.expenseBreakdown.forEach { cat ->
                        appendLine("• ${cat.category}: ${FormatUtils.money(cat.total, currency)} (${cat.percent}%)")
                    }
                }
                appendLine()
                val netVal = if (reportCalc.reportType == ReportType.EXPENSES) {
                    reportCalc.totalExpenses
                } else {
                    reportCalc.currentLedgerBalance
                }
                val netStatus = when {
                    reportCalc.reportType == ReportType.EXPENSES ->
                        if (netVal > 0.009) strings.reportExpenses else strings.statusSettled
                    netVal > 0.009 -> strings.statusDebtOwed
                    netVal < -0.009 -> strings.statusCreditYours
                    else -> strings.statusSettled
                }
                val bottomTotalLine = "${strings.totalBalanceBottomLabel}: ${FormatUtils.money(abs(netVal), currency)} ($netStatus)"
                appendLine("*$bottomTotalLine*")
                append("${strings.appName} · $DEVELOPER_NAME")
            }
        }
    }

    fun buildPlainSummary(
        rep: ReportCalculation,
        cur: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null
    ): String {
        val stmt = rep.statement
        if (stmt != null) {
            val totalDebits = FormatUtils.roundMoney(stmt.rows.sumOf { it.debit })
            val totalCredits = FormatUtils.roundMoney(stmt.rows.sumOf { it.credit })
            val closing = stmt.rows.lastOrNull()?.balance ?: stmt.openingForPeriod
            val closingState = when {
                closing > 0.009 -> "${strings.statusDebtOwed} (${FormatUtils.money(closing, cur)})"
                closing < -0.009 -> "${strings.statusCreditYours} (${FormatUtils.money(abs(closing), cur)})"
                else -> strings.statusSettled
            }
            return when (strings.lang) {
                AppLanguage.AR -> "بدأ الحساب مع «${stmt.shopBalance.shop.name}» برصيد افتتاحي ${FormatUtils.money(stmt.openingForPeriod, cur)}، أُضيفت عليه مشتريات آجلة بقيمة ${FormatUtils.money(totalDebits, cur)} وسُدد منه ${FormatUtils.money(totalCredits, cur)}؛ والرصيد النهائي الآن: $closingState."
                AppLanguage.EN -> "Account for \"${stmt.shopBalance.shop.name}\" opened at ${FormatUtils.money(stmt.openingForPeriod, cur)}, added ${FormatUtils.money(totalDebits, cur)} in credit purchases, and settled ${FormatUtils.money(totalCredits, cur)}; closing status: $closingState."
                AppLanguage.FR -> "Compte « ${stmt.shopBalance.shop.name} » : solde initial de ${FormatUtils.money(stmt.openingForPeriod, cur)}, achats à crédit de ${FormatUtils.money(totalDebits, cur)} et paiements de ${FormatUtils.money(totalCredits, cur)} ; statut final : $closingState."
            }
        }
        return when (rep.reportType) {
            ReportType.PURCHASES -> {
                val cashPct = if (rep.totalPurchases > 0.009) {
                    ((rep.totalPaidAtPurchase / rep.totalPurchases) * 100.0).toInt().coerceIn(0, 100)
                } else 0
                when (strings.lang) {
                    AppLanguage.AR -> "تم تسجيل ${rep.purchaseCount} فاتورة مشتريات بإجمالي ${FormatUtils.money(rep.totalPurchases, cur)}؛ دُفع منها نقداً ${FormatUtils.money(rep.totalPaidAtPurchase, cur)} ($cashPct%)، وبقي آجل على الحساب ${FormatUtils.money(rep.totalCreditFromPurchases, cur)}."
                    AppLanguage.EN -> "Recorded ${rep.purchaseCount} purchase invoices totaling ${FormatUtils.money(rep.totalPurchases, cur)}: ${FormatUtils.money(rep.totalPaidAtPurchase, cur)} ($cashPct%) paid immediately in cash and ${FormatUtils.money(rep.totalCreditFromPurchases, cur)} added to shop credit."
                    AppLanguage.FR -> "${rep.purchaseCount} factures enregistrées pour un total de ${FormatUtils.money(rep.totalPurchases, cur)} : ${FormatUtils.money(rep.totalPaidAtPurchase, cur)} ($cashPct%) payés comptant et ${FormatUtils.money(rep.totalCreditFromPurchases, cur)} à crédit."
                }
            }
            ReportType.PAYMENTS -> {
                val avg = if (rep.paymentCount > 0) rep.totalPayments / rep.paymentCount else 0.0
                when (strings.lang) {
                    AppLanguage.AR -> "تم تنفيذ ${rep.paymentCount} عملية تسديد للمحلات بإجمالي ${FormatUtils.money(rep.totalPayments, cur)}، وبمتوسط ${FormatUtils.money(avg, cur)} لكل دفعة لتخفيض إجمالي المديونية."
                    AppLanguage.EN -> "Completed ${rep.paymentCount} shop payments totaling ${FormatUtils.money(rep.totalPayments, cur)} with an average installment of ${FormatUtils.money(avg, cur)}, reducing outstanding debt."
                    AppLanguage.FR -> "${rep.paymentCount} paiements effectués pour un total de ${FormatUtils.money(rep.totalPayments, cur)} (moyenne : ${FormatUtils.money(avg, cur)} par versement)."
                }
            }
            ReportType.EXPENSES -> {
                val avg = if (rep.expenseCount > 0) rep.totalExpenses / rep.expenseCount else 0.0
                val topCat = rep.expenseBreakdown.firstOrNull()?.let { "${it.category} (${it.percent}%)" } ?: "—"
                when (strings.lang) {
                    AppLanguage.AR -> "بلغت المصروفات النقدية المباشرة ${FormatUtils.money(rep.totalExpenses, cur)} موزعة على ${rep.expenseCount} عملية (متوسط ${FormatUtils.money(avg, cur)})، وكان أعلى تصنيف إنفاقاً هو: $topCat."
                    AppLanguage.EN -> "Direct cash expenses reached ${FormatUtils.money(rep.totalExpenses, cur)} across ${rep.expenseCount} entries (avg ${FormatUtils.money(avg, cur)}). Highest spending category: $topCat."
                    AppLanguage.FR -> "Les dépenses directes s'élèvent à ${FormatUtils.money(rep.totalExpenses, cur)} sur ${rep.expenseCount} opérations (moyenne : ${FormatUtils.money(avg, cur)}). Catégorie principale : $topCat."
                }
            }
            ReportType.ALL -> {
                val totalCashOut = FormatUtils.roundMoney(rep.totalPaidAtPurchase + rep.totalPayments + rep.totalExpenses)
                val netDesc = when {
                    rep.netDebtChange > 0.009 -> when (strings.lang) {
                        AppLanguage.AR -> "ارتفع صافي الدين بمقدار ${FormatUtils.money(rep.netDebtChange, cur)}"
                        AppLanguage.EN -> "net debt increased by ${FormatUtils.money(rep.netDebtChange, cur)}"
                        AppLanguage.FR -> "la dette nette a augmenté de ${FormatUtils.money(rep.netDebtChange, cur)}"
                    }
                    rep.netDebtChange < -0.009 -> when (strings.lang) {
                        AppLanguage.AR -> "انخفض صافي الدين بمقدار ${FormatUtils.money(abs(rep.netDebtChange), cur)}"
                        AppLanguage.EN -> "net debt decreased by ${FormatUtils.money(abs(rep.netDebtChange), cur)}"
                        AppLanguage.FR -> "la dette nette a diminué de ${FormatUtils.money(abs(rep.netDebtChange), cur)}"
                    }
                    else -> when (strings.lang) {
                        AppLanguage.AR -> "حافظ صافي الدين على توازنه دون زيادة"
                        AppLanguage.EN -> "net debt remained unchanged"
                        AppLanguage.FR -> "la dette nette est restée stable"
                    }
                }
                when (strings.lang) {
                    AppLanguage.AR -> "ملخص الفترة: إجمالي المشتريات ${FormatUtils.money(rep.totalPurchases, cur)}، التسديدات ${FormatUtils.money(rep.totalPayments, cur)}، والمصاريف النقدية ${FormatUtils.money(rep.totalExpenses, cur)} (إجمالي السيولة المدفوعة ${FormatUtils.money(totalCashOut, cur)})، وبذلك $netDesc."
                    AppLanguage.EN -> "Period overview: purchases ${FormatUtils.money(rep.totalPurchases, cur)}, payments ${FormatUtils.money(rep.totalPayments, cur)}, and cash expenses ${FormatUtils.money(rep.totalExpenses, cur)} (total cash out: ${FormatUtils.money(totalCashOut, cur)}); $netDesc."
                    AppLanguage.FR -> "Synthèse : achats ${FormatUtils.money(rep.totalPurchases, cur)}, paiements ${FormatUtils.money(rep.totalPayments, cur)} et dépenses cash ${FormatUtils.money(rep.totalExpenses, cur)} (sortie totale : ${FormatUtils.money(totalCashOut, cur)}) ; $netDesc."
                }
            }
            ReportType.PERSONAL_DEBTS -> when (strings.lang) {
                AppLanguage.AR -> "إجمالي المتبقي عليك للآخرين ${FormatUtils.money(rep.personalOwedByMeRemaining, cur)}، والمتبقي لك عند الآخرين ${FormatUtils.money(rep.personalOwedToMeRemaining, cur)} ضمن ${rep.personalDebtsCount} سجل."
                AppLanguage.EN -> "Personal debts overview across ${rep.personalDebtsCount} entries: remaining you owe ${FormatUtils.money(rep.personalOwedByMeRemaining, cur)}, remaining owed to you ${FormatUtils.money(rep.personalOwedToMeRemaining, cur)}."
                AppLanguage.FR -> "Synthèse des dettes personnelles (${rep.personalDebtsCount} écritures) : vous devez ${FormatUtils.money(rep.personalOwedByMeRemaining, cur)}, on vous doit ${FormatUtils.money(rep.personalOwedToMeRemaining, cur)}."
            }
        }
    }

    private fun buildKpis(
        rep: ReportCalculation,
        cur: String,
        strings: AppStrings
    ): List<Pair<String, String>> = when (strings.lang) {
        AppLanguage.AR -> when (rep.reportType) {
            ReportType.PURCHASES -> listOf(
                "عدد الفواتير" to "${rep.purchaseCount}",
                "إجمالي المشتريات" to FormatUtils.money(rep.totalPurchases, cur),
                "المدفوع نقداً" to FormatUtils.money(rep.totalPaidAtPurchase, cur),
                "الآجل (الدين المضاف)" to FormatUtils.money(rep.totalCreditFromPurchases, cur)
            )
            ReportType.PAYMENTS -> {
                val avg = if (rep.paymentCount > 0) rep.totalPayments / rep.paymentCount else 0.0
                val maxPay = if (rep.maxPaymentAmount > 0.0) rep.maxPaymentAmount else (rep.rows.maxOfOrNull { it.amount } ?: 0.0)
                listOf(
                    "عدد التسديدات" to "${rep.paymentCount}",
                    "إجمالي المسدد" to FormatUtils.money(rep.totalPayments, cur),
                    "متوسط الدفعة" to FormatUtils.money(avg, cur),
                    "أكبر دفعة تسديد" to FormatUtils.money(maxPay, cur)
                )
            }
            ReportType.EXPENSES -> {
                val avg = if (rep.expenseCount > 0) rep.totalExpenses / rep.expenseCount else 0.0
                val topCat = rep.expenseBreakdown.firstOrNull()?.let { "${it.category} (${it.percent}%)" } ?: "—"
                listOf(
                    "عدد المصاريف" to "${rep.expenseCount}",
                    "إجمالي المصروفات" to FormatUtils.money(rep.totalExpenses, cur),
                    "متوسط المصروف" to FormatUtils.money(avg, cur),
                    "أعلى تصنيف إنفاقاً" to topCat
                )
            }
            ReportType.ALL -> listOf(
                "مشتريات الفترة" to FormatUtils.money(rep.totalPurchases, cur),
                "تسديدات الفترة" to FormatUtils.money(rep.totalPayments, cur),
                "مصاريف نقدية" to FormatUtils.money(rep.totalExpenses, cur),
                "صافي حركة الدين" to FormatUtils.money(rep.netDebtChange, cur)
            )
            ReportType.PERSONAL_DEBTS -> listOf(
                "عدد السجلات" to "${rep.personalDebtsCount}",
                "إجمالي الديون" to FormatUtils.money(rep.personalOwedByMeTotal + rep.personalOwedToMeTotal, cur),
                "المدفوع / المستلم" to FormatUtils.money(rep.personalOwedByMePaid + rep.personalOwedToMeCollected, cur)
            )
        }
        AppLanguage.EN -> when (rep.reportType) {
            ReportType.PURCHASES -> listOf(
                "Invoices Count" to "${rep.purchaseCount}",
                "Total Purchases" to FormatUtils.money(rep.totalPurchases, cur),
                "Paid in Cash" to FormatUtils.money(rep.totalPaidAtPurchase, cur),
                "Credit Added" to FormatUtils.money(rep.totalCreditFromPurchases, cur)
            )
            ReportType.PAYMENTS -> {
                val avg = if (rep.paymentCount > 0) rep.totalPayments / rep.paymentCount else 0.0
                val maxPay = if (rep.maxPaymentAmount > 0.0) rep.maxPaymentAmount else (rep.rows.maxOfOrNull { it.amount } ?: 0.0)
                listOf(
                    "Payments Count" to "${rep.paymentCount}",
                    "Total Paid" to FormatUtils.money(rep.totalPayments, cur),
                    "Average Payment" to FormatUtils.money(avg, cur),
                    "Largest Payment" to FormatUtils.money(maxPay, cur)
                )
            }
            ReportType.EXPENSES -> {
                val avg = if (rep.expenseCount > 0) rep.totalExpenses / rep.expenseCount else 0.0
                val topCat = rep.expenseBreakdown.firstOrNull()?.let { "${it.category} (${it.percent}%)" } ?: "—"
                listOf(
                    "Expenses Count" to "${rep.expenseCount}",
                    "Total Expenses" to FormatUtils.money(rep.totalExpenses, cur),
                    "Average Expense" to FormatUtils.money(avg, cur),
                    "Top Category" to topCat
                )
            }
            ReportType.ALL -> listOf(
                "Period Purchases" to FormatUtils.money(rep.totalPurchases, cur),
                "Period Payments" to FormatUtils.money(rep.totalPayments, cur),
                "Cash Expenses" to FormatUtils.money(rep.totalExpenses, cur),
                "Net Debt Change" to FormatUtils.money(rep.netDebtChange, cur)
            )
            ReportType.PERSONAL_DEBTS -> listOf(
                "Entries" to "${rep.personalDebtsCount}",
                "Total Debts" to FormatUtils.money(rep.personalOwedByMeTotal + rep.personalOwedToMeTotal, cur),
                "Settled Total" to FormatUtils.money(rep.personalOwedByMePaid + rep.personalOwedToMeCollected, cur)
            )
        }
        AppLanguage.FR -> when (rep.reportType) {
            ReportType.PURCHASES -> listOf(
                "Factures" to "${rep.purchaseCount}",
                "Total achats" to FormatUtils.money(rep.totalPurchases, cur),
                "Payé comptant" to FormatUtils.money(rep.totalPaidAtPurchase, cur),
                "Crédit ajouté" to FormatUtils.money(rep.totalCreditFromPurchases, cur)
            )
            ReportType.PAYMENTS -> {
                val avg = if (rep.paymentCount > 0) rep.totalPayments / rep.paymentCount else 0.0
                val maxPay = if (rep.maxPaymentAmount > 0.0) rep.maxPaymentAmount else (rep.rows.maxOfOrNull { it.amount } ?: 0.0)
                listOf(
                    "Paiements" to "${rep.paymentCount}",
                    "Total payé" to FormatUtils.money(rep.totalPayments, cur),
                    "Paiement moyen" to FormatUtils.money(avg, cur),
                    "Plus grand paiement" to FormatUtils.money(maxPay, cur)
                )
            }
            ReportType.EXPENSES -> {
                val avg = if (rep.expenseCount > 0) rep.totalExpenses / rep.expenseCount else 0.0
                val topCat = rep.expenseBreakdown.firstOrNull()?.let { "${it.category} (${it.percent}%)" } ?: "—"
                listOf(
                    "Dépenses" to "${rep.expenseCount}",
                    "Total dépenses" to FormatUtils.money(rep.totalExpenses, cur),
                    "Dépense moyenne" to FormatUtils.money(avg, cur),
                    "Catégorie principale" to topCat
                )
            }
            ReportType.ALL -> listOf(
                "Achats période" to FormatUtils.money(rep.totalPurchases, cur),
                "Paiements période" to FormatUtils.money(rep.totalPayments, cur),
                "Dépenses cash" to FormatUtils.money(rep.totalExpenses, cur),
                "Variation nette dette" to FormatUtils.money(rep.netDebtChange, cur)
            )
            ReportType.PERSONAL_DEBTS -> listOf(
                "Écritures" to "${rep.personalDebtsCount}",
                "Total dettes" to FormatUtils.money(rep.personalOwedByMeTotal + rep.personalOwedToMeTotal, cur),
                "Total réglé" to FormatUtils.money(rep.personalOwedByMePaid + rep.personalOwedToMeCollected, cur)
            )
        }
    }

    fun buildPrintableReportHtml(
        rep: ReportCalculation,
        cur: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): String {
        val esc = FormatUtils::escapeHtml
        val isRtl = strings.lang.isRtl
        val dirAttr = if (isRtl) "rtl" else "ltr"
        val langAttr = strings.lang.code
        val alignEdge = if (isRtl) "right" else "left"
        val oppositeEdge = if (isRtl) "left" else "right"

        val reportHeading = rep.statement?.let { "${strings.statementBtn}: ${it.shopBalance.shop.name}" }
            ?: strings.reportTitle(rep.reportType)
        val startWord = when (strings.lang) {
            AppLanguage.AR -> "البداية"
            AppLanguage.EN -> "Start"
            AppLanguage.FR -> "Début"
        }
        val nowWord = when (strings.lang) {
            AppLanguage.AR -> "الآن"
            AppLanguage.EN -> "Now"
            AppLanguage.FR -> "Aujourd'hui"
        }
        val toWord = when (strings.lang) {
            AppLanguage.AR -> "إلى"
            AppLanguage.EN -> "to"
            AppLanguage.FR -> "au"
        }
        val periodText = FormatUtils.formatPhoneDateRange(
            from = rep.from,
            to = rep.to,
            context = context,
            startWord = startWord,
            nowWord = nowWord,
            toWord = toWord,
            langCode = strings.lang.code
        )
        val scopeLabel = when {
            rep.statement != null -> "${strings.shopLabel}: ${rep.statement.shopBalance.shop.name} (${rep.statement.shopBalance.shop.category})"
            rep.selectedShopName.isNotBlank() -> "${strings.shopLabel}: ${rep.selectedShopName}"
            rep.selectedExpenseCategory.isNotBlank() -> "${strings.categoryLabel}: ${rep.selectedExpenseCategory}"
            rep.reportType == ReportType.EXPENSES -> strings.allCategoriesFilter
            else -> strings.allShopsFilter
        }
        val issueDateIso = FormatUtils.todayISO()
        val issueDateDisplay = FormatUtils.formatPhoneDate(issueDateIso, context, strings.lang.code)
        val refCode = "HB-${issueDateIso.replace("-", "")}-${rep.reportType.fileSlug.uppercase(Locale.US)}"
        val issueTime = try {
            SimpleDateFormat("HH:mm", Locale.US).format(Date())
        } catch (_: Exception) {
            ""
        }
        val kpis = buildKpis(rep, cur, strings)
        val kpisHtml = kpis.mapIndexed { idx, (label, value) ->
            val kpiColorClass = when (rep.reportType) {
                ReportType.PURCHASES -> if (idx in 1..3 && !value.startsWith("0 ")) "debit" else ""
                ReportType.PAYMENTS -> if (idx in 1..3 && !value.startsWith("0 ")) "credit" else ""
                ReportType.EXPENSES -> if (idx in 1..2 && !value.startsWith("0 ")) "debit" else ""
                ReportType.ALL -> when (idx) {
                    0 -> if (rep.totalPurchases > 0.009) "debit" else ""
                    1 -> if (rep.totalPayments > 0.009) "credit" else ""
                    2 -> if (rep.totalExpenses > 0.009) "debit" else ""
                    3 -> if (rep.netDebtChange > 0.009) "debit" else if (rep.netDebtChange < -0.009) "credit" else ""
                    else -> ""
                }
                ReportType.PERSONAL_DEBTS -> when (idx) {
                    2 -> if ((rep.personalOwedByMePaid + rep.personalOwedToMeCollected) > 0.009) "credit" else ""
                    else -> ""
                }
            }
            """
            <div class="kpi-card">
                <div class="kpi-label">${esc(label)}</div>
                <div class="kpi-value $kpiColorClass">${esc(value)}</div>
            </div>
            """.trimIndent()
        }.joinToString("")
        val totalHeader = when (strings.lang) {
            AppLanguage.AR -> "الإجمالي"
            AppLanguage.EN -> "Total"
            AppLanguage.FR -> "Total"
        }
        val shareHeader = when (strings.lang) {
            AppLanguage.AR -> "النسبة"
            AppLanguage.EN -> "Share"
            AppLanguage.FR -> "Part"
        }

        val expenseBreakdownHtml = if ((rep.reportType == ReportType.EXPENSES || (rep.reportType == ReportType.ALL && rep.statement == null)) && rep.expenseBreakdown.isNotEmpty()) {
            val rows = rep.expenseBreakdown.joinToString("") { cat ->
                val totCss = if (cat.total > 0.009) "debit" else ""
                """
                <tr>
                    <td><strong>${esc(cat.category)}</strong></td>
                    <td class="num $totCss"><strong>${esc(FormatUtils.money(cat.total, cur))}</strong></td>
                    <td>
                        <div class="bar-wrap"><div class="bar-fill bar-teal" style="width:${cat.percent.coerceIn(2, 100)}%"></div></div>
                        <span class="pct">${cat.percent}%</span>
                    </td>
                </tr>
                """.trimIndent()
            }
            """
            <div class="section-title">${esc(strings.expenseBreakdownTitle)}</div>
            <table>
                <thead><tr><th>${esc(strings.categoryLabel)}</th><th>$totalHeader</th><th>$shareHeader</th></tr></thead>
                <tbody>$rows</tbody>
            </table>
            """.trimIndent()
        } else ""

        val stmtHtml = rep.statement?.let { stmt ->
            val sRows = if (stmt.rows.isEmpty()) {
                "<tr><td colspan='5' style='text-align:center;color:#64748b'>${esc(strings.noMovementsPeriod)}</td></tr>"
            } else {
                stmt.rows.joinToString("") { r ->
                    val debitTxt = if (r.debit > 0) esc(FormatUtils.money(r.debit, cur)) else "—"
                    val creditTxt = if (r.credit > 0) esc(FormatUtils.money(r.credit, cur)) else "—"
                    val rowDateDisplay = esc(FormatUtils.formatPhoneDate(r.date, context, strings.lang.code))
                    val balCss = if (r.balance > 0.009) "debit" else if (r.balance < -0.009) "credit" else ""
                    """
                    <tr>
                        <td class="num">$rowDateDisplay</td>
                        <td>${esc(r.title)}</td>
                        <td class="num debit">$debitTxt</td>
                        <td class="num credit">$creditTxt</td>
                        <td class="num $balCss"><strong>${esc(FormatUtils.money(r.balance, cur))}</strong></td>
                    </tr>
                    """.trimIndent()
                }
            }
            val closingBal = stmt.rows.lastOrNull()?.balance ?: stmt.openingForPeriod
            val openBalCss = if (stmt.openingForPeriod > 0.009) "debit" else if (stmt.openingForPeriod < -0.009) "credit" else ""
            val closeBalHex = if (closingBal > 0.009) "#f87171" else if (closingBal < -0.009) "#4ade80" else "#ffffff"
            val colDesc = when (strings.lang) {
                AppLanguage.AR -> "البيان"
                AppLanguage.EN -> "Description"
                AppLanguage.FR -> "Libellé"
            }
            val colDebit = when (strings.lang) {
                AppLanguage.AR -> "دين (+)"
                AppLanguage.EN -> "Debit (+)"
                AppLanguage.FR -> "Débit (+)"
            }
            val colCredit = when (strings.lang) {
                AppLanguage.AR -> "مسدد (-)"
                AppLanguage.EN -> "Paid (-)"
                AppLanguage.FR -> "Payé (-)"
            }
            val colBal = when (strings.lang) {
                AppLanguage.AR -> "الرصيد"
                AppLanguage.EN -> "Balance"
                AppLanguage.FR -> "Solde"
            }
            val openDateDisplay = esc(FormatUtils.formatPhoneDate(rep.from, context, strings.lang.code, "—"))
            """
            <div class="section-title">${esc(strings.statementBtn)}: ${esc(stmt.shopBalance.shop.name)}</div>
            <table>
                <thead><tr><th>${esc(strings.dateLabel)}</th><th>$colDesc</th><th>$colDebit</th><th>$colCredit</th><th>$colBal</th></tr></thead>
                <tbody>
                    <tr class="open-row">
                        <td class="num">$openDateDisplay</td>
                        <td>${esc(strings.openingBalanceLabel)}</td>
                        <td>—</td>
                        <td>—</td>
                        <td class="num $openBalCss"><strong>${esc(FormatUtils.money(stmt.openingForPeriod, cur))}</strong></td>
                    </tr>
                    $sRows
                </tbody>
            </table>
            """.trimIndent()
        } ?: ""

        val specializedSectionHtml = if (rep.statement == null) {
            when (rep.reportType) {
                ReportType.PURCHASES -> {
                    val bodyRows = if (rep.rows.isEmpty()) {
                        "<tr><td colspan='5' style='text-align:center;color:#64748b'>${esc(strings.noOpsPeriod)}</td></tr>"
                    } else {
                        rep.rows.joinToString("") { r ->
                            val rowDateDisplay = esc(FormatUtils.formatPhoneDate(r.date, context, strings.lang.code))
                            val paidCss = if (r.paidAmount > 0.009) "debit" else ""
                            val creditCss = if (r.creditAmount > 0.009) "debit" else ""
                            val amtCss = if (r.amount > 0.009) "debit" else ""
                            """
                            <tr>
                                <td class="num">$rowDateDisplay</td>
                                <td>${esc(r.label)}</td>
                                <td class="num $paidCss">${esc(FormatUtils.money(r.paidAmount, cur))}</td>
                                <td class="num $creditCss">${esc(FormatUtils.money(r.creditAmount, cur))}</td>
                                <td class="num $amtCss"><strong>${esc(FormatUtils.money(r.amount, cur))}</strong></td>
                            </tr>
                            """.trimIndent()
                        }
                    }
                    """
                    <div class="section-title">${esc(strings.purchasesReportTableTitle)}</div>
                    <table>
                        <thead><tr><th>${esc(strings.dateLabel)}</th><th>${esc(strings.detailsColWord)}</th><th>${esc(strings.cashWord)}</th><th>${esc(strings.creditWord)}</th><th>$totalHeader</th></tr></thead>
                        <tbody>$bodyRows</tbody>
                    </table>
                    """.trimIndent()
                }
                ReportType.PAYMENTS -> {
                    val bodyRows = if (rep.rows.isEmpty()) {
                        "<tr><td colspan='3' style='text-align:center;color:#64748b'>${esc(strings.noOpsPeriod)}</td></tr>"
                    } else {
                        rep.rows.joinToString("") { r ->
                            val rowDateDisplay = esc(FormatUtils.formatPhoneDate(r.date, context, strings.lang.code))
                            """
                            <tr>
                                <td class="num">$rowDateDisplay</td>
                                <td>${esc(r.label)}</td>
                                <td class="num credit"><strong>${esc(FormatUtils.money(r.amount, cur))}</strong></td>
                            </tr>
                            """.trimIndent()
                        }
                    }
                    """
                    <div class="section-title">${esc(strings.paymentsReportTableTitle)}</div>
                    <table>
                        <thead><tr><th>${esc(strings.dateLabel)}</th><th>${esc(strings.detailsColWord)}</th><th>$totalHeader</th></tr></thead>
                        <tbody>$bodyRows</tbody>
                    </table>
                    """.trimIndent()
                }
                ReportType.EXPENSES -> {
                    val bodyRows = if (rep.rows.isEmpty()) {
                        "<tr><td colspan='4' style='text-align:center;color:#64748b'>${esc(strings.noOpsPeriod)}</td></tr>"
                    } else {
                        rep.rows.joinToString("") { r ->
                            val rowDateDisplay = esc(FormatUtils.formatPhoneDate(r.date, context, strings.lang.code))
                            """
                            <tr>
                                <td class="num">$rowDateDisplay</td>
                                <td><span class="badge">${esc(r.detail)}</span></td>
                                <td>${esc(r.label)}</td>
                                <td class="num debit"><strong>${esc(FormatUtils.money(r.amount, cur))}</strong></td>
                            </tr>
                            """.trimIndent()
                        }
                    }
                    """
                    <div class="section-title">${esc(strings.expensesReportTableTitle)}</div>
                    <table>
                        <thead><tr><th>${esc(strings.dateLabel)}</th><th>${esc(strings.categoryLabel)}</th><th>${esc(strings.detailsColWord)}</th><th>$totalHeader</th></tr></thead>
                        <tbody>$bodyRows</tbody>
                    </table>
                    """.trimIndent()
                }
                ReportType.ALL -> {
                    val bodyRows = if (rep.rows.isEmpty()) {
                        "<tr><td colspan='4' style='text-align:center;color:#64748b'>${esc(strings.noOpsPeriod)}</td></tr>"
                    } else {
                        rep.rows.joinToString("") { r ->
                            val rowDateDisplay = esc(FormatUtils.formatPhoneDate(r.date, context, strings.lang.code))
                            val amtCss = if (r.amount <= 0.009) "" else if (r.type == strings.paymentsWord || r.type == strings.tabPayments) "credit" else "debit"
                            """
                            <tr>
                                <td class="num">$rowDateDisplay</td>
                                <td><span class="badge">${esc(r.type)}</span></td>
                                <td>${esc(r.label)}</td>
                                <td class="num $amtCss"><strong>${esc(FormatUtils.money(r.amount, cur))}</strong></td>
                            </tr>
                            """.trimIndent()
                        }
                    }
                    """
                    <div class="section-title">${esc(strings.allOpsReportTableTitle)}</div>
                    <table>
                        <thead><tr><th>${esc(strings.dateLabel)}</th><th>${esc(strings.typeColWord)}</th><th>${esc(strings.detailsColWord)}</th><th>$totalHeader</th></tr></thead>
                        <tbody>$bodyRows</tbody>
                    </table>
                    """.trimIndent()
                }
                ReportType.PERSONAL_DEBTS -> {
                    val bodyRows = if (rep.rows.isEmpty()) {
                        "<tr><td colspan='6' style='text-align:center;color:#64748b'>${esc(strings.noOpsPeriod)}</td></tr>"
                    } else {
                        rep.rows.joinToString("") { r ->
                            val rowDateDisplay = esc(FormatUtils.formatPhoneDate(r.date, context, strings.lang.code))
                            val amtCss = if (r.isPositive) "credit" else "debit"
                            val remCss = if (r.creditAmount <= 0.009) "" else if (r.isPositive) "credit" else "debit"
                            val movementsHtml = buildDebtMovementsHtmlBlock(r.movements, cur, strings, context)
                            """
                            <tr>
                                <td class="num">$rowDateDisplay</td>
                                <td><span class="badge">${esc(r.type)}</span></td>
                                <td>${esc(r.label)}</td>
                                <td class="num $amtCss"><strong>${esc(FormatUtils.money(r.amount, cur))}</strong></td>
                                <td class="num credit">${esc(FormatUtils.money(r.paidAmount, cur))}</td>
                                <td class="num $remCss"><strong>${esc(FormatUtils.money(r.creditAmount, cur))}</strong></td>
                            </tr>
                            <tr class="move-row">
                                <td colspan="6">$movementsHtml</td>
                            </tr>
                            """.trimIndent()
                        }
                    }
                    """
                    <div class="section-title">${esc(strings.personalDebtsReportTableTitle)}</div>
                    <table>
                        <thead><tr><th>${esc(strings.dateLabel)}</th><th>${esc(strings.typeColWord)}</th><th>${esc(strings.detailsColWord)}</th><th>$totalHeader</th><th>${esc(strings.totalPaidLabel)}</th><th>${esc(strings.remainingLabel)}</th></tr></thead>
                        <tbody>$bodyRows</tbody>
                    </table>
                    """.trimIndent()
                }
            }
        } else ""

        val htmlNetRaw = when {
            rep.statement != null -> rep.statement.rows.lastOrNull()?.balance ?: rep.statement.openingForPeriod
            rep.reportType == ReportType.EXPENSES -> rep.totalExpenses
            else -> rep.currentLedgerBalance
        }
        val bottomPrimaryBalance = abs(htmlNetRaw)
        val isExpenseOnly = rep.statement == null && rep.reportType == ReportType.EXPENSES
        val bottomSecondaryNote = when {
            isExpenseOnly -> if (htmlNetRaw > 0.009) strings.reportExpenses else strings.statusSettled
            htmlNetRaw > 0.009 -> strings.statusDebtOwed
            htmlNetRaw < -0.009 -> strings.statusCreditYours
            else -> strings.statusSettled
        }

        val subtitleDoc = when (strings.lang) {
            AppLanguage.AR -> "تقرير مالي معتمد صادر آلياً من نظام إدارة الديون والمصاريف المنزلية"
            AppLanguage.EN -> "Official financial statement generated locally from Home Ledger System"
            AppLanguage.FR -> "Relevé financier officiel généré localement hors ligne"
        }
        val refLabel = when (strings.lang) {
            AppLanguage.AR -> "المرجع"
            AppLanguage.EN -> "Ref"
            AppLanguage.FR -> "Réf"
        }
        val issueLabel = when (strings.lang) {
            AppLanguage.AR -> "الإصدار"
            AppLanguage.EN -> "Issued"
            AppLanguage.FR -> "Émis"
        }
        val curLabel = when (strings.lang) {
            AppLanguage.AR -> "العملة"
            AppLanguage.EN -> "Currency"
            AppLanguage.FR -> "Devise"
        }
        val periodTitle = when (strings.lang) {
            AppLanguage.AR -> "الفترة المشمولة"
            AppLanguage.EN -> "Period"
            AppLanguage.FR -> "Période"
        }
        val scopeTitle = when (strings.lang) {
            AppLanguage.AR -> "نطاق التقرير"
            AppLanguage.EN -> "Scope"
            AppLanguage.FR -> "Portée"
        }
        val recordsTitle = when (strings.lang) {
            AppLanguage.AR -> "عدد السجلات"
            AppLanguage.EN -> "Records"
            AppLanguage.FR -> "Opérations"
        }
        val reviewSign1 = when (strings.lang) {
            AppLanguage.AR -> "ملاحظات المراجعة / الاعتماد:"
            AppLanguage.EN -> "Review / Approval Notes:"
            AppLanguage.FR -> "Notes d'approbation :"
        }
        val reviewSign2 = when (strings.lang) {
            AppLanguage.AR -> "تاريخ المراجعة والتوقيع:"
            AppLanguage.EN -> "Review Date & Signature:"
            AppLanguage.FR -> "Date et signature :"
        }
        val bottomColorHex = when {
            isExpenseOnly -> if (htmlNetRaw > 0.009) "#f87171" else "#ffffff"
            htmlNetRaw > 0.009 -> "#f87171"
            htmlNetRaw < -0.009 -> "#4ade80"
            else -> "#ffffff"
        }
        val totalOpsCount = maxOf(rep.totalRowsCount, rep.rows.size)

        return """
        <!DOCTYPE html>
        <html lang="$langAttr" dir="$dirAttr">
        <head>
            <meta charset="UTF-8" />
            <style>
                @page { size: A4; margin: 14mm 12mm; }
                * { box-sizing: border-box; }
                body {
                    font-family: 'Segoe UI', Tahoma, Arial, sans-serif;
                    color: #1e293b;
                    margin: 0;
                    padding: 0;
                    font-size: 12px;
                    line-height: 1.5;
                    -webkit-print-color-adjust: exact;
                    print-color-adjust: exact;
                }
                .header {
                    background: linear-gradient(135deg, ${pdfTheme.primaryDarkHex} 0%, ${pdfTheme.primaryMidHex} 100%);
                    color: #ffffff;
                    border-radius: 12px;
                    padding: 18px 20px;
                    margin-bottom: 14px;
                    border-bottom: 4px solid ${pdfTheme.accentHex};
                }
                .header-top {
                    display: flex;
                    justify-content: space-between;
                    align-items: flex-start;
                    gap: 12px;
                }
                .brand-name {
                    font-size: 11px;
                    color: ${pdfTheme.accentLightHex};
                    font-weight: 700;
                    letter-spacing: 0.4px;
                    margin-bottom: 4px;
                }
                .report-title {
                    font-size: 20px;
                    font-weight: 800;
                    margin: 0;
                    color: #ffffff;
                }
                .report-sub {
                    font-size: 11.5px;
                    color: #dbeafe;
                    margin-top: 4px;
                }
                .ref-box {
                    background: rgba(255,255,255,0.12);
                    border: 1px solid rgba(255,255,255,0.22);
                    border-radius: 8px;
                    padding: 8px 12px;
                    font-size: 11px;
                    text-align: $oppositeEdge;
                    min-width: 170px;
                }
                .meta-bar {
                    display: flex;
                    flex-wrap: wrap;
                    gap: 10px;
                    background: #f8fafc;
                    border: 1px solid #cbd5e1;
                    border-radius: 10px;
                    padding: 10px 14px;
                    margin-bottom: 14px;
                    font-size: 11.5px;
                }
                .meta-item { flex: 1; min-width: 140px; }
                .meta-item span { color: #64748b; display: block; font-size: 10.5px; }
                .meta-item strong { color: #0f172a; }
                .kpi-grid {
                    display: flex;
                    flex-wrap: wrap;
                    gap: 10px;
                    margin-bottom: 16px;
                }
                .kpi-card {
                    flex: 1;
                    min-width: 130px;
                    background: #ffffff;
                    border: 1px solid #cbd5e1;
                    border-top: 3px solid ${pdfTheme.primaryHex};
                    border-radius: 10px;
                    padding: 10px 12px;
                }
                .kpi-label { font-size: 10.5px; color: #64748b; margin-bottom: 4px; }
                .kpi-value { font-size: 14.5px; font-weight: 800; color: ${pdfTheme.primaryHex}; font-variant-numeric: tabular-nums; }
                .bottom-balance-bar {
                    background: linear-gradient(135deg, ${pdfTheme.primaryDarkHex} 0%, ${pdfTheme.primaryHex} 100%);
                    color: #ffffff;
                    border-radius: 10px;
                    padding: 12px 16px;
                    margin: 10px 0 14px 0;
                    border-$alignEdge: 5px solid ${pdfTheme.accentHex};
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    gap: 12px;
                    page-break-inside: avoid;
                }
                .bottom-balance-label {
                    font-size: 12.5px;
                    font-weight: 800;
                    color: #ffffff;
                }
                .bottom-balance-note {
                    font-size: 10.5px;
                    color: #cbd5e1;
                    margin-top: 2px;
                }
                .bottom-balance-value {
                    font-size: 16px;
                    font-weight: 800;
                    color: ${pdfTheme.accentLightHex};
                    font-variant-numeric: tabular-nums;
                    white-space: nowrap;
                }
                .section-title {
                    font-size: 13.5px;
                    font-weight: 800;
                    color: ${pdfTheme.primaryHex};
                    border-$alignEdge: 4px solid ${pdfTheme.accentHex};
                    padding-$alignEdge: 8px;
                    margin: 14px 0 8px 0;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-bottom: 14px;
                    font-size: 11.5px;
                }
                thead { display: table-header-group; }
                tr { page-break-inside: avoid; }
                th, td {
                    border: 1px solid #cbd5e1;
                    padding: 7px 8px;
                    text-align: $alignEdge;
                    vertical-align: middle;
                }
                th {
                    background: ${pdfTheme.tableHeaderBgHex};
                    color: ${pdfTheme.primaryHex};
                    font-weight: 700;
                }
                tbody tr:nth-child(even) { background: ${pdfTheme.zebraBgHex}; }
                .open-row { background: #fffbeb !important; }
                .total-row td {
                    background: ${pdfTheme.primaryHex} !important;
                    color: #ffffff !important;
                    font-weight: 800;
                }
                .num { font-variant-numeric: tabular-nums; white-space: nowrap; }
                .debit { color: #b91c1c; }
                .credit { color: #15803d; }
                .badge {
                    display: inline-block;
                    background: ${pdfTheme.badgeBgHex};
                    color: ${pdfTheme.primaryHex};
                    border-radius: 6px;
                    padding: 2px 6px;
                    font-size: 10.5px;
                    font-weight: 700;
                    white-space: nowrap;
                }
                .move-row td {
                    background: #f8fafc !important;
                    padding: 6px 12px;
                    font-size: 10.8px;
                    color: #334155;
                }
                .move-title {
                    font-weight: 700;
                    color: #153956;
                    margin-bottom: 4px;
                    font-size: 10.5px;
                }
                .move-list {
                    list-style: none;
                    margin: 0;
                    padding: 0;
                }
                .move-list li {
                    display: flex;
                    flex-wrap: wrap;
                    align-items: center;
                    gap: 6px;
                    padding: 3px 0;
                    border-top: 1px dashed #cbd5e1;
                }
                .move-list li:first-child { border-top: none; }
                .move-badge-in {
                    background: #dcfce7;
                    color: #15803d;
                    border-radius: 5px;
                    padding: 1px 6px;
                    font-size: 10px;
                    font-weight: 700;
                    white-space: nowrap;
                }
                .move-badge-out {
                    background: #fef3c7;
                    color: #92400e;
                    border-radius: 5px;
                    padding: 1px 6px;
                    font-size: 10px;
                    font-weight: 700;
                    white-space: nowrap;
                }
                .no-move {
                    color: #64748b;
                    font-style: italic;
                }
                .bar-wrap {
                    display: inline-block;
                    width: 68px;
                    height: 7px;
                    background: #e2e8f0;
                    border-radius: 6px;
                    overflow: hidden;
                    vertical-align: middle;
                    margin-$oppositeEdge: 6px;
                }
                .bar-fill { height: 100%; background: ${pdfTheme.primaryHex}; border-radius: 6px; }
                .bar-teal { background: ${pdfTheme.accentHex}; }
                .pct { font-size: 10.5px; font-weight: 700; color: #334155; }
                .sign-row {
                    display: flex;
                    gap: 16px;
                    margin-top: 14px;
                    margin-bottom: 14px;
                    page-break-inside: avoid;
                }
                .sign-box {
                    flex: 1;
                    border: 1px dashed #94a3b8;
                    border-radius: 8px;
                    padding: 10px 12px;
                    font-size: 11px;
                    color: #475569;
                    min-height: 54px;
                }
                .dev-footer {
                    margin-top: 14px;
                    background: #f1f5f9;
                    border: 1px solid #cbd5e1;
                    border-top: 3px solid ${pdfTheme.primaryHex};
                    border-radius: 10px;
                    padding: 12px 14px;
                    page-break-inside: avoid;
                }
                .dev-title {
                    font-weight: 800;
                    color: #153956;
                    font-size: 12px;
                    margin-bottom: 6px;
                }
                .dev-contacts {
                    display: flex;
                    flex-wrap: wrap;
                    gap: 12px;
                    font-size: 11px;
                    color: #334155;
                }
                .dev-note {
                    margin-top: 6px;
                    font-size: 10px;
                    color: #64748b;
                }
            </style>
        </head>
        <body>
            <div class="header">
                <div class="header-top">
                    <div>
                        <div class="brand-name">${formatBmSoftHtml("${esc(strings.appName)} · $DEVELOPER_NAME")}</div>
                        <h1 class="report-title">${esc(reportHeading)}</h1>
                        <div class="report-sub">${esc(subtitleDoc)}</div>
                    </div>
                    <div class="ref-box">
                        <div><strong>$refLabel:</strong> ${esc(refCode)}</div>
                        <div><strong>$issueLabel:</strong> ${esc(issueDateDisplay)} ${esc(issueTime)}</div>
                        <div><strong>$curLabel:</strong> ${esc(cur.ifBlank { "—" })}</div>
                    </div>
                </div>
            </div>

            <div class="meta-bar">
                <div class="meta-item"><span>$periodTitle</span><strong>${esc(periodText)}</strong></div>
                <div class="meta-item"><span>$scopeTitle</span><strong>${esc(scopeLabel)}</strong></div>
                <div class="meta-item"><span>$recordsTitle</span><strong>$totalOpsCount</strong></div>
            </div>

            <div class="kpi-grid">$kpisHtml</div>

            $stmtHtml
            $specializedSectionHtml
            $expenseBreakdownHtml

            <div class="bottom-balance-bar">
                <div>
                    <div class="bottom-balance-label">${esc(strings.totalBalanceBottomLabel)}</div>
                    <div class="bottom-balance-note" style="color:$bottomColorHex;font-weight:800;">${esc(bottomSecondaryNote)}</div>
                </div>
                <div class="bottom-balance-value" style="color:$bottomColorHex;">${esc(FormatUtils.money(bottomPrimaryBalance, cur))}</div>
            </div>

            <div class="sign-row">
                <div class="sign-box">$reviewSign1<br/>....................................................</div>
                <div class="sign-box">$reviewSign2<br/>....................................................</div>
            </div>

            <div class="dev-footer">
                <div class="dev-title">${formatBmSoftHtml(esc(strings.devFooterLine))}</div>
                <div class="dev-contacts">
                    <span>Email: <strong dir="ltr">$DEVELOPER_EMAIL</strong></span>
                    <span>WhatsApp: <strong dir="ltr">$DEVELOPER_WHATSAPP</strong></span>
                    <span>Telegram: <strong dir="ltr">$DEVELOPER_TELEGRAM</strong></span>
                </div>
                <div class="dev-note">${formatBmSoftHtml("${esc(strings.appName)} · $DEVELOPER_NAME · $refLabel: ${esc(refCode)}")}</div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    suspend fun generateReportPdf(
        context: Context,
        rep: ReportCalculation,
        currency: String,
        strings: AppStrings = ArabicStrings,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val fileName = SecurityUtils.sanitizeSafeFileName(
            if (rep.statement != null) {
                "statement-${rep.statement.shopBalance.shop.name}-${FormatUtils.todayISO()}.pdf"
            } else {
                "hesab-${rep.reportType.fileSlug}-${FormatUtils.todayISO()}.pdf"
            },
            "report.pdf"
        )
        val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)

        val pageWidth = 595f
        val pageHeight = 842f
        val margin = 32f
        val contentWidth = pageWidth - margin * 2f
        val isRtl = strings.lang.isRtl
        val textDir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR

        val reportHeading = rep.statement?.let { "${strings.statementBtn}: ${it.shopBalance.shop.name}" }
            ?: strings.reportTitle(rep.reportType)
        val startWord = when (strings.lang) {
            AppLanguage.AR -> "البداية"
            AppLanguage.EN -> "Start"
            AppLanguage.FR -> "Début"
        }
        val nowWord = when (strings.lang) {
            AppLanguage.AR -> "الآن"
            AppLanguage.EN -> "Now"
            AppLanguage.FR -> "Aujourd'hui"
        }
        val toWord = when (strings.lang) {
            AppLanguage.AR -> "إلى"
            AppLanguage.EN -> "to"
            AppLanguage.FR -> "au"
        }
        val periodText = FormatUtils.formatPhoneDateRange(
            from = rep.from,
            to = rep.to,
            context = context,
            startWord = startWord,
            nowWord = nowWord,
            toWord = toWord,
            langCode = strings.lang.code
        )
        val scopeLabel = when {
            rep.statement != null -> "${strings.shopLabel}: ${rep.statement.shopBalance.shop.name} (${rep.statement.shopBalance.shop.category})"
            rep.selectedShopName.isNotBlank() -> "${strings.shopLabel}: ${rep.selectedShopName}"
            rep.selectedExpenseCategory.isNotBlank() -> "${strings.categoryLabel}: ${rep.selectedExpenseCategory}"
            rep.reportType == ReportType.EXPENSES -> strings.allCategoriesFilter
            else -> strings.allShopsFilter
        }
        val issueDateIso = FormatUtils.todayISO()
        val issueDateDisplay = FormatUtils.formatPhoneDate(issueDateIso, context, strings.lang.code)
        val refCode = "HB-${issueDateIso.replace("-", "")}-${rep.reportType.fileSlug.uppercase(Locale.US)}"
        val issueTime = try {
            SimpleDateFormat("HH:mm", Locale.US).format(Date())
        } catch (_: Exception) {
            ""
        }
        val subtitleDoc = when (strings.lang) {
            AppLanguage.AR -> "تقرير مالي معتمد صادر آلياً من نظام إدارة الديون والمصاريف المنزلية"
            AppLanguage.EN -> "Official financial statement generated locally from Home Ledger System"
            AppLanguage.FR -> "Relevé financier officiel généré localement hors ligne"
        }
        val refLabel = when (strings.lang) {
            AppLanguage.AR -> "المرجع"
            AppLanguage.EN -> "Ref"
            AppLanguage.FR -> "Réf"
        }
        val issueLabel = when (strings.lang) {
            AppLanguage.AR -> "الإصدار"
            AppLanguage.EN -> "Issued"
            AppLanguage.FR -> "Émis"
        }
        val curLabel = when (strings.lang) {
            AppLanguage.AR -> "العملة"
            AppLanguage.EN -> "Currency"
            AppLanguage.FR -> "Devise"
        }
        val periodTitle = when (strings.lang) {
            AppLanguage.AR -> "الفترة المشمولة"
            AppLanguage.EN -> "Period"
            AppLanguage.FR -> "Période"
        }
        val scopeTitle = when (strings.lang) {
            AppLanguage.AR -> "نطاق التقرير"
            AppLanguage.EN -> "Scope"
            AppLanguage.FR -> "Portée"
        }
        val recordsTitle = when (strings.lang) {
            AppLanguage.AR -> "عدد السجلات"
            AppLanguage.EN -> "Records"
            AppLanguage.FR -> "Opérations"
        }
        val totalOpsCount = maxOf(rep.totalRowsCount, rep.rows.size)
        val totalHeader = when (strings.lang) {
            AppLanguage.AR -> "الإجمالي"
            AppLanguage.EN -> "Total"
            AppLanguage.FR -> "Total"
        }
        val shareHeader = when (strings.lang) {
            AppLanguage.AR -> "النسبة"
            AppLanguage.EN -> "Share"
            AppLanguage.FR -> "Part"
        }
        val reviewSign1 = when (strings.lang) {
            AppLanguage.AR -> "ملاحظات المراجعة / الاعتماد:"
            AppLanguage.EN -> "Review / Approval Notes:"
            AppLanguage.FR -> "Notes d'approbation :"
        }
        val reviewSign2 = when (strings.lang) {
            AppLanguage.AR -> "تاريخ المراجعة والتوقيع:"
            AppLanguage.EN -> "Review Date & Signature:"
            AppLanguage.FR -> "Date et signature :"
        }

        val document = PdfDocument()
        var pageNum = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNum).create()
        )
        var canvas = page.canvas
        var y = margin

        val navyDark = pdfTheme.primaryDarkInt
        val navyMid = pdfTheme.primaryColorInt
        val navyPrimary = pdfTheme.primaryColorInt
        val goldColor = pdfTheme.accentColorInt
        val borderColor = Color.rgb(203, 213, 225)
        val slateSoft = pdfTheme.zebraBgInt
        val footerSlate = Color.rgb(241, 245, 249)
        val thBgColor = pdfTheme.tableHeaderBgInt
        val openRowColor = Color.rgb(255, 251, 235)
        val tealColor = pdfTheme.accentColorInt
        val trackColor = Color.rgb(226, 232, 240)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        val dashedBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(148, 163, 184)
            style = Paint.Style.STROKE
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
        }
        val fillWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val fillMetaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = slateSoft }
        val fillFooterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = footerSlate }
        val fillThPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = thBgColor }
        val fillOpenRowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = openRowColor }
        val fillNavyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navyPrimary }
        val fillGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldColor }
        val fillTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
        val fillTealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tealColor }
        val refBoxBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(32, 255, 255, 255) }
        val refBoxStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfTheme.accentLightInt
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfTheme.subHeaderInt
            textSize = 9.5f
        }
        val refTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.8f
        }
        val metaLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.5f
        }
        val metaValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyPrimary
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyPrimary
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val thTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyPrimary
            textSize = 9.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            textSize = 9.2f
        }
        val cellBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val debitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(185, 28, 28)
            textSize = 9.2f
        }
        val debitBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(185, 28, 28)
            textSize = 9.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val creditPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(21, 128, 61)
            textSize = 9.2f
        }
        val creditBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(21, 128, 61)
            textSize = 9.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteRedBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 113, 113)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteGreenBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(74, 222, 128)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiRedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(185, 28, 28)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiGreenPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(21, 128, 61)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val signLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 9.2f
        }
        val devTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyPrimary
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val pageFootPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.2f
        }

        fun makeLayout(
            text: CharSequence,
            paint: TextPaint,
            width: Float,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
        ): StaticLayout {
            val formatted = if (text is String) formatBmSoftPdfText(text) else text
            return StaticLayout.Builder
                .obtain(formatted, 0, formatted.length, paint, width.toInt().coerceAtLeast(16))
                .setAlignment(align)
                .setTextDirection(textDir)
                .setLineSpacing(2f, 1.0f)
                .build()
        }

        fun drawLayoutAt(layout: StaticLayout, x: Float, top: Float) {
            canvas.save()
            canvas.translate(x, top)
            layout.draw(canvas)
            canvas.restore()
        }

        fun drawPageNumberFooter() {
            val footerText = "${strings.appName} ($DEVELOPER_NAME) · #$pageNum"
            val layout = makeLayout(footerText, pageFootPaint, contentWidth, Layout.Alignment.ALIGN_CENTER)
            drawLayoutAt(layout, margin, pageHeight - 23f)
        }

        fun ensureSpace(neededHeight: Float): Boolean {
            if (y + neededHeight > pageHeight - margin - 20f) {
                drawPageNumberFooter()
                document.finishPage(page)
                pageNum += 1
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNum).create()
                )
                canvas = page.canvas
                y = margin
                return true
            }
            return false
        }

        fun drawSectionTitle(title: String) {
            ensureSpace(32f)
            val titleLayout = makeLayout(title, sectionTitlePaint, contentWidth - 14f)
            val barH = titleLayout.height.toFloat().coerceAtLeast(15f)
            val barLeft = if (isRtl) pageWidth - margin - 4f else margin
            canvas.drawRect(barLeft, y, barLeft + 4f, y + barH, fillGoldPaint)
            val textX = if (isRtl) margin else margin + 10f
            drawLayoutAt(titleLayout, textX, y)
            y += barH + 8f
        }

        // 1. Header Card (Navy gradient + gold bottom bar + Ref box)
        val headerPadH = 16f
        val headerPadV = 14f
        val innerHeaderW = contentWidth - headerPadH * 2f
        val refBoxW = 152f
        val headerGap = 12f
        val mainHeaderTextW = innerHeaderW - refBoxW - headerGap

        val brandL = makeLayout("${strings.appName} · $DEVELOPER_NAME", brandPaint, mainHeaderTextW)
        val titleL = makeLayout(reportHeading, titlePaint, mainHeaderTextW)
        val subL = makeLayout(subtitleDoc, subHeaderPaint, mainHeaderTextW)
        val mainColH = brandL.height + 4f + titleL.height + 4f + subL.height

        val refLinesText = "$refLabel: $refCode\n$issueLabel: $issueDateDisplay $issueTime\n$curLabel: ${currency.ifBlank { "—" }}"
        val refL = makeLayout(refLinesText, refTextPaint, refBoxW - 16f)
        val refBoxH = refL.height + 14f

        val headerH = maxOf(mainColH, refBoxH) + headerPadV * 2f + 4f
        val headerRect = RectF(margin, y, pageWidth - margin, y + headerH)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                headerRect.left,
                headerRect.top,
                headerRect.right,
                headerRect.bottom,
                navyDark,
                navyMid,
                Shader.TileMode.CLAMP
            )
        }
        val headerPath = Path().apply { addRoundRect(headerRect, 12f, 12f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(headerPath)
        canvas.drawRect(headerRect, headerPaint)
        canvas.drawRect(headerRect.left, headerRect.bottom - 4f, headerRect.right, headerRect.bottom, fillGoldPaint)
        canvas.restore()

        val mainColX = if (isRtl) headerRect.right - headerPadH - mainHeaderTextW else headerRect.left + headerPadH
        val refBoxX = if (isRtl) headerRect.left + headerPadH else headerRect.right - headerPadH - refBoxW

        var hy = headerRect.top + headerPadV
        drawLayoutAt(brandL, mainColX, hy)
        hy += brandL.height + 4f
        drawLayoutAt(titleL, mainColX, hy)
        hy += titleL.height + 4f
        drawLayoutAt(subL, mainColX, hy)

        val refRect = RectF(refBoxX, headerRect.top + headerPadV, refBoxX + refBoxW, headerRect.top + headerPadV + refBoxH)
        canvas.drawRoundRect(refRect, 8f, 8f, refBoxBgPaint)
        canvas.drawRoundRect(refRect, 8f, 8f, refBoxStrokePaint)
        drawLayoutAt(refL, refRect.left + 8f, refRect.top + 7f)

        y = headerRect.bottom + 12f

        // 2. Meta Bar (Period | Scope | Records)
        val metaItems = listOf(
            periodTitle to periodText,
            scopeTitle to scopeLabel,
            recordsTitle to "$totalOpsCount"
        )
        val orderedMeta = if (isRtl) metaItems.reversed() else metaItems
        val metaColW = (contentWidth - 24f) / 3f
        val metaLayouts = orderedMeta.map { (lbl, value) ->
            makeLayout(lbl, metaLabelPaint, metaColW - 8f) to makeLayout(value, metaValuePaint, metaColW - 8f)
        }
        val metaMaxH = metaLayouts.maxOf { (l, v) -> l.height + 3f + v.height }
        val metaRect = RectF(margin, y, pageWidth - margin, y + metaMaxH + 18f)
        canvas.drawRoundRect(metaRect, 10f, 10f, fillMetaPaint)
        canvas.drawRoundRect(metaRect, 10f, 10f, borderPaint)
        metaLayouts.forEachIndexed { idx, (lblL, valL) ->
            val colX = metaRect.left + 12f + idx * metaColW
            drawLayoutAt(lblL, colX, metaRect.top + 9f)
            drawLayoutAt(valL, colX, metaRect.top + 9f + lblL.height + 3f)
        }
        y = metaRect.bottom + 12f

        // 3. KPI Cards Grid (4 equal cards with 3pt navy top accent bar)
        val kpis = buildKpis(rep, currency, strings)
        val indexedKpis = kpis.mapIndexed { idx, pair ->
            val vPaint = when (rep.reportType) {
                ReportType.PURCHASES -> if (idx in 1..3 && !pair.second.startsWith("0 ")) kpiRedPaint else kpiValuePaint
                ReportType.PAYMENTS -> if (idx in 1..3 && !pair.second.startsWith("0 ")) kpiGreenPaint else kpiValuePaint
                ReportType.EXPENSES -> if (idx in 1..2 && !pair.second.startsWith("0 ")) kpiRedPaint else kpiValuePaint
                ReportType.ALL -> when (idx) {
                    0 -> if (rep.totalPurchases > 0.009) kpiRedPaint else kpiValuePaint
                    1 -> if (rep.totalPayments > 0.009) kpiGreenPaint else kpiValuePaint
                    2 -> if (rep.totalExpenses > 0.009) kpiRedPaint else kpiValuePaint
                    3 -> if (rep.netDebtChange > 0.009) kpiRedPaint else if (rep.netDebtChange < -0.009) kpiGreenPaint else kpiValuePaint
                    else -> kpiValuePaint
                }
                ReportType.PERSONAL_DEBTS -> when (idx) {
                    2 -> if ((rep.personalOwedByMePaid + rep.personalOwedToMeCollected) > 0.009) kpiGreenPaint else kpiValuePaint
                    else -> kpiValuePaint
                }
            }
            Triple(pair.first, pair.second, vPaint)
        }
        val orderedKpis = if (isRtl) indexedKpis.reversed() else indexedKpis
        val kpiGap = 8f
        val kpiCardW = (contentWidth - kpiGap * (orderedKpis.size - 1)) / orderedKpis.size
        val kpiLayouts = orderedKpis.map { (lbl, value, vPaint) ->
            makeLayout(lbl, metaLabelPaint, kpiCardW - 16f) to makeLayout(value, vPaint, kpiCardW - 16f)
        }
        val kpiCardH = kpiLayouts.maxOf { (l, v) -> l.height + 5f + v.height } + 20f
        ensureSpace(kpiCardH + 10f)
        kpiLayouts.forEachIndexed { idx, (lblL, valL) ->
            val left = margin + idx * (kpiCardW + kpiGap)
            val cardRect = RectF(left, y, left + kpiCardW, y + kpiCardH)
            val cardPath = Path().apply { addRoundRect(cardRect, 9f, 9f, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(cardPath)
            canvas.drawRect(cardRect, fillWhitePaint)
            canvas.drawRect(cardRect.left, cardRect.top, cardRect.right, cardRect.top + 3f, fillNavyPaint)
            canvas.restore()
            canvas.drawRoundRect(cardRect, 9f, 9f, borderPaint)
            drawLayoutAt(lblL, cardRect.left + 8f, cardRect.top + 10f)
            drawLayoutAt(valL, cardRect.left + 8f, cardRect.top + 10f + lblL.height + 5f)
        }
        y += kpiCardH + 12f

        // Helper for bordered table cells
        fun drawTableRow(
            colWidths: List<Float>,
            cellLayouts: List<StaticLayout>,
            bgPaint: Paint?,
            minRowH: Float = 22f
        ) {
            val rowH = (cellLayouts.maxOf { it.height.toFloat() } + 11f).coerceAtLeast(minRowH)
            var cx = margin
            colWidths.forEachIndexed { idx, w ->
                val cellRect = RectF(cx, y, cx + w, y + rowH)
                if (bgPaint != null) {
                    canvas.drawRect(cellRect, bgPaint)
                }
                canvas.drawRect(cellRect, borderPaint)
                val layout = cellLayouts[idx]
                val ty = cellRect.top + (rowH - layout.height) / 2f
                drawLayoutAt(layout, cellRect.left + 6f, ty)
                cx += w
            }
            y += rowH
        }

        // 4. Shop Statement Table (if a specific shop is selected)
        rep.statement?.let { stmt ->
            val colDesc = when (strings.lang) {
                AppLanguage.AR -> "البيان"
                AppLanguage.EN -> "Description"
                AppLanguage.FR -> "Libellé"
            }
            val colDebit = when (strings.lang) {
                AppLanguage.AR -> "دين (+)"
                AppLanguage.EN -> "Debit (+)"
                AppLanguage.FR -> "Débit (+)"
            }
            val colCredit = when (strings.lang) {
                AppLanguage.AR -> "مسدد (-)"
                AppLanguage.EN -> "Paid (-)"
                AppLanguage.FR -> "Payé (-)"
            }
            val colBal = when (strings.lang) {
                AppLanguage.AR -> "الرصيد"
                AppLanguage.EN -> "Balance"
                AppLanguage.FR -> "Solde"
            }

            val baseWidths = listOf(74f, 197f, 82f, 82f, 96f)
            val baseHeaders = listOf(strings.dateLabel, colDesc, colDebit, colCredit, colBal)
            val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
            val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

            fun drawStatementHeader() {
                val hLayouts = headers.mapIndexed { idx, h ->
                    makeLayout(h, thTextPaint, colWidths[idx] - 12f)
                }
                drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
            }

            drawSectionTitle("${strings.statementBtn}: ${stmt.shopBalance.shop.name}")
            ensureSpace(50f)
            drawStatementHeader()

            val openDateStr = FormatUtils.formatPhoneDate(rep.from, context, strings.lang.code, "—")
            val openBalPaint = when {
                stmt.openingForPeriod > 0.009 -> debitBoldPaint
                stmt.openingForPeriod < -0.009 -> creditBoldPaint
                else -> cellBoldPaint
            }
            val openCellsRaw = listOf(
                openDateStr to cellPaint,
                strings.openingBalanceLabel to cellPaint,
                "—" to cellPaint,
                "—" to cellPaint,
                FormatUtils.money(stmt.openingForPeriod, currency) to openBalPaint
            )
            val openCells = if (isRtl) openCellsRaw.reversed() else openCellsRaw
            val openLayouts = openCells.mapIndexed { idx, (txt, p) ->
                makeLayout(txt, p, colWidths[idx] - 12f)
            }
            if (ensureSpace(openLayouts.maxOf { it.height.toFloat() } + 12f)) {
                drawStatementHeader()
            }
            drawTableRow(colWidths, openLayouts, fillOpenRowPaint)

            if (stmt.rows.isEmpty()) {
                val emptyL = makeLayout(strings.noMovementsPeriod, cellPaint, contentWidth - 12f, Layout.Alignment.ALIGN_CENTER)
                val rh = emptyL.height + 14f
                ensureSpace(rh)
                val emptyRect = RectF(margin, y, pageWidth - margin, y + rh)
                canvas.drawRect(emptyRect, fillWhitePaint)
                canvas.drawRect(emptyRect, borderPaint)
                drawLayoutAt(emptyL, margin + 6f, y + 7f)
                y += rh
            } else {
                stmt.rows.forEachIndexed { rIdx, r ->
                    val debitTxt = if (r.debit > 0) FormatUtils.money(r.debit, currency) else "—"
                    val creditTxt = if (r.credit > 0) FormatUtils.money(r.credit, currency) else "—"
                    val rDateStr = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                    val rowBalPaint = when {
                        r.balance > 0.009 -> debitBoldPaint
                        r.balance < -0.009 -> creditBoldPaint
                        else -> cellBoldPaint
                    }
                    val rowCellsRaw = listOf(
                        rDateStr to cellPaint,
                        r.title to cellPaint,
                        debitTxt to if (r.debit > 0) debitPaint else cellPaint,
                        creditTxt to if (r.credit > 0) creditPaint else cellPaint,
                        FormatUtils.money(r.balance, currency) to rowBalPaint
                    )
                    val rowCells = if (isRtl) rowCellsRaw.reversed() else rowCellsRaw
                    val rowLayouts = rowCells.mapIndexed { idx, (txt, p) ->
                        makeLayout(txt, p, colWidths[idx] - 12f)
                    }
                    val estH = rowLayouts.maxOf { it.height.toFloat() } + 12f
                    if (ensureSpace(estH)) {
                        drawStatementHeader()
                    }
                    val rowBg = if (rIdx % 2 == 1) fillMetaPaint else fillWhitePaint
                    drawTableRow(colWidths, rowLayouts, rowBg)
                }
            }

            y += 12f
        }

        // 4b. Specialized Report Section Table (when rep.statement == null)
        if (rep.statement == null) {
            when (rep.reportType) {
                ReportType.PURCHASES -> {
                    val baseWidths = listOf(68f, 219f, 80f, 80f, 84f) // sum = 531
                    val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
                    val baseHeaders = listOf(strings.dateLabel, strings.detailsColWord, strings.cashWord, strings.creditWord, totalHeader)
                    val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

                    fun drawHeader() {
                        val hLayouts = headers.mapIndexed { idx, h -> makeLayout(h, thTextPaint, colWidths[idx] - 12f) }
                        drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
                    }

                    drawSectionTitle(strings.purchasesReportTableTitle)
                    ensureSpace(50f)
                    drawHeader()

                    if (rep.rows.isEmpty()) {
                        val emptyL = makeLayout(strings.noOpsPeriod, cellPaint, contentWidth - 12f, Layout.Alignment.ALIGN_CENTER)
                        val rh = emptyL.height + 14f
                        ensureSpace(rh)
                        val emptyRect = RectF(margin, y, pageWidth - margin, y + rh)
                        canvas.drawRect(emptyRect, fillWhitePaint)
                        canvas.drawRect(emptyRect, borderPaint)
                        drawLayoutAt(emptyL, margin + 6f, y + 7f)
                        y += rh
                    } else {
                        rep.rows.take(1500).forEachIndexed { idx, r ->
                            val rDate = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                            val rowCellsRaw = listOf(
                                rDate to cellPaint,
                                r.label to cellPaint,
                                FormatUtils.money(r.paidAmount, currency) to if (r.paidAmount > 0.009) debitPaint else cellPaint,
                                FormatUtils.money(r.creditAmount, currency) to if (r.creditAmount > 0.009) debitPaint else cellPaint,
                                FormatUtils.money(r.amount, currency) to if (r.amount > 0.009) debitBoldPaint else cellBoldPaint
                            )
                            val rowCells = if (isRtl) rowCellsRaw.reversed() else rowCellsRaw
                            val rowLayouts = rowCells.mapIndexed { cIdx, (txt, p) -> makeLayout(txt, p, colWidths[cIdx] - 12f) }
                            val estH = rowLayouts.maxOf { it.height.toFloat() } + 12f
                            if (ensureSpace(estH)) drawHeader()
                            drawTableRow(colWidths, rowLayouts, if (idx % 2 == 1) fillMetaPaint else fillWhitePaint)
                        }
                    }

                    y += 10f
                }

                ReportType.PAYMENTS -> {
                    val baseWidths = listOf(84f, 327f, 120f) // sum = 531
                    val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
                    val baseHeaders = listOf(strings.dateLabel, strings.detailsColWord, totalHeader)
                    val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

                    fun drawHeader() {
                        val hLayouts = headers.mapIndexed { idx, h -> makeLayout(h, thTextPaint, colWidths[idx] - 12f) }
                        drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
                    }

                    drawSectionTitle(strings.paymentsReportTableTitle)
                    ensureSpace(50f)
                    drawHeader()

                    if (rep.rows.isEmpty()) {
                        val emptyL = makeLayout(strings.noOpsPeriod, cellPaint, contentWidth - 12f, Layout.Alignment.ALIGN_CENTER)
                        val rh = emptyL.height + 14f
                        ensureSpace(rh)
                        val emptyRect = RectF(margin, y, pageWidth - margin, y + rh)
                        canvas.drawRect(emptyRect, fillWhitePaint)
                        canvas.drawRect(emptyRect, borderPaint)
                        drawLayoutAt(emptyL, margin + 6f, y + 7f)
                        y += rh
                    } else {
                        rep.rows.take(1500).forEachIndexed { idx, r ->
                            val rDate = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                            val rowCellsRaw = listOf(
                                rDate to cellPaint,
                                r.label to cellPaint,
                                FormatUtils.money(r.amount, currency) to creditBoldPaint
                            )
                            val rowCells = if (isRtl) rowCellsRaw.reversed() else rowCellsRaw
                            val rowLayouts = rowCells.mapIndexed { cIdx, (txt, p) -> makeLayout(txt, p, colWidths[cIdx] - 12f) }
                            val estH = rowLayouts.maxOf { it.height.toFloat() } + 12f
                            if (ensureSpace(estH)) drawHeader()
                            drawTableRow(colWidths, rowLayouts, if (idx % 2 == 1) fillMetaPaint else fillWhitePaint)
                        }
                    }

                    y += 10f
                }

                ReportType.EXPENSES -> {
                    val baseWidths = listOf(80f, 110f, 231f, 110f) // sum = 531
                    val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
                    val baseHeaders = listOf(strings.dateLabel, strings.categoryLabel, strings.detailsColWord, totalHeader)
                    val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

                    fun drawHeader() {
                        val hLayouts = headers.mapIndexed { idx, h -> makeLayout(h, thTextPaint, colWidths[idx] - 12f) }
                        drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
                    }

                    drawSectionTitle(strings.expensesReportTableTitle)
                    ensureSpace(50f)
                    drawHeader()

                    if (rep.rows.isEmpty()) {
                        val emptyL = makeLayout(strings.noOpsPeriod, cellPaint, contentWidth - 12f, Layout.Alignment.ALIGN_CENTER)
                        val rh = emptyL.height + 14f
                        ensureSpace(rh)
                        val emptyRect = RectF(margin, y, pageWidth - margin, y + rh)
                        canvas.drawRect(emptyRect, fillWhitePaint)
                        canvas.drawRect(emptyRect, borderPaint)
                        drawLayoutAt(emptyL, margin + 6f, y + 7f)
                        y += rh
                    } else {
                        rep.rows.take(1500).forEachIndexed { idx, r ->
                            val rDate = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                            val rowCellsRaw = listOf(
                                rDate to cellPaint,
                                r.detail to cellBoldPaint,
                                r.label to cellPaint,
                                FormatUtils.money(r.amount, currency) to debitBoldPaint
                            )
                            val rowCells = if (isRtl) rowCellsRaw.reversed() else rowCellsRaw
                            val rowLayouts = rowCells.mapIndexed { cIdx, (txt, p) -> makeLayout(txt, p, colWidths[cIdx] - 12f) }
                            val estH = rowLayouts.maxOf { it.height.toFloat() } + 12f
                            if (ensureSpace(estH)) drawHeader()
                            drawTableRow(colWidths, rowLayouts, if (idx % 2 == 1) fillMetaPaint else fillWhitePaint)
                        }
                    }

                    y += 10f
                }

                ReportType.ALL -> {
                    val baseWidths = listOf(80f, 110f, 231f, 110f) // sum = 531
                    val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
                    val baseHeaders = listOf(strings.dateLabel, strings.typeColWord, strings.detailsColWord, totalHeader)
                    val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

                    fun drawHeader() {
                        val hLayouts = headers.mapIndexed { idx, h -> makeLayout(h, thTextPaint, colWidths[idx] - 12f) }
                        drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
                    }

                    drawSectionTitle(strings.allOpsReportTableTitle)
                    ensureSpace(50f)
                    drawHeader()

                    if (rep.rows.isEmpty()) {
                        val emptyL = makeLayout(strings.noOpsPeriod, cellPaint, contentWidth - 12f, Layout.Alignment.ALIGN_CENTER)
                        val rh = emptyL.height + 14f
                        ensureSpace(rh)
                        val emptyRect = RectF(margin, y, pageWidth - margin, y + rh)
                        canvas.drawRect(emptyRect, fillWhitePaint)
                        canvas.drawRect(emptyRect, borderPaint)
                        drawLayoutAt(emptyL, margin + 6f, y + 7f)
                        y += rh
                    } else {
                        rep.rows.take(1500).forEachIndexed { idx, r ->
                            val rDate = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                            val rowAmtPaint = when {
                                r.amount <= 0.009 -> cellBoldPaint
                                r.type == strings.paymentsWord || r.type == strings.tabPayments -> creditBoldPaint
                                else -> debitBoldPaint
                            }
                            val rowCellsRaw = listOf(
                                rDate to cellPaint,
                                r.type to cellBoldPaint,
                                r.label to cellPaint,
                                FormatUtils.money(r.amount, currency) to rowAmtPaint
                            )
                            val rowCells = if (isRtl) rowCellsRaw.reversed() else rowCellsRaw
                            val rowLayouts = rowCells.mapIndexed { cIdx, (txt, p) -> makeLayout(txt, p, colWidths[cIdx] - 12f) }
                            val estH = rowLayouts.maxOf { it.height.toFloat() } + 12f
                            if (ensureSpace(estH)) drawHeader()
                            drawTableRow(colWidths, rowLayouts, if (idx % 2 == 1) fillMetaPaint else fillWhitePaint)
                        }
                    }

                    y += 10f
                }

                ReportType.PERSONAL_DEBTS -> {
                    val baseWidths = listOf(66f, 84f, 173f, 70f, 68f, 70f) // sum = 531
                    val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
                    val baseHeaders = listOf(strings.dateLabel, strings.typeColWord, strings.detailsColWord, totalHeader, strings.totalPaidLabel, strings.remainingLabel)
                    val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

                    fun drawHeader() {
                        val hLayouts = headers.mapIndexed { idx, h -> makeLayout(h, thTextPaint, colWidths[idx] - 10f) }
                        drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
                    }

                    drawSectionTitle(strings.personalDebtsReportTableTitle)
                    ensureSpace(50f)
                    drawHeader()

                    if (rep.rows.isEmpty()) {
                        val emptyL = makeLayout(strings.noOpsPeriod, cellPaint, contentWidth - 12f, Layout.Alignment.ALIGN_CENTER)
                        val rh = emptyL.height + 14f
                        ensureSpace(rh)
                        val emptyRect = RectF(margin, y, pageWidth - margin, y + rh)
                        canvas.drawRect(emptyRect, fillWhitePaint)
                        canvas.drawRect(emptyRect, borderPaint)
                        drawLayoutAt(emptyL, margin + 6f, y + 7f)
                        y += rh
                    } else {
                        rep.rows.take(1500).forEachIndexed { idx, r ->
                            val rDate = FormatUtils.formatPhoneDate(r.date, context, strings.lang.code)
                            val rowPaint = if (r.isPositive) creditBoldPaint else debitBoldPaint
                            val rowCellsRaw = listOf(
                                rDate to cellPaint,
                                r.type to cellBoldPaint,
                                r.label to cellPaint,
                                FormatUtils.money(r.amount, currency) to rowPaint,
                                FormatUtils.money(r.paidAmount, currency) to creditPaint,
                                FormatUtils.money(r.creditAmount, currency) to if (r.creditAmount > 0.009) rowPaint else cellPaint
                            )
                            val rowCells = if (isRtl) rowCellsRaw.reversed() else rowCellsRaw
                            val rowLayouts = rowCells.mapIndexed { cIdx, (txt, p) -> makeLayout(txt, p, colWidths[cIdx] - 10f) }
                            val estH = rowLayouts.maxOf { it.height.toFloat() } + 12f
                            if (ensureSpace(estH)) drawHeader()
                            drawTableRow(colWidths, rowLayouts, if (idx % 2 == 1) fillMetaPaint else fillWhitePaint)

                            if (r.movements.isEmpty()) {
                                val noMoveL = makeLayout("↳ ${strings.debtNoMovementsYet}", metaLabelPaint, contentWidth - 20f)
                                val subH = noMoveL.height + 10f
                                if (ensureSpace(subH)) drawHeader()
                                val subRect = RectF(margin, y, pageWidth - margin, y + subH)
                                canvas.drawRect(subRect, fillMetaPaint)
                                canvas.drawRect(subRect, borderPaint)
                                drawLayoutAt(noMoveL, margin + 10f, y + 5f)
                                y += subH
                            } else {
                                val hdrL = makeLayout("${strings.debtMovementsSectionLabel} (${r.movements.size}):", cellBoldPaint, contentWidth - 20f)
                                val hdrH = hdrL.height + 8f
                                if (ensureSpace(hdrH + 18f)) drawHeader()
                                val hdrRect = RectF(margin, y, pageWidth - margin, y + hdrH)
                                canvas.drawRect(hdrRect, fillMetaPaint)
                                canvas.drawRect(hdrRect, borderPaint)
                                drawLayoutAt(hdrL, margin + 10f, y + 4f)
                                y += hdrH

                                r.movements.forEach { m ->
                                    val mDate = FormatUtils.formatPhoneDate(m.date, context, strings.lang.code)
                                    val mNote = if (m.note.isNotBlank()) " · ${m.note}" else ""
                                    val docTag = if (m.hasDocument) " 📎" else ""
                                    val lineTxt = "↳ $mDate · ${m.movementTypeLabel}: ${FormatUtils.money(m.amount, currency)}$mNote$docTag"
                                    val mLayout = makeLayout(lineTxt, creditPaint, contentWidth - 24f)
                                    val mH = mLayout.height + 8f
                                    if (ensureSpace(mH)) drawHeader()
                                    val mRect = RectF(margin, y, pageWidth - margin, y + mH)
                                    canvas.drawRect(mRect, fillMetaPaint)
                                    canvas.drawRect(mRect, borderPaint)
                                    drawLayoutAt(mLayout, margin + 12f, y + 4f)
                                    y += mH
                                }
                            }
                        }
                    }

                    y += 10f
                }
            }
        }

        // 5. Expense Breakdown Table (strictly only for Expenses & unfiltered Comprehensive reports)
        if ((rep.reportType == ReportType.EXPENSES || (rep.reportType == ReportType.ALL && rep.statement == null)) && rep.expenseBreakdown.isNotEmpty()) {
            val baseWidths = listOf(241f, 130f, 160f) // Category, Total, Share bar + %
            val colWidths = if (isRtl) baseWidths.reversed() else baseWidths
            val baseHeaders = listOf(strings.categoryLabel, totalHeader, shareHeader)
            val headers = if (isRtl) baseHeaders.reversed() else baseHeaders

            fun drawExpenseHeader() {
                val hLayouts = headers.mapIndexed { idx, h ->
                    makeLayout(h, thTextPaint, colWidths[idx] - 12f)
                }
                drawTableRow(colWidths, hLayouts, fillThPaint, 24f)
            }

            drawSectionTitle(strings.expenseBreakdownTitle)
            ensureSpace(50f)
            drawExpenseHeader()

            rep.expenseBreakdown.forEachIndexed { idx, cat ->
                val catL = makeLayout(cat.category, cellBoldPaint, baseWidths[0] - 12f)
                val totL = makeLayout(FormatUtils.money(cat.total, currency), if (cat.total > 0.009) debitBoldPaint else cellPaint, baseWidths[1] - 12f)
                val pctL = makeLayout("${cat.percent}%", cellBoldPaint, 36f)
                val rowH = (maxOf(catL.height, totL.height, pctL.height).toFloat() + 12f).coerceAtLeast(24f)
                if (ensureSpace(rowH)) {
                    drawExpenseHeader()
                }
                val rowBg = if (idx % 2 == 1) fillMetaPaint else fillWhitePaint
                val catColX = if (isRtl) margin + baseWidths[2] + baseWidths[1] else margin
                val totColX = if (isRtl) margin + baseWidths[2] else margin + baseWidths[0]
                val shareColX = if (isRtl) margin else margin + baseWidths[0] + baseWidths[1]

                val catRect = RectF(catColX, y, catColX + baseWidths[0], y + rowH)
                val totRect = RectF(totColX, y, totColX + baseWidths[1], y + rowH)
                val shareRect = RectF(shareColX, y, shareColX + baseWidths[2], y + rowH)

                listOf(catRect, totRect, shareRect).forEach { r ->
                    canvas.drawRect(r, rowBg)
                    canvas.drawRect(r, borderPaint)
                }
                drawLayoutAt(catL, catRect.left + 6f, catRect.top + (rowH - catL.height) / 2f)
                drawLayoutAt(totL, totRect.left + 6f, totRect.top + (rowH - totL.height) / 2f)

                val trackW = 86f
                val trackH = 7f
                val trackLeft = if (isRtl) shareRect.right - 8f - trackW else shareRect.left + 8f
                val trackTop = shareRect.top + (rowH - trackH) / 2f
                val trackRect = RectF(trackLeft, trackTop, trackLeft + trackW, trackTop + trackH)
                canvas.drawRoundRect(trackRect, 4f, 4f, fillTrackPaint)
                val fillW = trackW * (cat.percent.coerceIn(2, 100) / 100f)
                val fillRect = if (isRtl) {
                    RectF(trackRect.right - fillW, trackRect.top, trackRect.right, trackRect.bottom)
                } else {
                    RectF(trackRect.left, trackRect.top, trackRect.left + fillW, trackRect.bottom)
                }
                canvas.drawRoundRect(fillRect, 4f, 4f, fillTealPaint)

                val pctX = if (isRtl) trackRect.left - 42f else trackRect.right + 8f
                drawLayoutAt(pctL, pctX, shareRect.top + (rowH - pctL.height) / 2f)

                y += rowH
            }
            y += 14f
        }

        // 5b. Single Unified Net Balance Banner (present once at the bottom of every PDF report)
        val pdfNetRaw = when {
            rep.statement != null -> rep.statement.rows.lastOrNull()?.balance ?: rep.statement.openingForPeriod
            rep.reportType == ReportType.EXPENSES -> rep.totalExpenses
            else -> rep.currentLedgerBalance
        }
        val pdfBottomPrimaryBalance = abs(pdfNetRaw)
        val pdfIsExpenseOnly = rep.statement == null && rep.reportType == ReportType.EXPENSES
        val pdfBottomNote = when {
            pdfIsExpenseOnly -> if (pdfNetRaw > 0.009) strings.reportExpenses else strings.statusSettled
            pdfNetRaw > 0.009 -> strings.statusDebtOwed
            pdfNetRaw < -0.009 -> strings.statusCreditYours
            else -> strings.statusSettled
        }
        val pdfBottomColor = when {
            pdfIsExpenseOnly -> if (pdfNetRaw > 0.009) Color.rgb(248, 113, 113) else Color.WHITE
            pdfNetRaw > 0.009 -> Color.rgb(248, 113, 113)
            pdfNetRaw < -0.009 -> Color.rgb(74, 222, 128)
            else -> Color.WHITE
        }
        val bottomValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfBottomColor
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bottomNotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfBottomColor
            textSize = 9.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valBoxW = 148f
        val lblBoxW = contentWidth - valBoxW - 36f
        val bTitleL = makeLayout(strings.totalBalanceBottomLabel, whiteBoldPaint, lblBoxW)
        val bNoteL = makeLayout(pdfBottomNote, bottomNotePaint, lblBoxW)
        val bValL = makeLayout(FormatUtils.money(pdfBottomPrimaryBalance, currency), bottomValPaint, valBoxW)
        val bBoxH = maxOf(bTitleL.height + 3f + bNoteL.height, bValL.height.toFloat()) + 20f
        ensureSpace(bBoxH + 14f)
        val bRect = RectF(margin, y, pageWidth - margin, y + bBoxH)
        val bPath = Path().apply { addRoundRect(bRect, 10f, 10f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(bPath)
        canvas.drawRect(bRect, fillNavyPaint)
        val bAccentLeft = if (isRtl) bRect.right - 5f else bRect.left
        canvas.drawRect(bAccentLeft, bRect.top, bAccentLeft + 5f, bRect.bottom, fillGoldPaint)
        canvas.restore()
        if (isRtl) {
            val lblX = bRect.right - 14f - lblBoxW
            drawLayoutAt(bTitleL, lblX, bRect.top + 10f)
            drawLayoutAt(bNoteL, lblX, bRect.top + 10f + bTitleL.height + 3f)
            drawLayoutAt(bValL, bRect.left + 12f, bRect.top + (bBoxH - bValL.height) / 2f)
        } else {
            val lblX = bRect.left + 14f
            drawLayoutAt(bTitleL, lblX, bRect.top + 10f)
            drawLayoutAt(bNoteL, lblX, bRect.top + 10f + bTitleL.height + 3f)
            drawLayoutAt(bValL, bRect.right - 12f - valBoxW, bRect.top + (bBoxH - bValL.height) / 2f)
        }
        y = bRect.bottom + 14f

        // 6. Signature Boxes (Review / Approval)
        val signGap = 12f
        val signBoxW = (contentWidth - signGap) / 2f
        val signL1 = makeLayout("$reviewSign1\n....................................................", signLabelPaint, signBoxW - 20f)
        val signL2 = makeLayout("$reviewSign2\n....................................................", signLabelPaint, signBoxW - 20f)
        val signBoxH = maxOf(signL1.height, signL2.height) + 22f
        ensureSpace(signBoxH + 14f)

        val firstSignRect = RectF(margin, y, margin + signBoxW, y + signBoxH)
        val secondSignRect = RectF(margin + signBoxW + signGap, y, pageWidth - margin, y + signBoxH)
        canvas.drawRoundRect(firstSignRect, 8f, 8f, dashedBorderPaint)
        canvas.drawRoundRect(secondSignRect, 8f, 8f, dashedBorderPaint)
        if (isRtl) {
            drawLayoutAt(signL1, secondSignRect.left + 10f, secondSignRect.top + 10f)
            drawLayoutAt(signL2, firstSignRect.left + 10f, firstSignRect.top + 10f)
        } else {
            drawLayoutAt(signL1, firstSignRect.left + 10f, firstSignRect.top + 10f)
            drawLayoutAt(signL2, secondSignRect.left + 10f, secondSignRect.top + 10f)
        }
        y = firstSignRect.bottom + 14f

        // 7. Developer Footer Card (BM-SOFT)
        val devTitleL = makeLayout(strings.devFooterLine, devTitlePaint, contentWidth - 24f)
        val devContactsL = makeLayout(
            "Email: $DEVELOPER_EMAIL   ·   WhatsApp: $DEVELOPER_WHATSAPP   ·   Telegram: $DEVELOPER_TELEGRAM",
            cellPaint,
            contentWidth - 24f
        )
        val devNoteL = makeLayout(
            "${strings.appName} · $DEVELOPER_NAME · $refLabel: $refCode",
            pageFootPaint,
            contentWidth - 24f
        )
        val devBoxH = devTitleL.height + 5f + devContactsL.height + 5f + devNoteL.height + 22f
        ensureSpace(devBoxH + 8f)

        val devRect = RectF(margin, y, pageWidth - margin, y + devBoxH)
        val devPath = Path().apply { addRoundRect(devRect, 10f, 10f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(devPath)
        canvas.drawRect(devRect, fillFooterPaint)
        canvas.drawRect(devRect.left, devRect.top, devRect.right, devRect.top + 3f, fillNavyPaint)
        canvas.restore()
        canvas.drawRoundRect(devRect, 10f, 10f, borderPaint)

        var dy = devRect.top + 11f
        drawLayoutAt(devTitleL, devRect.left + 12f, dy)
        dy += devTitleL.height + 5f
        drawLayoutAt(devContactsL, devRect.left + 12f, dy)
        dy += devContactsL.height + 5f
        drawLayoutAt(devNoteL, devRect.left + 12f, dy)

        drawPageNumberFooter()
        document.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        outFile
    }

    enum class DebtVoucherKind {
        RECEIPT,    // سند قبض (استلام مبلغ من مدين لك)
        PAYMENT,    // سند دفع / صرف (سداد مبلغ لدائن عليك)
        PROMISSORY  // سند دين / التزام مالي أصلي
    }

    data class DebtVoucherPayload(
        val voucherNo: String,
        val kind: DebtVoucherKind,
        val direction: String,
        val personName: String,
        val phone: String,
        val category: String,
        val voucherDate: String,
        val voucherAmount: Double,
        val originalDebtAmount: Double,
        val totalSettledBeforeOrWithVoucher: Double,
        val remainingBalance: Double,
        val note: String,
        val hasAttachedDocument: Boolean
    )

    fun resolveVoucherTitle(kind: DebtVoucherKind, strings: AppStrings): String = when (kind) {
        DebtVoucherKind.RECEIPT -> strings.voucherReceiptTitle
        DebtVoucherKind.PAYMENT -> strings.voucherPaymentTitle
        DebtVoucherKind.PROMISSORY -> strings.voucherPromissoryTitle
    }

    fun buildDebtVoucherText(
        payload: DebtVoucherPayload,
        currency: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null
    ): String {
        val voucherTitle = resolveVoucherTitle(payload.kind, strings)
        val dateText = FormatUtils.formatPhoneDate(payload.voucherDate, context, strings.lang.code)
        val dirLabel = if (payload.direction == DebtDirection.OWED_TO_ME) {
            strings.debtOwedToMe
        } else {
            strings.debtOwedByMe
        }
        return buildString {
            appendLine("🧾 *$voucherTitle*")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("${strings.voucherNoLabel}: #${payload.voucherNo}")
            appendLine("${strings.dateLabel}: $dateText")
            appendLine("${strings.voucherPartyLabel}: ${payload.personName}")
            if (payload.phone.isNotBlank()) {
                appendLine("${strings.phoneLabel}: ${payload.phone}")
            }
            appendLine("${strings.voucherTypeLabel}: $dirLabel (${payload.category})")
            appendLine("${strings.voucherPaidAmountLabel}: ${FormatUtils.money(payload.voucherAmount, currency)}")
            appendLine("${strings.voucherOriginalDebtLabel}: ${FormatUtils.money(payload.originalDebtAmount, currency)}")
            appendLine("${strings.totalPaidLabel}: ${FormatUtils.money(payload.totalSettledBeforeOrWithVoucher, currency)}")
            appendLine("${strings.voucherRemainingLabel}: ${FormatUtils.money(payload.remainingBalance, currency)}")
            if (payload.note.isNotBlank()) {
                appendLine("${strings.notesLabel}: ${payload.note}")
            }
            if (payload.hasAttachedDocument) {
                appendLine("📎 ${strings.voucherDocAttachedNote}")
            }
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("${strings.appName} — ${strings.devFooterLine}")
        }
    }

    fun buildDebtVoucherHtml(
        payload: DebtVoucherPayload,
        currency: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): String {
        val dir = if (strings.lang.isRtl) "rtl" else "ltr"
        val textAlign = if (strings.lang.isRtl) "right" else "left"
        val isPositiveAccent = payload.kind == DebtVoucherKind.RECEIPT ||
            (payload.kind == DebtVoucherKind.PROMISSORY && payload.direction == DebtDirection.OWED_TO_ME)
        val accentHex = if (isPositiveAccent) "#16A34A" else "#DC2626"
        val accentBg = if (isPositiveAccent) "#ECFDF5" else "#FEF2F2"
        val remHex = when {
            payload.remainingBalance <= 0.009 -> "#16A34A"
            payload.direction == DebtDirection.OWED_TO_ME -> "#16A34A"
            else -> "#DC2626"
        }
        val voucherTitle = resolveVoucherTitle(payload.kind, strings)
        val dirLabel = if (payload.direction == DebtDirection.OWED_TO_ME) {
            strings.debtOwedToMe
        } else {
            strings.debtOwedByMe
        }
        val dateText = FormatUtils.formatPhoneDate(payload.voucherDate, context, strings.lang.code)
        val issuedAt = FormatUtils.formatDateTimeArabic(FormatUtils.nowISO(), strings.lang.code, "-")
        val signLeft = when (strings.lang) {
            AppLanguage.AR -> "توقيع المسلم / الدافع"
            AppLanguage.EN -> "Payer Signature"
            AppLanguage.FR -> "Signature payeur"
        }
        val signRight = when (strings.lang) {
            AppLanguage.AR -> "توقيع المستلم / الختم"
            AppLanguage.EN -> "Receiver Signature"
            AppLanguage.FR -> "Signature bénéficiaire"
        }
        return """
            <!DOCTYPE html>
            <html dir="$dir" lang="${strings.lang.code}">
            <head>
              <meta charset="UTF-8" />
              <style>
                * { box-sizing: border-box; }
                body { font-family: Tahoma, Arial, sans-serif; margin: 18px; color: #0F172A; background: #FFF; }
                .voucher { max-width: 720px; margin: auto; border: 2px solid ${pdfTheme.primaryDarkHex}; border-radius: 14px; overflow: hidden; }
                .header { background: linear-gradient(135deg, ${pdfTheme.primaryDarkHex}, ${pdfTheme.primaryMidHex}); color: #F8FAFC; padding: 18px 20px; border-bottom: 4px solid ${pdfTheme.accentHex}; display: flex; justify-content: space-between; align-items: center; }
                .brand { color: ${pdfTheme.accentLightHex}; font-size: 13px; font-weight: 700; }
                .vtitle { font-size: 20px; font-weight: 800; margin-top: 4px; }
                .vno { background: rgba(255,255,255,0.12); border: 1px solid ${pdfTheme.accentHex}; color: ${pdfTheme.accentLightHex}; border-radius: 999px; padding: 6px 14px; font-weight: 700; font-size: 13px; }
                .amt-banner { background: $accentBg; border-bottom: 1px solid #E2E8F0; padding: 14px 20px; display: flex; justify-content: space-between; align-items: center; }
                .amt-lbl { font-size: 13px; color: #475569; font-weight: 600; }
                .amt-val { font-size: 24px; font-weight: 800; color: $accentHex; }
                .grid { width: 100%; border-collapse: collapse; }
                .grid td { padding: 11px 18px; border-bottom: 1px solid #E2E8F0; text-align: $textAlign; font-size: 13px; }
                .grid td.k { width: 38%; color: #475569; font-weight: 700; background: #F8FAFC; }
                .grid td.v { color: #0F172A; font-weight: 600; }
                .rem { color: $remHex; font-weight: 800; font-size: 15px; }
                .signs { display: flex; gap: 14px; padding: 16px 20px; }
                .sign-box { flex: 1; border: 1.5px dashed #94A3B8; border-radius: 10px; padding: 14px; min-height: 68px; font-size: 12px; color: #475569; }
                .footer { background: #F8FAFC; border-top: 1px solid #E2E8F0; padding: 10px 18px; font-size: 11px; color: #475569; text-align: center; }
              </style>
            </head>
            <body>
              <div class="voucher">
                <div class="header">
                  <div>
                    <div class="brand">${FormatUtils.escapeHtml(strings.appName)} · ${formatBmSoftHtml("BM-SOFT®")}</div>
                    <div class="vtitle">${FormatUtils.escapeHtml(voucherTitle)}</div>
                  </div>
                  <div class="vno">${FormatUtils.escapeHtml(strings.voucherNoLabel)}: #${FormatUtils.escapeHtml(payload.voucherNo)}</div>
                </div>
                <div class="amt-banner">
                  <div>
                    <div class="amt-lbl">${FormatUtils.escapeHtml(strings.voucherPaidAmountLabel)}</div>
                    <div style="font-size:12px;color:#64748B;">${FormatUtils.escapeHtml(dateText)}</div>
                  </div>
                  <div class="amt-val">${FormatUtils.escapeHtml(FormatUtils.money(payload.voucherAmount, currency))}</div>
                </div>
                <table class="grid">
                  <tr><td class="k">${FormatUtils.escapeHtml(strings.voucherPartyLabel)}</td><td class="v">${FormatUtils.escapeHtml(payload.personName)}</td></tr>
                  ${if (payload.phone.isNotBlank()) "<tr><td class=\"k\">${FormatUtils.escapeHtml(strings.phoneLabel)}</td><td class=\"v\">${FormatUtils.escapeHtml(payload.phone)}</td></tr>" else ""}
                  <tr><td class="k">${FormatUtils.escapeHtml(strings.voucherTypeLabel)}</td><td class="v">${FormatUtils.escapeHtml("$dirLabel · ${payload.category}")}</td></tr>
                  <tr><td class="k">${FormatUtils.escapeHtml(strings.voucherOriginalDebtLabel)}</td><td class="v">${FormatUtils.escapeHtml(FormatUtils.money(payload.originalDebtAmount, currency))}</td></tr>
                  <tr><td class="k">${FormatUtils.escapeHtml(strings.totalPaidLabel)}</td><td class="v">${FormatUtils.escapeHtml(FormatUtils.money(payload.totalSettledBeforeOrWithVoucher, currency))}</td></tr>
                  <tr><td class="k">${FormatUtils.escapeHtml(strings.voucherRemainingLabel)}</td><td class="rem">${FormatUtils.escapeHtml(FormatUtils.money(payload.remainingBalance, currency))}</td></tr>
                  ${if (payload.note.isNotBlank()) "<tr><td class=\"k\">${FormatUtils.escapeHtml(strings.notesLabel)}</td><td class=\"v\">${FormatUtils.escapeHtml(payload.note)}</td></tr>" else ""}
                  ${if (payload.hasAttachedDocument) "<tr><td class=\"k\">📎</td><td class=\"v\">${FormatUtils.escapeHtml(strings.voucherDocAttachedNote)}</td></tr>" else ""}
                </table>
                <div class="signs">
                  <div class="sign-box">$signLeft</div>
                  <div class="sign-box">$signRight</div>
                </div>
                <div class="footer">
                  ${formatBmSoftHtml(FormatUtils.escapeHtml(strings.devFooterLine))} · $issuedAt<br/>
                  Email: $DEVELOPER_EMAIL · WhatsApp: $DEVELOPER_WHATSAPP · Telegram: $DEVELOPER_TELEGRAM
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    suspend fun generateDebtVoucherPdf(
        context: Context,
        payload: DebtVoucherPayload,
        currency: String,
        strings: AppStrings = ArabicStrings,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val safeParty = SecurityUtils.sanitizeSafeFileName(payload.personName, "voucher")
        val fileName = SecurityUtils.sanitizeSafeFileName(
            "voucher-${payload.voucherNo}-$safeParty.pdf",
            "voucher.pdf"
        )
        val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)

        val pageWidth = 595
        val pageHeight = 842
        val margin = 32f
        val contentWidth = pageWidth - margin * 2f
        val isRtl = strings.lang.isRtl
        val dirHeuristic = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR

        fun makeLayout(
            text: CharSequence,
            paint: TextPaint,
            maxW: Float,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
        ): StaticLayout = StaticLayout.Builder
            .obtain(formatBmSoftPdfText(text), 0, formatBmSoftPdfText(text).length, paint, maxW.toInt().coerceAtLeast(20))
            .setAlignment(align)
            .setTextDirection(dirHeuristic)
            .setLineSpacing(2f, 1.12f)
            .setIncludePad(false)
            .build()

        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val canvas = page.canvas

        val isPositiveAccent = payload.kind == DebtVoucherKind.RECEIPT ||
            (payload.kind == DebtVoucherKind.PROMISSORY && payload.direction == DebtDirection.OWED_TO_ME)
        val accentColor = if (isPositiveAccent) Color.rgb(22, 163, 74) else Color.rgb(220, 38, 38)
        val accentFill = if (isPositiveAccent) Color.rgb(236, 253, 245) else Color.rgb(254, 242, 242)
        val remColor = when {
            payload.remainingBalance <= 0.009 -> Color.rgb(22, 163, 74)
            payload.direction == DebtDirection.OWED_TO_ME -> Color.rgb(22, 163, 74)
            else -> Color.rgb(220, 38, 38)
        }

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.primaryDarkInt }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.accentColorInt }
        val bannerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentFill }
        val metaBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.zebraBgInt }
        val whiteBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val dashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(148, 163, 184)
            style = Paint.Style.STROKE
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
        }

        val whiteTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val goldSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfTheme.accentLightInt
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val amountValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10.5f
        }
        val remValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = remColor
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val smallPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9f
        }

        var y = margin
        val voucherTitle = resolveVoucherTitle(payload.kind, strings)
        val dateText = FormatUtils.formatPhoneDate(payload.voucherDate, context, strings.lang.code)
        val dirLabel = if (payload.direction == DebtDirection.OWED_TO_ME) strings.debtOwedToMe else strings.debtOwedByMe

        // Header Box
        val headerH = 74f
        val hRect = RectF(margin, y, pageWidth - margin, y + headerH)
        canvas.drawRoundRect(hRect, 12f, 12f, navyPaint)
        canvas.drawRect(margin, y + headerH - 4f, pageWidth - margin, y + headerH, goldPaint)

        val brandL = makeLayout("${strings.appName} · $DEVELOPER_NAME", goldSubPaint, contentWidth - 150f)
        val titleL = makeLayout(voucherTitle, whiteTitlePaint, contentWidth - 150f)
        val noL = makeLayout("${strings.voucherNoLabel}: #${payload.voucherNo}", goldSubPaint, 135f)
        canvas.save()
        if (isRtl) {
            canvas.translate(hRect.right - 16f - (contentWidth - 150f), y + 14f)
            brandL.draw(canvas)
            canvas.translate(0f, brandL.height + 4f)
            titleL.draw(canvas)
            canvas.restore()
            canvas.save()
            canvas.translate(hRect.left + 16f, y + 26f)
            noL.draw(canvas)
        } else {
            canvas.translate(hRect.left + 16f, y + 14f)
            brandL.draw(canvas)
            canvas.translate(0f, brandL.height + 4f)
            titleL.draw(canvas)
            canvas.restore()
            canvas.save()
            canvas.translate(hRect.right - 16f - 135f, y + 26f)
            noL.draw(canvas)
        }
        canvas.restore()
        y = hRect.bottom + 12f

        // Amount Highlight Banner
        val amtH = 60f
        val aRect = RectF(margin, y, pageWidth - margin, y + amtH)
        canvas.drawRoundRect(aRect, 10f, 10f, bannerBgPaint)
        canvas.drawRoundRect(aRect, 10f, 10f, borderPaint)
        val amtLblL = makeLayout("${strings.voucherPaidAmountLabel} ($dateText)", labelPaint, contentWidth * 0.55f)
        val amtValL = makeLayout(FormatUtils.money(payload.voucherAmount, currency), amountValPaint, contentWidth * 0.4f)
        canvas.save()
        if (isRtl) {
            canvas.translate(aRect.right - 14f - contentWidth * 0.55f, aRect.top + (amtH - amtLblL.height) / 2f)
            amtLblL.draw(canvas)
            canvas.restore()
            canvas.save()
            canvas.translate(aRect.left + 14f, aRect.top + (amtH - amtValL.height) / 2f)
            amtValL.draw(canvas)
        } else {
            canvas.translate(aRect.left + 14f, aRect.top + (amtH - amtLblL.height) / 2f)
            amtLblL.draw(canvas)
            canvas.restore()
            canvas.save()
            canvas.translate(aRect.right - 14f - contentWidth * 0.4f, aRect.top + (amtH - amtValL.height) / 2f)
            amtValL.draw(canvas)
        }
        canvas.restore()
        y = aRect.bottom + 12f

        // Details Table
        val rows = buildList {
            add(Triple(strings.voucherPartyLabel, payload.personName, valuePaint))
            if (payload.phone.isNotBlank()) add(Triple(strings.phoneLabel, payload.phone, valuePaint))
            add(Triple(strings.voucherTypeLabel, "$dirLabel · ${payload.category}", valuePaint))
            add(Triple(strings.voucherOriginalDebtLabel, FormatUtils.money(payload.originalDebtAmount, currency), valuePaint))
            add(Triple(strings.totalPaidLabel, FormatUtils.money(payload.totalSettledBeforeOrWithVoucher, currency), valuePaint))
            add(Triple(strings.voucherRemainingLabel, FormatUtils.money(payload.remainingBalance, currency), remValPaint))
            if (payload.note.isNotBlank()) add(Triple(strings.notesLabel, payload.note, valuePaint))
            if (payload.hasAttachedDocument) add(Triple("📎", strings.voucherDocAttachedNote, valuePaint))
        }
        val keyW = contentWidth * 0.36f
        val valW = contentWidth * 0.64f
        rows.forEach { (k, v, vPaint) ->
            val kL = makeLayout(k, labelPaint, keyW - 18f)
            val vL = makeLayout(v, vPaint, valW - 18f)
            val rH = maxOf(kL.height, vL.height).toFloat() + 18f
            val kRect = if (isRtl) RectF(margin + valW, y, pageWidth - margin, y + rH) else RectF(margin, y, margin + keyW, y + rH)
            val vRect = if (isRtl) RectF(margin, y, margin + valW, y + rH) else RectF(margin + keyW, y, pageWidth - margin, y + rH)
            canvas.drawRect(kRect, metaBgPaint)
            canvas.drawRect(vRect, whiteBgPaint)
            canvas.drawRect(kRect, borderPaint)
            canvas.drawRect(vRect, borderPaint)
            canvas.save()
            canvas.translate(kRect.left + 9f, kRect.top + (rH - kL.height) / 2f)
            kL.draw(canvas)
            canvas.restore()
            canvas.save()
            canvas.translate(vRect.left + 9f, vRect.top + (rH - vL.height) / 2f)
            vL.draw(canvas)
            canvas.restore()
            y += rH
        }
        y += 18f

        // Signatures
        val signGap = 14f
        val signW = (contentWidth - signGap) / 2f
        val sign1Txt = when (strings.lang) {
            AppLanguage.AR -> "توقيع الدافع / المسلم\n\n................................."
            AppLanguage.EN -> "Payer Signature\n\n................................."
            AppLanguage.FR -> "Signature payeur\n\n................................."
        }
        val sign2Txt = when (strings.lang) {
            AppLanguage.AR -> "توقيع المستلم / الختم\n\n................................."
            AppLanguage.EN -> "Receiver Signature / Stamp\n\n................................."
            AppLanguage.FR -> "Signature bénéficiaire\n\n................................."
        }
        val s1L = makeLayout(sign1Txt, labelPaint, signW - 20f)
        val s2L = makeLayout(sign2Txt, labelPaint, signW - 20f)
        val signH = maxOf(s1L.height, s2L.height) + 22f
        val sRect1 = RectF(margin, y, margin + signW, y + signH)
        val sRect2 = RectF(margin + signW + signGap, y, pageWidth - margin, y + signH)
        canvas.drawRoundRect(sRect1, 8f, 8f, dashedPaint)
        canvas.drawRoundRect(sRect2, 8f, 8f, dashedPaint)
        canvas.save()
        canvas.translate((if (isRtl) sRect2 else sRect1).left + 10f, y + 10f)
        s1L.draw(canvas)
        canvas.restore()
        canvas.save()
        canvas.translate((if (isRtl) sRect1 else sRect2).left + 10f, y + 10f)
        s2L.draw(canvas)
        canvas.restore()
        y += signH + 18f

        // Footer
        val footRect = RectF(margin, y, pageWidth - margin, y + 54f)
        canvas.drawRoundRect(footRect, 8f, 8f, metaBgPaint)
        canvas.drawRoundRect(footRect, 8f, 8f, borderPaint)
        val f1 = makeLayout(strings.devFooterLine, labelPaint, contentWidth - 20f)
        val f2 = makeLayout("Email: $DEVELOPER_EMAIL · WhatsApp: $DEVELOPER_WHATSAPP · Telegram: $DEVELOPER_TELEGRAM", smallPaint, contentWidth - 20f)
        canvas.save()
        canvas.translate(footRect.left + 10f, footRect.top + 10f)
        f1.draw(canvas)
        canvas.translate(0f, f1.height + 5f)
        f2.draw(canvas)
        canvas.restore()

        document.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        outFile
    }

    data class DebtMovementDetail(
        val date: String,
        val movementTypeLabel: String,
        val amount: Double,
        val note: String = "",
        val hasDocument: Boolean = false,
        val isReceipt: Boolean = true
    )

    private fun buildDebtMovementsHtmlBlock(
        movements: List<DebtMovementDetail>,
        currency: String,
        strings: AppStrings,
        context: Context?
    ): String {
        val esc = FormatUtils::escapeHtml
        if (movements.isEmpty()) {
            return "<span class=\"no-move\">${esc(strings.debtNoMovementsYet)}</span>"
        }
        val itemsHtml = movements.joinToString("") { m ->
            val mDate = esc(FormatUtils.formatPhoneDate(m.date, context, strings.lang.code))
            val badgeCls = if (m.isReceipt) "move-badge-in" else "move-badge-out"
            val mAmt = esc(FormatUtils.money(m.amount, currency))
            val mNote = if (m.note.isNotBlank()) " <span style=\"color:#475569;\">· ${esc(m.note)}</span>" else ""
            val docIcon = if (m.hasDocument) " <span>📎</span>" else ""
            "<li><span class=\"num\">$mDate</span><span class=\"$badgeCls\">${esc(m.movementTypeLabel)}</span><strong class=\"num credit\">$mAmt</strong>$mNote$docIcon</li>"
        }
        return "<div class=\"move-title\">${esc(strings.debtMovementsSectionLabel)} (${movements.size})</div><ul class=\"move-list\">$itemsHtml</ul>"
    }

    data class PersonDebtStatementRow(
        val date: String,
        val kindLabel: String,
        val detail: String,
        val originalAmount: Double,
        val settledAmount: Double,
        val remainingAmount: Double,
        val direction: String,
        val settlements: List<DebtMovementDetail> = emptyList()
    )

    data class PersonDebtStatementPayload(
        val personName: String,
        val phone: String,
        val totalOwedByMeRemaining: Double,
        val totalOwedToMeRemaining: Double,
        val totalOriginalAmount: Double,
        val totalSettledAmount: Double,
        val netBalanceSigned: Double, // positive = owed to me, negative = owed by me
        val rows: List<PersonDebtStatementRow>
    )

    fun buildPersonDebtStatementText(
        payload: PersonDebtStatementPayload,
        currency: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null
    ): String {
        val netAbs = kotlin.math.abs(payload.netBalanceSigned)
        val netLabel = when {
            payload.netBalanceSigned > 0.009 -> "${strings.netBalanceOwedToMeLabel}: ${FormatUtils.money(netAbs, currency)}"
            payload.netBalanceSigned < -0.009 -> "${strings.netBalanceOwedByMeLabel}: ${FormatUtils.money(netAbs, currency)}"
            else -> "${strings.netAccountBalanceLabel}: ${strings.statusSettled}"
        }
        return buildString {
            appendLine("📒 *${strings.personAccountReportTitle}: ${payload.personName}*")
            if (payload.phone.isNotBlank()) {
                appendLine("${strings.phoneLabel}: ${payload.phone}")
            }
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("${strings.voucherOriginalDebtLabel}: ${FormatUtils.money(payload.totalOriginalAmount, currency)}")
            appendLine("${strings.totalPaidLabel}: ${FormatUtils.money(payload.totalSettledAmount, currency)}")
            appendLine(netLabel)
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            payload.rows.forEach { row ->
                val d = FormatUtils.formatPhoneDate(row.date, context, strings.lang.code)
                appendLine("• $d | ${row.kindLabel} (${row.detail})")
                appendLine("  ${strings.voucherOriginalDebtLabel}: ${FormatUtils.money(row.originalAmount, currency)} · ${strings.totalPaidLabel}: ${FormatUtils.money(row.settledAmount, currency)} · ${strings.remainingLabel}: ${FormatUtils.money(row.remainingAmount, currency)}")
                if (row.settlements.isEmpty()) {
                    appendLine("  ↳ ${strings.debtNoMovementsYet}")
                } else {
                    row.settlements.forEach { m ->
                        val mDate = FormatUtils.formatPhoneDate(m.date, context, strings.lang.code)
                        val mNote = if (m.note.isNotBlank()) " · ${m.note}" else ""
                        val docTag = if (m.hasDocument) " 📎" else ""
                        appendLine("  ↳ $mDate | ${m.movementTypeLabel}: ${FormatUtils.money(m.amount, currency)}$mNote$docTag")
                    }
                }
            }
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("${strings.appName} — ${strings.devFooterLine}")
        }
    }

    fun buildPersonDebtStatementHtml(
        payload: PersonDebtStatementPayload,
        currency: String,
        strings: AppStrings = ArabicStrings,
        context: Context? = null,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): String {
        val dir = if (strings.lang.isRtl) "rtl" else "ltr"
        val align = if (strings.lang.isRtl) "right" else "left"
        val netAbs = kotlin.math.abs(payload.netBalanceSigned)
        val netColor = when {
            payload.netBalanceSigned > 0.009 -> "#16A34A"
            payload.netBalanceSigned < -0.009 -> "#DC2626"
            else -> "#475569"
        }
        val netText = when {
            payload.netBalanceSigned > 0.009 -> "${strings.netBalanceOwedToMeLabel}: ${FormatUtils.money(netAbs, currency)}"
            payload.netBalanceSigned < -0.009 -> "${strings.netBalanceOwedByMeLabel}: ${FormatUtils.money(netAbs, currency)}"
            else -> "${strings.netAccountBalanceLabel}: ${strings.statusSettled}"
        }
        val esc = FormatUtils::escapeHtml
        val rowsHtml = payload.rows.joinToString("") { row ->
            val dateDisp = esc(FormatUtils.formatPhoneDate(row.date, context, strings.lang.code))
            val amtCls = if (row.direction == DebtDirection.OWED_TO_ME) "credit" else "debit"
            val movementsHtml = buildDebtMovementsHtmlBlock(row.settlements, currency, strings, context)
            """
            <tr>
                <td class="num">$dateDisp</td>
                <td>${esc(row.kindLabel)}</td>
                <td>${esc(row.detail)}</td>
                <td class="num $amtCls">${esc(FormatUtils.money(row.originalAmount, currency))}</td>
                <td class="num credit">${esc(FormatUtils.money(row.settledAmount, currency))}</td>
                <td class="num $amtCls"><strong>${esc(FormatUtils.money(row.remainingAmount, currency))}</strong></td>
            </tr>
            <tr class="move-row">
                <td colspan="6">$movementsHtml</td>
            </tr>
            """.trimIndent()
        }
        val issuedAt = FormatUtils.formatDateTimeArabic(FormatUtils.nowISO(), strings.lang.code, "-")
        return """
            <!DOCTYPE html>
            <html dir="$dir" lang="${strings.lang.code}">
            <head>
              <meta charset="UTF-8" />
              <style>
                body { font-family: Tahoma, Arial, sans-serif; margin: 18px; color: #0F172A; background: #FFF; }
                .box { max-width: 780px; margin: auto; border: 1.5px solid #CBD5E1; border-radius: 14px; overflow: hidden; }
                .hdr { background: linear-gradient(135deg, ${pdfTheme.primaryDarkHex}, ${pdfTheme.primaryMidHex}); color: #F8FAFC; padding: 18px 20px; border-bottom: 4px solid ${pdfTheme.accentHex}; }
                .brand { color: ${pdfTheme.accentLightHex}; font-size: 13px; font-weight: 700; }
                .title { font-size: 20px; font-weight: 800; margin-top: 4px; }
                .net { background: ${pdfTheme.zebraBgHex}; padding: 12px 20px; border-bottom: 1px solid #E2E8F0; font-size: 16px; font-weight: 800; color: $netColor; }
                table { width: 100%; border-collapse: collapse; }
                th, td { padding: 10px 12px; border-bottom: 1px solid #E2E8F0; text-align: $align; font-size: 12.5px; }
                th { background: ${pdfTheme.tableHeaderBgHex}; color: ${pdfTheme.primaryHex}; font-weight: 700; }
                .num { font-variant-numeric: tabular-nums; white-space: nowrap; }
                .debit { color: #DC2626; }
                .credit { color: #16A34A; }
                .move-row td { background: #F8FAFC; padding: 7px 14px; font-size: 11px; color: #334155; }
                .move-title { font-weight: 700; color: #0F172A; margin-bottom: 4px; font-size: 11px; }
                .move-list { list-style: none; margin: 0; padding: 0; }
                .move-list li { display: flex; flex-wrap: wrap; align-items: center; gap: 6px; padding: 3px 0; border-top: 1px dashed #CBD5E1; }
                .move-list li:first-child { border-top: none; }
                .move-badge-in { background: #DCFCE7; color: #15803D; border-radius: 5px; padding: 1px 6px; font-size: 10.5px; font-weight: 700; white-space: nowrap; }
                .move-badge-out { background: #FEF3C7; color: #92400E; border-radius: 5px; padding: 1px 6px; font-size: 10.5px; font-weight: 700; white-space: nowrap; }
                .no-move { color: #64748B; font-style: italic; }
                .ftr { background: #F8FAFC; padding: 10px 16px; font-size: 11px; color: #475569; text-align: center; }
              </style>
            </head>
            <body>
              <div class="box">
                <div class="hdr">
                  <div class="brand">${esc(strings.appName)} · ${formatBmSoftHtml("BM-SOFT®")}</div>
                  <div class="title">${esc(strings.personAccountReportTitle)}: ${esc(payload.personName)}</div>
                  ${if (payload.phone.isNotBlank()) "<div style='font-size:12px;color:#CBD5E1;margin-top:4px;'>${esc(strings.phoneLabel)}: ${esc(payload.phone)}</div>" else ""}
                </div>
                <div class="net">${esc(netText)}</div>
                <table>
                  <thead>
                    <tr>
                      <th>${esc(strings.dateLabel)}</th>
                      <th>${esc(strings.voucherTypeLabel)}</th>
                      <th>${esc(strings.detailsColWord)}</th>
                      <th>${esc(strings.voucherOriginalDebtLabel)}</th>
                      <th>${esc(strings.totalPaidLabel)}</th>
                      <th>${esc(strings.remainingLabel)}</th>
                    </tr>
                  </thead>
                  <tbody>$rowsHtml</tbody>
                </table>
                <div class="ftr">
                  ${formatBmSoftHtml(esc(strings.devFooterLine))} · $issuedAt<br/>
                  Email: $DEVELOPER_EMAIL · WhatsApp: $DEVELOPER_WHATSAPP · Telegram: $DEVELOPER_TELEGRAM
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    suspend fun generatePersonDebtStatementPdf(
        context: Context,
        payload: PersonDebtStatementPayload,
        currency: String,
        strings: AppStrings = ArabicStrings,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val safeParty = SecurityUtils.sanitizeSafeFileName(payload.personName, "person")
        val fileName = SecurityUtils.sanitizeSafeFileName(
            "account-$safeParty-${FormatUtils.todayISO()}.pdf",
            "account.pdf"
        )
        val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)

        val pageWidth = 595
        val pageHeight = 842
        val margin = 30f
        val contentWidth = pageWidth - margin * 2f
        val isRtl = strings.lang.isRtl
        val dirHeuristic = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR

        fun makeLayout(text: CharSequence, paint: TextPaint, maxW: Float): StaticLayout =
            StaticLayout.Builder
                .obtain(formatBmSoftPdfText(text), 0, formatBmSoftPdfText(text).length, paint, maxW.toInt().coerceAtLeast(20))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(dirHeuristic)
                .setLineSpacing(2f, 1.12f)
                .setIncludePad(false)
                .build()

        val document = PdfDocument()
        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.primaryDarkInt }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.accentColorInt }
        val netFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.zebraBgInt }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val goldSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfTheme.accentLightInt
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val netColor = when {
            payload.netBalanceSigned > 0.009 -> Color.rgb(22, 163, 74)
            payload.netBalanceSigned < -0.009 -> Color.rgb(220, 38, 38)
            else -> Color.rgb(71, 85, 105)
        }
        val netPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = netColor
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9.5f
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 9f
        }

        var y = margin
        val hRect = RectF(margin, y, pageWidth - margin, y + 66f)
        canvas.drawRoundRect(hRect, 10f, 10f, navyPaint)
        canvas.drawRect(margin, y + 62f, pageWidth - margin, y + 66f, goldPaint)
        val brandL = makeLayout("${strings.appName} · $DEVELOPER_NAME", goldSubPaint, contentWidth - 24f)
        val titleL = makeLayout("${strings.personAccountReportTitle}: ${payload.personName}", titlePaint, contentWidth - 24f)
        canvas.save()
        canvas.translate(margin + 12f, y + 10f)
        brandL.draw(canvas)
        canvas.translate(0f, brandL.height + 4f)
        titleL.draw(canvas)
        canvas.restore()
        y = hRect.bottom + 10f

        val netAbs = kotlin.math.abs(payload.netBalanceSigned)
        val netText = when {
            payload.netBalanceSigned > 0.009 -> "${strings.netBalanceOwedToMeLabel}: ${FormatUtils.money(netAbs, currency)}"
            payload.netBalanceSigned < -0.009 -> "${strings.netBalanceOwedByMeLabel}: ${FormatUtils.money(netAbs, currency)}"
            else -> "${strings.netAccountBalanceLabel}: ${strings.statusSettled}"
        }
        val netL = makeLayout(netText, netPaint, contentWidth - 20f)
        val netRect = RectF(margin, y, pageWidth - margin, y + netL.height + 18f)
        canvas.drawRoundRect(netRect, 8f, 8f, netFillPaint)
        canvas.drawRoundRect(netRect, 8f, 8f, borderPaint)
        canvas.save()
        canvas.translate(margin + 10f, y + 9f)
        netL.draw(canvas)
        canvas.restore()
        y = netRect.bottom + 12f

        val moveFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(240, 253, 244) }
        val movePayPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(21, 128, 61)
            textSize = 8.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val moveHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 8.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        payload.rows.forEach { row ->
            val dateDisp = FormatUtils.formatPhoneDate(row.date, context, strings.lang.code)
            val line1 = "$dateDisp · ${row.kindLabel} (${row.detail})"
            val line2 = "${strings.voucherOriginalDebtLabel}: ${FormatUtils.money(row.originalAmount, currency)}  |  ${strings.totalPaidLabel}: ${FormatUtils.money(row.settledAmount, currency)}  |  ${strings.remainingLabel}: ${FormatUtils.money(row.remainingAmount, currency)}"
            val l1 = makeLayout(line1, bodyPaint, contentWidth - 18f)
            val l2 = makeLayout(line2, metaPaint, contentWidth - 18f)
            val summaryH = l1.height + l2.height + 16f

            val moveLayouts = if (row.settlements.isEmpty()) {
                listOf(makeLayout("↳ ${strings.debtNoMovementsYet}", metaPaint, contentWidth - 26f) to false)
            } else {
                listOf(makeLayout("${strings.debtMovementsSectionLabel} (${row.settlements.size}):", moveHeaderPaint, contentWidth - 26f) to false) +
                    row.settlements.map { m ->
                        val mDate = FormatUtils.formatPhoneDate(m.date, context, strings.lang.code)
                        val mNote = if (m.note.isNotBlank()) " · ${m.note}" else ""
                        val docTag = if (m.hasDocument) " 📎" else ""
                        makeLayout("↳ $mDate · ${m.movementTypeLabel}: ${FormatUtils.money(m.amount, currency)}$mNote$docTag", movePayPaint, contentWidth - 26f) to true
                    }
            }
            val subInnerH = moveLayouts.sumOf { (ml, _) -> ml.height + 4 } + 10f
            val combinedH = summaryH + subInnerH + 6f

            if (combinedH <= pageHeight - 100f) {
                if (y + combinedH > pageHeight - 54f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    y = margin
                }
                val rRect = RectF(margin, y, pageWidth - margin, y + combinedH)
                canvas.drawRoundRect(rRect, 6f, 6f, borderPaint)
                canvas.save()
                canvas.translate(margin + 9f, y + 7f)
                l1.draw(canvas)
                canvas.translate(0f, l1.height + 3f)
                l2.draw(canvas)
                canvas.restore()

                val subTop = y + summaryH
                val subRect = RectF(margin + 6f, subTop, pageWidth - margin - 6f, y + combinedH - 6f)
                canvas.drawRoundRect(subRect, 5f, 5f, moveFillPaint)
                var sy = subTop + 5f
                moveLayouts.forEach { (ml, _) ->
                    canvas.save()
                    canvas.translate(margin + 13f, sy)
                    ml.draw(canvas)
                    canvas.restore()
                    sy += ml.height + 4f
                }
                y += combinedH + 6f
            } else {
                if (y + summaryH > pageHeight - 54f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    y = margin
                }
                val rRect = RectF(margin, y, pageWidth - margin, y + summaryH)
                canvas.drawRoundRect(rRect, 6f, 6f, borderPaint)
                canvas.save()
                canvas.translate(margin + 9f, y + 7f)
                l1.draw(canvas)
                canvas.translate(0f, l1.height + 3f)
                l2.draw(canvas)
                canvas.restore()
                y += summaryH + 2f

                moveLayouts.forEach { (ml, _) ->
                    val itemH = ml.height + 8f
                    if (y + itemH > pageHeight - 54f) {
                        document.finishPage(page)
                        pageNum++
                        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                        canvas = page.canvas
                        y = margin
                    }
                    val itemRect = RectF(margin + 6f, y, pageWidth - margin - 6f, y + itemH)
                    canvas.drawRoundRect(itemRect, 4f, 4f, moveFillPaint)
                    canvas.save()
                    canvas.translate(margin + 13f, y + 4f)
                    ml.draw(canvas)
                    canvas.restore()
                    y += itemH + 2f
                }
                y += 4f
            }
        }

        val fL = makeLayout("${strings.devFooterLine} · $DEVELOPER_EMAIL · $DEVELOPER_WHATSAPP", metaPaint, contentWidth)
        canvas.save()
        canvas.translate(margin, (pageHeight - margin - fL.height).coerceAtLeast(y + 8f))
        fL.draw(canvas)
        canvas.restore()

        document.finishPage(page)
        FileOutputStream(outFile).use { fos -> document.writeTo(fos) }
        document.close()
        outFile
    }

    data class SectionTableExportPayload(
        val slug: String,
        val title: String,
        val subtitle: String,
        val columns: List<String>,
        val rows: List<List<String>>,
        val summaryPairs: List<Pair<String, String>>,
        val footerLabel: String,
        val footerValue: String,
        val footerIsCredit: Boolean = false,
        val footerIsOwed: Boolean = false
    )

    fun buildSectionExportText(
        payload: SectionTableExportPayload,
        strings: AppStrings = ArabicStrings
    ): String = buildString {
        appendLine("📊 *${payload.title}*")
        if (payload.subtitle.isNotBlank()) appendLine(payload.subtitle)
        appendLine()
        if (payload.summaryPairs.isNotEmpty()) {
            payload.summaryPairs.forEach { (k, v) ->
                appendLine("• $k: $v")
            }
            appendLine()
        }
        payload.rows.take(40).forEach { cols ->
            appendLine("• ${cols.joinToString(" | ")}")
        }
        if (payload.rows.size > 40) {
            appendLine("... (+${payload.rows.size - 40})")
        }
        appendLine()
        appendLine("*${payload.footerLabel}: ${payload.footerValue}*")
        append("${strings.appName} · $DEVELOPER_NAME")
    }

    fun buildSectionExportHtml(
        payload: SectionTableExportPayload,
        strings: AppStrings = ArabicStrings,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): String {
        val dir = if (strings.lang.isRtl) "rtl" else "ltr"
        val align = if (strings.lang.isRtl) "right" else "left"
        val issuedAt = FormatUtils.formatDateTimeArabic(FormatUtils.nowISO(), strings.lang.code, "-")
        fun esc(s: String) = FormatUtils.escapeHtml(s)
        val kpiHtml = payload.summaryPairs.joinToString("") { (k, v) ->
            """<div class="kpi"><div class="kl">${esc(k)}</div><div class="kv">${esc(v)}</div></div>"""
        }
        val thHtml = payload.columns.joinToString("") { "<th>${esc(it)}</th>" }
        val trHtml = if (payload.rows.isEmpty()) {
            """<tr><td colspan="${payload.columns.size.coerceAtLeast(1)}" style="text-align:center;color:#64748B;">${esc(strings.noMovementsPeriod)}</td></tr>"""
        } else {
            payload.rows.joinToString("") { cols ->
                val tds = cols.joinToString("") { "<td>${esc(it)}</td>" }
                "<tr>$tds</tr>"
            }
        }
        val footColor = when {
            payload.footerIsOwed -> "#F87171"
            payload.footerIsCredit -> "#4ADE80"
            else -> "#FFFFFF"
        }
        return """
            <!DOCTYPE html>
            <html dir="$dir" lang="${strings.lang.code}">
            <head>
              <meta charset="UTF-8" />
              <style>
                * { box-sizing: border-box; }
                body { font-family: Tahoma, Arial, sans-serif; margin: 18px; color: #0F172A; background: #FFF; }
                .wrap { max-width: 900px; margin: auto; }
                .hdr { background: linear-gradient(135deg, ${pdfTheme.primaryDarkHex}, ${pdfTheme.primaryMidHex}); color: #F8FAFC; padding: 16px 20px; border-radius: 12px; border-bottom: 4px solid ${pdfTheme.accentHex}; margin-bottom: 12px; }
                .brand { color: ${pdfTheme.accentLightHex}; font-size: 12px; font-weight: 700; }
                .title { font-size: 19px; font-weight: 800; margin-top: 4px; }
                .sub { font-size: 12px; color: #E2E8F0; margin-top: 4px; }
                .kpis { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 12px; }
                .kpi { flex: 1 1 160px; border: 1px solid #CBD5E1; border-top: 3px solid ${pdfTheme.primaryHex}; border-radius: 8px; padding: 9px 12px; background: ${pdfTheme.zebraBgHex}; }
                .kl { font-size: 11px; color: #64748B; font-weight: 700; }
                .kv { font-size: 14px; font-weight: 800; margin-top: 3px; color: ${pdfTheme.primaryHex}; }
                table { width: 100%; border-collapse: collapse; margin-bottom: 12px; }
                th { background: ${pdfTheme.primaryHex}; color: #FFFFFF; font-size: 12px; padding: 9px 8px; text-align: $align; }
                td { border: 1px solid #CBD5E1; padding: 7px 8px; font-size: 12px; text-align: $align; }
                tr:nth-child(even) td { background: ${pdfTheme.zebraBgHex}; }
                .net { background: ${pdfTheme.primaryDarkHex}; color: #FFFFFF; border-radius: 10px; padding: 12px 16px; display: flex; justify-content: space-between; align-items: center; border-inline-start: 5px solid ${pdfTheme.accentHex}; margin-bottom: 12px; }
                .ftr { text-align: center; font-size: 11px; color: #475569; padding: 10px; border: 1px solid #E2E8F0; border-radius: 8px; background: #F8FAFC; }
              </style>
            </head>
            <body>
              <div class="wrap">
                <div class="hdr">
                  <div class="brand">${esc(strings.appName)} · ${formatBmSoftHtml("BM-SOFT®")}</div>
                  <div class="title">${esc(payload.title)}</div>
                  ${if (payload.subtitle.isNotBlank()) "<div class=\"sub\">${esc(payload.subtitle)}</div>" else ""}
                </div>
                ${if (payload.summaryPairs.isNotEmpty()) "<div class=\"kpis\">$kpiHtml</div>" else ""}
                <table>
                  <thead><tr>$thHtml</tr></thead>
                  <tbody>$trHtml</tbody>
                </table>
                <div class="net">
                  <span style="font-weight:700;">${esc(payload.footerLabel)}</span>
                  <span style="font-size:16px;font-weight:800;color:$footColor;">${esc(payload.footerValue)}</span>
                </div>
                <div class="ftr">
                  ${formatBmSoftHtml(esc(strings.devFooterLine))} · $issuedAt<br/>
                  Email: $DEVELOPER_EMAIL · WhatsApp: $DEVELOPER_WHATSAPP · Telegram: $DEVELOPER_TELEGRAM
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    suspend fun generateSectionExportPdf(
        context: Context,
        payload: SectionTableExportPayload,
        strings: AppStrings = ArabicStrings,
        pdfTheme: PdfPaletteSpec = resolvePdfPalette()
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val fileName = SecurityUtils.sanitizeSafeFileName(
            "hesab-${payload.slug}-${FormatUtils.todayISO()}.pdf",
            "section-report.pdf"
        )
        val outFile = SecurityUtils.resolveConfinedFile(exportDir, fileName)

        val pageWidth = 595
        val pageHeight = 842
        val margin = 28f
        val contentWidth = pageWidth - margin * 2f
        val isRtl = strings.lang.isRtl
        val dirHeuristic = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR

        fun makeLayout(text: CharSequence, paint: TextPaint, maxW: Float): StaticLayout {
            val formatted = formatBmSoftPdfText(text)
            return StaticLayout.Builder
                .obtain(formatted, 0, formatted.length, paint, maxW.toInt().coerceAtLeast(18))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(dirHeuristic)
                .setLineSpacing(2f, 1.12f)
                .setIncludePad(false)
                .build()
        }

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.primaryColorInt }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.accentColorInt }
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pdfTheme.zebraBgInt }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfTheme.accentLightInt
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pdfTheme.subHeaderInt
            textSize = 9.5f
        }
        val thPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 8.8f
        }
        val kpiLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.5f
        }

        val document = PdfDocument()
        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin

        fun nextPage() {
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            canvas = page.canvas
            y = margin
        }

        fun ensureSpace(needed: Float): Boolean {
            if (y + needed > pageHeight - 48f) {
                nextPage()
                return true
            }
            return false
        }

        // Header banner
        val brandL = makeLayout("${strings.appName} · $DEVELOPER_NAME", brandPaint, contentWidth - 24f)
        val titleL = makeLayout(payload.title, titlePaint, contentWidth - 24f)
        val subL = if (payload.subtitle.isNotBlank()) makeLayout(payload.subtitle, subPaint, contentWidth - 24f) else null
        val hH = brandL.height + titleL.height + (subL?.height ?: 0) + 28f
        val hRect = RectF(margin, y, pageWidth - margin, y + hH)
        canvas.drawRoundRect(hRect, 10f, 10f, navyPaint)
        canvas.drawRect(margin, hRect.bottom - 3.5f, pageWidth - margin, hRect.bottom, goldPaint)
        var hy = y + 10f
        canvas.save(); canvas.translate(margin + 12f, hy); brandL.draw(canvas); canvas.restore()
        hy += brandL.height + 3f
        canvas.save(); canvas.translate(margin + 12f, hy); titleL.draw(canvas); canvas.restore()
        hy += titleL.height + 3f
        if (subL != null) {
            canvas.save(); canvas.translate(margin + 12f, hy); subL.draw(canvas); canvas.restore()
        }
        y = hRect.bottom + 10f

        // Summary KPI strip
        if (payload.summaryPairs.isNotEmpty()) {
            val pairs = if (isRtl) payload.summaryPairs.reversed() else payload.summaryPairs
            val gap = 6f
            val cardW = (contentWidth - gap * (pairs.size - 1)) / pairs.size
            val layouts = pairs.map { (k, v) ->
                makeLayout(k, kpiLabelPaint, cardW - 12f) to makeLayout(v, kpiValPaint, cardW - 12f)
            }
            val cardH = layouts.maxOf { (l, v) -> l.height + v.height } + 18f
            ensureSpace(cardH + 8f)
            layouts.forEachIndexed { idx, (kl, vl) ->
                val x = margin + idx * (cardW + gap)
                val r = RectF(x, y, x + cardW, y + cardH)
                canvas.drawRoundRect(r, 7f, 7f, zebraPaint)
                canvas.drawRoundRect(r, 7f, 7f, borderPaint)
                canvas.save(); canvas.translate(x + 6f, y + 6f); kl.draw(canvas); canvas.translate(0f, kl.height + 3f); vl.draw(canvas); canvas.restore()
            }
            y += cardH + 10f
        }

        // Table
        val colCount = payload.columns.size.coerceAtLeast(1)
        val rawCols = if (isRtl) payload.columns.reversed() else payload.columns
        val colWidths = List(colCount) { idx ->
            when {
                colCount == 4 && ((!isRtl && idx == 1) || (isRtl && idx == 2)) -> contentWidth * 0.40f
                colCount == 4 -> contentWidth * 0.20f
                else -> contentWidth / colCount
            }
        }

        fun drawHeader() {
            val hl = rawCols.mapIndexed { i, h -> makeLayout(h, thPaint, colWidths[i] - 10f) }
            val rh = (hl.maxOf { it.height.toFloat() } + 12f).coerceAtLeast(22f)
            var cx = margin
            colWidths.forEachIndexed { i, cw ->
                val rect = RectF(cx, y, cx + cw, y + rh)
                canvas.drawRect(rect, navyPaint)
                canvas.drawRect(rect, borderPaint)
                canvas.save(); canvas.translate(cx + 5f, y + (rh - hl[i].height) / 2f); hl[i].draw(canvas); canvas.restore()
                cx += cw
            }
            y += rh
        }

        ensureSpace(44f)
        drawHeader()

        payload.rows.forEachIndexed { rIdx, rowCols ->
            val ordered = if (isRtl) rowCols.reversed() else rowCols
            val layouts = ordered.mapIndexed { i, text ->
                makeLayout(text, cellPaint, (colWidths.getOrElse(i) { contentWidth / colCount }) - 10f)
            }
            val rh = (layouts.maxOfOrNull { it.height.toFloat() } ?: 14f) + 10f
            val rowH = rh.coerceAtLeast(20f)
            if (ensureSpace(rowH)) drawHeader()
            val bg = if (rIdx % 2 == 1) zebraPaint else whitePaint
            var cx = margin
            colWidths.forEachIndexed { i, cw ->
                val rect = RectF(cx, y, cx + cw, y + rowH)
                canvas.drawRect(rect, bg)
                canvas.drawRect(rect, borderPaint)
                val l = layouts.getOrNull(i)
                if (l != null) {
                    canvas.save(); canvas.translate(cx + 5f, y + (rowH - l.height) / 2f); l.draw(canvas); canvas.restore()
                }
                cx += cw
            }
            y += rowH
        }
        y += 10f

        // Unified bottom balance bar
        val valColor = when {
            payload.footerIsOwed -> Color.rgb(248, 113, 113)
            payload.footerIsCredit -> Color.rgb(74, 222, 128)
            else -> Color.WHITE
        }
        val netTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val netValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = valColor
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val fLblL = makeLayout(payload.footerLabel, netTitlePaint, contentWidth * 0.56f)
        val fValL = makeLayout(payload.footerValue, netValPaint, contentWidth * 0.36f)
        val fBoxH = maxOf(fLblL.height, fValL.height) + 18f
        ensureSpace(fBoxH + 34f)
        val fRect = RectF(margin, y, pageWidth - margin, y + fBoxH)
        canvas.drawRoundRect(fRect, 8f, 8f, navyPaint)
        if (isRtl) {
            canvas.save(); canvas.translate(fRect.right - 12f - contentWidth * 0.56f, y + (fBoxH - fLblL.height) / 2f); fLblL.draw(canvas); canvas.restore()
            canvas.save(); canvas.translate(fRect.left + 12f, y + (fBoxH - fValL.height) / 2f); fValL.draw(canvas); canvas.restore()
        } else {
            canvas.save(); canvas.translate(fRect.left + 12f, y + (fBoxH - fLblL.height) / 2f); fLblL.draw(canvas); canvas.restore()
            canvas.save(); canvas.translate(fRect.right - 12f - contentWidth * 0.36f, y + (fBoxH - fValL.height) / 2f); fValL.draw(canvas); canvas.restore()
        }
        y = fRect.bottom + 8f

        val devL = makeLayout("${strings.devFooterLine} · $DEVELOPER_EMAIL · $DEVELOPER_WHATSAPP", footPaint, contentWidth)
        canvas.save(); canvas.translate(margin, y); devL.draw(canvas); canvas.restore()

        document.finishPage(page)
        FileOutputStream(outFile).use { fos -> document.writeTo(fos) }
        document.close()
        outFile
    }
}
