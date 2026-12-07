package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shops",
    indices = [
        Index(value = ["createdAt"], name = "idx_shops_createdAt"),
        Index(value = ["dueDate"], name = "idx_shops_dueDate")
    ]
)
data class ShopEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val phone: String = "",
    val openingBalance: Double = 0.0,
    val dueDate: String = "",
    val createdAt: String
)

@Entity(
    tableName = "purchases",
    indices = [
        Index(value = ["shopId"], name = "idx_purchases_shopId"),
        Index(value = ["date", "createdAt"], name = "idx_purchases_date_createdAt"),
        Index(value = ["shopId", "date", "createdAt"], name = "idx_purchases_shop_date_createdAt"),
        Index(value = ["receiptId"], name = "idx_purchases_receiptId")
    ]
)
data class PurchaseEntity(
    @PrimaryKey val id: String,
    val shopId: String,
    val date: String,
    val description: String,
    val amount: Double,
    val paid: Double = 0.0,
    val receiptId: String? = null,
    val createdAt: String
)

@Entity(
    tableName = "payments",
    indices = [
        Index(value = ["shopId"], name = "idx_payments_shopId"),
        Index(value = ["date", "createdAt"], name = "idx_payments_date_createdAt"),
        Index(value = ["shopId", "date", "createdAt"], name = "idx_payments_shop_date_createdAt"),
        Index(value = ["receiptId"], name = "idx_payments_receiptId")
    ]
)
data class PaymentEntity(
    @PrimaryKey val id: String,
    val shopId: String,
    val date: String,
    val amount: Double,
    val note: String = "",
    val receiptId: String? = null,
    val createdAt: String
)

@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["category"], name = "idx_expenses_category"),
        Index(value = ["date", "createdAt"], name = "idx_expenses_date_createdAt"),
        Index(value = ["category", "date", "createdAt"], name = "idx_expenses_cat_date_createdAt"),
        Index(value = ["receiptId"], name = "idx_expenses_receiptId")
    ]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val category: String,
    val date: String,
    val description: String,
    val amount: Double,
    val receiptId: String? = null,
    val createdAt: String
)

@Entity(
    tableName = "shopping_list",
    indices = [
        Index(value = ["done"], name = "idx_shopping_done"),
        Index(value = ["createdAt"], name = "idx_shopping_createdAt")
    ]
)
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val qty: String = "",
    val estimatedPrice: Double = 0.0,
    val done: Boolean = false,
    val createdAt: String
)

@Entity(tableName = "receipts")
data class ReceiptEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val fileName: String,
    val createdAt: String
)

@Entity(tableName = "backup_folder")
data class BackupRecordEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val filePath: String,
    val createdAt: String,
    val sizeBytes: Long,
    val shopsCount: Int,
    val transactionsCount: Int,
    val receiptsCount: Int
)

@Entity(
    tableName = "recurring_expenses",
    indices = [
        Index(value = ["isActive", "lastPostedMonth"], name = "idx_recurring_active_month")
    ]
)
data class RecurringExpenseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val dayOfMonth: Int = 1,
    val lastPostedMonth: String = "",
    val isActive: Boolean = true,
    val createdAt: String
)

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey val category: String,
    val monthlyLimit: Double,
    val updatedAt: String
)

object DebtDirection {
    const val OWED_BY_ME = "OWED_BY_ME"
    const val OWED_TO_ME = "OWED_TO_ME"
}

@Entity(
    tableName = "personal_debts",
    indices = [
        Index(value = ["direction"], name = "idx_personal_debts_direction"),
        Index(value = ["date", "createdAt"], name = "idx_personal_debts_date_createdAt"),
        Index(value = ["dueDate"], name = "idx_personal_debts_dueDate"),
        Index(value = ["receiptId"], name = "idx_personal_debts_receiptId")
    ]
)
data class PersonalDebtEntity(
    @PrimaryKey val id: String,
    val personName: String,
    val phone: String = "",
    val direction: String = DebtDirection.OWED_BY_ME,
    val category: String = "أخرى",
    val amount: Double,
    val date: String,
    val dueDate: String = "",
    val notes: String = "",
    val receiptId: String? = null,
    val createdAt: String
)

@Entity(
    tableName = "personal_debt_payments",
    indices = [
        Index(value = ["debtId"], name = "idx_personal_debt_payments_debtId"),
        Index(value = ["date", "createdAt"], name = "idx_personal_debt_payments_date_createdAt"),
        Index(value = ["receiptId"], name = "idx_personal_debt_payments_receiptId")
    ]
)
data class PersonalDebtPaymentEntity(
    @PrimaryKey val id: String,
    val debtId: String,
    val amount: Double,
    val date: String,
    val note: String = "",
    val receiptId: String? = null,
    val createdAt: String
)

