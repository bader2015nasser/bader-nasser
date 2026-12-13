package com.example.data.util

import com.example.data.local.DebtDirection
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PersonalDebtEntity
import com.example.data.local.PersonalDebtPaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ShopEntity
import kotlin.math.abs

enum class LedgerAccount(
    val code: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String
) {
    CASH_BOX("101", "الصندوق / النقدية", "Cash Box", "Caisse / Espèces"),
    INVENTORY_PURCHASES("120", "المشتريات والمخزون", "Purchases & Inventory", "Achats & Stock"),
    RECEIVABLE_DEBTORS("130", "المدينون (ديون لك)", "Receivables (Owed to You)", "Créances (On vous doit)"),
    SUPPLIERS_PAYABLE("201", "ذمم المحلات (دائنون)", "Suppliers Payable", "Fournisseurs à payer"),
    PAYABLE_CREDITORS("210", "الدائنون (ديون عليك)", "Personal Payables (You Owe)", "Dettes (Vous devez)"),
    OPENING_BALANCE_EQUITY("301", "الأرصدة الافتتاحية", "Opening Balances", "Soldes d'ouverture"),
    OPERATING_EXPENSES("501", "المصاريف النقدية", "Cash Expenses", "Dépenses en espèces");

    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.EN -> titleEn
        AppLanguage.FR -> titleFr
    }
}

data class JournalLine(
    val account: LedgerAccount,
    val debit: Double = 0.0,
    val credit: Double = 0.0,
    val memo: String = ""
) {
    val safeDebit: Double get() = FormatUtils.roundMoney(debit.coerceAtLeast(0.0))
    val safeCredit: Double get() = FormatUtils.roundMoney(credit.coerceAtLeast(0.0))
}

data class JournalEntry(
    val id: String,
    val date: String,
    val sourceType: String,
    val referenceId: String,
    val description: String,
    val lines: List<JournalLine>
) {
    val totalDebit: Double get() = FormatUtils.roundMoney(lines.sumOf { it.safeDebit })
    val totalCredit: Double get() = FormatUtils.roundMoney(lines.sumOf { it.safeCredit })
    val isBalanced: Boolean
        get() = lines.size >= 2 &&
            lines.all { (it.safeDebit > 0.0) xor (it.safeCredit > 0.0) } &&
            abs(totalDebit - totalCredit) <= 0.01 &&
            FormatUtils.isISODate(date)
}

data class AccountTrialRow(
    val account: LedgerAccount,
    val totalDebit: Double,
    val totalCredit: Double
) {
    val netBalance: Double get() = FormatUtils.roundMoney(totalDebit - totalCredit)
}

data class TrialBalanceReport(
    val entries: List<JournalEntry> = emptyList(),
    val accountRows: List<AccountTrialRow> = emptyList(),
    val totalDebit: Double = 0.0,
    val totalCredit: Double = 0.0,
    val isBalanced: Boolean = true,
    val invalidEntryCount: Int = 0
) {
    val entryCount: Int get() = entries.size
}

/**
 * CPA Double-Entry Accounting Engine.
 * Guarantees every recorded financial movement affects at least two accounts
 * with strictly non-negative Debit/Credit lines and balanced totals (Debit == Credit).
 */
object DoubleEntryEngine {

    fun entryForShopOpening(shop: ShopEntity): JournalEntry? {
        val opening = FormatUtils.roundMoney(shop.openingBalance)
        if (abs(opening) <= 0.009) return null
        val absVal = FormatUtils.roundMoney(abs(opening))
        val safeDate = FormatUtils.todayISO()
        val lines = if (opening > 0.0) {
            listOf(
                JournalLine(LedgerAccount.OPENING_BALANCE_EQUITY, debit = absVal, memo = shop.name),
                JournalLine(LedgerAccount.SUPPLIERS_PAYABLE, credit = absVal, memo = shop.name)
            )
        } else {
            listOf(
                JournalLine(LedgerAccount.SUPPLIERS_PAYABLE, debit = absVal, memo = shop.name),
                JournalLine(LedgerAccount.OPENING_BALANCE_EQUITY, credit = absVal, memo = shop.name)
            )
        }
        return JournalEntry(
            id = "OPEN-SHOP-${shop.id}",
            date = safeDate,
            sourceType = "SHOP_OPENING",
            referenceId = shop.id,
            description = shop.name,
            lines = lines
        )
    }

