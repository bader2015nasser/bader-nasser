package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class ShopPurchaseAgg(
    val shopId: String,
    val totalAmount: Double,
    val totalPaid: Double
)

data class ShopPaymentAgg(
    val shopId: String,
    val totalPayments: Double
)

data class GlobalPurchaseTotals(
    val count: Int,
    val totalAmount: Double,
    val totalPaid: Double,
    val totalCredit: Double
)

data class GlobalPaymentTotals(
    val count: Int,
    val totalAmount: Double
)

data class GlobalExpenseTotals(
    val count: Int,
    val totalAmount: Double
)

data class FilteredSummary(
    val count: Int,
    val totalAmount: Double
)

data class CategorySumTuple(
    val category: String,
    val total: Double
)

data class MonthSumTuple(
    val monthKey: String,
    val total: Double
)

data class ShopReportPurchaseAgg(
    val shopId: String,
    val count: Int,
    val totalAmount: Double,
    val totalPaid: Double,
    val totalCredit: Double
)

data class ShopReportPaymentAgg(
    val shopId: String,
    val count: Int,
    val totalAmount: Double
)

data class StatementSqlRow(
    val kind: String,
    val date: String,
    val createdAt: String,
    val title: String,
    val amount: Double,
    val paid: Double,
    val receiptId: String?
)

data class ReportAllSqlRow(
    val kind: String,
    val shopId: String,
    val category: String,
    val date: String,
    val createdAt: String,
    val title: String,
    val amount: Double,
    val paid: Double,
    val receiptId: String?
)

data class PersonalDebtAgg(
    val debtId: String,
    val totalPaid: Double
)

data class UnifiedOperationRow(
    val kind: String,
    val entityId: String,
    val shopId: String,
    val category: String,
    val date: String,
    val createdAt: String,
    val title: String,
    val subTitle: String,
    val amount: Double,
    val paid: Double,
    val receiptId: String?
)

