package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.FileInputStream
import java.io.FileOutputStream
import android.accounts.AccountManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppSettings
import com.example.data.local.DebtDirection
import com.example.data.util.AppLanguage
import com.example.data.util.BiometricAuthHelper
import com.example.data.util.DateFilterPreset
import com.example.data.util.GoogleDriveBackupClient
import com.example.data.util.LocalAppStrings
import com.example.data.util.stringsForLanguage
import com.example.ui.AppSection
import com.example.ui.HesabUiState
import com.example.ui.HesabViewModel
import com.example.ui.QuickEntryKind
import com.example.ui.UiEvent
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.HesabLogoMark
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.components.RealisticLockIcon
import com.example.ui.components.RealisticSectionIcon
import com.example.ui.components.ReceiptViewerDialog
import com.example.ui.screens.AboutGuideScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.CreditPurchasesLedgerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EntryDialogsHost
import com.example.ui.screens.ExpensesLedgerScreen
import com.example.ui.screens.OperationsLedgerScreen
import com.example.ui.screens.PaymentsLedgerScreen
import com.example.ui.screens.PersonalDebtsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.screens.ShopsScreen
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.HesabAlBaytTheme
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : FragmentActivity() {
    private val incomingBackupUriFlow = MutableStateFlow<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureIncomingBackupIntent(intent)
        setContent {
            val hesabViewModel: HesabViewModel = viewModel()
            val pendingIncomingUri by incomingBackupUriFlow.collectAsStateWithLifecycle()
            LaunchedEffect(pendingIncomingUri) {
                val uri = pendingIncomingUri ?: return@LaunchedEffect
                incomingBackupUriFlow.value = null
                hesabViewModel.handleIncomingBackupUri(uri)
            }
            val uiState by hesabViewModel.uiState.collectAsStateWithLifecycle()
            val useDarkTheme = when (uiState.settings.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }
            val appLang = AppLanguage.fromCode(uiState.settings.languageCode)
            val appStrings = stringsForLanguage(appLang.code)
            val layoutDir = if (appLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val baseDensity = LocalDensity.current
            val effectiveFontScale = if (uiState.settings.fontScale <= 0f) {
                baseDensity.fontScale.coerceIn(0.85f, 1.50f)
            } else {
                uiState.settings.fontScale.coerceIn(0.85f, 1.45f)
            }

            HesabAlBaytTheme(
                darkTheme = useDarkTheme,
                fontStyleMode = uiState.settings.fontStyleMode,
                palette = AppThemePalette.fromKey(uiState.settings.colorTheme)
            ) {
                CompositionLocalProvider(
                    LocalDensity provides Density(baseDensity.density, effectiveFontScale),
                    LocalLayoutDirection provides layoutDir,
                    LocalAppStrings provides appStrings
                ) {
                    HesabAlBaytApp(viewModel = hesabViewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureIncomingBackupIntent(intent)
    }

    private fun captureIncomingBackupIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri ->
                incomingBackupUriFlow.value = uri
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HesabAlBaytApp(
    viewModel: HesabViewModel = viewModel()
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var dhikrDismissed by rememberSaveable { mutableStateOf(false) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    var openSearchScopes by rememberSaveable { mutableStateOf(listOf<String>()) }

    val currentSearchScopeKey = uiState.currentSection.name
    val topSearchExpanded = currentSearchScopeKey in openSearchScopes
    val hasActiveFilterInScope = uiState.screenSearchQuery.isNotBlank() ||
        uiState.dateFilterPreset != DateFilterPreset.ALL
    val onToggleTopSearch: () -> Unit = {
        openSearchScopes = if (topSearchExpanded) {
            openSearchScopes - currentSearchScopeKey
        } else {
            openSearchScopes + currentSearchScopeKey
        }
    }
    val onCloseCurrentSearch: () -> Unit = {
        openSearchScopes = openSearchScopes - currentSearchScopeKey
    }

    val showStartupDhikr = !dhikrDismissed &&
        uiState.initialLockChecked &&
        !uiState.isLocked

    val coroutineScope = rememberCoroutineScope()
    var pendingExportFilePath by remember { mutableStateOf<String?>(null) }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val filePath = pendingExportFilePath
        pendingExportFilePath = null
        if (uri != null && filePath != null) {
            coroutineScope.launch(Dispatchers.IO) {
                runCatching {
                    viewModel.repository.copyFileToContentUri(File(filePath), uri)
                }.onSuccess {
                    viewModel.notifyMessage(str.toastSaved)
                }.onFailure {
                    viewModel.notifyMessage(str.backupSectionTitle, isError = true)
                }
            }
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val filePath = pendingExportFilePath
        pendingExportFilePath = null
        if (uri != null && filePath != null) {
            coroutineScope.launch(Dispatchers.IO) {
                runCatching {
                    viewModel.repository.copyFileToContentUri(File(filePath), uri)
                }.onSuccess {
                    viewModel.notifyMessage(str.toastSaved)
                }.onFailure {
                    viewModel.notifyMessage(str.exportCsvBtn, isError = true)
                }
            }
        }
    }

    val driveConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.onDriveConsentResult(result.resultCode, result.data)
    }

    val googleAccountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val selectedEmail = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        if (!selectedEmail.isNullOrBlank()) {
            viewModel.connectGoogleDrive(selectedEmail)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Toast -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.ExportJsonFile -> {
                    pendingExportFilePath = event.filePath
                    createJsonLauncher.launch(event.fileName)
                }
                is UiEvent.ExportCsvFile -> {
                    pendingExportFilePath = event.filePath
                    createCsvLauncher.launch(event.fileName)
                }
                is UiEvent.PrintReportHtml -> {
                    printReportHtml(context, event.jobName, event.html)
                }
                is UiEvent.PrintPdfFile -> {
                    printPdfFile(context, event.jobName, event.filePath)
                }
                is UiEvent.ShareJson -> {
                    val file = File(event.filePath)
                    if (file.exists()) {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_SUBJECT, "${str.navBackup} - ${str.appName}")
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, str.shareBackupBtn))
                    }
                }
                is UiEvent.ShareImage -> {
                    val file = File(event.filePath)
                    if (file.exists()) {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/jpeg"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, event.fileName))
                        }
                    }
                }
                is UiEvent.ShareText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.subject)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, event.subject))
                    }
                }
                is UiEvent.SharePdf -> {
                    val file = File(event.filePath)
                    if (file.exists()) {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_SUBJECT, event.fileName)
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, event.fileName))
                        }
                    }
                }
                is UiEvent.SendBackupEmail -> {
                    val file = File(event.filePath)
                    if (file.exists()) {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        val emailIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            if (event.email.isNotBlank()) {
                                putExtra(Intent.EXTRA_EMAIL, arrayOf(event.email))
                            }
                            putExtra(Intent.EXTRA_SUBJECT, event.subject)
                            putExtra(Intent.EXTRA_TEXT, event.bodyText)
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(emailIntent, str.sendBackupEmailBtn))
                        }.onFailure {
                            viewModel.notifyMessage(str.noEmailAppError, isError = true)
                        }
                    }
                }
                is UiEvent.RequestDriveConsent -> {
                    runCatching {
                        driveConsentLauncher.launch(
                            IntentSenderRequest.Builder(event.pendingIntent.intentSender).build()
                        )
                    }.onFailure {
                        viewModel.notifyMessage(str.driveAuthFailedMsg, isError = true)
                    }
                }
                is UiEvent.RequestGoogleAccountPicker -> {
                    runCatching {
                        googleAccountPickerLauncher.launch(
                            GoogleDriveBackupClient.buildGoogleAccountChooserIntent()
                        )
                    }.onFailure {
                        viewModel.connectGoogleDrive(null)
                    }
                }
            }
        }
    }

    if (uiState.currentSection != AppSection.DASHBOARD) {
        BackHandler {
            viewModel.navigateTo(AppSection.DASHBOARD)
        }
    }

    val showBackButton = uiState.currentSection != AppSection.DASHBOARD
    val topBarBg = hc.topBarBg

    val visibleNavSections = remember(uiState.settings.bottomNavSections) {
        AppSettings.sanitizeBottomNavSections(uiState.settings.bottomNavSections).mapNotNull { key ->
            AppSection.entries.firstOrNull { it.name == key }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val darkNavBg = hc.navBarBg

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = hc.bg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && visibleNavSections.isNotEmpty()) {
                    HesabDarkBottomBar(
                        sections = visibleNavSections,
                        currentSection = uiState.currentSection,
                        backgroundColor = darkNavBg,
                        onSelectSection = { viewModel.navigateTo(it) },
                        sectionLabel = { sec -> sectionShortLabel(sec, str) }
                    )
                }
            },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = topBarBg,
                            titleContentColor = Color(0xFFF8FAFC),
                            navigationIconContentColor = Color(0xFFF8FAFC),
                            actionIconContentColor = Color(0xFFF8FAFC)
                        ),
                        navigationIcon = {
                            if (showBackButton) {
                                IconButton(
                                    onClick = { viewModel.navigateTo(AppSection.DASHBOARD) },
                                    modifier = Modifier.testTag("top_back_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = str.backToHome
                                    )
                                }
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HesabLogoMark(size = 38.dp)
                                Column {
                                    Text(
                                        text = when (uiState.currentSection) {
                                            AppSection.SHOPS -> str.tileShops
                                            AppSection.OPERATIONS, AppSection.TRANSACTIONS -> str.tileOperations
                                            AppSection.CREDIT_PURCHASES -> str.tileCreditPurchases
                                            AppSection.PAYMENTS_LOG -> str.tilePaymentsLog
                                            AppSection.EXPENSES_LOG -> str.tileExpensesLog
                                            AppSection.PERSONAL_DEBTS -> str.personalDebtsTitle
                                            AppSection.DEBTS_OWED_TO_ME -> str.tileDebtForYou
                                            AppSection.DEBTS_OWED_BY_ME -> str.tileDebtOnYou
                                            AppSection.REPORTS -> str.navReports
                                            AppSection.SHOPPING_LIST -> str.navShopping
                                            AppSection.ANALYTICS -> str.navAnalytics
                                            AppSection.BACKUP -> str.navBackup
                                            AppSection.SETTINGS -> str.navSettings
                                            AppSection.ABOUT -> str.navAbout
                                            AppSection.DASHBOARD -> str.appName
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF8FAFC),
                                        maxLines = 2
                                    )
                                    Text(
                                        text = str.appTagline,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE2E8F0),
                                        maxLines = 2
                                    )
                                }
                            }
                        },
                        actions = {
                            Row(
                                modifier = Modifier.padding(end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val searchActive = topSearchExpanded || hasActiveFilterInScope
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (searchActive) hc.gold.copy(alpha = 0.22f) else Color(0x1FFFFFFF),
                                    border = BorderStroke(
                                        1.dp,
                                        if (searchActive) hc.gold else Color(0x33FFFFFF)
                                    )
                                ) {
                                    Box {
                                        IconButton(
                                            onClick = onToggleTopSearch,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .testTag("top_search_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Search,
                                                contentDescription = str.searchBtnLabel,
                                                tint = if (searchActive) hc.gold else Color(0xFFF8FAFC),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        if (hasActiveFilterInScope && !topSearchExpanded) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(7.dp)
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(hc.gold)
                                            )
                                        }
                                    }
                                }

                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (topMenuExpanded) hc.gold.copy(alpha = 0.22f) else Color(0x1FFFFFFF),
                                        border = BorderStroke(
                                            1.dp,
                                            if (topMenuExpanded) hc.gold else Color(0x33FFFFFF)
                                        )
                                    ) {
                                        IconButton(
                                            onClick = { topMenuExpanded = true },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .testTag("top_hidden_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Menu,
                                                contentDescription = str.navSettings,
                                                tint = if (topMenuExpanded) hc.gold else Color(0xFFF8FAFC),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = topMenuExpanded,
                                        onDismissRequest = { topMenuExpanded = false },
                                        containerColor = hc.card,
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(1.dp, hc.cardBorder),
                                        modifier = Modifier
                                            .widthIn(min = 220.dp, max = 280.dp)
                                            .testTag("top_hidden_menu")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            HesabLogoMark(size = 28.dp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = str.appName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = hc.textPrimary
                                                )
                                                BmSoftBrandText(fontSize = 11.sp)
                                            }
                                        }
                                        HorizontalDivider(color = hc.cardBorder)

                                        if (uiState.currentSection != AppSection.DASHBOARD) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = str.navDashboard,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = hc.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    RealisticSectionIcon(
                                                        section = AppSection.DASHBOARD,
                                                        size = 26.dp
                                                    )
                                                },
                                                onClick = {
                                                    topMenuExpanded = false
                                                    viewModel.navigateTo(AppSection.DASHBOARD)
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("menu_nav_dashboard")
                                            )
                                        }

                                        val settingsSelected = uiState.currentSection == AppSection.SETTINGS
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = str.navSettings,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (settingsSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (settingsSelected) hc.gold else hc.textPrimary
                                                )
                                            },
                                            leadingIcon = {
                                                RealisticSectionIcon(
                                                    section = AppSection.SETTINGS,
                                                    size = 26.dp
                                                )
                                            },
                                            trailingIcon = if (settingsSelected) {
                                                {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(hc.gold)
                                                    )
                                                }
                                            } else null,
                                            onClick = {
                                                topMenuExpanded = false
                                                viewModel.navigateTo(AppSection.SETTINGS)
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("menu_nav_settings")
                                        )

                                        if (uiState.settings.pinCode.isNotEmpty()) {
                                            HorizontalDivider(color = hc.cardBorder)
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = str.lockApp,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = hc.gold
                                                    )
                                                },
                                                leadingIcon = { RealisticLockIcon(size = 24.dp) },
                                                onClick = {
                                                    topMenuExpanded = false
                                                    viewModel.lockNow()
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("menu_lock_button")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    )
                    if (hc.isDark) {
                        HorizontalDivider(color = hc.cardBorder)
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(hc.bg)
            ) {
                if (useRail && visibleNavSections.isNotEmpty()) {
                    HesabDarkSideRail(
                        sections = visibleNavSections,
                        currentSection = uiState.currentSection,
                        backgroundColor = darkNavBg,
                        onSelectSection = { viewModel.navigateTo(it) },
                        sectionLabel = { sec -> sectionShortLabel(sec, str) }
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            AnimatedContent(
                                targetState = uiState.currentSection,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(220)) togetherWith
                                        fadeOut(animationSpec = tween(160))
                                },
                                label = "section_transition"
                            ) { section ->
                                MainContentRouter(
                                    section = section,
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    searchExpanded = topSearchExpanded,
                                    onCloseSearch = onCloseCurrentSearch
                                )
                            }
                        }
                    }
                }
            }
        }

        EntryDialogsHost(
            uiState = uiState,
            viewModel = viewModel
        )

        uiState.viewingReceipt?.let { (receipt, titles) ->
            ReceiptViewerDialog(
                receipt = receipt,
                title = titles.first,
                subtitle = titles.second,
                onShareImage = { viewModel.shareReceiptImage(receipt.filePath, receipt.fileName) },
                onDismiss = { viewModel.closeReceiptViewer() }
            )
        }

        uiState.viewingPdfPreview?.let { pdf ->
            PdfPreviewDialog(
                filePath = pdf.filePath,
                title = pdf.title,
                onSharePdf = { viewModel.sharePreviewPdf(pdf.filePath, pdf.fileName) },
                onPrintPdf = { viewModel.printPreviewPdf(pdf.filePath, pdf.title) },
                onDismiss = { viewModel.closePdfPreview() }
            )
        }

        AnimatedVisibility(
            visible = uiState.initialLockChecked && uiState.isLocked,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val fragmentActivity = context as? FragmentActivity
            val canUseBiometric = remember(context) { BiometricAuthHelper.canUseBiometric(context) }
            LockScreenOverlay(
                hasRecoveryPhrase = uiState.settings.pinRecoveryAnswer.isNotEmpty(),
                cooldownSecondsLeft = uiState.cooldownSecondsLeft,
                pinError = uiState.pinError,
                biometricEnabled = uiState.settings.biometricEnabled,
                canUseBiometric = canUseBiometric && fragmentActivity != null,
                onBiometricRequest = {
                    if (fragmentActivity != null) {
                        BiometricAuthHelper.authenticate(
                            activity = fragmentActivity,
                            title = str.appName,
                            onSuccess = { viewModel.unlockViaBiometric() },
                            onError = { msg -> viewModel.notifyMessage(msg, isError = true) }
                        )
                    }
                },
                onUnlockAttempt = { viewModel.attemptUnlock(it) },
                onVerifyRecovery = { viewModel.verifyRecoveryAndUnlock(it) },
                onResetApp = { viewModel.resetAppFromLock() }
            )
        }
        AnimatedVisibility(
            visible = showStartupDhikr,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(550))
        ) {
            StartupDhikrOverlay(
                line1 = AppSettings.DEFAULT_DHIKR_LINE1,
                line2 = AppSettings.DEFAULT_DHIKR_LINE2,
                line3 = AppSettings.DEFAULT_DHIKR_LINE3,
                startButtonLabel = str.startUsingAppBtn,
                onDismiss = { dhikrDismissed = true }
            )
        }
    }
}