    fun entryForPurchase(purchase: PurchaseEntity, shopName: String): JournalEntry {
        val total = FormatUtils.roundMoney(abs(purchase.amount))
        val paid = FormatUtils.roundMoney(abs(purchase.paid))
        val diff = FormatUtils.roundMoney(total - paid)
        val lines = buildList {
            add(
                JournalLine(
                    account = LedgerAccount.INVENTORY_PURCHASES,
                    debit = total,
                    memo = "$shopName - ${purchase.description}"
                )
            )
            if (paid > 0.009) {
                add(
                    JournalLine(
                        account = LedgerAccount.CASH_BOX,
                        credit = paid,
                        memo = shopName
                    )
                )
            }
            if (diff > 0.009) {
                // Credit portion increases supplier payable
                add(
                    JournalLine(
                        account = LedgerAccount.SUPPLIERS_PAYABLE,
                        credit = diff,
                        memo = shopName
                    )
                )
            } else if (diff < -0.009) {
                // Overpayment on invoice creates customer credit surplus against supplier
                add(
                    JournalLine(
                        account = LedgerAccount.SUPPLIERS_PAYABLE,
                        debit = FormatUtils.roundMoney(abs(diff)),
                        memo = shopName
                    )
                )
            }
        }
        return JournalEntry(
            id = "PUR-${purchase.id}",
            date = purchase.date,
            sourceType = "PURCHASE",
            referenceId = purchase.id,
            description = "$shopName: ${purchase.description}",
            lines = lines
        )
    }

    fun entryForPayment(payment: PaymentEntity, shopName: String): JournalEntry {
        val amt = FormatUtils.roundMoney(abs(payment.amount))
        return JournalEntry(
            id = "PAY-${payment.id}",
            date = payment.date,
            sourceType = "PAYMENT",
            referenceId = payment.id,
            description = if (payment.note.isNotBlank()) "$shopName - ${payment.note}" else shopName,
            lines = listOf(
                JournalLine(LedgerAccount.SUPPLIERS_PAYABLE, debit = amt, memo = shopName),
                JournalLine(LedgerAccount.CASH_BOX, credit = amt, memo = shopName)
            )
        )
    }

    fun entryForExpense(expense: ExpenseEntity): JournalEntry {
        val amt = FormatUtils.roundMoney(abs(expense.amount))
        return JournalEntry(
            id = "EXP-${expense.id}",
            date = expense.date,
            sourceType = "EXPENSE",
            referenceId = expense.id,
            description = "${expense.category}: ${expense.description}",
            lines = listOf(
                JournalLine(LedgerAccount.OPERATING_EXPENSES, debit = amt, memo = expense.category),
                JournalLine(LedgerAccount.CASH_BOX, credit = amt, memo = expense.description)
            )
        )
    }

    fun entryForPersonalDebt(debt: PersonalDebtEntity): JournalEntry {
        val amt = FormatUtils.roundMoney(abs(debt.amount))
        val lines = if (debt.direction == DebtDirection.OWED_TO_ME) {
            listOf(
                JournalLine(LedgerAccount.RECEIVABLE_DEBTORS, debit = amt, memo = debt.personName),
                JournalLine(LedgerAccount.CASH_BOX, credit = amt, memo = debt.personName)
            )
        } else {
            listOf(
                JournalLine(LedgerAccount.CASH_BOX, debit = amt, memo = debt.personName),
                JournalLine(LedgerAccount.PAYABLE_CREDITORS, credit = amt, memo = debt.personName)
            )
        }
        return JournalEntry(
            id = "PDEBT-${debt.id}",
            date = debt.date,
            sourceType = "PERSONAL_DEBT",
            referenceId = debt.id,
            description = "${debt.personName}: ${debt.category}",
            lines = lines
        )
    }

