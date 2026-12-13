package com.example.data.util

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import com.example.data.local.AppSettings
import com.example.data.local.CategoryBudgetEntity
import com.example.data.local.DebtDirection
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PersonalDebtEntity
import com.example.data.local.PersonalDebtPaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ReceiptEntity
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShopEntity
import com.example.data.local.ShoppingItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.Reader

data class ParsedBackupReceipt(
    val id: String,
    val dataUrl: String = "",
    val fileName: String,
    val createdAt: String,
    val tempFilePath: String? = null
)

data class ParsedBackupData(
    val shops: List<ShopEntity>,
    val purchases: List<PurchaseEntity>,
    val payments: List<PaymentEntity>,
    val expenses: List<ExpenseEntity>,
    val shoppingList: List<ShoppingItemEntity>,
    val recurringExpenses: List<RecurringExpenseEntity> = emptyList(),
    val categoryBudgets: List<CategoryBudgetEntity> = emptyList(),
    val personalDebts: List<PersonalDebtEntity> = emptyList(),
    val personalDebtPayments: List<PersonalDebtPaymentEntity> = emptyList(),
    val receipts: Map<String, ParsedBackupReceipt>,
    val settings: AppSettings
)

data class BackupStreamStats(
    val shopsCount: Int,
    val transactionsCount: Int,
    val receiptsCount: Int
)