@Composable
private fun StartupDhikrOverlay(
    line1: String,
    line2: String,
    line3: String,
    startButtonLabel: String,
    onDismiss: () -> Unit
) {
    val lines = listOf(line1, line2, line3).filter { it.isNotBlank() }
    if (lines.isEmpty()) return
    val hc = HesabTheme.colors
    val backdropInteractionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB80B131E))
            .clickable(
                interactionSource = backdropInteractionSource,
                indication = null,
                onClick = {}
            )
            .padding(24.dp)
            .testTag("startup_dhikr_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101C2C)),
            border = BorderStroke(1.5.dp, Color(0xFFE5B54B))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HesabLogoMark(size = 56.dp)
                if (line1.isNotBlank()) {
                    Text(
                        text = line1,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE5B54B),
                        textAlign = TextAlign.Center
                    )
                }
                if (line2.isNotBlank()) {
                    Text(
                        text = line2,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF8FAFC),
                        textAlign = TextAlign.Center
                    )
                }
                if (line3.isNotBlank()) {
                    Text(
                        text = line3,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF22C55E),
                        textAlign = TextAlign.Center
                    )
                }
                BmSoftBrandText(fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = hc.gold,
                        contentColor = hc.onGold
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("start_using_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = startButtonLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MainContentRouter(
    section: AppSection,
    uiState: HesabUiState,
    viewModel: HesabViewModel,
    searchExpanded: Boolean,
    onCloseSearch: () -> Unit
) {
    when (section) {
        AppSection.DASHBOARD -> DashboardScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onNavigateSection = { viewModel.navigateTo(it) },
            onOpenQuickEntry = { viewModel.openQuickEntryDialog(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onQuickPay = { viewModel.openQuickPay(it) },
            onPostAllDueRecurring = { viewModel.postAllDueRecurring() },
            onPreviewDashboardReport = { viewModel.previewSectionReport(AppSection.DASHBOARD) },
            onPrintDashboardReport = { viewModel.printSectionReport(AppSection.DASHBOARD) },
            onShareDashboardPdf = { viewModel.shareSectionReportPdf(AppSection.DASHBOARD) },
            onShareDashboardText = { viewModel.shareSectionReportText(AppSection.DASHBOARD) }
        )

        AppSection.SHOPS -> ShopsScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onOpenAddShop = { viewModel.openAddShop() },
            onNewInvoice = { viewModel.openPurchaseForShop(it, showHistoryFirst = false) },
            onEditShop = { viewModel.startEditShop(it) },
            onDeleteShop = { viewModel.deleteShop(it) },
            onQuickPay = { viewModel.openQuickPay(it) },
            onOpenStatement = { viewModel.openShopStatement(it) },
            onShareShop = { viewModel.shareShopSummary(it) },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.SHOPS) },
            onPrintReport = { viewModel.printSectionReport(AppSection.SHOPS) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.SHOPS) },
            onShareText = { viewModel.shareSectionReportText(AppSection.SHOPS) }
        )

        AppSection.OPERATIONS, AppSection.TRANSACTIONS -> OperationsLedgerScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onOpenQuickEntry = { viewModel.openQuickEntryDialog(it) },
            onEditOperation = { kind, id -> viewModel.startEditOperationByKind(kind, id) },
            onPayPurchase = { viewModel.payPurchaseById(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onDeleteOperation = { kind, id -> viewModel.deleteOperationByKind(kind, id) },
            onLoadMore = { viewModel.loadMoreOperations() },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.OPERATIONS) },
            onPrintReport = { viewModel.printSectionReport(AppSection.OPERATIONS) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.OPERATIONS) },
            onShareText = { viewModel.shareSectionReportText(AppSection.OPERATIONS) }
        )

        AppSection.CREDIT_PURCHASES -> CreditPurchasesLedgerScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onOpenAddPurchase = { viewModel.openQuickEntryDialog(QuickEntryKind.PURCHASE) },
            onQuickPayShop = { viewModel.openQuickPay(it) },
            onEditPurchase = { viewModel.startEditPurchase(it) },
            onRepeatPurchase = { viewModel.repeatPurchase(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onDeletePurchase = { viewModel.deletePurchase(it) },
            onLoadMore = { viewModel.loadMorePurchases() },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.CREDIT_PURCHASES) },
            onPrintReport = { viewModel.printSectionReport(AppSection.CREDIT_PURCHASES) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.CREDIT_PURCHASES) },
            onShareText = { viewModel.shareSectionReportText(AppSection.CREDIT_PURCHASES) }
        )

        AppSection.PAYMENTS_LOG -> PaymentsLedgerScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onOpenAddPayment = { viewModel.openQuickEntryDialog(QuickEntryKind.PAYMENT) },
            onEditPayment = { viewModel.startEditPayment(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onDeletePayment = { viewModel.deletePayment(it) },
            onLoadMore = { viewModel.loadMorePayments() },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.PAYMENTS_LOG) },
            onPrintReport = { viewModel.printSectionReport(AppSection.PAYMENTS_LOG) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.PAYMENTS_LOG) },
            onShareText = { viewModel.shareSectionReportText(AppSection.PAYMENTS_LOG) }
        )

        AppSection.EXPENSES_LOG -> ExpensesLedgerScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onCategoryFilterChange = { viewModel.setExpensesCategoryFilter(it) },
            onOpenAddExpense = { viewModel.openQuickEntryDialog(QuickEntryKind.EXPENSE) },
            onEditExpense = { viewModel.startEditExpense(it) },
            onRepeatExpense = { viewModel.repeatExpense(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onDeleteExpense = { viewModel.deleteExpense(it) },
            onSaveRecurringExpense = { id, title, cat, amt, day, active ->
                viewModel.saveRecurringExpense(id, title, cat, amt, day, active)
            },
            onToggleRecurringActive = { id, active -> viewModel.toggleRecurringActive(id, active) },
            onDeleteRecurringExpense = { viewModel.deleteRecurringExpense(it) },
            onPostRecurringExpense = { viewModel.postRecurringExpense(it) },
            onLoadMore = { viewModel.loadMoreExpenses() },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.EXPENSES_LOG) },
            onPrintReport = { viewModel.printSectionReport(AppSection.EXPENSES_LOG) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.EXPENSES_LOG) },
            onShareText = { viewModel.shareSectionReportText(AppSection.EXPENSES_LOG) }
        )

        AppSection.SHOPPING_LIST -> ShoppingListScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onAddItem = { name, qty, price -> viewModel.addShoppingItem(name, qty, price) },
            onToggleItem = { id, done -> viewModel.toggleShoppingItem(id, done) },
            onDeleteItem = { viewModel.deleteShoppingItem(it) },
            onTransferDoneToPurchase = { viewModel.transferDoneItemsToPurchase() },
            onClearDoneItems = { viewModel.clearDoneShoppingItems() },
            onShareShoppingList = { viewModel.shareShoppingListText() },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.SHOPPING_LIST) },
            onPrintReport = { viewModel.printSectionReport(AppSection.SHOPPING_LIST) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.SHOPPING_LIST) },
            onShareText = { viewModel.shareSectionReportText(AppSection.SHOPPING_LIST) }
        )

        AppSection.PERSONAL_DEBTS, AppSection.DEBTS_OWED_TO_ME, AppSection.DEBTS_OWED_BY_ME -> PersonalDebtsScreen(
            uiState = uiState,
            mediaStorage = viewModel.repository.mediaStorage,
            forcedDirection = when (section) {
                AppSection.DEBTS_OWED_TO_ME -> DebtDirection.OWED_TO_ME
                AppSection.DEBTS_OWED_BY_ME -> DebtDirection.OWED_BY_ME
                else -> null
            },
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onSavePersonalDebt = { name, phone, dir, cat, amtRaw, date, dueDate, notes, removeExisting ->
                viewModel.savePersonalDebt(name, phone, dir, cat, amtRaw, date, dueDate, notes, removeExisting)
            },
            onEditPersonalDebt = { viewModel.startEditPersonalDebt(it) },
            onCancelEditPersonalDebt = { viewModel.cancelEditPersonalDebt() },
            onDeletePersonalDebt = { viewModel.deletePersonalDebt(it) },
            onSavePayment = { summary, amtRaw, date, note, issueAfter ->
                viewModel.savePersonalDebtPayment(summary, amtRaw, date, note, issueAfter)
            },
            onDeletePayment = { viewModel.deletePersonalDebtPayment(it) },
            onIssueVoucherPdf = { summary, payment -> viewModel.issueDebtVoucherPdf(summary, payment) },
            onPreviewVoucherPdf = { summary, payment -> viewModel.previewDebtVoucherPdf(summary, payment) },
            onPrintVoucher = { summary, payment -> viewModel.printDebtVoucher(summary, payment) },
            onIssueVoucherText = { summary, payment -> viewModel.issueDebtVoucherText(summary, payment) },
            onSharePersonReportText = { name, summaries -> viewModel.sharePersonDebtReportText(name, summaries) },
            onPrintPersonReport = { name, summaries -> viewModel.printPersonDebtReport(name, summaries) },
            onSharePersonReportPdf = { name, summaries -> viewModel.sharePersonDebtReportPdf(name, summaries) },
            onPreviewPersonReportPdf = { name, summaries -> viewModel.previewPersonDebtReportPdf(name, summaries) },
            onAttachReceipt = { kind, uri -> viewModel.attachReceiptFromUri(kind, uri) },
            onClearDraftReceipt = { viewModel.clearDraftReceipt(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) },
            onPreviewReport = { viewModel.previewSectionReport(section) },
            onPrintReport = { viewModel.printSectionReport(section) },
            onSharePdf = { viewModel.shareSectionReportPdf(section) },
            onShareText = { viewModel.shareSectionReportText(section) }
        )

        AppSection.REPORTS -> ReportsScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onReportTypeChange = { viewModel.setReportType(it) },
            onFromChange = { viewModel.setReportFrom(it) },
            onToChange = { viewModel.setReportTo(it) },
            onShopChange = { viewModel.setReportShopId(it) },
            onExpenseCategoryChange = { viewModel.setReportExpenseCategory(it) },
            onDebtDirectionChange = { viewModel.setReportDebtDirection(it) },
            onApplyPreset = { viewModel.applyReportPreset(it) },
            onPrintReport = { viewModel.printReport() },
            onExportReportCsv = { viewModel.exportReportCsv() },
            onExportStatementCsv = { viewModel.exportStatementCsv() },
            onShareStatementText = { viewModel.shareStatementText() },
            onShareReportPdf = { viewModel.shareReportPdf() },
            onPreviewReportPdf = { viewModel.previewReportPdf() },
            onOpenAnalytics = { viewModel.navigateTo(AppSection.ANALYTICS) },
            onLoadMoreStatementRows = { viewModel.loadMoreStatementRows() },
            onLoadMoreReportRows = { viewModel.loadMoreReportRows() },
            onToggleDoubleEntryBalance = { viewModel.setShowDoubleEntryBalance(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) }
        )

        AppSection.ANALYTICS -> AnalyticsScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onQuickPay = { viewModel.openQuickPay(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onOpenReports = { viewModel.navigateTo(AppSection.REPORTS) },
            onOpenSettings = { viewModel.navigateTo(AppSection.SETTINGS) },
            onPreviewReport = { viewModel.previewSectionReport(AppSection.ANALYTICS) },
            onPrintReport = { viewModel.printSectionReport(AppSection.ANALYTICS) },
            onSharePdf = { viewModel.shareSectionReportPdf(AppSection.ANALYTICS) },
            onShareText = { viewModel.shareSectionReportText(AppSection.ANALYTICS) }
        )

        AppSection.BACKUP -> BackupScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onCreateBackup = { alsoDownload, password, replaceOlder ->
                viewModel.createBackup(alsoDownload, password, replaceOlder)
            },
            onShareLatestBackup = { password -> viewModel.shareLatestBackup(password) },
            onSaveBackupEmail = { email -> viewModel.saveBackupEmail(email) },
            onSendBackupToEmail = { email, password -> viewModel.sendBackupToEmail(email, password) },
            onEmailFolderBackup = { record, email -> viewModel.emailFolderBackup(record, email) },
            onPrepareRestoreFromFolder = { viewModel.prepareRestoreFromFolder(it) },
            onDownloadFolderBackup = { viewModel.downloadFolderBackup(it) },
            onShareFolderBackup = { viewModel.shareFolderBackup(it) },
            onDeleteFolderBackup = { viewModel.deleteFolderBackup(it) },
            onPickExternalBackupUri = { viewModel.prepareRestoreFromUri(it) },
            onDecryptAndPrepareRestore = { viewModel.decryptAndPrepareRestore(it) },
            onCancelEncryptedRestore = { viewModel.cancelEncryptedRestore() },
            onConfirmRestore = { viewModel.confirmRestore() },
            onCancelRestore = { viewModel.cancelRestore() },
            onConnectGoogleDrive = { viewModel.connectGoogleDrive(null) },
            onSwitchGoogleDriveAccount = { viewModel.requestSwitchGoogleDriveAccount() },
            onDisconnectGoogleDrive = { viewModel.disconnectGoogleDrive() },
            onGoogleDriveAutoDailyToggle = { viewModel.setGoogleDriveBackupEnabled(it) },
            onGoogleDriveDeleteOldToggle = { viewModel.setGoogleDriveDeleteOldEnabled(it) },
            onUploadToGoogleDriveNow = { viewModel.uploadBackupToGoogleDriveNow() },
            onRefreshGoogleDriveBackups = { viewModel.refreshGoogleDriveBackups() },
            onRestoreFromGoogleDrive = { viewModel.prepareRestoreFromGoogleDrive(it) },
            onDeleteFromGoogleDrive = { viewModel.deleteGoogleDriveBackup(it) }
        )

        AppSection.SETTINGS -> SettingsScreen(
            uiState = uiState,
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onSaveGeneralSettings = { cur, budgetRaw -> viewModel.saveGeneralSettings(cur, budgetRaw) },
            onThemeModeChange = { viewModel.setThemeMode(it) },
            onColorThemeChange = { viewModel.setColorTheme(it) },
            onPdfColorThemeChange = { viewModel.setPdfColorTheme(it) },
            onLanguageCodeChange = { viewModel.setLanguageCode(it) },
            onFontScaleChange = { viewModel.setFontScale(it) },
            onFontStyleModeChange = { viewModel.setFontStyleMode(it) },
            onSaveCategoryBudget = { cat, limit -> viewModel.saveCategoryBudget(cat, limit) },
            onDeleteCategoryBudget = { viewModel.deleteCategoryBudget(it) },
            onSaveRecurringExpense = { id, title, cat, amt, day, active ->
                viewModel.saveRecurringExpense(id, title, cat, amt, day, active)
            },
            onToggleRecurringActive = { id, active -> viewModel.toggleRecurringActive(id, active) },
            onDeleteRecurringExpense = { viewModel.deleteRecurringExpense(it) },
            onPostRecurringExpense = { viewModel.postRecurringExpense(it) },
            onRemoveCustomShopCategory = { viewModel.removeShopCategory(it) },
            onRemoveCustomExpenseCategory = { viewModel.removeExpenseCategory(it) },
            onSavePinSettings = { pin, rec -> viewModel.savePinSettings(pin, rec) },
            onBiometricToggle = { viewModel.setBiometricEnabled(it) },
            onDisablePin = { viewModel.disablePinProtection() },
            onDueNotificationsToggle = { viewModel.setDueNotificationsEnabled(it) },
            onAutoDailyBackupToggle = { viewModel.setAutoDailyBackupEnabled(it) },
            onGoogleDriveAutoDailyToggle = { viewModel.setGoogleDriveBackupEnabled(it) },
            onGoogleDriveDeleteOldToggle = { viewModel.setGoogleDriveDeleteOldEnabled(it) },
            onOpenBackupScreen = { viewModel.navigateTo(AppSection.BACKUP) },
            onShowExtraReportDetailsToggle = { viewModel.setShowExtraReportDetails(it) },
            onShowDoubleEntryBalanceToggle = { viewModel.setShowDoubleEntryBalance(it) },
            onLoadSampleData = { viewModel.loadSampleData() },
            onClearAllData = { viewModel.clearAllData() },
            onOpenAbout = { viewModel.navigateTo(AppSection.ABOUT) },
            onDashboardTileVisibilityChange = { tile, visible -> viewModel.setDashboardTileVisible(tile, visible) },
            onShowAllSections = { viewModel.showAllSections() },
            onToggleBottomNavSection = { sec, visible -> viewModel.setBottomNavSectionVisible(sec, visible) },
            onResetBottomNavSections = { viewModel.resetBottomNavSections() },
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) }
        )

        AppSection.ABOUT -> AboutGuideScreen(
            searchExpanded = searchExpanded,
            onDismissSearch = onCloseSearch,
            searchQuery = uiState.screenSearchQuery,
            datePreset = uiState.dateFilterPreset,
            specificDateIso = uiState.specificDateIso,
            onSearchQueryChange = { viewModel.setScreenSearchQuery(it) },
            onDatePresetChange = { preset, iso -> viewModel.setDateFilterPreset(preset, iso) },
            onClearSearchAndDate = { viewModel.clearScreenSearchAndDate() },
            onOpenSettings = { viewModel.navigateTo(AppSection.SETTINGS) },
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) }
        )
    }
}

