package com.example.data.util

data class AboutSectionItem(
    val title: String,
    val description: String
)

data class GuideStepItem(
    val stepNumber: Int,
    val title: String,
    val summary: String,
    val tip: String
)

data class AboutScreenContent(
    val brandTitle: String,
    val brandSubtitle: String,
    val sloganLabel: String,
    val sloganText: String,
    val sloganSubtext: String,
    val visionCardTitle: String,
    val visionTitle: String,
    val visionBody: String,
    val missionTitle: String,
    val missionBody: String,
    val pillars: List<String>,
    val filterAll: String,
    val filterVision: String,
    val filterWhatsNew: String,
    val filterPrivacy: String,
    val filterDisclaimer: String,
    val filterGuide: String,
    val filterContact: String,
    val whatsNewTitle: String,
    val whatsNewBadge: String,
    val whatsNewIntro: String,
    val whatsNewItems: List<AboutSectionItem>,
    val privacyTitle: String,
    val privacyIntro: String,
    val privacyItems: List<AboutSectionItem>,
    val disclaimerTitle: String,
    val disclaimerBadge: String,
    val disclaimerItems: List<AboutSectionItem>,
    val guideTitle: String,
    val guideIntro: String,
    val guideSteps: List<GuideStepItem>,
    val acceptAcknowledgeLabel: String,
    val quickSettingsBtn: String
)

