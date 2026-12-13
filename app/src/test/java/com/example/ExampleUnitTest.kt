package com.example

import com.example.data.local.AppSettings
import com.example.data.local.DebtDirection
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PersonalDebtEntity
import com.example.data.local.PersonalDebtPaymentEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.ShopEntity
import com.example.data.local.ShoppingItemEntity
import com.example.data.util.AppLanguage
import com.example.data.util.ArabicStrings
import com.example.data.util.BackupCrypto
import com.example.data.util.BackupEngine
import com.example.data.util.ContactPickerUtils
import com.example.data.util.DateFilterPreset
import com.example.data.util.DoubleEntryEngine
import com.example.data.util.DriveBackupFile
import com.example.data.util.EnglishStrings
import com.example.data.util.FormatUtils
import com.example.data.util.FrenchStrings
import com.example.data.util.GoogleDriveBackupClient
import com.example.data.util.LedgerAccount
import com.example.data.util.SecurityUtils
import com.example.data.util.StatementShareUtils
import com.example.data.util.aboutContentFor
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.PdfColorTheme
import com.example.worker.HesabReminderWorker
import java.util.Calendar
import com.example.ui.PersonalDebtSummary
import com.example.ui.ReportCalculation
import com.example.ui.ReportRow
import com.example.ui.ReportType
import com.example.ui.ShopBalance
import com.example.ui.ShopReportBreakdown
import com.example.ui.ShopStatement
import com.example.ui.StatementRow
import com.example.ui.components.PdfZoomConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {
    @Test
    fun pinHashingAndVerificationWorks() {
        val hash = SecurityUtils.hashSecret("1234", "pin")
        assertTrue(SecurityUtils.isHashed(hash))
        val (valid, migrate) = SecurityUtils.verifySecret("1234", hash, "pin")
        assertTrue(valid)
        assertFalse(migrate)
        val (wrong, _) = SecurityUtils.verifySecret("9999", hash, "pin")
        assertFalse(wrong)
    }

    @Test
    fun csvFormulaInjectionIsEscaped() {
        assertEquals("'=cmd()", FormatUtils.csvCell("=cmd()"))
        assertEquals("'+123", FormatUtils.csvCell("+123"))
        assertEquals("\"hello, world\"", FormatUtils.csvCell("hello, world"))
    }

    @Test
    fun moneyFormattingAndLocalizedParsingWork() {
        assertEquals("1,500 ر.ي", FormatUtils.money(1500.0, "ر.ي"))
        assertEquals("12.50 ر.س", FormatUtils.money(12.5, "ر.س"))
        assertEquals(1500.5, FormatUtils.parseLocalizedNumber("١٥٠٠٫٥")!!, 0.001)
        assertEquals(250.25, FormatUtils.parseLocalizedNumber("250,25")!!, 0.001)
    }

    @Test
    fun pathTraversalAndUnsafeIdsAreBlocked() {
        val safeId = SecurityUtils.sanitizeSafeId("../../etc/passwd", "rcpt")
        assertFalse(safeId.contains("/"))
        assertFalse(safeId.contains(".."))

        val baseDir = File(System.getProperty("java.io.tmpdir"), "hesab_test_base").apply { mkdirs() }
        val resolved = SecurityUtils.resolveConfinedFile(baseDir, "../../evil.json")
        assertTrue(resolved.canonicalPath.startsWith(baseDir.canonicalPath + File.separator))
        assertFalse(SecurityUtils.isPathInsideDir(baseDir, File(baseDir, "../outside.json").absolutePath))
    }

    @Test
    fun phoneNormalizationHandlesBidiAndArabicDigits() {
        val raw = "\u202A+٩٦٧ ٧٧١-٢٣٤\t٥٦٧\u202C"
        assertEquals("+967 771-234 567", ContactPickerUtils.normalizePhoneNumber(raw))
        assertEquals("771234567", ContactPickerUtils.normalizePhoneNumber("٧٧١٢٣٤٥٦٧"))
        assertEquals("", ContactPickerUtils.normalizePhoneNumber("   \u200E "))
    }

    @Test
    fun statementAndShopShareTextIncludesBalancesAndRows() {
        val shop = ShopEntity(
            id = "shop_1",
            name = "بقالة الأمل",
            category = "بقالة",
            phone = "777000111",
            openingBalance = 1000.0,
            dueDate = "2026-12-10",
            createdAt = "2026-12-01T10:00:00Z"
        )
        val balance = ShopBalance(shop, totalPurchases = 500.0, totalPaidAtPurchase = 0.0, totalPayments = 200.0, balance = 1300.0)
        val purchases = listOf(PurchaseEntity("p1", "shop_1", "2026-12-02", "أرز وسكر", 500.0, 0.0, null, "2026-12-02T10:00:00Z"))
        val payments = listOf(PaymentEntity("py1", "shop_1", "2026-12-03", 200.0, "دفعة", null, "2026-12-03T10:00:00Z"))

        val shopText = StatementShareUtils.buildShopSummaryText(balance, "ر.ي", purchases, payments)
        assertTrue(shopText.contains("بقالة الأمل"))
        assertTrue(shopText.contains("1,300 ر.ي"))
        assertTrue(shopText.contains("أرز وسكر"))

        val report = ReportCalculation(
            from = "2026-12-01",
            to = "2026-12-03",
            totalPurchases = 500.0,
            totalPayments = 200.0,
            totalExpenses = 0.0,
            netDebtChange = 300.0,
            rows = emptyList(),
            expenseBreakdown = emptyList(),
            statement = ShopStatement(
                shopBalance = balance,
                openingForPeriod = 1000.0,
                rows = listOf(StatementRow("2026-12-02", "فاتورة: أرز وسكر", 500.0, 0.0, 1500.0, null))
            )
        )
        val stmtText = StatementShareUtils.buildStatementText(report, "ر.ي")
        assertTrue(stmtText.contains("كشف: بقالة الأمل"))
        assertTrue(stmtText.contains("1,500 ر.ي"))
    }

    @Test
    fun backupCryptoRejectsShortPasswordsAndRoundTripsAesGcm() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupCrypto.encryptBackup("{}", "123")
        }

        val secretJson = """{"app":"دفتر حسابي","balance":1500.5}""".toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encryptPayload(secretJson, "mySecret2026")
        val decrypted = BackupCrypto.decryptPayload(encrypted, "mySecret2026")
        assertEquals(String(secretJson, Charsets.UTF_8), String(decrypted, Charsets.UTF_8))

        assertThrows(IllegalArgumentException::class.java) {
            BackupCrypto.decryptPayload(encrypted, "wrongPass")
        }

        val tampered = encrypted.copy(
            ciphertext = encrypted.ciphertext.clone().apply { this[0] = (this[0].toInt() xor 0xFF).toByte() }
        )
        assertThrows(IllegalArgumentException::class.java) {
            BackupCrypto.decryptPayload(tampered, "mySecret2026")
        }
    }

    @Test
    fun printableReportIncludesDeveloperContactsTypeTitleAndEscapesHtml() {
        val rep = ReportCalculation(
            reportType = ReportType.PURCHASES,
            from = "2026-12-01",
            to = "2026-12-03",
            selectedShopName = "<script>alert(1)</script> بقالة النور",
            totalPurchases = 1200.0,
            totalPaidAtPurchase = 400.0,
            totalCreditFromPurchases = 800.0,
            totalPayments = 0.0,
            totalExpenses = 0.0,
            netDebtChange = 800.0,
            purchaseCount = 1,
            rows = listOf(
                ReportRow(
                    date = "2026-12-02",
                    createdAt = "2026-12-02T10:00:00Z",
                    type = "مشتريات",
                    label = "فاتورة بقالة النور",
                    detail = "نقد: 400 · آجل: 800",
                    amount = 1200.0,
                    receiptId = null
                )
            ),
            expenseBreakdown = emptyList(),
            shopBreakdown = listOf(
                ShopReportBreakdown("بقالة النور", count = 1, total = 1200.0, paid = 400.0, credit = 800.0, percent = 100)
            ),
            statement = null,
            totalRowsCount = 1
        )

        val html = StatementShareUtils.buildPrintableReportHtml(rep, "ر.ي")
        assertTrue(html.contains("تقرير المشتريات التفصيلي"))
        assertTrue(html.contains("BM-SOFT"))
        assertTrue(html.contains("bm.2026.soft@gmail.com"))
        assertTrue(html.contains("+967717806060"))
        assertTrue(html.contains("@BM_2026_SOFT"))
        assertFalse(html.contains("<script>alert(1)</script>"))
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"))
        assertFalse(html.contains(ArabicStrings.shopBreakdownPurchases))
        assertFalse(html.contains(ArabicStrings.reportDetailsTitle))

        val expText = StatementShareUtils.buildStatementText(
            rep.copy(reportType = ReportType.EXPENSES, totalExpenses = 350.0, expenseCount = 2),
            "ر.ي"
        )
        assertTrue(expText.contains("تقرير المصروفات النقدية"))
        assertTrue(expText.contains("BM-SOFT"))
        assertFalse(expText.contains(ArabicStrings.reportDetailsTitle))
    }

    @Test
    fun whatsappPhoneSanitizerAndUrlBuilderWork() {
        assertEquals("967717806060", FormatUtils.sanitizePhoneForWhatsApp("+967 717-806-060"))
        assertEquals("967771234567", FormatUtils.sanitizePhoneForWhatsApp("00٩٦٧ ٧٧١٢٣٤٥٦٧"))
        assertEquals("", FormatUtils.sanitizePhoneForWhatsApp("12345"))
        assertEquals("", FormatUtils.sanitizePhoneForWhatsApp("   "))

        val url = FormatUtils.buildWhatsAppUrl("+967 771 234 567", "Hello Shop")
        assertTrue(url!!.startsWith("https://wa.me/967771234567?text="))
        assertTrue(url.contains("Hello%20Shop"))
        assertNull(FormatUtils.buildWhatsAppUrl("123", "Hello"))
    }

    @Test
    fun multiLanguagePrintableReportsUseCorrectDirectionAndLabels() {
        val rep = ReportCalculation(
            reportType = ReportType.PAYMENTS,
            from = "2026-12-01",
            to = "2026-12-03",
            totalPurchases = 0.0,
            totalPayments = 500.0,
            totalExpenses = 0.0,
            netDebtChange = -500.0,
            paymentCount = 1,
            rows = emptyList(),
            expenseBreakdown = emptyList(),
            statement = null
        )

        val enHtml = StatementShareUtils.buildPrintableReportHtml(rep, "USD", EnglishStrings)
        assertTrue(enHtml.contains("<html lang=\"en\" dir=\"ltr\">"))
        assertTrue(enHtml.contains(EnglishStrings.reportTitle(ReportType.PAYMENTS)))
        assertTrue(enHtml.contains("BM-SOFT"))

        val frHtml = StatementShareUtils.buildPrintableReportHtml(rep, "EUR", FrenchStrings)
        assertTrue(frHtml.contains("<html lang=\"fr\" dir=\"ltr\">"))
        assertTrue(frHtml.contains(FrenchStrings.reportTitle(ReportType.PAYMENTS)))
        assertTrue(frHtml.contains("BM-SOFT"))
    }

    @Test
    fun shoppingListShareTextFormatsPendingItemsAndTotalEstimate() {
        val items = listOf(
            ShoppingItemEntity("i1", "حليب", "2 لتر", 800.0, done = false, createdAt = "2026-12-01"),
            ShoppingItemEntity("i2", "خبز", "1 كيس", 300.0, done = true, createdAt = "2026-12-01")
        )
        val text = StatementShareUtils.buildShoppingListText(items, "ر.ي", EnglishStrings)
        assertTrue(text.contains("حليب"))
        assertTrue(text.contains("2 لتر"))
        assertTrue(text.contains("800 ر.ي"))
        assertFalse(text.contains("خبز"))
        assertTrue(text.contains("BM-SOFT"))
    }

    @Test
    fun largePayloadEncryptionRoundTripsAndDetectsEncryptedHeaderOnDisk() {
        val tempDir = File(System.getProperty("java.io.tmpdir"), "hesab_stream_crypto_test").apply { mkdirs() }
        val plainFile = File(tempDir, "plain_large.json")
        val encHeaderFile = File(tempDir, "encrypted_header.enc.json")
        try {
            val largePayload = buildString(180_000) {
                append("{\"items\":[")
                repeat(2500) { idx ->
                    if (idx > 0) append(',')
                    append("{\"id\":\"pur_$idx\",\"desc\":\"صنف تجربة $idx\",\"amt\":${idx * 12.5}}")
                }
                append("]}")
            }
            plainFile.writeText(largePayload, Charsets.UTF_8)
            assertFalse(BackupCrypto.isEncryptedFile(plainFile))

            encHeaderFile.writeText("{\"hesabEncryptedBackup\":true,\"version\":1}", Charsets.UTF_8)
            assertTrue(BackupCrypto.isEncryptedFile(encHeaderFile))

            val encrypted = BackupCrypto.encryptPayload(largePayload.toByteArray(Charsets.UTF_8), "StrongPass2026")
            val decrypted = BackupCrypto.decryptPayload(encrypted, "StrongPass2026")
            assertEquals(largePayload, String(decrypted, Charsets.UTF_8))

            assertThrows(IllegalArgumentException::class.java) {
                BackupCrypto.decryptPayload(encrypted, "WrongPass2026")
            }
        } finally {
            plainFile.delete()
            encHeaderFile.delete()
        }
    }

    @Test
    fun paginatedReportUsesFullSqlAggregatesForKpisAndText() {
        val pagedSubset = listOf(
            ReportRow("2026-12-03", "2026-12-03T10:00:00Z", "تسديد", "بقالة الخير", "دفعة", 250.0, null)
        )
        val rep = ReportCalculation(
            reportType = ReportType.PAYMENTS,
            from = "2026-01-01",
            to = "2026-12-31",
            totalPurchases = 0.0,
            totalPayments = 50_000.0,
            totalExpenses = 0.0,
            netDebtChange = -50_000.0,
            paymentCount = 1200,
            rows = pagedSubset,
            expenseBreakdown = emptyList(),
            statement = null,
            totalRowsCount = 1200,
            maxPaymentAmount = 9500.0
        )

        val html = StatementShareUtils.buildPrintableReportHtml(rep, "ر.ي", EnglishStrings)
        assertTrue(html.contains("9,500"))
        assertTrue(html.contains("1200"))

        val text = StatementShareUtils.buildStatementText(rep, "ر.ي", EnglishStrings)
        assertTrue(text.contains("9,500"))
    }

    @Test
    fun brandingAndAboutContentAreCompleteAcrossAllLanguages() {
        assertEquals("دفتر حسابي", ArabicStrings.appName)
        assertEquals("Daftar Hesabi", EnglishStrings.appName)
        assertEquals("Daftar Hesabi", FrenchStrings.appName)

        AppLanguage.entries.forEach { lang ->
            val content = aboutContentFor(lang)
            assertTrue(content.brandTitle.isNotBlank())
            assertTrue(content.sloganText.isNotBlank())
            assertTrue(content.visionBody.isNotBlank())
            assertTrue(content.missionBody.isNotBlank())
            assertEquals(3, content.pillars.size)
            assertEquals(5, content.privacyItems.size)
            assertEquals(3, content.disclaimerItems.size)
            assertEquals(8, content.guideSteps.size)
        }
    }

    @Test
    fun phoneDateAndRangeFormattingHandleEmptyAndIsoDates() {
        assertEquals("—", FormatUtils.formatPhoneDate("", null, "ar", "—"))
        assertEquals("2026/12/04", FormatUtils.formatPhoneDate("2026-12-04", null, "ar"))
        assertEquals("Dec 4, 2026", FormatUtils.formatPhoneDate("2026-12-04", null, "en"))
        assertEquals("04/12/2026", FormatUtils.formatPhoneDate("2026-12-04", null, "fr"))

        val rangeAr = FormatUtils.formatPhoneDateRange(
            from = "2026-12-01",
            to = "",
            context = null,
            startWord = "البداية",
            nowWord = "الآن",
            toWord = "إلى",
            langCode = "ar"
        )
        assertEquals("2026/12/01 إلى الآن", rangeAr)
    }

    @Test
    fun specializedReportsExcludeExecutiveSummaryIncludeBottomBalanceAndBmSoftTrademark() {
        assertEquals("عليك دين", ArabicStrings.statusDebtOwed)
        assertTrue(ArabicStrings.devFooterLine.contains("BM-SOFT®"))
        assertTrue(EnglishStrings.devFooterLine.contains("BM-SOFT®"))
        assertTrue(FrenchStrings.devFooterLine.contains("BM-SOFT®"))

        ReportType.entries.forEach { type ->
            val rep = ReportCalculation(
                reportType = type,
                from = "2026-12-01",
                to = "2026-12-04",
                totalPurchases = 1000.0,
                totalPaidAtPurchase = 400.0,
                totalCreditFromPurchases = 600.0,
                totalPayments = 350.0,
                totalExpenses = 200.0,
                netDebtChange = 250.0,
                currentLedgerBalance = 1250.0,
                purchaseCount = 2,
                paymentCount = 1,
                expenseCount = 3,
                rows = emptyList(),
                expenseBreakdown = emptyList(),
                statement = null
            )
            // Executive summary prose still exists for AnalyticsScreen
            val summaryAr = StatementShareUtils.buildPlainSummary(rep, "ر.ي", ArabicStrings)
            assertTrue(summaryAr.isNotBlank())

            // Reports HTML must NOT include Executive Summary, MUST include BM-SOFT® (with small superscript ®) & Bottom Total Balance
            val htmlAr = StatementShareUtils.buildPrintableReportHtml(rep, "ر.ي", ArabicStrings)
            assertFalse(htmlAr.contains(ArabicStrings.reportSummaryBoxTitle))
            assertTrue(htmlAr.contains(ArabicStrings.totalBalanceBottomLabel))
            assertTrue(htmlAr.contains("BM-SOFT<sup"))
            assertTrue(htmlAr.contains("®</sup>"))

            val htmlEn = StatementShareUtils.buildPrintableReportHtml(rep, "USD", EnglishStrings)
            assertFalse(htmlEn.contains(EnglishStrings.reportSummaryBoxTitle))
            assertTrue(htmlEn.contains(EnglishStrings.totalBalanceBottomLabel))
            assertTrue(htmlEn.contains("BM-SOFT<sup"))
            assertTrue(htmlEn.contains("®</sup>"))

            val expectedTableTitle = when (type) {
                ReportType.PURCHASES -> EnglishStrings.purchasesReportTableTitle
                ReportType.PAYMENTS -> EnglishStrings.paymentsReportTableTitle
                ReportType.EXPENSES -> EnglishStrings.expensesReportTableTitle
                ReportType.PERSONAL_DEBTS -> EnglishStrings.personalDebtsReportTableTitle
                ReportType.ALL -> EnglishStrings.allOpsReportTableTitle
            }
            assertTrue(htmlEn.contains(expectedTableTitle))

            val sharedTextAr = StatementShareUtils.buildStatementText(rep, "ر.ي", ArabicStrings)
            assertTrue(sharedTextAr.contains(ArabicStrings.totalBalanceBottomLabel))
            assertTrue(sharedTextAr.contains("BM-SOFT®"))
        }
    }

    @Test
    fun dailyBackupPruningAndEndOfDaySchedulingWorkCorrectly() {
        val tempDir = File(System.getProperty("java.io.tmpdir"), "hesab_prune_test_${System.nanoTime()}").apply {
            mkdirs()
        }
        try {
            val old1 = File(tempDir, "hesab-albayt-2026-12-01.json").apply { writeText("{}") }
            val old2 = File(tempDir, "hesab-albayt-2026-12-02.enc.json").apply { writeText("{}") }
            val latest = File(tempDir, "hesab-albayt-daily-2026-12-06_23-30.json").apply { writeText("{\"ok\":true}") }

            val deleted = BackupEngine.pruneOlderBackupFiles(tempDir, latest)
            assertEquals(2, deleted)
            assertFalse(old1.exists())
            assertFalse(old2.exists())
            assertTrue(latest.exists())
        } finally {
            tempDir.deleteRecursively()
        }

        // Before 23:30 (e.g. 20:00) -> 3.5 hours delay same day
        val beforeTarget = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 6, 20, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val delayBefore = HesabReminderWorker.computeMillisUntilEndOfDay(beforeTarget, 23, 30)
        assertEquals(3 * 60 * 60_000L + 30 * 60_000L, delayBefore)

        // After 23:30 (e.g. 23:45) -> wraps to next day at 23:30 (23h 45m)
        val afterTarget = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 6, 23, 45, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val delayAfter = HesabReminderWorker.computeMillisUntilEndOfDay(afterTarget, 23, 30)
        assertEquals(23 * 60 * 60_000L + 45 * 60_000L, delayAfter)

        // AppSettings offline backup defaults & multilingual backup strings
        val settings = AppSettings()
        assertTrue(settings.autoDailyBackupEnabled)
        assertEquals("", settings.backupEmail)
        assertEquals("", settings.lastAutoBackupDate)

        assertTrue(ArabicStrings.emailBackupTitle.isNotBlank())
        assertTrue(EnglishStrings.emailBackupTitle.isNotBlank())
        assertTrue(FrenchStrings.emailBackupTitle.isNotBlank())
    }

    @Test
    fun personalDebtSummaryVouchersAndStartupDhikrDefaultsWork() {
        val debt = PersonalDebtEntity(
            id = "debt_1",
            personName = "أحمد صالح",
            phone = "777123456",
            direction = DebtDirection.OWED_TO_ME,
            category = "قرض شخصي",
            amount = 5000.0,
            date = "2026-12-01",
            dueDate = "2026-12-30",
            notes = "بضمان سند خطي",
            receiptId = "rcpt_1",
            createdAt = "2026-12-01T09:00:00Z"
        )
        val p1 = PersonalDebtPaymentEntity(
            id = "p_1",
            debtId = "debt_1",
            amount = 2000.0,
            date = "2026-12-05",
            note = "دفعة أولى",
            receiptId = "rcpt_2",
            createdAt = "2026-12-05T12:00:00Z"
        )
        val summary = PersonalDebtSummary(
            debt = debt,
            payments = listOf(p1),
            totalSettled = 2000.0,
            remaining = 3000.0
        )
        assertEquals(3000.0, summary.remaining, 0.001)

        val receiptVoucher = StatementShareUtils.DebtVoucherPayload(
            voucherNo = "V-001",
            kind = StatementShareUtils.DebtVoucherKind.RECEIPT,
            direction = DebtDirection.OWED_TO_ME,
            personName = debt.personName,
            phone = debt.phone,
            category = debt.category,
            voucherDate = p1.date,
            voucherAmount = p1.amount,
            originalDebtAmount = debt.amount,
            totalSettledBeforeOrWithVoucher = 2000.0,
            remainingBalance = 3000.0,
            note = p1.note,
            hasAttachedDocument = true
        )
        val voucherText = StatementShareUtils.buildDebtVoucherText(receiptVoucher, "ر.ي", ArabicStrings)
        assertTrue(voucherText.contains(ArabicStrings.voucherReceiptTitle))
        assertTrue(voucherText.contains("أحمد صالح"))
        assertTrue(voucherText.contains("2,000 ر.ي"))
        assertTrue(voucherText.contains("3,000 ر.ي"))
        assertTrue(voucherText.contains("BM-SOFT®"))

        val voucherHtml = StatementShareUtils.buildDebtVoucherHtml(receiptVoucher, "ر.ي", ArabicStrings)
        assertTrue(voucherHtml.contains("BM-SOFT<sup"))
        assertTrue(voucherHtml.contains(ArabicStrings.voucherDocAttachedNote))

        // Startup Dhikr defaults & hidden sections match user's exact specification
        val defaults = AppSettings()
        assertTrue(defaults.startupDhikrEnabled)
        assertEquals("بسم الله نبدأ، وعلى الله نتوكل", defaults.startupDhikrLine1)
        assertEquals("مرحباً بك في دفتر حسابي — حساباتك واضحة، وحقوقك محفوظة بلمسة واحدة.", defaults.startupDhikrLine2)
        assertEquals("صلِّ على النبي ﷺ واذكر الله", defaults.startupDhikrLine3)
        assertEquals("بدء استخدام البرنامج", ArabicStrings.startUsingAppBtn)
        assertTrue(EnglishStrings.startUsingAppBtn.isNotBlank())
        assertTrue(FrenchStrings.startUsingAppBtn.isNotBlank())
        assertTrue(defaults.hiddenSections.isEmpty())

        // Person Debt Account Statement Text & HTML formatting with settlement movements
        val accountPayload = StatementShareUtils.PersonDebtStatementPayload(
            personName = "أحمد صالح",
            phone = "777123456",
            totalOwedByMeRemaining = 0.0,
            totalOwedToMeRemaining = 3000.0,
            totalOriginalAmount = 5000.0,
            totalSettledAmount = 2000.0,
            netBalanceSigned = 3000.0,
            rows = listOf(
                StatementShareUtils.PersonDebtStatementRow(
                    date = debt.date,
                    kindLabel = ArabicStrings.debtOwedToMe,
                    detail = debt.category,
                    originalAmount = 5000.0,
                    settledAmount = 2000.0,
                    remainingAmount = 3000.0,
                    direction = DebtDirection.OWED_TO_ME,
                    settlements = listOf(
                        StatementShareUtils.DebtMovementDetail(
                            date = p1.date,
                            movementTypeLabel = ArabicStrings.debtMovementReceiveLabel,
                            amount = p1.amount,
                            note = p1.note,
                            hasDocument = true,
                            isReceipt = true
                        )
                    )
                )
            )
        )
        val accountText = StatementShareUtils.buildPersonDebtStatementText(accountPayload, "ر.ي", ArabicStrings)
        assertTrue(accountText.contains(ArabicStrings.personAccountReportTitle))
        assertTrue(accountText.contains("أحمد صالح"))
        assertTrue(accountText.contains("3,000 ر.ي"))
        assertTrue(accountText.contains(ArabicStrings.debtMovementReceiveLabel))
        assertTrue(accountText.contains("2,000 ر.ي"))
        assertTrue(accountText.contains("دفعة أولى"))
        assertTrue(accountText.contains("BM-SOFT®"))

        val accountHtml = StatementShareUtils.buildPersonDebtStatementHtml(accountPayload, "ر.ي", ArabicStrings)
        assertTrue(accountHtml.contains("BM-SOFT<sup"))
        assertTrue(accountHtml.contains("أحمد صالح"))
        assertTrue(accountHtml.contains(ArabicStrings.debtMovementsSectionLabel))
        assertTrue(accountHtml.contains(ArabicStrings.debtMovementReceiveLabel))
        assertTrue(accountHtml.contains("2,000 ر.ي"))
        assertTrue(accountHtml.contains("دفعة أولى"))

        // Total Personal Debts Report Text & HTML formatting with pay & receive movements
        val totalDebtReport = ReportCalculation(
            reportType = ReportType.PERSONAL_DEBTS,
            from = "2026-12-01",
            to = "2026-12-10",
            totalPurchases = 0.0,
            totalPayments = 0.0,
            totalExpenses = 0.0,
            netDebtChange = 0.0,
            personalOwedByMeTotal = 4000.0,
            personalOwedByMePaid = 1500.0,
            personalOwedByMeRemaining = 2500.0,
            personalOwedToMeTotal = 5000.0,
            personalOwedToMeCollected = 2000.0,
            personalOwedToMeRemaining = 3000.0,
            personalDebtsCount = 2,
            rows = listOf(
                ReportRow(
                    date = "2026-12-01",
                    createdAt = "2026-12-01T09:00:00Z",
                    type = ArabicStrings.debtOwedToMe,
                    label = "أحمد صالح",
                    detail = "قرض شخصي",
                    amount = 5000.0,
                    receiptId = null,
                    paidAmount = 2000.0,
                    creditAmount = 3000.0,
                    isPositive = true,
                    movements = listOf(
                        StatementShareUtils.DebtMovementDetail(
                            date = "2026-12-05",
                            movementTypeLabel = ArabicStrings.debtMovementReceiveLabel,
                            amount = 2000.0,
                            note = "تحصيل نقدي",
                            hasDocument = false,
                            isReceipt = true
                        )
                    )
                ),
                ReportRow(
                    date = "2026-12-02",
                    createdAt = "2026-12-02T10:00:00Z",
                    type = ArabicStrings.debtOwedByMe,
                    label = "سعيد محمد",
                    detail = "سلفة",
                    amount = 4000.0,
                    receiptId = null,
                    paidAmount = 1500.0,
                    creditAmount = 2500.0,
                    isPositive = false,
                    movements = listOf(
                        StatementShareUtils.DebtMovementDetail(
                            date = "2026-12-06",
                            movementTypeLabel = ArabicStrings.debtMovementPayLabel,
                            amount = 1500.0,
                            note = "سداد حوالة",
                            hasDocument = true,
                            isReceipt = false
                        )
                    )
                )
            ),
            expenseBreakdown = emptyList(),
            statement = null,
            totalRowsCount = 2
        )
        val totalDebtText = StatementShareUtils.buildStatementText(totalDebtReport, "ر.ي", ArabicStrings)
        assertTrue(totalDebtText.contains(ArabicStrings.debtMovementReceiveLabel))
        assertTrue(totalDebtText.contains(ArabicStrings.debtMovementPayLabel))
        assertTrue(totalDebtText.contains("تحصيل نقدي"))
        assertTrue(totalDebtText.contains("سداد حوالة"))

        val totalDebtHtml = StatementShareUtils.buildPrintableReportHtml(totalDebtReport, "ر.ي", ArabicStrings)
        assertTrue(totalDebtHtml.contains(ArabicStrings.debtMovementsSectionLabel))
        assertTrue(totalDebtHtml.contains(ArabicStrings.debtMovementReceiveLabel))
        assertTrue(totalDebtHtml.contains(ArabicStrings.debtMovementPayLabel))
        assertTrue(totalDebtHtml.contains("تحصيل نقدي"))
        assertTrue(totalDebtHtml.contains("سداد حوالة"))
        assertTrue(totalDebtHtml.contains("1,500 ر.ي"))
    }

    @Test
    fun reportsShowSingleUnifiedNetBalanceWithRedOwedAndGreenCreditColors() {
        assertEquals("صافي الرصيد", ArabicStrings.totalBalanceBottomLabel)
        assertEquals("عليك دين", ArabicStrings.statusDebtOwed)
        assertEquals("رصيد لك", ArabicStrings.statusCreditYours)

        val owedReport = ReportCalculation(
            reportType = ReportType.PERSONAL_DEBTS,
            from = "2026-12-01",
            to = "2026-12-10",
            totalPurchases = 0.0,
            totalPayments = 0.0,
            totalExpenses = 0.0,
            netDebtChange = 0.0,
            currentLedgerBalance = 2500.0,
            personalOwedByMeTotal = 4000.0,
            personalOwedByMePaid = 1500.0,
            personalOwedByMeRemaining = 2500.0,
            rows = emptyList(),
            expenseBreakdown = emptyList(),
            statement = null
        )
        val owedHtml = StatementShareUtils.buildPrintableReportHtml(owedReport, "ر.ي", ArabicStrings)
        assertFalse(owedHtml.contains("class=\"total-row\""))
        assertTrue(owedHtml.contains("صافي الرصيد"))
        assertTrue(owedHtml.contains("عليك دين"))
        assertTrue(owedHtml.contains("#f87171"))
        val owedText = StatementShareUtils.buildStatementText(owedReport, "ر.ي", ArabicStrings)
        assertTrue(owedText.contains("صافي الرصيد: 2,500 ر.ي (عليك دين)"))

        val creditReport = owedReport.copy(
            currentLedgerBalance = -3000.0,
            personalOwedByMeRemaining = 0.0,
            personalOwedToMeTotal = 5000.0,
            personalOwedToMeCollected = 2000.0,
            personalOwedToMeRemaining = 3000.0
        )
        val creditHtml = StatementShareUtils.buildPrintableReportHtml(creditReport, "ر.ي", ArabicStrings)
        assertFalse(creditHtml.contains("class=\"total-row\""))
        assertTrue(creditHtml.contains("صافي الرصيد"))
        assertTrue(creditHtml.contains("رصيد لك"))
        assertTrue(creditHtml.contains("#4ade80"))
        val creditText = StatementShareUtils.buildStatementText(creditReport, "ر.ي", ArabicStrings)
        assertTrue(creditText.contains("صافي الرصيد: 3,000 ر.ي (رصيد لك)"))

        val shop = ShopEntity("s1", "محل السلام", "عام", "", 0.0, "", "2026-12-01")
        val shopBal = ShopBalance(shop, 0.0, 0.0, 500.0, -500.0)
        val stmtReport = ReportCalculation(
            reportType = ReportType.ALL,
            from = "2026-12-01",
            to = "2026-12-10",
            totalPurchases = 0.0,
            totalPayments = 500.0,
            totalExpenses = 0.0,
            netDebtChange = -500.0,
            currentLedgerBalance = -500.0,
            rows = emptyList(),
            expenseBreakdown = emptyList(),
            statement = ShopStatement(
                shopBalance = shopBal,
                openingForPeriod = 0.0,
                rows = listOf(StatementRow("2026-12-02", "دفعة", 0.0, 500.0, -500.0, null))
            )
        )
        val stmtHtml = StatementShareUtils.buildPrintableReportHtml(stmtReport, "ر.ي", ArabicStrings)
        assertFalse(stmtHtml.contains("class=\"total-row\""))
        assertTrue(stmtHtml.contains("صافي الرصيد"))
        assertTrue(stmtHtml.contains("رصيد لك"))
        assertTrue(stmtHtml.contains("#4ade80"))
    }

    @Test
    fun pdfPreviewZoomConfigAndLocalizationWork() {
        var zoom = PdfZoomConfig.DEFAULT_ZOOM
        assertEquals(1.0f, zoom, 0.001f)

        zoom = PdfZoomConfig.zoomIn(zoom)
        assertEquals(1.25f, zoom, 0.001f)
        zoom = PdfZoomConfig.zoomIn(zoom)
        assertEquals(1.5f, zoom, 0.001f)

        // Repeated zoom-in respects MAX_ZOOM ceiling
        repeat(15) { zoom = PdfZoomConfig.zoomIn(zoom) }
        assertEquals(PdfZoomConfig.MAX_ZOOM, zoom, 0.001f)

        // Zoom-out steps down cleanly and respects MIN_ZOOM floor
        zoom = PdfZoomConfig.zoomOut(1.0f)
        assertEquals(0.75f, zoom, 0.001f)
        repeat(10) { zoom = PdfZoomConfig.zoomOut(zoom) }
        assertEquals(PdfZoomConfig.MIN_ZOOM, zoom, 0.001f)

        assertEquals(PdfZoomConfig.MIN_ZOOM, PdfZoomConfig.clampZoom(0.1f), 0.001f)
        assertEquals(PdfZoomConfig.MAX_ZOOM, PdfZoomConfig.clampZoom(9.0f), 0.001f)

        assertEquals("معاينة PDF", ArabicStrings.previewPdfBtn)
        assertEquals("تكبير", ArabicStrings.pdfZoomInDesc)
        assertEquals("تصغير", ArabicStrings.pdfZoomOutDesc)
        assertEquals("صفحة 1 من 3", ArabicStrings.pdfPageLabel(1, 3))
        assertTrue(EnglishStrings.previewPdfBtn.isNotBlank())
        assertTrue(FrenchStrings.previewPdfBtn.isNotBlank())
    }

    @Test
    fun shopFirstPurchaseAndPaymentStringsAreCompleteAcrossLanguages() {
        assertEquals("فاتورة مشتريات", ArabicStrings.quickPurchase)
        assertEquals("السداد", ArabicStrings.quickPayment)
        assertEquals("فاتورة مشتريات", ArabicStrings.purchaseInvoicePrefix)
        assertEquals("سند سداد", ArabicStrings.paymentVoucherPrefix)
        assertEquals("سجل المشتريات", ArabicStrings.purchasesLogTitle)
        assertEquals("سداد فاتورة", ArabicStrings.payInvoiceBtn)
        assertEquals("فاتورة جديدة لنفس المحل", ArabicStrings.newInvoiceSameShopBtn)
        assertEquals("سند سداد جديد لنفس المحل", ArabicStrings.newPaymentSameShopBtn)
        assertEquals("فواتير المحل", ArabicStrings.shopInvoicesBtn)

        listOf(ArabicStrings, EnglishStrings, FrenchStrings).forEach { strings ->
            assertTrue(strings.pickShopPurchaseTitle.isNotBlank())
            assertTrue(strings.pickShopPaymentTitle.isNotBlank())
            assertTrue(strings.pickShopScrollHint.isNotBlank())
            assertTrue(strings.owedOnlyFilter.isNotBlank())
            assertTrue(strings.tapToOpenInvoice.isNotBlank())
            assertTrue(strings.tapToOpenPayment.isNotBlank())
            assertTrue(strings.changeShopBtn.isNotBlank())
            assertTrue(strings.shopPreviousBalanceLabel.isNotBlank())
            assertTrue(strings.newInvoiceTabLabel.isNotBlank())
            assertTrue(strings.newPaymentTabLabel.isNotBlank())
            assertTrue(strings.shopMovementsTabLabel.isNotBlank())
            assertTrue(strings.payInvoiceBtn.isNotBlank())
            assertTrue(strings.newInvoiceSameShopBtn.isNotBlank())
            assertTrue(strings.newPaymentSameShopBtn.isNotBlank())
            assertTrue(strings.shopInvoicesBtn.isNotBlank())
            assertTrue(strings.invoiceSavedSuccessMsg.isNotBlank())
            assertTrue(strings.paymentSavedSuccessMsg.isNotBlank())
            assertTrue(strings.noShopMovementsYet.isNotBlank())
            assertTrue(strings.bottomNavCustomizationTitle.isNotBlank())
            assertTrue(strings.bottomNavCustomizationDesc.isNotBlank())
            assertTrue(strings.resetBottomNavBtn.isNotBlank())
            assertTrue(strings.homeAlwaysVisibleNote.isNotBlank())
            assertTrue(strings.newInvoiceBtn.isNotBlank())
            assertTrue(strings.shopsDirectoryViewLabel.isNotBlank())
            assertTrue(strings.allShopsLogViewLabel.isNotBlank())
            assertTrue(strings.allShopsPaymentsViewLabel.isNotBlank())
            assertTrue(strings.thisShopOnlyFilter.isNotBlank())
            assertTrue(strings.payBtnLabel.isNotBlank())
            assertTrue(strings.searchBtnLabel.isNotBlank())
        }
    }

    @Test
    fun bottomNavCustomizationExcludesShopsAndAlwaysKeepsDashboard() {
        val defaults = com.example.data.local.AppSettings.DEFAULT_BOTTOM_NAV_SECTIONS
        assertFalse("SHOPS" in defaults)
        assertTrue("DASHBOARD" in defaults)
        assertTrue("TRANSACTIONS" in defaults)
        assertTrue("PERSONAL_DEBTS" in defaults)
        assertTrue("REPORTS" in defaults)

        val sanitized = com.example.data.local.AppSettings.sanitizeBottomNavSections(
            listOf("SHOPS", "SHOPPING_LIST", "ANALYTICS", "SETTINGS")
        )
        assertFalse("SHOPS" in sanitized)
        assertEquals("DASHBOARD", sanitized.first())
        assertTrue("SHOPPING_LIST" in sanitized)
        assertTrue("ANALYTICS" in sanitized)
        assertTrue("SETTINGS" in sanitized)
    }

    @Test
    fun globalSearchLocalizationStringsAreCompleteAcrossLanguages() {
        listOf(ArabicStrings, EnglishStrings, FrenchStrings).forEach { strings ->
            assertTrue(strings.searchScreenHint.isNotBlank())
            assertTrue(strings.noSearchResults.isNotBlank())
            assertTrue(strings.edit.isNotBlank())
        }
        assertEquals("تعديل", ArabicStrings.edit)
    }

    @Test
    fun googleDriveBackupPruningDefaultsAndLocalizationWork() {
        val defaults = AppSettings()
        assertFalse(defaults.googleDriveBackupEnabled)
        assertTrue(defaults.googleDriveDeleteOldEnabled)
        assertEquals("", defaults.googleDriveEmail)
        assertEquals(
            "231067972062-26okti5v0dsqtj6s12vdkt1co0mqmlk2.apps.googleusercontent.com",
            GoogleDriveBackupClient.DRIVE_OAUTH_CLIENT_ID
        )
        assertEquals(
            "https://www.googleapis.com/auth/drive.file",
            GoogleDriveBackupClient.DRIVE_FILE_SCOPE
        )

        assertTrue(GoogleDriveBackupClient.isValidDriveId("1AbCdEfGhIjKlMnOpQrStUvWxYz_1234"))
        assertFalse(GoogleDriveBackupClient.isValidDriveId("../evil"))
        assertFalse(GoogleDriveBackupClient.isValidDriveId("short"))

        val files = listOf(
            DriveBackupFile("1KeepNewestFileId_001", "hesab-albayt-daily-2026-12-08_23-30.json", 4096L, "2026-12-08T23:30:00Z"),
            DriveBackupFile("1OldBackupFileId_002", "hesab-albayt-daily-2026-12-07_23-30.json", 3900L, "2026-12-07T23:30:00Z"),
            DriveBackupFile("1OldBackupFileId_003", "hesab-albayt-2026-12-06_18-00.enc.json", 3800L, "2026-12-06T18:00:00Z"),
            DriveBackupFile("1NonJsonNotesId_004", "readme.txt", 120L, "2026-12-05T10:00:00Z")
        )
        val toDelete = GoogleDriveBackupClient.selectOldDriveBackupIdsToDelete(files, "1KeepNewestFileId_001")
        assertEquals(listOf("1OldBackupFileId_002", "1OldBackupFileId_003"), toDelete)
        assertTrue(GoogleDriveBackupClient.selectOldDriveBackupIdsToDelete(files, "../bad").isEmpty())

        listOf(ArabicStrings, EnglishStrings, FrenchStrings).forEach { strings ->
            assertTrue(strings.googleDriveTitle.isNotBlank())
            assertTrue(strings.connectGoogleDriveBtn.isNotBlank())
            assertTrue(strings.driveAutoDailyTitle.isNotBlank())
            assertTrue(strings.driveDeleteOldTitle.isNotBlank())
            assertTrue(strings.driveBackupNowBtn.isNotBlank())
            assertTrue(strings.driveBackupsListTitle.isNotBlank())
        }
    }

    @Test
    fun doubleEntryEngineMaintainsStrictBalanceAcrossAllMovementTypes() {
        val shops = listOf(
            ShopEntity("s1", "سوبرماركت الخير", "بقالة", "", 500.0, "", "2026-12-01"),
            ShopEntity("s2", "مخبز السلام", "مخبز", "", 0.0, "", "2026-12-01")
        )
        val cashPurchase = PurchaseEntity("p1", "s1", "2026-12-02", "شراء نقدي", 1000.0, 1000.0, null, "2026-12-02T10:00:00Z")
        val creditPurchase = PurchaseEntity("p2", "s1", "2026-12-03", "شراء آجل", 2000.0, 400.0, null, "2026-12-03T10:00:00Z")
        val overpaidPurchase = PurchaseEntity("p3", "s2", "2026-12-04", "دفعة زائدة", 500.0, 750.0, null, "2026-12-04T10:00:00Z")
        val payment = PaymentEntity("pay1", "s1", "2026-12-05", 1200.0, "سداد جزء", null, "2026-12-05T10:00:00Z")
        val expense = ExpenseEntity("exp1", "كهرباء", "2026-12-06", "فاتورة شهرية", 350.0, null, "2026-12-06T10:00:00Z")
        val debtToMe = PersonalDebtEntity("d1", "أحمد", "", DebtDirection.OWED_TO_ME, "سلف", 900.0, "2026-12-07", "", "", null, "2026-12-07T10:00:00Z")
        val debtByMe = PersonalDebtEntity("d2", "خالد", "", DebtDirection.OWED_BY_ME, "توريد", 600.0, "2026-12-07", "", "", null, "2026-12-07T11:00:00Z")
        val debtSettles = listOf(
            PersonalDebtPaymentEntity("dp1", "d1", 1000.0, "2026-12-08", "تحصيل مع فائض", null, "2026-12-08T10:00:00Z"),
            PersonalDebtPaymentEntity("dp2", "d2", 600.0, "2026-12-08", "سداد كامل", null, "2026-12-08T11:00:00Z")
        )

        // Cash purchase affects Inventory Purchases Debit + Cash Box Credit only (no Supplier Payable)
        val cashEntry = DoubleEntryEngine.entryForPurchase(cashPurchase, "سوبرماركت الخير")
        assertTrue(cashEntry.isBalanced)
        assertEquals(2, cashEntry.lines.size)
        assertTrue(cashEntry.lines.none { it.account == LedgerAccount.SUPPLIERS_PAYABLE })

        // Mixed credit purchase splits Cash Box Credit + Suppliers Payable Credit
        val creditEntry = DoubleEntryEngine.entryForPurchase(creditPurchase, "سوبرماركت الخير")
        assertTrue(creditEntry.isBalanced)
        assertEquals(2000.0, creditEntry.totalDebit, 0.001)
        assertEquals(2000.0, creditEntry.totalCredit, 0.001)
        assertEquals(1600.0, creditEntry.lines.first { it.account == LedgerAccount.SUPPLIERS_PAYABLE }.safeCredit, 0.001)

        // Overpaid purchase creates Supplier Debit surplus (رصيد لك) and stays balanced
        val overpaidEntry = DoubleEntryEngine.entryForPurchase(overpaidPurchase, "مخبز السلام")
        assertTrue(overpaidEntry.isBalanced)
        assertEquals(750.0, overpaidEntry.totalDebit, 0.001)
        assertEquals(750.0, overpaidEntry.totalCredit, 0.001)

        val trial = DoubleEntryEngine.buildTrialBalance(
            shops = shops,
            purchases = listOf(cashPurchase, creditPurchase, overpaidPurchase),
            payments = listOf(payment),
            expenses = listOf(expense),
            personalDebts = listOf(debtToMe, debtByMe),
            personalDebtPayments = debtSettles
        )
        assertTrue(trial.isBalanced)
        assertEquals(0, trial.invalidEntryCount)
        assertEquals(trial.totalDebit, trial.totalCredit, 0.01)
        assertEquals(10, trial.entryCount)
    }

    @Test
    fun strictNumericValidationRejectsNegativesAndZeroWhereRequired() {
        assertNull(FormatUtils.parseStrictNonNegativeNumber("-100"))
        assertNull(FormatUtils.parseStrictNonNegativeNumber("−50"))
        assertNull(FormatUtils.parseStrictNonNegativeNumber(""))
        assertNull(FormatUtils.parseStrictNonNegativeNumber("abc"))
        assertEquals(0.0, FormatUtils.parseStrictNonNegativeNumber("0")!!, 0.001)
        assertEquals(250.5, FormatUtils.parseStrictNonNegativeNumber("٢٥٠٫٥")!!, 0.001)

        assertNull(FormatUtils.parseStrictPositiveNumber("0"))
        assertNull(FormatUtils.parseStrictPositiveNumber("-1"))
        assertEquals(150.0, FormatUtils.parseStrictPositiveNumber("١٥٠")!!, 0.001)
    }

    @Test
    fun expandedBottomNavCandidatesExcludeShopsAndAllowAllSectionToggles() {
        val candidates = com.example.data.local.AppSettings.ALL_BOTTOM_NAV_CANDIDATES
        assertFalse("SHOPS" in candidates)
        assertTrue("CREDIT_PURCHASES" in candidates)
        assertTrue("PAYMENTS_LOG" in candidates)
        assertTrue("EXPENSES_LOG" in candidates)
        assertTrue("DEBTS_OWED_TO_ME" in candidates)
        assertTrue("DEBTS_OWED_BY_ME" in candidates)
        assertEquals(
            listOf("DASHBOARD", "TRANSACTIONS", "PERSONAL_DEBTS", "REPORTS"),
            com.example.data.local.AppSettings.DEFAULT_BOTTOM_NAV_SECTIONS
        )
    }

    @Test
    fun customDateRangeEncodingDecodingAndMatchingWorks() {
        // Reversed range should automatically swap to ascending chronological order
        val encoded = FormatUtils.encodeDateRange("2026-12-10", "2026-12-01")
        assertEquals("2026-12-01..2026-12-10", encoded)
        assertEquals("2026-12-01" to "2026-12-10", FormatUtils.decodeDateRange(encoded))
        assertEquals(
            "2026-12-01" to "2026-12-10",
            FormatUtils.resolveDateRange(DateFilterPreset.CUSTOM_RANGE, encoded, "2026-12-15")
        )

        // Matching inclusive bounds
        assertTrue(FormatUtils.matchesDatePreset("2026-12-01", DateFilterPreset.CUSTOM_RANGE, encoded))
        assertTrue(FormatUtils.matchesDatePreset("2026-12-05", DateFilterPreset.CUSTOM_RANGE, encoded))
        assertTrue(FormatUtils.matchesDatePreset("2026-12-10", DateFilterPreset.CUSTOM_RANGE, encoded))
        assertFalse(FormatUtils.matchesDatePreset("2026-11-30", DateFilterPreset.CUSTOM_RANGE, encoded))
        assertFalse(FormatUtils.matchesDatePreset("2026-12-11", DateFilterPreset.CUSTOM_RANGE, encoded))

        // Open-ended start or end range
        val fromOnly = FormatUtils.encodeDateRange("2026-12-05", "")
        assertEquals("2026-12-05..", fromOnly)
        assertEquals("2026-12-05" to "", FormatUtils.decodeDateRange(fromOnly))
        assertTrue(FormatUtils.matchesDatePreset("2026-12-20", DateFilterPreset.CUSTOM_RANGE, fromOnly))
        assertFalse(FormatUtils.matchesDatePreset("2026-12-04", DateFilterPreset.CUSTOM_RANGE, fromOnly))

        val toOnly = FormatUtils.encodeDateRange("", "2026-12-05")
        assertEquals("..2026-12-05", toOnly)
        assertEquals("" to "2026-12-05", FormatUtils.decodeDateRange(toOnly))
        assertTrue(FormatUtils.matchesDatePreset("2026-12-01", DateFilterPreset.CUSTOM_RANGE, toOnly))
        assertFalse(FormatUtils.matchesDatePreset("2026-12-06", DateFilterPreset.CUSTOM_RANGE, toOnly))
    }

    @Test
    fun appThemesPdfColorPalettesAndTrialBalanceDefaultsWork() {
        val defaults = AppSettings()
        assertEquals("ROYAL_NAVY", defaults.colorTheme)
        assertEquals("MATCH_APP", defaults.pdfColorTheme)
        assertTrue(defaults.showDoubleEntryBalance)

        // Palette enum resolution & distinctness
        assertEquals(6, AppThemePalette.entries.size)
        assertEquals(7, PdfColorTheme.entries.size)
        assertEquals(AppThemePalette.EMERALD_LUXE, AppThemePalette.fromKey("emerald_luxe"))
        assertEquals(AppThemePalette.ROYAL_NAVY, AppThemePalette.fromKey("UNKNOWN"))
        assertEquals(PdfColorTheme.PURPLE_LUXURY, PdfColorTheme.fromKey("purple_luxury"))
        assertEquals(PdfColorTheme.MATCH_APP, PdfColorTheme.fromKey("UNKNOWN"))

        // MATCH_APP inherits app color palette
        assertEquals("CLASSIC_NAVY", StatementShareUtils.resolvePdfPalette("MATCH_APP", "ROYAL_NAVY").key)
        assertEquals("EMERALD_FINANCE", StatementShareUtils.resolvePdfPalette("MATCH_APP", "EMERALD_LUXE").key)
        assertEquals("ROYAL_SAPPHIRE", StatementShareUtils.resolvePdfPalette("MATCH_APP", "SAPPHIRE_TECH").key)
        assertEquals("PURPLE_LUXURY", StatementShareUtils.resolvePdfPalette("MATCH_APP", "INDIGO_AMETHYST").key)
        assertEquals("WARM_BURGUNDY", StatementShareUtils.resolvePdfPalette("MATCH_APP", "COPPER_BRONZE").key)
        assertEquals("MODERN_SLATE", StatementShareUtils.resolvePdfPalette("MATCH_APP", "SLATE_TEAL").key)

        // Explicit PDF theme overrides app theme
        val purplePalette = StatementShareUtils.resolvePdfPalette("PURPLE_LUXURY", "EMERALD_LUXE")
        assertEquals("PURPLE_LUXURY", purplePalette.key)
        assertEquals("#5B21B6", purplePalette.primaryHex)

        // All 4 HTML builders embed selected PDF palette hex colors
        val reportHtml = StatementShareUtils.buildPrintableReportHtml(
            rep = ReportCalculation(
                reportType = ReportType.ALL,
                from = "2026-12-01",
                to = "2026-12-10",
                totalPurchases = 500.0,
                totalPayments = 200.0,
                totalExpenses = 100.0,
                netDebtChange = 300.0,
                rows = emptyList(),
                expenseBreakdown = emptyList(),
                statement = null
            ),
            cur = "ر.ي",
            strings = ArabicStrings,
            pdfTheme = purplePalette
        )
        assertTrue(reportHtml.contains("#5B21B6"))

        val voucherHtml = StatementShareUtils.buildDebtVoucherHtml(
            payload = StatementShareUtils.DebtVoucherPayload(
                voucherNo = "V-101",
                kind = StatementShareUtils.DebtVoucherKind.RECEIPT,
                direction = DebtDirection.OWED_TO_ME,
                personName = "أحمد",
                phone = "770000000",
                category = "عام",
                voucherDate = "2026-12-08",
                voucherAmount = 250.0,
                originalDebtAmount = 500.0,
                totalSettledBeforeOrWithVoucher = 250.0,
                remainingBalance = 250.0,
                note = "دفعة",
                hasAttachedDocument = false
            ),
            currency = "ر.ي",
            strings = ArabicStrings,
            pdfTheme = purplePalette
        )
        assertTrue(voucherHtml.contains(purplePalette.primaryDarkHex))
        assertTrue(voucherHtml.contains(purplePalette.accentHex))

        val personHtml = StatementShareUtils.buildPersonDebtStatementHtml(
            payload = StatementShareUtils.PersonDebtStatementPayload(
                personName = "أحمد",
                phone = "770000000",
                totalOwedByMeRemaining = 0.0,
                totalOwedToMeRemaining = 250.0,
                totalOriginalAmount = 500.0,
                totalSettledAmount = 250.0,
                netBalanceSigned = 250.0,
                rows = emptyList()
            ),
            currency = "ر.ي",
            strings = ArabicStrings,
            pdfTheme = purplePalette
        )
        assertTrue(personHtml.contains("#5B21B6"))

        val sectionHtml = StatementShareUtils.buildSectionExportHtml(
            payload = StatementShareUtils.SectionTableExportPayload(
                slug = "operations",
                title = "سجل العمليات",
                subtitle = "2026-12",
                columns = listOf("التاريخ", "البيان", "الحركة"),
                rows = listOf(listOf("2026-12-08", "شراء", "500")),
                summaryPairs = listOf("الإجمالي" to "500 ر.ي"),
                footerLabel = "الصافي",
                footerValue = "500 ر.ي"
            ),
            strings = ArabicStrings,
            pdfTheme = purplePalette
        )
        assertTrue(sectionHtml.contains("#5B21B6"))
    }

    @Test
    fun newFeatureLocalizationStringsAreNonBlankAcrossAllLanguages() {
        listOf(ArabicStrings, EnglishStrings, FrenchStrings).forEach { strings ->
            assertTrue(strings.filterDateRange.isNotBlank())
            assertTrue(strings.selectDateRangeTitle.isNotBlank())
            assertTrue(strings.rangeFromLabel.isNotBlank())
            assertTrue(strings.rangeToLabel.isNotBlank())
            assertTrue(strings.clearRangeBtn.isNotBlank())
            assertTrue(strings.colorThemeTitle.isNotBlank())
            assertTrue(strings.colorThemeDesc.isNotBlank())
            assertTrue(strings.themePaletteRoyalNavy.isNotBlank())
            assertTrue(strings.themePaletteEmerald.isNotBlank())
            assertTrue(strings.themePaletteSapphire.isNotBlank())
            assertTrue(strings.themePaletteAmethyst.isNotBlank())
            assertTrue(strings.themePaletteCopper.isNotBlank())
            assertTrue(strings.themePaletteTeal.isNotBlank())
            assertTrue(strings.pdfColorThemeTitle.isNotBlank())
            assertTrue(strings.pdfColorThemeDesc.isNotBlank())
            assertTrue(strings.pdfThemeMatchApp.isNotBlank())
            assertTrue(strings.pdfThemeClassicNavy.isNotBlank())
            assertTrue(strings.pdfThemeEmerald.isNotBlank())
            assertTrue(strings.pdfThemeSapphire.isNotBlank())
            assertTrue(strings.pdfThemePurple.isNotBlank())
            assertTrue(strings.pdfThemeCopper.isNotBlank())
            assertTrue(strings.pdfThemeCharcoal.isNotBlank())
            assertTrue(strings.showDoubleEntryTitle.isNotBlank())
            assertTrue(strings.showDoubleEntryDesc.isNotBlank())
            assertTrue(strings.hideTrialBalanceBtn.isNotBlank())
            assertTrue(strings.showTrialBalanceBtn.isNotBlank())
        }
    }
}