private fun printReportHtml(context: Context, jobName: String, html: String) {
    val webView = WebView(context).apply {
        settings.javaScriptEnabled = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
    }
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean = true

        override fun onPageFinished(view: WebView?, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val printAdapter = view?.createPrintDocumentAdapter(jobName) ?: return
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
}

private fun printPdfFile(context: Context, jobName: String, filePath: String) {
    val file = File(filePath)
    if (!file.exists()) return
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val adapter = object : PrintDocumentAdapter() {
        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder(file.name)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                return
            }
            runCatching {
                FileInputStream(file).use { input ->
                    FileOutputStream(destination.fileDescriptor).use { output ->
                        input.copyTo(output)
                    }
                }
            }.onSuccess {
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            }.onFailure { err ->
                callback.onWriteFailed(err.message)
            }
        }
    }
    printManager.print(jobName, adapter, PrintAttributes.Builder().build())
}

private fun isSectionNavSelected(current: AppSection, target: AppSection): Boolean =
    current == target ||
        (target == AppSection.TRANSACTIONS && current == AppSection.OPERATIONS) ||
        (target == AppSection.OPERATIONS && current == AppSection.TRANSACTIONS)

private fun sectionShortLabel(section: AppSection, str: com.example.data.util.AppStrings): String = when (section) {
    AppSection.DASHBOARD -> str.navDashboard
    AppSection.SHOPS -> str.tileShops
    AppSection.OPERATIONS, AppSection.TRANSACTIONS -> str.tileOperations
    AppSection.CREDIT_PURCHASES -> str.tileCreditPurchases
    AppSection.PAYMENTS_LOG -> str.tilePaymentsLog
    AppSection.EXPENSES_LOG -> str.tileExpensesLog
    AppSection.SHOPPING_LIST -> str.navShopping
    AppSection.PERSONAL_DEBTS -> str.navPersonalDebtsShort
    AppSection.DEBTS_OWED_TO_ME -> str.tileDebtForYou
    AppSection.DEBTS_OWED_BY_ME -> str.tileDebtOnYou
    AppSection.REPORTS -> str.navReports
    AppSection.ANALYTICS -> str.navAnalyticsShort
    AppSection.BACKUP -> str.navBackup
    AppSection.SETTINGS -> str.navSettings
    AppSection.ABOUT -> str.navAbout
}