fun aboutContentFor(lang: AppLanguage): AboutScreenContent = when (lang) {
    AppLanguage.AR -> AboutScreenContent(
        brandTitle = "دفتر حسابي",
        brandSubtitle = "إدارة الديون، المشتريات، التسديدات والمصاريف باحترافية · بدون إنترنت",
        sloganLabel = "شعار التطبيق",
        sloganText = "«أمانةُ الرقم.. وراحةُ البال»",
        sloganSubtext = "وضوح مالي كامل، خصوصية محلية مغلقة، وتحكّم فوري بكل تفاصيل حساباتك اليومية.",
        visionCardTitle = "الرؤية والرسالة",
        visionTitle = "رؤيتنا",
        visionBody = "أن يكون «دفتر حسابي» المرجع المالي الشخصي الأول لكل فرد وأسرة في إدارة الديون اليومية ومصاريف المنزل بأعلى درجات الدقة والبساطة دون أي تعقيد محاسبي أو الحاجة للاتصال بالإنترنت.",
        missionTitle = "رسالتنا",
        missionBody = "توفير دفتر رقمي موثوق يحفظ الحقوق ويوثّق السندات والفواتير، ويمنح المستخدم تقارير مالية احترافية قابلة للطباعة والمشاركة بضغطة زر مع التزام صارم بأمان البيانات وخصوصيتها.",
        pillars = listOf("دقة الحساب", "أمان محلي 100%", "سرعة لا محدودة"),
        filterAll = "الكل",
        filterVision = "الشعار والرؤية",
        filterWhatsNew = "مميزات التحديث الجديد",
        filterPrivacy = "الخصوصية والأمان",
        filterDisclaimer = "إخلاء المسؤولية",
        filterGuide = "شرح البرنامج",
        filterContact = "التواصل",
        whatsNewTitle = "مميزات التحديث الجديد",
        whatsNewBadge = "جديد",
        whatsNewIntro = "أبرز الإضافات والتحسينات الجديدة في «دفتر حسابي» (BM-SOFT®):",
        whatsNewItems = listOf(
            AboutSectionItem(
                title = "قسم الديون الشخصية (ديون لي وعليّ)",
                description = "قسم متكامل لتسجيل الديون التي عليك للآخرين والديون التي لك عند الآخرين، مع تتبع الدفعات والمواعيد والتواصل السريع."
            ),
            AboutSectionItem(
                title = "إصدار سندات القبض والدفع وتوثيق المستندات",
                description = "إمكانية إصدار وطباعة ومشاركة سندات قبض ودفع رسمية بصيغة PDF أو نص مع تصوير وإرفاق صور المستندات وربطها مباشرة بكل عملية سداد أو استلام."
            ),
            AboutSectionItem(
                title = "تقرير الديون الشخصية المستقل",
                description = "إضافة تقرير مخصص للديون الشخصية في قسم التقارير والطباعة والتصدير بصيغة PDF و CSV وبإجمالي الرصيد المتبقي."
            ),
            AboutSectionItem(
                title = "رسالة الذكر القابلة للتخصيص عند التشغيل",
                description = "نافذة ترحيبية روحانية تظهر تلقائياً عند فتح التطبيق (بسم الله، الصلاة على النبي، وذكر الله) وتختفي تلقائياً، مع إمكانية تعديل نصوصها أو إيقافها من الإعدادات."
            ),
            AboutSectionItem(
                title = "نسخ احتياطي تلقائي يومي ونسخ عبر البريد",
                description = "نسخ تلقائي نهاية كل يوم يحذف النسخ الأقدم ويبقي على النسخة المعدلة فقط، مع إمكانية النسخ اليدوي وإرسال النسخ الاحتياطية لبريدك الإلكتروني واستعادتها بسهولة."
            )
        ),
        privacyTitle = "سياسة الخصوصية والأمان",
        privacyIntro = "صُمم «دفتر حسابي» ليكون سجلّك الخاص تماماً؛ جميع حساباتك وصور فواتيرك تبقى على هاتفك فقط وتحت تحكمك الكامل.",
        privacyItems = listOf(
            AboutSectionItem(
                title = "حفظ خاص على هاتفك 100% بدون إنترنت",
                description = "كل بيانات المحلات والفواتير والتسديدات والمصاريف وصور السندات محفوظة داخل جهازك فقط ولا يتم رفعها أو إرسالها لأي جهة خارجية (تخزين محلي Offline-First)."
            ),
            AboutSectionItem(
                title = "بدون إعلانات وبدون أي تتبع",
                description = "التطبيق خالٍ تماماً من الإعلانات وأدوات التتبع التسويقي، ولا يجمع عنك أي معلومات شخصية أو استخدامية."
            ),
            AboutSectionItem(
                title = "نسخ احتياطي محمي بكلمة سر قوية",
                description = "عند حفظ نسخة احتياطية مشفرة ومشاركتها، تُقفل بكلمة سر لا يفتحها غيرك أبداً لحماية ملفاتك (تشفير AES-256-GCM / PBKDF2-HMAC-SHA256)."
            ),
            AboutSectionItem(
                title = "قفل برمز سري والبصمة",
                description = "يمكنك قفل التطبيق برمز سري أو ببصمة الإصبع والوجه مع حماية ذكية تمنع المحاولات المتكررة الخاطئة (تجزئة آمنة Salted Hash)."
            ),
            AboutSectionItem(
                title = "أذونات محدودة عند الحاجة فقط",
                description = "لا يطلب التطبيق أي إذن إلا عند استخدامك المباشر له: الكاميرا/المعرض لتصوير سند، الأسماء لاختيار رقم محل فقط، والإشعارات لتذكيرك بمواعيد السداد."
            )
        ),
        disclaimerTitle = "إخلاء المسؤولية والشروط",
        disclaimerBadge = "مهم للمستخدم",
        disclaimerItems = listOf(
            AboutSectionItem(
                title = "أداة تنظيم شخصية مساعدة",
                description = "يُعد «دفتر حسابي» دفتراً إلكترونياً شخصياً لتسهيل متابعة الديون والمشتريات والمصاريف اليومية، ولا يغني عن المستندات القانونية الرسمية أو الاستشارات المحاسبية والضريبية المعتمدة."
            ),
            AboutSectionItem(
                title = "دقة الإدخال والمراجعة",
                description = "تعتمد دقة الأرصدة والكشوفات والتقارير كلياً على صحة البيانات التي يدخلها المستخدم؛ لذا يُنصح دائماً بمطابقة الأرصدة والوثائق مع المحلات أو الأطراف المعنية."
            ),
            AboutSectionItem(
                title = "مسؤولية النسخ الاحتياطي وكلمات المرور",
                description = "نظراً لعدم وجود خوادم سحابية لحفظ بياناتك، فإن أخذ نسخ احتياطية دورية وحفظها في مكان آمن، وتذكّر رمز PIN وكلمة مرور النسخ المشفرة، يقع ضمن مسؤولية المستخدم الكاملة؛ ولا يتحمل المطور أي مسؤولية عن فقدان البيانات نتيجة تلف الجهاز أو حذفه أو نسيان كلمة التشفير."
            )
        ),
        guideTitle = "شرح عمل البرنامج خطوة بخطوة",
        guideIntro = "دليل عملي سريع يوضح كيفية الاستفادة القصوى من جميع أقسام «دفتر حسابي»:",
        guideSteps = listOf(
            GuideStepItem(
                stepNumber = 1,
                title = "إضافة المحلات والجهات (`المحلات`)",
                summary = "ابدأ بإضافة المحل أو البقالة أو الشخص، مع تحديد التصنيف ورقم الهاتف (أو الاختيار السريع من جهات الاتصال)، وأي رصيد افتتاحي سابق وموعد سداد متوقع.",
                tip = "يمكنك لاحقاً الاتصال بالمحل أو إرسال تذكير واتساب جاهز بالرصيد بضغطة واحدة."
            ),
            GuideStepItem(
                stepNumber = 2,
                title = "تسجيل المشتريات الآجلة والنقدية (`العمليات ← المشتريات`)",
                summary = "اختر المحل وسجل تفاصيل الفاتورة والمبلغ الإجمالي وما تم دفعه نقداً؛ ليحسب البرنامج المبلغ الآجل ويضيفه فوراً إلى حساب المحل.",
                tip = "استخدم زر «تكرار» لإعادة تسجيل الفواتير المتكررة سريعاً، أو أرفق صورة الفاتورة كدليل."
            ),
            GuideStepItem(
                stepNumber = 3,
                title = "تسجيل التسديدات وإرفاق السندات (`العمليات ← التسديدات`)",
                summary = "عند سداد دفعة أو تصفية الحساب، اختر المحل وأدخل المبلغ المسدد (أو اضغط على زر السداد السريع لكامل الرصيد المتبقي) وأرفق صورة سند القبض إن وجدت.",
                tip = "يُخصم المبلغ فوراً من صافي الدين ويظهر ضمن كشف الحساب وتقارير التسديد."
            ),
            GuideStepItem(
                stepNumber = 4,
                title = "المصاريف النقدية والدورية وسقوف الميزانية (`المصاريف`)",
                summary = "سجل مصاريفك اليومية حسب التصنيف، وأنشئ فواتير دورية ثابتة (مثل الكهرباء والإنترنت والإيجار) لتسجيلها شهرياً بضغطة زر مع مراقبة حدود الإنفاق.",
                tip = "حدد سقفاً شهرياً لكل تصنيف من الإعدادات ليظهر لك تنبيه ذكي عند الاقتراب من الحد."
            ),
            GuideStepItem(
                stepNumber = 5,
                title = "قائمة المقاضي الذكية (`المقاضي`)",
                summary = "دوّن احتياجات المنزل مع الكمية والسعر التقديري وشارك القائمة عبر واتساب، وعند الشراء ضع علامة ✓ وحوّل المشتريات مباشرة إلى فاتورة شراء.",
                tip = "تعمل القائمة بشكل مستقل وتحسب لك التكلفة التقديرية المتبقية تلقائياً."
            ),
            GuideStepItem(
                stepNumber = 6,
                title = "التقارير الاحترافية وكشف الحساب (`التقارير`)",
                summary = "اختر نوع التقرير (الشامل، المشتريات، التسديدات، المصاريف) وحدد الفترة الزمنية أو المحل لعرض الرسوم البيانية، ثم اطبع التقرير أو صدّره بصيغة PDF أو CSV.",
                tip = "عند اختيار محل محدد يظهر لك كشف حساب تفصيلي بالرصيد التراكمي الافتتاحي والختامي."
            ),
            GuideStepItem(
                stepNumber = 7,
                title = "النسخ الاحتياطي المشفر والاستعادة (`النسخ الاحتياطي`)",
                summary = "أنشئ نسخة احتياطية كاملة (تضم البيانات وصور السندات) داخل مجلد التطبيق أو صدّرها مشفرة بكلمة مرور لتأمينها على ذاكرة خارجية أو سحابتك الخاصة.",
                tip = "استخدم «استعادة» لاسترجاع كافة بياناتك في أي وقت أو عند الانتقال لهاتف جديد."
            ),
            GuideStepItem(
                stepNumber = 8,
                title = "الأمان واللغة والمظهر (`الإعدادات`)",
                summary = "فعّل قفل التطبيق برمز PIN والبصمة، تنبيهات مواعيد السداد، النسخ اليومي التلقائي نهاية اليوم، وبدّل بين اللغة العربية والإنجليزية والفرنسية والمظهر الداكن أو الفاتح.",
                tip = "إضافة عبارة استرداد للرمز تحميك من نسيان رقم الدخول لاحقاً."
            )
        ),
        acceptAcknowledgeLabel = "خصوصيتك وأمان بياناتك في «دفتر حسابي» أولوية قصوى دائماً.",
        quickSettingsBtn = "الإعدادات والأمان"
    )

    AppLanguage.EN -> AboutScreenContent(
        brandTitle = "Daftar Hesabi",
        brandSubtitle = "Personal Debt, Purchases, Payments & Home Expense Ledger · Offline",
        sloganLabel = "Our Motto",
        sloganText = "«Precision in Every Entry, Peace of Mind Every Day»",
        sloganSubtext = "Total financial clarity, strict on-device privacy, and instant control over every household account.",
        visionCardTitle = "Vision & Mission",
        visionTitle = "Our Vision",
        visionBody = "To be the most trusted offline personal ledger empowering individuals and families to track store debts, invoices, and home budgets effortlessly with complete transparency.",
        missionTitle = "Our Mission",
        missionBody = "Deliver a fast, reliable, zero-internet digital ledger that preserves receipt evidence and generates print-ready reports while keeping every byte private on your device.",
        pillars = listOf("Crystal Clarity", "100% On-Device Security", "Unlimited Scale"),
        filterAll = "All",
        filterVision = "Logo & Vision",
        filterWhatsNew = "What's New",
        filterPrivacy = "Privacy & Security",
        filterDisclaimer = "Disclaimer",
        filterGuide = "How It Works",
        filterContact = "Contact",
        whatsNewTitle = "What's New in This Update",
        whatsNewBadge = "NEW",
        whatsNewIntro = "Latest capabilities added to Daftar Hesabi (BM-SOFT®):",
        whatsNewItems = listOf(
            AboutSectionItem(
                title = "Personal Debts Section (Owed & Receivable)",
                description = "Dedicated section to track debts you owe others and debts others owe you, with installment tracking and quick reminders."
            ),
            AboutSectionItem(
                title = "Receipt & Payment Vouchers + Document Linking",
                description = "Issue, print, or share PDF/text Receipt Vouchers (سند قبض) and Payment Vouchers (سند دفع), and attach camera/gallery document photos to each debt or settlement."
            ),
            AboutSectionItem(
                title = "Dedicated Personal Debts Report",
                description = "Generate, print, and export dedicated Personal Debts reports in PDF and CSV formats alongside your shop statements."
            ),
            AboutSectionItem(
                title = "Customizable Startup Dhikr Greeting",
                description = "A serene startup remembrance overlay appears when opening the app and fades out automatically, fully customizable in Settings."
            ),
            AboutSectionItem(
                title = "End-of-Day Auto Backup & Email Restore",
                description = "Automatic daily backup at the end of each day keeps only the latest modified copy on-device, plus manual controls and one-tap email backup & restore."
            )
        ),
        privacyTitle = "Privacy & Security Policy",
        privacyIntro = "Daftar Hesabi is designed for complete personal privacy: your records and receipt photos stay strictly on your phone.",
        privacyItems = listOf(
            AboutSectionItem(
                title = "100% Private on Your Phone (Offline)",
                description = "All shops, invoices, payments, expenses, and receipt photos stay exclusively on your device with no external servers (local SQLite storage)."
            ),
            AboutSectionItem(
                title = "Zero Ads & Zero Tracking",
                description = "No ads, no analytics trackers, and no personal data collection anywhere in the app."
            ),
            AboutSectionItem(
                title = "Password-Locked Backups",
                description = "Encrypted backup files lock behind your password so nobody else can open them (AES-256-GCM / PBKDF2-HMAC-SHA256)."
            ),
            AboutSectionItem(
                title = "PIN Lock & Biometric Unlock",
                description = "Protect access with a PIN code and Fingerprint/Face unlock with automatic cooldown against wrong attempts (Salted Hash)."
            ),
            AboutSectionItem(
                title = "Permissions Only When Needed",
                description = "Camera/Gallery is used only to attach receipts, Contacts only to pick a shop phone number, and Notifications only for due reminders."
            )
        ),
        disclaimerTitle = "Disclaimer & Terms of Use",
        disclaimerBadge = "Important Notice",
        disclaimerItems = listOf(
            AboutSectionItem(
                title = "Personal Bookkeeping Aid",
                description = "Daftar Hesabi is a personal financial organization utility and does not replace certified accounting software, official tax filings, or professional legal/financial advice."
            ),
            AboutSectionItem(
                title = "User Data Accuracy",
                description = "All calculated balances, statements, and reports reflect user-entered records. Always verify totals and receipts directly with merchants when settling accounts."
            ),
            AboutSectionItem(
                title = "Backup & Password Responsibility",
                description = "Because the app is 100% offline with no cloud account recovery, maintaining external backups and remembering your PIN or backup encryption password is the user's sole responsibility."
            )
        ),
        guideTitle = "Step-by-Step User Guide",
        guideIntro = "Learn how every section of Daftar Hesabi works together seamlessly:",
        guideSteps = listOf(
            GuideStepItem(
                stepNumber = 1,
                title = "Add Shops & Creditors (Shops)",
                summary = "Create entries for stores or suppliers with category, phone number (with quick Contacts picker), opening balance, and optional due date.",
                tip = "Call or send a pre-filled WhatsApp balance reminder in one tap."
            ),
            GuideStepItem(
                stepNumber = 2,
                title = "Record Credit & Cash Purchases (Ledger → Purchases)",
                summary = "Pick a shop, enter total invoice amount and cash paid; the unpaid portion automatically adds to that shop's balance.",
                tip = "Attach receipt photos or tap Repeat to re-log common invoices quickly."
            ),
            GuideStepItem(
                stepNumber = 3,
                title = "Log Payments (Ledger → Payments)",
                summary = "Record full or partial repayments (with a one-tap Quick Pay full balance button) and attach payment voucher photos.",
                tip = "Balances update immediately across the dashboard and statements."
            ),
            GuideStepItem(
                stepNumber = 4,
                title = "Cash Expenses, Recurring Bills & Limits (Expenses)",
                summary = "Track daily cash spending by category, configure monthly recurring fixed bills (rent, utilities, internet), and monitor category limits.",
                tip = "Visual warning banners alert you before overspending a category budget."
            ),
            GuideStepItem(
                stepNumber = 5,
                title = "Smart Grocery List (Groceries)",
                summary = "Add items with quantities and estimated prices, share the list as text, and convert checked items into a purchase invoice in one tap.",
                tip = "Track remaining estimated cost automatically as you check items off."
            ),
            GuideStepItem(
                stepNumber = 6,
                title = "Reports & Shop Statements (Reports)",
                summary = "Analyze 6-month charts, filter by report type, date range, or shop, and print or export polished PDF and CSV statements.",
                tip = "Selecting a single shop reveals a running-balance account statement."
            ),
            GuideStepItem(
                stepNumber = 7,
                title = "Encrypted, Daily & Email Backup (Backup)",
                summary = "Automatic daily backup deletes older copies and keeps only the latest modified version, while manual and email backups let you archive and restore anytime.",
                tip = "Tap an email attachment or pick your saved file to restore all accounts and receipts."
            ),
            GuideStepItem(
                stepNumber = 8,
                title = "Security, Language & Theme (Settings)",
                summary = "Set PIN + biometric lock, due-date reminders, custom categories, currency, Light/Dark theme, and Arabic/English/French languages.",
                tip = "Always add a recovery phrase when configuring your PIN."
            )
        ),
        acceptAcknowledgeLabel = "Your privacy and financial clarity are protected offline at all times.",
        quickSettingsBtn = "Settings & Lock"
    )

    AppLanguage.FR -> AboutScreenContent(
        brandTitle = "Daftar Hesabi",
        brandSubtitle = "Gestion des dettes, achats, paiements et dépenses · Hors ligne",
        sloganLabel = "Notre Devise",
        sloganText = "«Précision à chaque ligne, sérénité au quotidien»",
        sloganSubtext = "Clarté financière totale, confidentialité locale absolue et contrôle instantané de vos comptes.",
        visionCardTitle = "Vision & Mission",
        visionTitle = "Notre Vision",
        visionBody = "Devenir le carnet financier personnel hors ligne de référence pour aider chaque foyer à suivre ses dettes et dépenses en toute simplicité et transparence.",
        missionTitle = "Notre Mission",
        missionBody = "Offrir un registre numérique rapide et fiable conservant reçus et factures, avec des rapports imprimables en un clic et un respect total de la vie privée.",
        pillars = listOf("Clarté totale", "Sécurité 100% locale", "Capacité illimitée"),
        filterAll = "Tout",
        filterVision = "Logo & Vision",
        filterWhatsNew = "Nouveautés",
        filterPrivacy = "Confidentialité",
        filterDisclaimer = "Avis légal",
        filterGuide = "Guide",
        filterContact = "Contact",
        whatsNewTitle = "Nouveautés de cette mise à jour",
        whatsNewBadge = "NOUVEAU",
        whatsNewIntro = "Les dernières améliorations de Daftar Hesabi (BM-SOFT®) :",
        whatsNewItems = listOf(
            AboutSectionItem(
                title = "Module Dettes Personnelles",
                description = "Suivez ce que vous devez aux autres et ce qu'on vous doit, avec suivi des versements et rappels rapides."
            ),
            AboutSectionItem(
                title = "Reçus & Bons de Paiement + Pièces jointes",
                description = "Émettez, imprimez ou partagez des reçus officiels en PDF/texte et joignez des photos justificatives à chaque règlement."
            ),
            AboutSectionItem(
                title = "Rapport dédié aux Dettes Personnelles",
                description = "Consultez, imprimez et exportez en PDF/CSV votre relevé complet des dettes personnelles."
            ),
            AboutSectionItem(
                title = "Message Dhikr personnalisable au lancement",
                description = "Un message spirituel s'affiche brièvement à l'ouverture de l'application, modifiable depuis les Paramètres."
            ),
            AboutSectionItem(
                title = "Sauvegarde quotidienne auto & par e-mail",
                description = "Sauvegarde automatique chaque fin de journée ne conservant que la dernière copie modifiée, plus sauvegarde manuelle et envoi/restauration par e-mail."
            )
        ),
        privacyTitle = "Confidentialité & Sécurité",
        privacyIntro = "Daftar Hesabi protège votre vie privée : vos données et reçus restent strictement sur votre téléphone.",
        privacyItems = listOf(
            AboutSectionItem(
                title = "100% privé sur votre appareil (Hors ligne)",
                description = "Toutes vos boutiques, factures, paiements, dépenses et reçus restent uniquement sur votre téléphone sans serveur externe (SQLite local)."
            ),
            AboutSectionItem(
                title = "Zéro publicité, zéro pistage",
                description = "Aucune régie publicitaire ni traceur d'analyse dans l'application."
            ),
            AboutSectionItem(
                title = "Sauvegardes protégées par mot de passe",
                description = "Les sauvegardes chiffrées sont verrouillées par votre mot de passe pour rester illisibles par des tiers (AES-256-GCM / PBKDF2-HMAC-SHA256)."
            ),
            AboutSectionItem(
                title = "Verrouillage PIN & Biométrie",
                description = "Protégez l'accès par code PIN et empreinte/visage avec temporisation anti-intrusion (hachage salé)."
            ),
            AboutSectionItem(
                title = "Permissions minimales",
                description = "Caméra/galerie uniquement pour les reçus, Contacts uniquement pour choisir un numéro, et Notifications pour vos rappels."
            )
        ),
        disclaimerTitle = "Clause de non-responsabilité",
        disclaimerBadge = "Information importante",
        disclaimerItems = listOf(
            AboutSectionItem(
                title = "Outil d'organisation personnelle",
                description = "Daftar Hesabi est un carnet d'aide à la gestion domestique et ne remplace pas un logiciel comptable certifié ni un conseil juridique ou fiscal."
            ),
            AboutSectionItem(
                title = "Exactitude des saisies",
                description = "Les soldes et rapports reflètent uniquement les écritures saisies par l'utilisateur. Vérifiez toujours les montants directement avec vos commerçants."
            ),
            AboutSectionItem(
                title = "Responsabilité des sauvegardes",
                description = "Fonctionnant sans cloud, la conservation régulière de sauvegardes et la mémorisation du code PIN ou mot de passe de chiffrement relèvent de la responsabilité de l'utilisateur."
            )
        ),
        guideTitle = "Mode d'emploi étape par étape",
        guideIntro = "Découvrez comment utiliser chaque module de Daftar Hesabi :",
        guideSteps = listOf(
            GuideStepItem(1, "Ajouter vos boutiques (Boutiques)", "Enregistrez vos fournisseurs avec catégorie, téléphone (sélection rapide depuis Contacts), solde initial et échéance.", "Envoyez un rappel WhatsApp pré-rempli en un clic."),
            GuideStepItem(2, "Saisir les achats (Opérations → Achats)", "Choisissez la boutique, le total et l'avance payée comptant : le reste s'ajoute automatiquement à la dette.", "Joignez une photo du reçu ou utilisez Répéter."),
            GuideStepItem(3, "Enregistrer les paiements (Paiements)", "Saisissez vos versements avec bouton de règlement rapide du solde total et photo de justificatif.", "Le solde global se met à jour instantanément."),
            GuideStepItem(4, "Dépenses cash & factures fixes (Dépenses)", "Suivez vos dépenses par catégorie, programmez vos factures mensuelles et fixez des plafonds budgétaires.", "Des alertes visuelles vous préviennent avant dépassement."),
            GuideStepItem(5, "Liste de courses intelligente (Courses)", "Préparez vos achats avec prix estimé, partagez la liste et transformez les articles cochés en facture.", "Calcul automatique du coût estimé restant."),
            GuideStepItem(6, "Rapports & Relevés (Rapports)", "Consultez les graphiques sur 6 mois, filtrez par période ou boutique et exportez en PDF/CSV ou impression.", "Sélectionnez une boutique pour afficher son relevé détaillé."),
            GuideStepItem(7, "Sauvegarde chiffrée & E-mail (Sauvegarde)", "La sauvegarde de fin de journée conserve uniquement la dernière copie, et vous pouvez envoyer/restaurer via votre e-mail.", "Touchez une pièce jointe dans votre boîte e-mail pour restaurer.") ,
            GuideStepItem(8, "Sécurité, Langue & Thème (Paramètres)", "Configurez PIN, biométrie, rappels, devise, thème clair/sombre et langue AR/EN/FR.", "Pensez à définir une phrase de récupération pour votre PIN.")
        ),
        acceptAcknowledgeLabel = "Votre confidentialité et votre tranquillité financière restent notre priorité.",
        quickSettingsBtn = "Paramètres & Sécurité"
    )
}
