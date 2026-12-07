package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ShopEntity::class,
        PurchaseEntity::class,
        PaymentEntity::class,
        ExpenseEntity::class,
        ShoppingItemEntity::class,
        ReceiptEntity::class,
        BackupRecordEntity::class,
        RecurringExpenseEntity::class,
        CategoryBudgetEntity::class,
        PersonalDebtEntity::class,
        PersonalDebtPaymentEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun paymentDao(): PaymentDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun shoppingListDao(): ShoppingListDao
    abstract fun receiptDao(): ReceiptDao
    abstract fun backupFolderDao(): BackupFolderDao
    abstract fun recurringExpenseDao(): RecurringExpenseDao
    abstract fun categoryBudgetDao(): CategoryBudgetDao
    abstract fun personalDebtDao(): PersonalDebtDao
    abstract fun personalDebtPaymentDao(): PersonalDebtPaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE shopping_list ADD COLUMN estimatedPrice REAL NOT NULL DEFAULT 0.0"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recurring_expenses` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `dayOfMonth` INTEGER NOT NULL DEFAULT 1,
                        `lastPostedMonth` TEXT NOT NULL DEFAULT '',
                        `isActive` INTEGER NOT NULL DEFAULT 1,
                        `createdAt` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `category_budgets` (
                        `category` TEXT NOT NULL,
                        `monthlyLimit` REAL NOT NULL,
                        `updatedAt` TEXT NOT NULL,
                        PRIMARY KEY(`category`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_shops_createdAt` ON `shops` (`createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_shops_dueDate` ON `shops` (`dueDate`)")

                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_purchases_shopId` ON `purchases` (`shopId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_purchases_date_createdAt` ON `purchases` (`date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_purchases_shop_date_createdAt` ON `purchases` (`shopId`, `date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_purchases_receiptId` ON `purchases` (`receiptId`)")

                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_payments_shopId` ON `payments` (`shopId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_payments_date_createdAt` ON `payments` (`date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_payments_shop_date_createdAt` ON `payments` (`shopId`, `date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_payments_receiptId` ON `payments` (`receiptId`)")

                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_expenses_category` ON `expenses` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_expenses_date_createdAt` ON `expenses` (`date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_expenses_cat_date_createdAt` ON `expenses` (`category`, `date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_expenses_receiptId` ON `expenses` (`receiptId`)")

                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_shopping_done` ON `shopping_list` (`done`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_shopping_createdAt` ON `shopping_list` (`createdAt`)")

                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_recurring_active_month` ON `recurring_expenses` (`isActive`, `lastPostedMonth`)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_debts` (
                        `id` TEXT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `phone` TEXT NOT NULL DEFAULT '',
                        `direction` TEXT NOT NULL DEFAULT 'OWED_BY_ME',
                        `category` TEXT NOT NULL DEFAULT 'أخرى',
                        `amount` REAL NOT NULL,
                        `date` TEXT NOT NULL,
                        `dueDate` TEXT NOT NULL DEFAULT '',
                        `notes` TEXT NOT NULL DEFAULT '',
                        `receiptId` TEXT,
                        `createdAt` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debts_direction` ON `personal_debts` (`direction`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debts_date_createdAt` ON `personal_debts` (`date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debts_dueDate` ON `personal_debts` (`dueDate`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debts_receiptId` ON `personal_debts` (`receiptId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_debt_payments` (
                        `id` TEXT NOT NULL,
                        `debtId` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `date` TEXT NOT NULL,
                        `note` TEXT NOT NULL DEFAULT '',
                        `receiptId` TEXT,
                        `createdAt` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debt_payments_debtId` ON `personal_debt_payments` (`debtId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debt_payments_date_createdAt` ON `personal_debt_payments` (`date`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_personal_debt_payments_receiptId` ON `personal_debt_payments` (`receiptId`)")
            }
        }

        private val HIGH_PERF_CALLBACK = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                runCatching {
                    db.execSQL("PRAGMA synchronous = NORMAL")
                    db.execSQL("PRAGMA temp_store = MEMORY")
                    db.query("PRAGMA cache_size = -16384").close()
                    db.query("PRAGMA mmap_size = 67108864").close()
                }
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hesab_albayt.db"
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .addCallback(HIGH_PERF_CALLBACK)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