class BackupEngine(
    private val context: Context,
    private val mediaStorage: MediaStorage
) {
    val backupDir: File
        get() = File(context.filesDir, "Hesab-AlBayt-Backups").apply { if (!exists()) mkdirs() }

    suspend fun streamBackupToFile(
        fileName: String,
        settings: AppSettings,
        fetchShopsBatch: suspend (limit: Int, offset: Int) -> List<ShopEntity>,
        fetchPurchasesBatch: suspend (limit: Int, offset: Int) -> List<PurchaseEntity>,
        fetchPaymentsBatch: suspend (limit: Int, offset: Int) -> List<PaymentEntity>,
        fetchExpensesBatch: suspend (limit: Int, offset: Int) -> List<ExpenseEntity>,
        fetchShoppingBatch: suspend (limit: Int, offset: Int) -> List<ShoppingItemEntity>,
        fetchRecurringAll: suspend () -> List<RecurringExpenseEntity>,
        fetchBudgetsAll: suspend () -> List<CategoryBudgetEntity>,
        fetchPersonalDebtsBatch: suspend (limit: Int, offset: Int) -> List<PersonalDebtEntity> = { _, _ -> emptyList() },
        fetchPersonalDebtPaymentsBatch: suspend (limit: Int, offset: Int) -> List<PersonalDebtPaymentEntity> = { _, _ -> emptyList() },
        fetchReceiptsBatch: suspend (limit: Int, offset: Int) -> List<ReceiptEntity>
    ): Pair<File, BackupStreamStats> = withContext(Dispatchers.IO) {
        val outFile = SecurityUtils.resolveConfinedFile(backupDir, fileName)
        var shopsCount = 0
        var transactionsCount = 0
        var receiptsCount = 0
        val entityBatchSize = 500
        val receiptBatchSize = 10

        BufferedWriter(OutputStreamWriter(FileOutputStream(outFile), Charsets.UTF_8), 65536).use { bw ->
            JsonWriter(bw).use { jw ->
                jw.beginObject()
                jw.name("version").value(2)

                jw.name("shops").beginArray()
                var offset = 0
                while (true) {
                    val batch = fetchShopsBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { s ->
                        jw.beginObject()
                        jw.name("id").value(s.id)
                        jw.name("name").value(s.name)
                        jw.name("category").value(s.category)
                        jw.name("phone").value(s.phone)
                        jw.name("openingBalance").value(s.openingBalance)
                        jw.name("dueDate").value(s.dueDate)
                        jw.name("createdAt").value(s.createdAt)
                        jw.endObject()
                        shopsCount++
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("purchases").beginArray()
                offset = 0
                while (true) {
                    val batch = fetchPurchasesBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { p ->
                        jw.beginObject()
                        jw.name("id").value(p.id)
                        jw.name("shopId").value(p.shopId)
                        jw.name("date").value(p.date)
                        jw.name("description").value(p.description)
                        jw.name("amount").value(p.amount)
                        jw.name("paid").value(p.paid)
                        if (p.receiptId != null) jw.name("receiptId").value(p.receiptId)
                        jw.name("createdAt").value(p.createdAt)
                        jw.endObject()
                        transactionsCount++
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("payments").beginArray()
                offset = 0
                while (true) {
                    val batch = fetchPaymentsBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { p ->
                        jw.beginObject()
                        jw.name("id").value(p.id)
                        jw.name("shopId").value(p.shopId)
                        jw.name("date").value(p.date)
                        jw.name("amount").value(p.amount)
                        jw.name("note").value(p.note)
                        if (p.receiptId != null) jw.name("receiptId").value(p.receiptId)
                        jw.name("createdAt").value(p.createdAt)
                        jw.endObject()
                        transactionsCount++
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("expenses").beginArray()
                offset = 0
                while (true) {
                    val batch = fetchExpensesBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { e ->
                        jw.beginObject()
                        jw.name("id").value(e.id)
                        jw.name("category").value(e.category)
                        jw.name("date").value(e.date)
                        jw.name("description").value(e.description)
                        jw.name("amount").value(e.amount)
                        if (e.receiptId != null) jw.name("receiptId").value(e.receiptId)
                        jw.name("createdAt").value(e.createdAt)
                        jw.endObject()
                        transactionsCount++
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("shoppingList").beginArray()
                offset = 0
                while (true) {
                    val batch = fetchShoppingBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { item ->
                        jw.beginObject()
                        jw.name("id").value(item.id)
                        jw.name("name").value(item.name)
                        jw.name("qty").value(item.qty)
                        jw.name("estimatedPrice").value(item.estimatedPrice)
                        jw.name("done").value(item.done)
                        jw.name("createdAt").value(item.createdAt)
                        jw.endObject()
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("recurringExpenses").beginArray()
                fetchRecurringAll().forEach { rec ->
                    jw.beginObject()
                    jw.name("id").value(rec.id)
                    jw.name("title").value(rec.title)
                    jw.name("category").value(rec.category)
                    jw.name("amount").value(rec.amount)
                    jw.name("dayOfMonth").value(rec.dayOfMonth)
                    jw.name("lastPostedMonth").value(rec.lastPostedMonth)
                    jw.name("isActive").value(rec.isActive)
                    jw.name("createdAt").value(rec.createdAt)
                    jw.endObject()
                }
                jw.endArray()

                jw.name("categoryBudgets").beginArray()
                fetchBudgetsAll().forEach { cb ->
                    jw.beginObject()
                    jw.name("category").value(cb.category)
                    jw.name("monthlyLimit").value(cb.monthlyLimit)
                    jw.name("updatedAt").value(cb.updatedAt)
                    jw.endObject()
                }
                jw.endArray()

                jw.name("personalDebts").beginArray()
                offset = 0
                while (true) {
                    val batch = fetchPersonalDebtsBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { d ->
                        jw.beginObject()
                        jw.name("id").value(d.id)
                        jw.name("personName").value(d.personName)
                        jw.name("phone").value(d.phone)
                        jw.name("direction").value(d.direction)
                        jw.name("category").value(d.category)
                        jw.name("amount").value(d.amount)
                        jw.name("date").value(d.date)
                        jw.name("dueDate").value(d.dueDate)
                        jw.name("notes").value(d.notes)
                        if (d.receiptId != null) jw.name("receiptId").value(d.receiptId)
                        jw.name("createdAt").value(d.createdAt)
                        jw.endObject()
                        transactionsCount++
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("personalDebtPayments").beginArray()
                offset = 0
                while (true) {
                    val batch = fetchPersonalDebtPaymentsBatch(entityBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { p ->
                        jw.beginObject()
                        jw.name("id").value(p.id)
                        jw.name("debtId").value(p.debtId)
                        jw.name("amount").value(p.amount)
                        jw.name("date").value(p.date)
                        jw.name("note").value(p.note)
                        if (p.receiptId != null) jw.name("receiptId").value(p.receiptId)
                        jw.name("createdAt").value(p.createdAt)
                        jw.endObject()
                        transactionsCount++
                    }
                    if (batch.size < entityBatchSize) break
                    offset += batch.size
                }
                jw.endArray()

                jw.name("receipts").beginObject()
                offset = 0
                while (true) {
                    val batch = fetchReceiptsBatch(receiptBatchSize, offset)
                    if (batch.isEmpty()) break
                    batch.forEach { r ->
                        val dataUrl = mediaStorage.readFileAsDataUrl(r.filePath)
                        if (dataUrl != null && SecurityUtils.isSafeBase64ImageDataUrl(dataUrl)) {
                            jw.name(r.id).beginObject()
                            jw.name("id").value(r.id)
                            jw.name("dataUrl").value(dataUrl)
                            jw.name("fileName").value(r.fileName)
                            jw.name("createdAt").value(r.createdAt)
                            jw.endObject()
                            receiptsCount++
                        }
                    }
                    if (batch.size < receiptBatchSize) break
                    offset += batch.size
                }
                jw.endObject()

                jw.name("settings").beginObject()
                jw.name("currency").value(settings.currency)
                jw.name("monthlyBudget").value(settings.monthlyBudget)
                jw.name("pinCode").value(settings.pinCode)
                jw.name("pinRecoveryAnswer").value(settings.pinRecoveryAnswer)
                jw.name("lastBackupAt").value(settings.lastBackupAt)
                jw.name("lastAutoBackupDate").value(settings.lastAutoBackupDate)
                jw.name("backupEmail").value(settings.backupEmail)
                jw.name("autoDailyBackupEnabled").value(settings.autoDailyBackupEnabled)
                jw.name("googleDriveBackupEnabled").value(settings.googleDriveBackupEnabled)
                jw.name("googleDriveDeleteOldEnabled").value(settings.googleDriveDeleteOldEnabled)
                jw.name("googleDriveEmail").value(settings.googleDriveEmail)
                jw.name("lastDriveBackupAt").value(settings.lastDriveBackupAt)
                jw.name("lastDriveBackupDate").value(settings.lastDriveBackupDate)
                jw.name("themeMode").value(settings.themeMode)
                jw.name("colorTheme").value(settings.colorTheme)
                jw.name("pdfColorTheme").value(settings.pdfColorTheme)
                jw.name("languageCode").value(settings.languageCode)
                jw.name("showExtraReportDetails").value(settings.showExtraReportDetails)
                jw.name("showDoubleEntryBalance").value(settings.showDoubleEntryBalance)
                jw.name("startupDhikrEnabled").value(settings.startupDhikrEnabled)
                jw.name("startupDhikrLine1").value(settings.startupDhikrLine1)
                jw.name("startupDhikrLine2").value(settings.startupDhikrLine2)
                jw.name("startupDhikrLine3").value(settings.startupDhikrLine3)
                jw.name("customShopCategories").beginArray()
                settings.customShopCategories.forEach { jw.value(it) }
                jw.endArray()
                jw.name("customExpenseCategories").beginArray()
                settings.customExpenseCategories.forEach { jw.value(it) }
                jw.endArray()
                jw.name("hiddenSections").beginArray()
                settings.hiddenSections.forEach { jw.value(it) }
                jw.endArray()
                jw.name("bottomNavSections").beginArray()
                settings.bottomNavSections.forEach { jw.value(it) }
                jw.endArray()
                jw.endObject()

                jw.endObject()
            }
        }

        outFile to BackupStreamStats(
            shopsCount = shopsCount,
            transactionsCount = transactionsCount,
            receiptsCount = receiptsCount
        )
    }

    suspend fun buildBackupJson(
        shops: List<ShopEntity>,
        purchases: List<PurchaseEntity>,
        payments: List<PaymentEntity>,
        expenses: List<ExpenseEntity>,
        shoppingList: List<ShoppingItemEntity>,
        recurringExpenses: List<RecurringExpenseEntity> = emptyList(),
        categoryBudgets: List<CategoryBudgetEntity> = emptyList(),
        personalDebts: List<PersonalDebtEntity> = emptyList(),
        personalDebtPayments: List<PersonalDebtPaymentEntity> = emptyList(),
        receipts: List<ReceiptEntity>,
        settings: AppSettings
    ): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 2)

        val shopsArr = JSONArray()
        shops.forEach { s ->
            shopsArr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("category", s.category)
                put("phone", s.phone)
                put("openingBalance", s.openingBalance)
                put("dueDate", s.dueDate)
                put("createdAt", s.createdAt)
            })
        }
        root.put("shops", shopsArr)

        val purArr = JSONArray()
        purchases.forEach { p ->
            purArr.put(JSONObject().apply {
                put("id", p.id)
                put("shopId", p.shopId)
                put("date", p.date)
                put("description", p.description)
                put("amount", p.amount)
                put("paid", p.paid)
                if (p.receiptId != null) put("receiptId", p.receiptId)
                put("createdAt", p.createdAt)
            })
        }
        root.put("purchases", purArr)

        val payArr = JSONArray()
        payments.forEach { p ->
            payArr.put(JSONObject().apply {
                put("id", p.id)
                put("shopId", p.shopId)
                put("date", p.date)
                put("amount", p.amount)
                put("note", p.note)
                if (p.receiptId != null) put("receiptId", p.receiptId)
                put("createdAt", p.createdAt)
            })
        }
        root.put("payments", payArr)

        val expArr = JSONArray()
        expenses.forEach { e ->
            expArr.put(JSONObject().apply {
                put("id", e.id)
                put("category", e.category)
                put("date", e.date)
                put("description", e.description)
                put("amount", e.amount)
                if (e.receiptId != null) put("receiptId", e.receiptId)
                put("createdAt", e.createdAt)
            })
        }
        root.put("expenses", expArr)

        val listArr = JSONArray()
        shoppingList.forEach { item ->
            listArr.put(JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("qty", item.qty)
                put("estimatedPrice", item.estimatedPrice)
                put("done", item.done)
                put("createdAt", item.createdAt)
            })
        }
        root.put("shoppingList", listArr)

        val recArr = JSONArray()
        recurringExpenses.forEach { rec ->
            recArr.put(JSONObject().apply {
                put("id", rec.id)
                put("title", rec.title)
                put("category", rec.category)
                put("amount", rec.amount)
                put("dayOfMonth", rec.dayOfMonth)
                put("lastPostedMonth", rec.lastPostedMonth)
                put("isActive", rec.isActive)
                put("createdAt", rec.createdAt)
            })
        }
        root.put("recurringExpenses", recArr)

        val cbArr = JSONArray()
        categoryBudgets.forEach { cb ->
            cbArr.put(JSONObject().apply {
                put("category", cb.category)
                put("monthlyLimit", cb.monthlyLimit)
                put("updatedAt", cb.updatedAt)
            })
        }
        root.put("categoryBudgets", cbArr)

        val debtArr = JSONArray()
        personalDebts.forEach { d ->
            debtArr.put(JSONObject().apply {
                put("id", d.id)
                put("personName", d.personName)
                put("phone", d.phone)
                put("direction", d.direction)
                put("category", d.category)
                put("amount", d.amount)
                put("date", d.date)
                put("dueDate", d.dueDate)
                put("notes", d.notes)
                if (d.receiptId != null) put("receiptId", d.receiptId)
                put("createdAt", d.createdAt)
            })
        }
        root.put("personalDebts", debtArr)

        val debtPayArr = JSONArray()
        personalDebtPayments.forEach { p ->
            debtPayArr.put(JSONObject().apply {
                put("id", p.id)
                put("debtId", p.debtId)
                put("amount", p.amount)
                put("date", p.date)
                put("note", p.note)
                if (p.receiptId != null) put("receiptId", p.receiptId)
                put("createdAt", p.createdAt)
            })
        }
        root.put("personalDebtPayments", debtPayArr)

        val receiptsObj = JSONObject()
        receipts.forEach { r ->
            val dataUrl = mediaStorage.readFileAsDataUrl(r.filePath)
            if (dataUrl != null && SecurityUtils.isSafeBase64ImageDataUrl(dataUrl)) {
                receiptsObj.put(r.id, JSONObject().apply {
                    put("id", r.id)
                    put("dataUrl", dataUrl)
                    put("fileName", r.fileName)
                    put("createdAt", r.createdAt)
                })
            }
        }
        root.put("receipts", receiptsObj)

        val settingsObj = JSONObject().apply {
            put("currency", settings.currency)
            put("monthlyBudget", settings.monthlyBudget)
            put("pinCode", settings.pinCode)
            put("pinRecoveryAnswer", settings.pinRecoveryAnswer)
            put("lastBackupAt", settings.lastBackupAt)
            put("lastAutoBackupDate", settings.lastAutoBackupDate)
            put("backupEmail", settings.backupEmail)
            put("autoDailyBackupEnabled", settings.autoDailyBackupEnabled)
            put("googleDriveBackupEnabled", settings.googleDriveBackupEnabled)
            put("googleDriveDeleteOldEnabled", settings.googleDriveDeleteOldEnabled)
            put("googleDriveEmail", settings.googleDriveEmail)
            put("lastDriveBackupAt", settings.lastDriveBackupAt)
            put("lastDriveBackupDate", settings.lastDriveBackupDate)
            put("themeMode", settings.themeMode)
            put("colorTheme", settings.colorTheme)
            put("pdfColorTheme", settings.pdfColorTheme)
            put("languageCode", settings.languageCode)
            put("showExtraReportDetails", settings.showExtraReportDetails)
            put("showDoubleEntryBalance", settings.showDoubleEntryBalance)
            put("startupDhikrEnabled", settings.startupDhikrEnabled)
            put("startupDhikrLine1", settings.startupDhikrLine1)
            put("startupDhikrLine2", settings.startupDhikrLine2)
            put("startupDhikrLine3", settings.startupDhikrLine3)
            put("customShopCategories", JSONArray(settings.customShopCategories))
            put("customExpenseCategories", JSONArray(settings.customExpenseCategories))
            put("hiddenSections", JSONArray(settings.hiddenSections.toList()))
            put("bottomNavSections", JSONArray(settings.bottomNavSections))
        }
        root.put("settings", settingsObj)

        root.toString(2)
    }

    companion object {
        fun pruneOlderBackupFiles(backupDir: File, keepFile: File): Int {
            if (!backupDir.exists() || !backupDir.isDirectory) return 0
            val keepCanonical = runCatching { keepFile.canonicalFile }.getOrNull() ?: return 0
            val dirCanonical = runCatching { backupDir.canonicalFile }.getOrNull() ?: return 0
            var deletedCount = 0
            dirCanonical.listFiles()?.forEach { child ->
                val childCanonical = runCatching { child.canonicalFile }.getOrNull() ?: return@forEach
                if (childCanonical.isFile && childCanonical != keepCanonical) {
                    if (runCatching { childCanonical.delete() }.getOrDefault(false)) {
                        deletedCount++
                    }
                }
            }
            return deletedCount
        }
    }

    suspend fun saveBackupFile(fileName: String, jsonContent: String): File = withContext(Dispatchers.IO) {
        val file = SecurityUtils.resolveConfinedFile(backupDir, fileName)
        file.writeText(jsonContent, Charsets.UTF_8)
        file
    }

    fun isBackupPathSafe(filePath: String?): Boolean =
        SecurityUtils.isPathInsideDir(backupDir, filePath)

    fun deleteBackupFile(filePath: String) {
        if (!isBackupPathSafe(filePath)) return
        runCatching { File(filePath).canonicalFile.delete() }
    }

    suspend fun parseBackupFromFile(file: File): ParsedBackupData = withContext(Dispatchers.IO) {
        mediaStorage.clearRestoreTempFiles()
        BufferedReader(InputStreamReader(FileInputStream(file), Charsets.UTF_8), 65536).use { reader ->
            parseBackupFromReader(reader, streamReceiptsToTemp = true)
        }
    }

    suspend fun validateAndParseBackup(raw: String): ParsedBackupData = withContext(Dispatchers.IO) {
        raw.reader().use { reader ->
            parseBackupFromReader(reader, streamReceiptsToTemp = false)
        }
    }

    private suspend fun parseBackupFromReader(
        reader: Reader,
        streamReceiptsToTemp: Boolean
    ): ParsedBackupData {
        var hasAnyCoreArray = false
        val receiptsMap = linkedMapOf<String, ParsedBackupReceipt>()
        val receiptIdMap = hashMapOf<String, String>()
        val shops = mutableListOf<ShopEntity>()
        val purchases = mutableListOf<PurchaseEntity>()
        val payments = mutableListOf<PaymentEntity>()
        val expenses = mutableListOf<ExpenseEntity>()
        val shoppingList = mutableListOf<ShoppingItemEntity>()
        val recurringExpenses = mutableListOf<RecurringExpenseEntity>()
        val categoryBudgets = mutableListOf<CategoryBudgetEntity>()
        val personalDebts = mutableListOf<PersonalDebtEntity>()
        val personalDebtPayments = mutableListOf<PersonalDebtPaymentEntity>()
        var parsedSettings = AppSettings()

        try {
            JsonReader(reader).use { jr ->
                jr.isLenient = true
                if (jr.peek() != JsonToken.BEGIN_OBJECT) {
                    throw IllegalArgumentException("صيغة الملف غير صالحة.")
                }
                jr.beginObject()
                while (jr.hasNext()) {
                    when (jr.nextName()) {
                        "shops" -> {
                            hasAnyCoreArray = true
                            readArrayOrSkip(jr) {
                                parseShop(jr)?.let { shops.add(it) }
                            }
                        }
                        "purchases" -> {
                            hasAnyCoreArray = true
                            readArrayOrSkip(jr) {
                                parsePurchase(jr)?.let { purchases.add(it) }
                            }
                        }
                        "payments" -> {
                            hasAnyCoreArray = true
                            readArrayOrSkip(jr) {
                                parsePayment(jr)?.let { payments.add(it) }
                            }
                        }
                        "expenses" -> {
                            hasAnyCoreArray = true
                            readArrayOrSkip(jr) {
                                parseExpense(jr)?.let { expenses.add(it) }
                            }
                        }
                        "shoppingList", "list" -> {
                            readArrayOrSkip(jr) {
                                parseShoppingItem(jr)?.let { shoppingList.add(it) }
                            }
                        }
                        "recurringExpenses" -> {
                            readArrayOrSkip(jr) {
                                parseRecurringExpense(jr)?.let { recurringExpenses.add(it) }
                            }
                        }
                        "categoryBudgets" -> {
                            readArrayOrSkip(jr) {
                                parseCategoryBudget(jr)?.let { categoryBudgets.add(it) }
                            }
                        }
                        "personalDebts" -> {
                            hasAnyCoreArray = true
                            readArrayOrSkip(jr) {
                                parsePersonalDebt(jr)?.let { personalDebts.add(it) }
                            }
                        }
                        "personalDebtPayments" -> {
                            readArrayOrSkip(jr) {
                                parsePersonalDebtPayment(jr)?.let { personalDebtPayments.add(it) }
                            }
                        }
                        "receipts" -> {
                            if (jr.peek() == JsonToken.BEGIN_OBJECT) {
                                jr.beginObject()
                                while (jr.hasNext()) {
                                    val key = jr.nextName()
                                    if (jr.peek() == JsonToken.BEGIN_OBJECT) {
                                        val rec = parseReceiptObject(jr, key, streamReceiptsToTemp)
                                        if (rec != null) {
                                            val (rawId, parsedRec) = rec
                                            receiptIdMap[key] = parsedRec.id
                                            receiptIdMap[rawId] = parsedRec.id
                                            receiptsMap[parsedRec.id] = parsedRec
                                        }
                                    } else {
                                        jr.skipValue()
                                    }
                                }
                                jr.endObject()
                            } else {
                                jr.skipValue()
                            }
                        }
                        "settings" -> {
                            if (jr.peek() == JsonToken.BEGIN_OBJECT) {
                                parsedSettings = parseSettings(jr)
                            } else {
                                jr.skipValue()
                            }
                        }
                        else -> jr.skipValue()
                    }
                }
                jr.endObject()
            }
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (_: Exception) {
            throw IllegalArgumentException("صيغة الملف غير صالحة.")
        }

        if (!hasAnyCoreArray) {
            throw IllegalArgumentException("الملف لا يحتوي على بيانات دفتر حسابي.")
        }

        fun resolveReceiptId(rawRid: String?): String? {
            if (rawRid.isNullOrBlank()) return null
            val trimmed = SecurityUtils.sanitizeText(rawRid, 64)
            if (trimmed.isEmpty()) return null
            return receiptIdMap[trimmed] ?: SecurityUtils.sanitizeSafeId(trimmed, "rcpt")
        }

        val normalizedPurchases = purchases.map { p ->
            p.copy(receiptId = resolveReceiptId(p.receiptId))
        }
        val normalizedPayments = payments.map { p ->
            p.copy(receiptId = resolveReceiptId(p.receiptId))
        }
        val normalizedExpenses = expenses.map { e ->
            e.copy(receiptId = resolveReceiptId(e.receiptId))
        }
        val normalizedPersonalDebts = personalDebts.map { d ->
            d.copy(receiptId = resolveReceiptId(d.receiptId))
        }
        val normalizedPersonalDebtPayments = personalDebtPayments.map { p ->
            p.copy(receiptId = resolveReceiptId(p.receiptId))
        }

        return ParsedBackupData(
            shops = shops,
            purchases = normalizedPurchases,
            payments = normalizedPayments,
            expenses = normalizedExpenses,
            shoppingList = shoppingList,
            recurringExpenses = recurringExpenses,
            categoryBudgets = categoryBudgets,
            personalDebts = normalizedPersonalDebts,
            personalDebtPayments = normalizedPersonalDebtPayments,
            receipts = receiptsMap,
            settings = parsedSettings
        )
    }

    private suspend inline fun readArrayOrSkip(jr: JsonReader, crossinline onObject: suspend () -> Unit) {
        if (jr.peek() != JsonToken.BEGIN_ARRAY) {
            jr.skipValue()
            return
        }
        jr.beginArray()
        while (jr.hasNext()) {
            if (jr.peek() == JsonToken.BEGIN_OBJECT) {
                onObject()
            } else {
                jr.skipValue()
            }
        }
        jr.endArray()
    }

    private fun parseShop(jr: JsonReader): ShopEntity? {
        var id = ""
        var name = ""
        var category = ""
        var phone = ""
        var opening = 0.0
        var dueDate = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "name" -> name = jr.nextSafeString()
                "category" -> category = jr.nextSafeString()
                "phone" -> phone = jr.nextSafeString()
                "openingBalance", "opening" -> opening = jr.nextSafeDouble(0.0)
                "dueDate", "due" -> dueDate = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        return ShopEntity(
            id = SecurityUtils.sanitizeSafeId(id, "shop"),
            name = SecurityUtils.sanitizeText(name, 120).ifEmpty { "محل" },
            category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
            phone = SecurityUtils.sanitizeText(phone, 30),
            openingBalance = SecurityUtils.sanitizeNumber(opening, 0.0),
            dueDate = if (FormatUtils.isISODate(dueDate)) dueDate else "",
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parsePurchase(jr: JsonReader): PurchaseEntity? {
        var id = ""
        var shopId = ""
        var date = ""
        var desc = ""
        var amount = 0.01
        var paid = 0.0
        var receiptId = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "shopId" -> shopId = jr.nextSafeString()
                "date" -> date = jr.nextSafeString()
                "description", "desc" -> if (desc.isEmpty()) desc = jr.nextSafeString() else jr.skipValue()
                "amount" -> amount = jr.nextSafeDouble(0.01)
                "paid" -> paid = jr.nextSafeDouble(0.0)
                "receiptId" -> receiptId = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        return PurchaseEntity(
            id = SecurityUtils.sanitizeSafeId(id, "pur"),
            shopId = SecurityUtils.sanitizeSafeId(shopId, "shop"),
            date = if (FormatUtils.isISODate(date)) date else FormatUtils.todayISO(),
            description = SecurityUtils.sanitizeText(desc, 300).ifEmpty { "مشتريات" },
            amount = SecurityUtils.sanitizeNumber(amount, 0.01),
            paid = SecurityUtils.sanitizeNumber(paid, 0.0),
            receiptId = SecurityUtils.sanitizeText(receiptId, 64).ifBlank { null },
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parsePayment(jr: JsonReader): PaymentEntity? {
        var id = ""
        var shopId = ""
        var date = ""
        var amount = 0.01
        var note = ""
        var receiptId = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "shopId" -> shopId = jr.nextSafeString()
                "date" -> date = jr.nextSafeString()
                "amount" -> amount = jr.nextSafeDouble(0.01)
                "note" -> note = jr.nextSafeString()
                "receiptId" -> receiptId = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        return PaymentEntity(
            id = SecurityUtils.sanitizeSafeId(id, "pay"),
            shopId = SecurityUtils.sanitizeSafeId(shopId, "shop"),
            date = if (FormatUtils.isISODate(date)) date else FormatUtils.todayISO(),
            amount = SecurityUtils.sanitizeNumber(amount, 0.01),
            note = SecurityUtils.sanitizeText(note, 250),
            receiptId = SecurityUtils.sanitizeText(receiptId, 64).ifBlank { null },
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parseExpense(jr: JsonReader): ExpenseEntity? {
        var id = ""
        var category = ""
        var date = ""
        var desc = ""
        var amount = 0.01
        var receiptId = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "category", "cat" -> if (category.isEmpty()) category = jr.nextSafeString() else jr.skipValue()
                "date" -> date = jr.nextSafeString()
                "description", "desc" -> if (desc.isEmpty()) desc = jr.nextSafeString() else jr.skipValue()
                "amount" -> amount = jr.nextSafeDouble(0.01)
                "receiptId" -> receiptId = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        return ExpenseEntity(
            id = SecurityUtils.sanitizeSafeId(id, "exp"),
            category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
            date = if (FormatUtils.isISODate(date)) date else FormatUtils.todayISO(),
            description = SecurityUtils.sanitizeText(desc, 300).ifEmpty { "مصروف" },
            amount = SecurityUtils.sanitizeNumber(amount, 0.01),
            receiptId = SecurityUtils.sanitizeText(receiptId, 64).ifBlank { null },
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parseShoppingItem(jr: JsonReader): ShoppingItemEntity? {
        var id = ""
        var name = ""
        var qty = ""
        var estimatedPrice = 0.0
        var done = false
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "name" -> name = jr.nextSafeString()
                "qty" -> qty = jr.nextSafeString()
                "estimatedPrice" -> estimatedPrice = jr.nextSafeDouble(0.0)
                "done" -> done = jr.nextSafeBoolean(false)
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        val cleanName = SecurityUtils.sanitizeText(name, 120)
        if (cleanName.isEmpty()) return null
        return ShoppingItemEntity(
            id = SecurityUtils.sanitizeSafeId(id, "item"),
            name = cleanName,
            qty = SecurityUtils.sanitizeText(qty, 60),
            estimatedPrice = SecurityUtils.sanitizeNumber(estimatedPrice, 0.0),
            done = done,
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parseRecurringExpense(jr: JsonReader): RecurringExpenseEntity? {
        var id = ""
        var title = ""
        var category = ""
        var amount = 0.01
        var dayOfMonth = 1
        var lastPostedMonth = ""
        var isActive = true
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "title" -> title = jr.nextSafeString()
                "category" -> category = jr.nextSafeString()
                "amount" -> amount = jr.nextSafeDouble(0.01)
                "dayOfMonth" -> dayOfMonth = jr.nextSafeInt(1)
                "lastPostedMonth" -> lastPostedMonth = jr.nextSafeString()
                "isActive" -> isActive = jr.nextSafeBoolean(true)
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        val cleanTitle = SecurityUtils.sanitizeText(title, 120)
        if (cleanTitle.isEmpty()) return null
        return RecurringExpenseEntity(
            id = SecurityUtils.sanitizeSafeId(id, "rec"),
            title = cleanTitle,
            category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
            amount = SecurityUtils.sanitizeNumber(amount, 0.01),
            dayOfMonth = dayOfMonth.coerceIn(1, 31),
            lastPostedMonth = SecurityUtils.sanitizeText(lastPostedMonth, 10),
            isActive = isActive,
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parseCategoryBudget(jr: JsonReader): CategoryBudgetEntity? {
        var category = ""
        var monthlyLimit = 0.0
        var updatedAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "category" -> category = jr.nextSafeString()
                "monthlyLimit" -> monthlyLimit = jr.nextSafeDouble(0.0)
                "updatedAt" -> updatedAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        val cat = SecurityUtils.sanitizeText(category, 60)
        val limit = SecurityUtils.sanitizeNumber(monthlyLimit, 0.0)
        if (cat.isEmpty() || limit <= 0.0) return null
        return CategoryBudgetEntity(
            category = cat,
            monthlyLimit = limit,
            updatedAt = SecurityUtils.sanitizeText(updatedAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parsePersonalDebt(jr: JsonReader): PersonalDebtEntity? {
        var id = ""
        var personName = ""
        var phone = ""
        var direction = DebtDirection.OWED_BY_ME
        var category = ""
        var amount = 0.01
        var date = ""
        var dueDate = ""
        var notes = ""
        var receiptId = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "personName" -> personName = jr.nextSafeString()
                "phone" -> phone = jr.nextSafeString()
                "direction" -> direction = jr.nextSafeString()
                "category" -> category = jr.nextSafeString()
                "amount" -> amount = jr.nextSafeDouble(0.01)
                "date" -> date = jr.nextSafeString()
                "dueDate" -> dueDate = jr.nextSafeString()
                "notes" -> notes = jr.nextSafeString()
                "receiptId" -> receiptId = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        val safeDir = if (direction == DebtDirection.OWED_TO_ME) DebtDirection.OWED_TO_ME else DebtDirection.OWED_BY_ME
        return PersonalDebtEntity(
            id = SecurityUtils.sanitizeSafeId(id, "pdebt"),
            personName = SecurityUtils.sanitizeText(personName, 120).ifEmpty { "شخص" },
            phone = SecurityUtils.sanitizeText(phone, 30),
            direction = safeDir,
            category = SecurityUtils.sanitizeText(category, 60).ifEmpty { "أخرى" },
            amount = SecurityUtils.sanitizeNumber(amount, 0.01),
            date = if (FormatUtils.isISODate(date)) date else FormatUtils.todayISO(),
            dueDate = if (FormatUtils.isISODate(dueDate)) dueDate else "",
            notes = SecurityUtils.sanitizeText(notes, 300),
            receiptId = SecurityUtils.sanitizeText(receiptId, 64).ifBlank { null },
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private fun parsePersonalDebtPayment(jr: JsonReader): PersonalDebtPaymentEntity? {
        var id = ""
        var debtId = ""
        var amount = 0.01
        var date = ""
        var note = ""
        var receiptId = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "debtId" -> debtId = jr.nextSafeString()
                "amount" -> amount = jr.nextSafeDouble(0.01)
                "date" -> date = jr.nextSafeString()
                "note" -> note = jr.nextSafeString()
                "receiptId" -> receiptId = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        if (debtId.isBlank()) return null
        return PersonalDebtPaymentEntity(
            id = SecurityUtils.sanitizeSafeId(id, "pdpay"),
            debtId = SecurityUtils.sanitizeSafeId(debtId, "pdebt"),
            amount = SecurityUtils.sanitizeNumber(amount, 0.01),
            date = if (FormatUtils.isISODate(date)) date else FormatUtils.todayISO(),
            note = SecurityUtils.sanitizeText(note, 250),
            receiptId = SecurityUtils.sanitizeText(receiptId, 64).ifBlank { null },
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() }
        )
    }

    private suspend fun parseReceiptObject(
        jr: JsonReader,
        key: String,
        streamReceiptsToTemp: Boolean
    ): Pair<String, ParsedBackupReceipt>? {
        var id = ""
        var dataUrl = ""
        var fileName = ""
        var createdAt = ""

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "id" -> id = jr.nextSafeString()
                "dataUrl" -> dataUrl = jr.nextSafeString()
                "fileName" -> fileName = jr.nextSafeString()
                "createdAt" -> createdAt = jr.nextSafeString()
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        if (!SecurityUtils.isSafeBase64ImageDataUrl(dataUrl)) return null
        val rawId = SecurityUtils.sanitizeText(id.ifEmpty { key }, 64)
        if (rawId.isEmpty()) return null
        val safeId = SecurityUtils.sanitizeSafeId(rawId, "rcpt")
        val tempFile = if (streamReceiptsToTemp) {
            mediaStorage.saveBase64DataUrlToTempFile(safeId, dataUrl)
        } else null

        if (streamReceiptsToTemp && tempFile == null) return null

        return rawId to ParsedBackupReceipt(
            id = safeId,
            dataUrl = if (streamReceiptsToTemp) "" else dataUrl.trim(),
            fileName = SecurityUtils.sanitizeSafeFileName(fileName.ifEmpty { "$safeId.jpg" }, "$safeId.jpg"),
            createdAt = SecurityUtils.sanitizeText(createdAt, 40).ifEmpty { FormatUtils.nowISO() },
            tempFilePath = tempFile?.absolutePath
        )
    }

    private fun parseSettings(jr: JsonReader): AppSettings {
        var currency = "ر.ي"
        var monthlyBudget = 0.0
        var pinCode = ""
        var pinRecoveryAnswer = ""
        var lastBackupAt = ""
        var lastAutoBackupDate = ""
        var backupEmail = ""
        var autoDailyBackupEnabled = true
        var googleDriveBackupEnabled = false
        var googleDriveDeleteOldEnabled = true
        var googleDriveEmail = ""
        var lastDriveBackupAt = ""
        var lastDriveBackupDate = ""
        var themeMode = "SYSTEM"
        var colorTheme = "ROYAL_NAVY"
        var pdfColorTheme = "MATCH_APP"
        var languageCode = "ar"
        var showExtraReportDetails = false
        var showDoubleEntryBalance = true
        var startupDhikrEnabled = true
        var startupDhikrLine1 = AppSettings.DEFAULT_DHIKR_LINE1
        var startupDhikrLine2 = AppSettings.DEFAULT_DHIKR_LINE2
        var startupDhikrLine3 = AppSettings.DEFAULT_DHIKR_LINE3
        val customShopCats = mutableListOf<String>()
        val customExpCats = mutableListOf<String>()
        val hiddenSectionsList = mutableListOf<String>()
        var bottomNavSectionsList: MutableList<String>? = null

        jr.beginObject()
        while (jr.hasNext()) {
            when (jr.nextName()) {
                "currency" -> currency = jr.nextSafeString().ifEmpty { "ر.ي" }
                "monthlyBudget", "budget" -> monthlyBudget = jr.nextSafeDouble(0.0)
                "pinCode", "pin" -> if (pinCode.isEmpty()) pinCode = jr.nextSafeString() else jr.skipValue()
                "pinRecoveryAnswer" -> pinRecoveryAnswer = jr.nextSafeString()
                "lastBackupAt" -> lastBackupAt = jr.nextSafeString()
                "lastAutoBackupDate" -> lastAutoBackupDate = jr.nextSafeString()
                "backupEmail" -> backupEmail = jr.nextSafeString()
                "autoDailyBackupEnabled", "autoWeeklyBackupEnabled" ->
                    autoDailyBackupEnabled = jr.nextSafeBoolean(true)
                "googleDriveBackupEnabled" -> googleDriveBackupEnabled = jr.nextSafeBoolean(false)
                "googleDriveDeleteOldEnabled" -> googleDriveDeleteOldEnabled = jr.nextSafeBoolean(true)
                "googleDriveEmail" -> googleDriveEmail = jr.nextSafeString()
                "lastDriveBackupAt" -> lastDriveBackupAt = jr.nextSafeString()
                "lastDriveBackupDate" -> lastDriveBackupDate = jr.nextSafeString()
                "themeMode" -> themeMode = jr.nextSafeString().ifEmpty { "SYSTEM" }
                "colorTheme" -> colorTheme = jr.nextSafeString().ifEmpty { "ROYAL_NAVY" }
                "pdfColorTheme" -> pdfColorTheme = jr.nextSafeString().ifEmpty { "MATCH_APP" }
                "languageCode" -> languageCode = jr.nextSafeString().ifEmpty { "ar" }
                "showExtraReportDetails" -> showExtraReportDetails = jr.nextSafeBoolean(false)
                "showDoubleEntryBalance" -> showDoubleEntryBalance = jr.nextSafeBoolean(true)
                "startupDhikrEnabled" -> startupDhikrEnabled = jr.nextSafeBoolean(true)
                "startupDhikrLine1" -> startupDhikrLine1 = jr.nextSafeString().ifEmpty { AppSettings.DEFAULT_DHIKR_LINE1 }
                "startupDhikrLine2" -> startupDhikrLine2 = jr.nextSafeString().ifEmpty { AppSettings.DEFAULT_DHIKR_LINE2 }
                "startupDhikrLine3" -> startupDhikrLine3 = jr.nextSafeString().ifEmpty { AppSettings.DEFAULT_DHIKR_LINE3 }
                "customShopCategories" -> readStringArray(jr, customShopCats)
                "customExpenseCategories" -> readStringArray(jr, customExpCats)
                "hiddenSections" -> readStringArray(jr, hiddenSectionsList)
                "bottomNavSections" -> {
                    val list = mutableListOf<String>()
                    readStringArray(jr, list)
                    bottomNavSectionsList = list
                }
                else -> jr.skipValue()
            }
        }
        jr.endObject()

        val rawTheme = themeMode.uppercase()
        val safeTheme = if (rawTheme in setOf("SYSTEM", "LIGHT", "DARK")) rawTheme else "SYSTEM"
        val safeColorTheme = com.example.ui.theme.AppThemePalette.fromKey(colorTheme).name
        val safePdfColorTheme = com.example.ui.theme.PdfColorTheme.fromKey(pdfColorTheme).name
        val rawLang = languageCode.lowercase()
        val safeLang = if (rawLang in setOf("ar", "en", "fr")) rawLang else "ar"

        return AppSettings(
            currency = SecurityUtils.sanitizeText(currency, 12).ifEmpty { "ر.ي" },
            monthlyBudget = SecurityUtils.sanitizeNumber(monthlyBudget, 0.0),
            pinCode = SecurityUtils.sanitizeText(pinCode, 100),
            pinRecoveryAnswer = SecurityUtils.sanitizeText(pinRecoveryAnswer, 100),
            lastBackupAt = SecurityUtils.sanitizeText(lastBackupAt, 40),
            lastAutoBackupDate = SecurityUtils.sanitizeText(lastAutoBackupDate, 20),
            backupEmail = SecurityUtils.sanitizeText(backupEmail, 120),
            lockoutUntilEpochMs = 0L,
            customShopCategories = customShopCats.distinct(),
            customExpenseCategories = customExpCats.distinct(),
            themeMode = safeTheme,
            colorTheme = safeColorTheme,
            pdfColorTheme = safePdfColorTheme,
            autoDailyBackupEnabled = autoDailyBackupEnabled,
            googleDriveBackupEnabled = googleDriveBackupEnabled,
            googleDriveDeleteOldEnabled = googleDriveDeleteOldEnabled,
            googleDriveEmail = SecurityUtils.sanitizeText(googleDriveEmail, 120),
            lastDriveBackupAt = SecurityUtils.sanitizeText(lastDriveBackupAt, 40),
            lastDriveBackupDate = SecurityUtils.sanitizeText(lastDriveBackupDate, 20),
            languageCode = safeLang,
            showExtraReportDetails = showExtraReportDetails,
            showDoubleEntryBalance = showDoubleEntryBalance,
            hiddenSections = hiddenSectionsList.toSet(),
            bottomNavSections = AppSettings.sanitizeBottomNavSections(bottomNavSectionsList),
            startupDhikrEnabled = startupDhikrEnabled,
            startupDhikrLine1 = SecurityUtils.sanitizeText(startupDhikrLine1, 140).ifEmpty { AppSettings.DEFAULT_DHIKR_LINE1 },
            startupDhikrLine2 = SecurityUtils.sanitizeText(startupDhikrLine2, 140).ifEmpty { AppSettings.DEFAULT_DHIKR_LINE2 },
            startupDhikrLine3 = SecurityUtils.sanitizeText(startupDhikrLine3, 140).ifEmpty { AppSettings.DEFAULT_DHIKR_LINE3 }
        )
    }

    private fun readStringArray(jr: JsonReader, target: MutableList<String>) {
        if (jr.peek() != JsonToken.BEGIN_ARRAY) {
            jr.skipValue()
            return
        }
        jr.beginArray()
        while (jr.hasNext()) {
            val s = SecurityUtils.sanitizeText(jr.nextSafeString(), 60)
            if (s.isNotEmpty()) target.add(s)
        }
        jr.endArray()
    }

    private fun JsonReader.nextSafeString(): String {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                ""
            }
            JsonToken.STRING, JsonToken.NUMBER -> nextString()
            JsonToken.BOOLEAN -> nextBoolean().toString()
            else -> {
                skipValue()
                ""
            }
        }
    }

    private fun JsonReader.nextSafeDouble(default: Double): Double {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                default
            }
            JsonToken.NUMBER -> nextDouble()
            JsonToken.STRING -> nextString().toDoubleOrNull() ?: default
            else -> {
                skipValue()
                default
            }
        }
    }

    private fun JsonReader.nextSafeInt(default: Int): Int {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                default
            }
            JsonToken.NUMBER -> runCatching { nextInt() }.getOrElse { nextDouble().toInt() }
            JsonToken.STRING -> nextString().toDoubleOrNull()?.toInt() ?: default
            else -> {
                skipValue()
                default
            }
        }
    }

    private fun JsonReader.nextSafeBoolean(default: Boolean): Boolean {
        return when (peek()) {
            JsonToken.NULL -> {
                nextNull()
                default
            }
            JsonToken.BOOLEAN -> nextBoolean()
            JsonToken.STRING -> nextString().toBooleanStrictOrNull() ?: default
            JsonToken.NUMBER -> nextInt() != 0
            else -> {
                skipValue()
                default
            }
        }
    }
}