    fun entryForPersonalDebtSettlement(
        payment: PersonalDebtPaymentEntity,
        debt: PersonalDebtEntity
    ): JournalEntry {
        val amt = FormatUtils.roundMoney(abs(payment.amount))
        val lines = if (debt.direction == DebtDirection.OWED_TO_ME) {
            // Receiving payment from debtor increases Cash, decreases Receivable
            listOf(
                JournalLine(LedgerAccount.CASH_BOX, debit = amt, memo = debt.personName),
                JournalLine(LedgerAccount.RECEIVABLE_DEBTORS, credit = amt, memo = debt.personName)
            )
        } else {
            // Paying creditor decreases Payable, decreases Cash
            listOf(
                JournalLine(LedgerAccount.PAYABLE_CREDITORS, debit = amt, memo = debt.personName),
                JournalLine(LedgerAccount.CASH_BOX, credit = amt, memo = debt.personName)
            )
        }
        return JournalEntry(
            id = "PSETTLE-${payment.id}",
            date = payment.date,
            sourceType = "PERSONAL_DEBT_SETTLEMENT",
            referenceId = payment.id,
            description = if (payment.note.isNotBlank()) "${debt.personName} - ${payment.note}" else debt.personName,
            lines = lines
        )
    }

    fun buildTrialBalance(
        shops: List<ShopEntity>,
        purchases: List<PurchaseEntity>,
        payments: List<PaymentEntity>,
        expenses: List<ExpenseEntity>,
        personalDebts: List<PersonalDebtEntity>,
        personalDebtPayments: List<PersonalDebtPaymentEntity>
    ): TrialBalanceReport {
        val shopMap = shops.associateBy { it.id }
        val debtMap = personalDebts.associateBy { it.id }

        val allEntries = buildList {
            shops.forEach { shop ->
                entryForShopOpening(shop)?.let(::add)
            }
            purchases.forEach { p ->
                val name = shopMap[p.shopId]?.name ?: "#${p.shopId}"
                add(entryForPurchase(p, name))
            }
            payments.forEach { p ->
                val name = shopMap[p.shopId]?.name ?: "#${p.shopId}"
                add(entryForPayment(p, name))
            }
            expenses.forEach { e ->
                add(entryForExpense(e))
            }
            personalDebts.forEach { d ->
                add(entryForPersonalDebt(d))
            }
            personalDebtPayments.forEach { sp ->
                val parent = debtMap[sp.debtId] ?: return@forEach
                add(entryForPersonalDebtSettlement(sp, parent))
            }
        }.sortedByDescending { it.date }

        val debitByAcc = LinkedHashMap<LedgerAccount, Double>()
        val creditByAcc = LinkedHashMap<LedgerAccount, Double>()
        LedgerAccount.entries.forEach { acc ->
            debitByAcc[acc] = 0.0
            creditByAcc[acc] = 0.0
        }

        var invalidCount = 0
        allEntries.forEach { entry ->
            if (!entry.isBalanced) invalidCount++
            entry.lines.forEach { line ->
                debitByAcc[line.account] = FormatUtils.roundMoney((debitByAcc[line.account] ?: 0.0) + line.safeDebit)
                creditByAcc[line.account] = FormatUtils.roundMoney((creditByAcc[line.account] ?: 0.0) + line.safeCredit)
            }
        }

        val rows = LedgerAccount.entries.mapNotNull { acc ->
            val d = debitByAcc[acc] ?: 0.0
            val c = creditByAcc[acc] ?: 0.0
            if (d > 0.001 || c > 0.001) AccountTrialRow(acc, d, c) else null
        }

        val totalDebit = FormatUtils.roundMoney(rows.sumOf { it.totalDebit })
        val totalCredit = FormatUtils.roundMoney(rows.sumOf { it.totalCredit })
        val balanced = invalidCount == 0 && abs(totalDebit - totalCredit) <= 0.01

        return TrialBalanceReport(
            entries = allEntries,
            accountRows = rows,
            totalDebit = totalDebit,
            totalCredit = totalCredit,
            isBalanced = balanced,
            invalidEntryCount = invalidCount
        )
    }
}