@Composable
private fun HesabDarkBottomBar(
    sections: List<AppSection>,
    currentSection: AppSection,
    backgroundColor: Color,
    onSelectSection: (AppSection) -> Unit,
    sectionLabel: (AppSection) -> String
) {
    val hc = HesabTheme.colors
    val scrollable = sections.size > 5
    Surface(
        color = backgroundColor,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar")
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(
                color = hc.gold.copy(alpha = 0.32f),
                thickness = 1.dp
            )
            val rowModifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            }
            Row(
                modifier = rowModifier,
                horizontalArrangement = if (scrollable) Arrangement.spacedBy(4.dp) else Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                sections.forEach { sec ->
                    val selected = isSectionNavSelected(currentSection, sec)
                    val label = sectionLabel(sec)
                    val pillColor = if (selected) hc.gold.copy(alpha = 0.22f) else Color.Transparent
                    val border = if (selected) BorderStroke(1.dp, hc.gold.copy(alpha = 0.50f)) else null
                    val textColor = if (selected) hc.navBarSelectedText else Color(0xFFCBD5E1)
                    Surface(
                        onClick = { onSelectSection(sec) },
                        shape = RoundedCornerShape(14.dp),
                        color = pillColor,
                        border = border,
                        modifier = Modifier
                            .let { if (scrollable) it.widthIn(min = 72.dp, max = 96.dp) else it.weight(1f) }
                            .heightIn(min = 58.dp)
                            .testTag("bottom_nav_${sec.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            RealisticSectionIcon(section = sec, size = 24.dp)
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HesabDarkSideRail(
    sections: List<AppSection>,
    currentSection: AppSection,
    backgroundColor: Color,
    onSelectSection: (AppSection) -> Unit,
    sectionLabel: (AppSection) -> String
) {
    val hc = HesabTheme.colors
    Surface(
        color = backgroundColor,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxHeight()
            .width(96.dp)
            .testTag("side_nav_rail")
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sections.forEach { sec ->
                    val selected = isSectionNavSelected(currentSection, sec)
                    val label = sectionLabel(sec)
                    Surface(
                        onClick = { onSelectSection(sec) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) hc.gold.copy(alpha = 0.22f) else Color.Transparent,
                        border = if (selected) BorderStroke(1.dp, hc.gold.copy(alpha = 0.50f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .testTag("rail_nav_${sec.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RealisticSectionIcon(section = sec, size = 24.dp)
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) hc.navBarSelectedText else Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(hc.gold.copy(alpha = 0.25f))
            )
        }
    }
}