@Dao
interface ShopDao {
    @Query("SELECT * FROM shops ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ShopEntity>>

    @Query("SELECT * FROM shops ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<ShopEntity>

    @Query("SELECT * FROM shops ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<ShopEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM shops LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query("SELECT COUNT(*) FROM shops")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(shop: ShopEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(shops: List<ShopEntity>)

    @Query("DELETE FROM shops WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM shops")
    suspend fun deleteAll()
}

@Dao
interface PurchaseDao {
    @Query("SELECT * FROM purchases ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases")
    suspend fun getAllOnce(): List<PurchaseEntity>

    @Query("SELECT * FROM purchases ORDER BY date DESC, createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<PurchaseEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM purchases LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query("SELECT COUNT(*) FROM purchases")
    suspend fun getCount(): Int

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PurchaseEntity?

    @Query("SELECT receiptId FROM purchases WHERE shopId = :shopId AND receiptId IS NOT NULL")
    suspend fun getReceiptIdsByShopId(shopId: String): List<String>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount,
               COALESCE(SUM(paid), 0.0) AS totalPaid,
               COALESCE(SUM(CASE WHEN amount > paid THEN amount - paid ELSE 0.0 END), 0.0) AS totalCredit
        FROM purchases
        """
    )
    fun observeGlobalTotals(): Flow<GlobalPurchaseTotals>

    @Query(
        """
        SELECT shopId,
               COALESCE(SUM(amount), 0.0) AS totalAmount,
               COALESCE(SUM(paid), 0.0) AS totalPaid
        FROM purchases
        GROUP BY shopId
        """
    )
    fun observeShopAggregates(): Flow<List<ShopPurchaseAgg>>

    @Query(
        """
        SELECT shopId,
               COALESCE(SUM(amount), 0.0) AS totalAmount,
               COALESCE(SUM(paid), 0.0) AS totalPaid
        FROM purchases
        GROUP BY shopId
        """
    )
    suspend fun getShopAggregatesOnce(): List<ShopPurchaseAgg>

    @Query("SELECT * FROM purchases ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE shopId = :shopId ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeByShop(shopId: String, limit: Int = 250): Flow<List<PurchaseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM purchases WHERE date LIKE :monthPrefix")
    fun observeMonthTotal(monthPrefix: String): Flow<Double>

    @Query(
        """
        SELECT substr(date, 1, 7) AS monthKey,
               COALESCE(SUM(amount), 0.0) AS total
        FROM purchases
        WHERE date >= :minDate
        GROUP BY substr(date, 1, 7)
        """
    )
    fun observeMonthlySums(minDate: String): Flow<List<MonthSumTuple>>

    @Query(
        """
        SELECT p.* FROM purchases p
        LEFT JOIN shops s ON p.shopId = s.id
        WHERE (:query = '' OR p.description LIKE '%' || :query || '%' OR p.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
          AND (:creditOnly = 0 OR p.amount - p.paid > 0.009)
          AND (:withReceiptOnly = 0 OR p.receiptId IS NOT NULL)
          AND (:fromDate = '' OR p.date >= :fromDate)
          AND (:toDate = '' OR p.date <= :toDate)
          AND (:shopId = '' OR p.shopId = :shopId)
        ORDER BY p.date DESC, p.createdAt DESC
        LIMIT :limit
        """
    )
    fun observeFiltered(
        query: String,
        creditOnly: Int,
        withReceiptOnly: Int,
        fromDate: String,
        toDate: String,
        shopId: String,
        limit: Int
    ): Flow<List<PurchaseEntity>>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(CASE WHEN :creditOnly = 1 THEN CASE WHEN p.amount > p.paid THEN p.amount - p.paid ELSE 0.0 END ELSE p.amount END), 0.0) AS totalAmount
        FROM purchases p
        LEFT JOIN shops s ON p.shopId = s.id
        WHERE (:query = '' OR p.description LIKE '%' || :query || '%' OR p.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
          AND (:creditOnly = 0 OR p.amount - p.paid > 0.009)
          AND (:withReceiptOnly = 0 OR p.receiptId IS NOT NULL)
          AND (:fromDate = '' OR p.date >= :fromDate)
          AND (:toDate = '' OR p.date <= :toDate)
          AND (:shopId = '' OR p.shopId = :shopId)
        """
    )
    fun observeFilteredSummary(
        query: String,
        creditOnly: Int,
        withReceiptOnly: Int,
        fromDate: String,
        toDate: String,
        shopId: String
    ): Flow<FilteredSummary>

    @Query(
        """
        SELECT 'PUR' AS kind, p.id AS entityId, p.shopId AS shopId, '' AS category, p.date AS date, p.createdAt AS createdAt,
               COALESCE(s.name, '') AS title, p.description AS subTitle, p.amount AS amount, p.paid AS paid, p.receiptId AS receiptId
        FROM purchases p
        LEFT JOIN shops s ON p.shopId = s.id
        WHERE (:query = '' OR p.description LIKE '%' || :query || '%' OR p.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
          AND (:fromDate = '' OR p.date >= :fromDate)
          AND (:toDate = '' OR p.date <= :toDate)
        UNION ALL
        SELECT 'PAY' AS kind, py.id AS entityId, py.shopId AS shopId, '' AS category, py.date AS date, py.createdAt AS createdAt,
               COALESCE(s.name, '') AS title, py.note AS subTitle, py.amount AS amount, 0.0 AS paid, py.receiptId AS receiptId
        FROM payments py
        LEFT JOIN shops s ON py.shopId = s.id
        WHERE (:query = '' OR py.note LIKE '%' || :query || '%' OR py.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
          AND (:fromDate = '' OR py.date >= :fromDate)
          AND (:toDate = '' OR py.date <= :toDate)
        UNION ALL
        SELECT 'EXP' AS kind, e.id AS entityId, '' AS shopId, e.category AS category, e.date AS date, e.createdAt AS createdAt,
               e.category AS title, e.description AS subTitle, e.amount AS amount, 0.0 AS paid, e.receiptId AS receiptId
        FROM expenses e
        WHERE (:query = '' OR e.category LIKE '%' || :query || '%' OR e.description LIKE '%' || :query || '%' OR e.date LIKE '%' || :query || '%')
          AND (:fromDate = '' OR e.date >= :fromDate)
          AND (:toDate = '' OR e.date <= :toDate)
        ORDER BY date DESC, createdAt DESC
        LIMIT :limit
        """
    )
    fun observeAllOperations(
        query: String,
        fromDate: String,
        toDate: String,
        limit: Int
    ): Flow<List<UnifiedOperationRow>>

    @Query(
        """
        SELECT (
            (SELECT COUNT(*) FROM purchases p LEFT JOIN shops s ON p.shopId = s.id
             WHERE (:query = '' OR p.description LIKE '%' || :query || '%' OR p.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
               AND (:fromDate = '' OR p.date >= :fromDate)
               AND (:toDate = '' OR p.date <= :toDate)) +
            (SELECT COUNT(*) FROM payments py LEFT JOIN shops s ON py.shopId = s.id
             WHERE (:query = '' OR py.note LIKE '%' || :query || '%' OR py.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
               AND (:fromDate = '' OR py.date >= :fromDate)
               AND (:toDate = '' OR py.date <= :toDate)) +
            (SELECT COUNT(*) FROM expenses e
             WHERE (:query = '' OR e.category LIKE '%' || :query || '%' OR e.description LIKE '%' || :query || '%' OR e.date LIKE '%' || :query || '%')
               AND (:fromDate = '' OR e.date >= :fromDate)
               AND (:toDate = '' OR e.date <= :toDate))
        )
        """
    )
    fun observeAllOperationsCount(
        query: String,
        fromDate: String,
        toDate: String
    ): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount,
               COALESCE(SUM(paid), 0.0) AS totalPaid,
               COALESCE(SUM(CASE WHEN amount > paid THEN amount - paid ELSE 0.0 END), 0.0) AS totalCredit
        FROM purchases
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:shopId = '' OR shopId = :shopId)
        """
    )
    suspend fun getReportTotals(from: String, to: String, shopId: String): GlobalPurchaseTotals

    @Query(
        """
        SELECT shopId,
               COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount,
               COALESCE(SUM(paid), 0.0) AS totalPaid,
               COALESCE(SUM(CASE WHEN amount > paid THEN amount - paid ELSE 0.0 END), 0.0) AS totalCredit
        FROM purchases
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:shopId = '' OR shopId = :shopId)
        GROUP BY shopId
        ORDER BY totalAmount DESC
        """
    )
    suspend fun getReportShopBreakdown(from: String, to: String, shopId: String): List<ShopReportPurchaseAgg>

    @Query(
        """
        SELECT * FROM purchases
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:shopId = '' OR shopId = :shopId)
        ORDER BY date DESC, createdAt DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getReportRows(from: String, to: String, shopId: String, limit: Int, offset: Int): List<PurchaseEntity>

    @Query(
        """
        SELECT COALESCE(SUM(amount - paid), 0.0)
        FROM purchases
        WHERE shopId = :shopId AND date < :beforeDate
        """
    )
    suspend fun getShopCreditBeforeDate(shopId: String, beforeDate: String): Double

    @Query(
        """
        SELECT 'PUR' AS kind, date, createdAt, description AS title, amount, paid, receiptId
        FROM purchases
        WHERE shopId = :shopId AND (:from = '' OR date >= :from) AND (:to = '' OR date <= :to)
        UNION ALL
        SELECT 'PAY' AS kind, date, createdAt, note AS title, amount, 0.0 AS paid, receiptId
        FROM payments
        WHERE shopId = :shopId AND (:from = '' OR date >= :from) AND (:to = '' OR date <= :to)
        ORDER BY date ASC, createdAt ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getShopStatementRowsAsc(
        shopId: String,
        from: String,
        to: String,
        limit: Int,
        offset: Int
    ): List<StatementSqlRow>

    @Query(
        """
        SELECT 'PUR' AS kind, p.shopId AS shopId, '' AS category, p.date AS date, p.createdAt AS createdAt,
               p.description AS title, p.amount AS amount, p.paid AS paid, p.receiptId AS receiptId
        FROM purchases p
        WHERE (:from = '' OR p.date >= :from) AND (:to = '' OR p.date <= :to) AND (:shopId = '' OR p.shopId = :shopId)
        UNION ALL
        SELECT 'PAY' AS kind, py.shopId AS shopId, '' AS category, py.date AS date, py.createdAt AS createdAt,
               py.note AS title, py.amount AS amount, 0.0 AS paid, py.receiptId AS receiptId
        FROM payments py
        WHERE (:from = '' OR py.date >= :from) AND (:to = '' OR py.date <= :to) AND (:shopId = '' OR py.shopId = :shopId)
        UNION ALL
        SELECT 'EXP' AS kind, '' AS shopId, e.category AS category, e.date AS date, e.createdAt AS createdAt,
               e.description AS title, e.amount AS amount, 0.0 AS paid, e.receiptId AS receiptId
        FROM expenses e
        WHERE :shopId = '' AND (:from = '' OR e.date >= :from) AND (:to = '' OR e.date <= :to)
        ORDER BY date DESC, createdAt DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getReportAllRows(
        from: String,
        to: String,
        shopId: String,
        limit: Int,
        offset: Int
    ): List<ReportAllSqlRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(purchase: PurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(purchases: List<PurchaseEntity>)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM purchases WHERE shopId = :shopId")
    suspend fun deleteByShopId(shopId: String)

    @Query("DELETE FROM purchases")
    suspend fun deleteAll()
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments")
    suspend fun getAllOnce(): List<PaymentEntity>

    @Query("SELECT * FROM payments ORDER BY date DESC, createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<PaymentEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM payments LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query("SELECT COUNT(*) FROM payments")
    suspend fun getCount(): Int

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PaymentEntity?

    @Query("SELECT receiptId FROM payments WHERE shopId = :shopId AND receiptId IS NOT NULL")
    suspend fun getReceiptIdsByShopId(shopId: String): List<String>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount
        FROM payments
        """
    )
    fun observeGlobalTotals(): Flow<GlobalPaymentTotals>

    @Query(
        """
        SELECT shopId,
               COALESCE(SUM(amount), 0.0) AS totalPayments
        FROM payments
        GROUP BY shopId
        """
    )
    fun observeShopAggregates(): Flow<List<ShopPaymentAgg>>

    @Query(
        """
        SELECT shopId,
               COALESCE(SUM(amount), 0.0) AS totalPayments
        FROM payments
        GROUP BY shopId
        """
    )
    suspend fun getShopAggregatesOnce(): List<ShopPaymentAgg>

    @Query("SELECT * FROM payments ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE shopId = :shopId ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeByShop(shopId: String, limit: Int = 250): Flow<List<PaymentEntity>>

    @Query(
        """
        SELECT substr(date, 1, 7) AS monthKey,
               COALESCE(SUM(amount), 0.0) AS total
        FROM payments
        WHERE date >= :minDate
        GROUP BY substr(date, 1, 7)
        """
    )
    fun observeMonthlySums(minDate: String): Flow<List<MonthSumTuple>>

    @Query(
        """
        SELECT py.* FROM payments py
        LEFT JOIN shops s ON py.shopId = s.id
        WHERE (:query = '' OR py.note LIKE '%' || :query || '%' OR py.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
          AND (:withReceiptOnly = 0 OR py.receiptId IS NOT NULL)
          AND (:fromDate = '' OR py.date >= :fromDate)
          AND (:toDate = '' OR py.date <= :toDate)
        ORDER BY py.date DESC, py.createdAt DESC
        LIMIT :limit
        """
    )
    fun observeFiltered(
        query: String,
        withReceiptOnly: Int,
        fromDate: String,
        toDate: String,
        limit: Int
    ): Flow<List<PaymentEntity>>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(py.amount), 0.0) AS totalAmount
        FROM payments py
        LEFT JOIN shops s ON py.shopId = s.id
        WHERE (:query = '' OR py.note LIKE '%' || :query || '%' OR py.date LIKE '%' || :query || '%' OR COALESCE(s.name, '') LIKE '%' || :query || '%')
          AND (:withReceiptOnly = 0 OR py.receiptId IS NOT NULL)
          AND (:fromDate = '' OR py.date >= :fromDate)
          AND (:toDate = '' OR py.date <= :toDate)
        """
    )
    fun observeFilteredSummary(
        query: String,
        withReceiptOnly: Int,
        fromDate: String,
        toDate: String
    ): Flow<FilteredSummary>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount
        FROM payments
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:shopId = '' OR shopId = :shopId)
        """
    )
    suspend fun getReportTotals(from: String, to: String, shopId: String): GlobalPaymentTotals

    @Query("SELECT COALESCE(MAX(amount), 0.0) FROM payments WHERE (:from = '' OR date >= :from) AND (:to = '' OR date <= :to) AND (:shopId = '' OR shopId = :shopId)")
    suspend fun getReportMaxAmount(from: String, to: String, shopId: String): Double

    @Query(
        """
        SELECT shopId,
               COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount
        FROM payments
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:shopId = '' OR shopId = :shopId)
        GROUP BY shopId
        ORDER BY totalAmount DESC
        """
    )
    suspend fun getReportShopBreakdown(from: String, to: String, shopId: String): List<ShopReportPaymentAgg>

    @Query(
        """
        SELECT * FROM payments
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:shopId = '' OR shopId = :shopId)
        ORDER BY date DESC, createdAt DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getReportRows(from: String, to: String, shopId: String, limit: Int, offset: Int): List<PaymentEntity>

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0.0)
        FROM payments
        WHERE shopId = :shopId AND date < :beforeDate
        """
    )
    suspend fun getShopPaidBeforeDate(shopId: String, beforeDate: String): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(payment: PaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PaymentEntity>)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM payments WHERE shopId = :shopId")
    suspend fun deleteByShopId(shopId: String)

    @Query("DELETE FROM payments")
    suspend fun deleteAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllOnce(): List<ExpenseEntity>

    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<ExpenseEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM expenses LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun getCount(): Int

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExpenseEntity?

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount
        FROM expenses
        """
    )
    fun observeGlobalTotals(): Flow<GlobalExpenseTotals>

    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE date LIKE :monthPrefix")
    fun observeMonthTotal(monthPrefix: String): Flow<Double>

    @Query(
        """
        SELECT category,
               COALESCE(SUM(amount), 0.0) AS total
        FROM expenses
        WHERE date LIKE :monthPrefix
        GROUP BY category
        """
    )
    fun observeCategorySumsForMonth(monthPrefix: String): Flow<List<CategorySumTuple>>

    @Query(
        """
        SELECT substr(date, 1, 7) AS monthKey,
               COALESCE(SUM(amount), 0.0) AS total
        FROM expenses
        WHERE date >= :minDate
        GROUP BY substr(date, 1, 7)
        """
    )
    fun observeMonthlySums(minDate: String): Flow<List<MonthSumTuple>>

    @Query(
        """
        SELECT * FROM expenses
        WHERE (:query = '' OR category LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR date LIKE '%' || :query || '%')
          AND (:withReceiptOnly = 0 OR receiptId IS NOT NULL)
          AND (:fromDate = '' OR date >= :fromDate)
          AND (:toDate = '' OR date <= :toDate)
          AND (:category = '' OR category = :category)
        ORDER BY date DESC, createdAt DESC
        LIMIT :limit
        """
    )
    fun observeFiltered(
        query: String,
        withReceiptOnly: Int,
        fromDate: String,
        toDate: String,
        category: String,
        limit: Int
    ): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount
        FROM expenses
        WHERE (:query = '' OR category LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR date LIKE '%' || :query || '%')
          AND (:withReceiptOnly = 0 OR receiptId IS NOT NULL)
          AND (:fromDate = '' OR date >= :fromDate)
          AND (:toDate = '' OR date <= :toDate)
          AND (:category = '' OR category = :category)
        """
    )
    fun observeFilteredSummary(
        query: String,
        withReceiptOnly: Int,
        fromDate: String,
        toDate: String,
        category: String
    ): Flow<FilteredSummary>

    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(amount), 0.0) AS totalAmount
        FROM expenses
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:category = '' OR category = :category)
        """
    )
    suspend fun getReportTotals(from: String, to: String, category: String): GlobalExpenseTotals

    @Query(
        """
        SELECT category,
               COALESCE(SUM(amount), 0.0) AS total
        FROM expenses
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:category = '' OR category = :category)
        GROUP BY category
        ORDER BY total DESC
        """
    )
    suspend fun getReportCategoryBreakdown(from: String, to: String, category: String): List<CategorySumTuple>

    @Query(
        """
        SELECT * FROM expenses
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:category = '' OR category = :category)
        ORDER BY date DESC, createdAt DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getReportRows(from: String, to: String, category: String, limit: Int, offset: Int): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_list ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_list")
    suspend fun getAllOnce(): List<ShoppingItemEntity>

    @Query("SELECT * FROM shopping_list ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<ShoppingItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShoppingItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShoppingItemEntity>)

    @Query("UPDATE shopping_list SET done = :done WHERE id = :id")
    suspend fun setDone(id: String, done: Boolean)

    @Query("DELETE FROM shopping_list WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM shopping_list WHERE done = 1")
    suspend fun deleteDone()

    @Query("DELETE FROM shopping_list")
    suspend fun deleteAll()
}

@Dao
interface ReceiptDao {
    @Query("SELECT * FROM receipts")
    fun observeAll(): Flow<List<ReceiptEntity>>

    @Query("SELECT * FROM receipts")
    suspend fun getAllOnce(): List<ReceiptEntity>

    @Query("SELECT * FROM receipts ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<ReceiptEntity>

    @Query("SELECT COUNT(*) FROM receipts")
    suspend fun getCount(): Int

    @Query("SELECT * FROM receipts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ReceiptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(receipt: ReceiptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(receipts: List<ReceiptEntity>)

    @Query("DELETE FROM receipts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM receipts")
    suspend fun deleteAll()
}

@Dao
interface BackupFolderDao {
    @Query("SELECT * FROM backup_folder ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BackupRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: BackupRecordEntity)

    @Query("DELETE FROM backup_folder WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM backup_folder")
    suspend fun deleteAll()
}

@Dao
interface RecurringExpenseDao {
    @Query("SELECT * FROM recurring_expenses ORDER BY dayOfMonth ASC, createdAt DESC")
    fun observeAll(): Flow<List<RecurringExpenseEntity>>

    @Query("SELECT * FROM recurring_expenses")
    suspend fun getAllOnce(): List<RecurringExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RecurringExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RecurringExpenseEntity>)

    @Query("UPDATE recurring_expenses SET lastPostedMonth = :month WHERE id = :id")
    suspend fun markPosted(id: String, month: String)

    @Query("UPDATE recurring_expenses SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: String, active: Boolean)

    @Query("DELETE FROM recurring_expenses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM recurring_expenses")
    suspend fun deleteAll()
}

@Dao
interface CategoryBudgetDao {
    @Query("SELECT * FROM category_budgets ORDER BY category ASC")
    fun observeAll(): Flow<List<CategoryBudgetEntity>>

    @Query("SELECT * FROM category_budgets")
    suspend fun getAllOnce(): List<CategoryBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CategoryBudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CategoryBudgetEntity>)

    @Query("DELETE FROM category_budgets WHERE category = :category")
    suspend fun deleteByCategory(category: String)

    @Query("DELETE FROM category_budgets")
    suspend fun deleteAll()
}

@Dao
interface PersonalDebtDao {
    @Query("SELECT * FROM personal_debts ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<PersonalDebtEntity>>

    @Query("SELECT * FROM personal_debts ORDER BY date DESC, createdAt DESC")
    suspend fun getAllOnce(): List<PersonalDebtEntity>

    @Query("SELECT * FROM personal_debts ORDER BY date DESC, createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<PersonalDebtEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM personal_debts LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query("SELECT * FROM personal_debts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PersonalDebtEntity?

    @Query("SELECT receiptId FROM personal_debts WHERE id = :id AND receiptId IS NOT NULL")
    suspend fun getReceiptIdsByDebtId(id: String): List<String>

    @Query(
        """
        SELECT * FROM personal_debts
        WHERE (:from = '' OR date >= :from)
          AND (:to = '' OR date <= :to)
          AND (:direction = '' OR :direction = 'ALL' OR direction = :direction)
        ORDER BY date DESC, createdAt DESC
        """
    )
    suspend fun getReportDebts(from: String, to: String, direction: String): List<PersonalDebtEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(debt: PersonalDebtEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(debts: List<PersonalDebtEntity>)

    @Query("DELETE FROM personal_debts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM personal_debts")
    suspend fun deleteAll()
}

@Dao
interface PersonalDebtPaymentDao {
    @Query("SELECT * FROM personal_debt_payments ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<PersonalDebtPaymentEntity>>

    @Query("SELECT * FROM personal_debt_payments ORDER BY date DESC, createdAt DESC")
    suspend fun getAllOnce(): List<PersonalDebtPaymentEntity>

    @Query("SELECT * FROM personal_debt_payments ORDER BY date DESC, createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getBatch(limit: Int, offset: Int): List<PersonalDebtPaymentEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM personal_debt_payments LIMIT 1)")
    suspend fun hasAny(): Boolean

    @Query(
        """
        SELECT debtId,
               COALESCE(SUM(amount), 0.0) AS totalPaid
        FROM personal_debt_payments
        GROUP BY debtId
        """
    )
    fun observeAggregates(): Flow<List<PersonalDebtAgg>>

    @Query("SELECT receiptId FROM personal_debt_payments WHERE debtId = :debtId AND receiptId IS NOT NULL")
    suspend fun getReceiptIdsByDebtId(debtId: String): List<String>

    @Query(
        """
        SELECT p.* FROM personal_debt_payments p
        INNER JOIN personal_debts d ON p.debtId = d.id
        WHERE (:from = '' OR p.date >= :from)
          AND (:to = '' OR p.date <= :to)
          AND (:direction = '' OR :direction = 'ALL' OR d.direction = :direction)
        ORDER BY p.date DESC, p.createdAt DESC
        """
    )
    suspend fun getReportPayments(from: String, to: String, direction: String): List<PersonalDebtPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(payment: PersonalDebtPaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PersonalDebtPaymentEntity>)

    @Query("DELETE FROM personal_debt_payments WHERE debtId = :debtId")
    suspend fun deleteByDebtId(debtId: String)

    @Query("DELETE FROM personal_debt_payments WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM personal_debt_payments")
    suspend fun deleteAll()
}

