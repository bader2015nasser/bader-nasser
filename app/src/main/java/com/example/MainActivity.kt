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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import com.example.data.util.AppLanguage
import com.example.data.util.AppStrings
import com.example.data.util.BiometricAuthHelper
import com.example.data.util.LocalAppStrings
import com.example.data.util.stringsForLanguage
import com.example.ui.AppSection
import com.example.ui.HesabUiState
import com.example.ui.HesabViewModel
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
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PersonalDebtsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.HesabAlBaytTheme
import com.example.ui.theme.HesabTheme
import com.example.ui.theme.NavyPrimary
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
                fontStyleMode = uiState.settings.fontStyleMode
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

private data class NavDestination(
    val section: AppSection,
    val label: String
)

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

    val showStartupDhikr = !dhikrDismissed &&
        uiState.initialLockChecked &&
        !uiState.isLocked

    val hiddenSections = uiState.settings.hiddenSections
    val bottomNavConfig = uiState.settings.bottomNavSections
    val primaryNavItems = remember(str, hiddenSections, bottomNavConfig) {
        val labelFor: (AppSection) -> String = { sec ->
            when (sec) {
                AppSection.DASHBOARD -> str.navDashboard
                AppSection.TRANSACTIONS -> str.navTransactions
                AppSection.PERSONAL_DEBTS -> str.navPersonalDebtsShort
                AppSection.REPORTS -> str.navReports
                AppSection.SHOPPING_LIST -> str.navShopping
                AppSection.ANALYTICS -> str.navAnalyticsShort
                AppSection.BACKUP -> str.navBackupShort
                AppSection.SETTINGS -> str.navSettings
                AppSection.ABOUT -> str.navAboutShort
                AppSection.SHOPS -> str.navTransactions
            }
        }
        AppSettings.sanitizeBottomNavSections(bottomNavConfig)
            .mapNotNull { name -> runCatching { AppSection.valueOf(name) }.getOrNull() }
            .filter { sec ->
                sec != AppSection.SHOPS &&
                    (sec == AppSection.DASHBOARD || sec == AppSection.SETTINGS || sec.name !in hiddenSections)
            }
            .map { sec -> NavDestination(sec, labelFor(sec)) }
    }

    val topMenuPrimaryItems = remember(str, hiddenSections) {
        listOf(
            NavDestination(AppSection.DASHBOARD, str.navDashboard),
            NavDestination(AppSection.TRANSACTIONS, str.navTransactions),
            NavDestination(AppSection.PERSONAL_DEBTS, str.personalDebtsTitle),
            NavDestination(AppSection.SHOPPING_LIST, str.navShopping),
            NavDestination(AppSection.REPORTS, str.navReports)
        ).filter { it.section == AppSection.DASHBOARD || it.section.name !in hiddenSections }
    }

    val topMenuUtilityItems = remember(str, hiddenSections) {
        listOf(
            NavDestination(AppSection.ANALYTICS, str.navAnalytics),
            NavDestination(AppSection.BACKUP, str.navBackup),
            NavDestination(AppSection.ABOUT, str.navAbout),
            NavDestination(AppSection.SETTINGS, str.navSettings)
        ).filter { it.section == AppSection.SETTINGS || it.section.name !in hiddenSections }
    }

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
            }
        }
    }

    if (uiState.currentSection != AppSection.DASHBOARD) {
        BackHandler {
            viewModel.navigateTo(AppSection.DASHBOARD)
        }
    }

    val isSecondaryUtilityScreen =
        uiState.currentSection == AppSection.SHOPPING_LIST ||
            uiState.currentSection == AppSection.ANALYTICS ||
            uiState.currentSection == AppSection.BACKUP ||
            uiState.currentSection == AppSection.SETTINGS ||
            uiState.currentSection == AppSection.ABOUT

    val topBarBg = if (hc.isDark) hc.bg else NavyPrimary
    val navBarBg = if (hc.isDark) hc.card else MaterialTheme.colorScheme.surface

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = hc.bg,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                                if (isSecondaryUtilityScreen) {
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
                                                AppSection.PERSONAL_DEBTS -> str.personalDebtsTitle
                                                AppSection.SHOPPING_LIST -> str.navShopping
                                                AppSection.ANALYTICS -> str.navAnalytics
                                                AppSection.BACKUP -> str.navBackup
                                                AppSection.SETTINGS -> str.navSettings
                                                AppSection.ABOUT -> str.navAbout
                                                else -> str.appName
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
                                Box(modifier = Modifier.padding(end = 4.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (topMenuExpanded) hc.gold.copy(alpha = 0.22f) else Color(0x1FFFFFFF),
                                        border = BorderStroke(
                                            1.dp,
                                            if (topMenuExpanded) hc.gold else Color(0x33FFFFFF)
                                        )
                                    ) {
                                        IconButton(
                                            onClick = { topMenuExpanded = true },
                                            modifier = Modifier.testTag("top_hidden_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Menu,
                                                contentDescription = str.navSettings,
                                                tint = if (topMenuExpanded) hc.gold else Color(0xFFF8FAFC)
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
                                            .widthIn(min = 240.dp, max = 300.dp)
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

                                        topMenuPrimaryItems.forEach { item ->
                                            val isSelected = uiState.currentSection == item.section
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = item.label,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) hc.gold else hc.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    RealisticSectionIcon(
                                                        section = item.section,
                                                        size = 26.dp
                                                    )
                                                },
                                                trailingIcon = if (isSelected) {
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
                                                    viewModel.navigateTo(item.section)
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("menu_nav_${item.section.name.lowercase()}")
                                            )
                                        }

                                        HorizontalDivider(color = hc.cardBorder)

                                        topMenuUtilityItems.forEach { item ->
                                            val isSelected = uiState.currentSection == item.section
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = item.label,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) hc.gold else hc.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    RealisticSectionIcon(
                                                        section = item.section,
                                                        size = 26.dp
                                                    )
                                                },
                                                trailingIcon = if (isSelected) {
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
                                                    viewModel.navigateTo(item.section)
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("menu_nav_${item.section.name.lowercase()}")
                                            )
                                        }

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
                        )
                        if (hc.isDark) {
                            HorizontalDivider(color = hc.cardBorder)
                        }
                    }
                },
                bottomBar = {
                    if (!useRail && primaryNavItems.size > 1) {
                        val selectedLabelColor = if (hc.isDark) Color(0xFFFBBF24) else Color(0xFF153956)
                        val unselectedLabelColor = if (hc.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                        val scrollableBar = primaryNavItems.size > 5
                        Surface(
                            color = navBarBg,
                            tonalElevation = if (hc.isDark) 0.dp else 4.dp,
                            shadowElevation = if (hc.isDark) 0.dp else 6.dp
                        ) {
                            Column {
                                HorizontalDivider(color = hc.cardBorder)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .let { baseMod ->
                                            if (scrollableBar) baseMod.horizontalScroll(rememberScrollState()) else baseMod
                                        }
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    primaryNavItems.forEach { item ->
                                        val isSelected = uiState.currentSection == item.section
                                        val itemModifier = if (scrollableBar) {
                                            Modifier.widthIn(min = 74.dp, max = 96.dp)
                                        } else {
                                            Modifier.weight(1f)
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = itemModifier
                                                .heightIn(min = 58.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { viewModel.navigateTo(item.section) }
                                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                                .testTag("bottom_nav_${item.section.name.lowercase()}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        if (isSelected) hc.gold.copy(alpha = 0.22f) else Color.Transparent
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                RealisticSectionIcon(
                                                    section = item.section,
                                                    size = if (isSelected) 30.dp else 27.dp
                                                )
                                            }
                                            Text(
                                                text = item.label,
                                                fontSize = if (scrollableBar) 10.5.sp else 11.5.sp,
                                                lineHeight = 13.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isSelected) selectedLabelColor else unselectedLabelColor,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                softWrap = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = navBarBg,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            val selectedRailLabel = if (hc.isDark) Color(0xFFFBBF24) else Color(0xFF153956)
                            val unselectedRailLabel = if (hc.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                            val railColors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.Unspecified,
                                selectedTextColor = selectedRailLabel,
                                indicatorColor = hc.gold.copy(alpha = 0.22f),
                                unselectedIconColor = Color.Unspecified,
                                unselectedTextColor = unselectedRailLabel
                            )
                            primaryNavItems.forEach { item ->
                                val isSelected = uiState.currentSection == item.section
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(item.section) },
                                    colors = railColors,
                                    icon = {
                                        RealisticSectionIcon(
                                            section = item.section,
                                            size = if (isSelected) 30.dp else 27.dp
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            val primarySet = primaryNavItems.map { it.section }.toSet()
                            if (AppSection.SHOPPING_LIST !in primarySet && AppSection.SHOPPING_LIST.name !in hiddenSections) {
                                NavigationRailItem(
                                    selected = uiState.currentSection == AppSection.SHOPPING_LIST,
                                    onClick = { viewModel.navigateTo(AppSection.SHOPPING_LIST) },
                                    colors = railColors,
                                    icon = { RealisticSectionIcon(AppSection.SHOPPING_LIST, size = 26.dp) },
                                    label = { Text(str.navShopping, textAlign = TextAlign.Center, maxLines = 2) }
                                )
                            }
                            if (AppSection.ANALYTICS !in primarySet && AppSection.ANALYTICS.name !in hiddenSections) {
                                NavigationRailItem(
                                    selected = uiState.currentSection == AppSection.ANALYTICS,
                                    onClick = { viewModel.navigateTo(AppSection.ANALYTICS) },
                                    colors = railColors,
                                    icon = { RealisticSectionIcon(AppSection.ANALYTICS, size = 26.dp) },
                                    label = { Text(str.navAnalyticsShort, textAlign = TextAlign.Center, maxLines = 2) }
                                )
                            }
                            if (AppSection.ABOUT !in primarySet && AppSection.ABOUT.name !in hiddenSections) {
                                NavigationRailItem(
                                    selected = uiState.currentSection == AppSection.ABOUT,
                                    onClick = { viewModel.navigateTo(AppSection.ABOUT) },
                                    colors = railColors,
                                    icon = { RealisticSectionIcon(AppSection.ABOUT, size = 26.dp) },
                                    label = { Text(str.navAboutShort, textAlign = TextAlign.Center, maxLines = 2) }
                                )
                            }
                            if (AppSection.BACKUP !in primarySet && AppSection.BACKUP.name !in hiddenSections) {
                                NavigationRailItem(
                                    selected = uiState.currentSection == AppSection.BACKUP,
                                    onClick = { viewModel.navigateTo(AppSection.BACKUP) },
                                    colors = railColors,
                                    icon = { RealisticSectionIcon(AppSection.BACKUP, size = 26.dp) },
                                    label = { Text(str.navBackupShort, textAlign = TextAlign.Center, maxLines = 2) }
                                )
                            }
                            if (AppSection.SETTINGS !in primarySet) {
                                NavigationRailItem(
                                    selected = uiState.currentSection == AppSection.SETTINGS,
                                    onClick = { viewModel.navigateTo(AppSection.SETTINGS) },
                                    colors = railColors,
                                    icon = { RealisticSectionIcon(AppSection.SETTINGS, size = 26.dp) },
                                    label = { Text(str.navSettings, textAlign = TextAlign.Center, maxLines = 2) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(hc.bg),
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
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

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
    viewModel: HesabViewModel
) {
    when (section) {
        AppSection.DASHBOARD -> DashboardScreen(
            uiState = uiState,
            onOpenBackup = { viewModel.navigateTo(AppSection.BACKUP) },
            onOpenAddShop = { viewModel.openAddShop() },
            onOpenShops = { viewModel.navigateTo(AppSection.TRANSACTIONS) },
            onOpenQuickTransaction = { viewModel.openQuickTransaction(it) },
            onOpenAnalytics = { viewModel.navigateTo(AppSection.ANALYTICS) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onQuickPay = { viewModel.openQuickPay(it) },
            onPostRecurring = { viewModel.postRecurringExpense(it) },
            onPostAllDueRecurring = { viewModel.postAllDueRecurring() },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onOpenSettings = { viewModel.navigateTo(AppSection.SETTINGS) },
            onOpenTransactions = { viewModel.navigateTo(AppSection.TRANSACTIONS) },
            onOpenPersonalDebts = { viewModel.navigateTo(AppSection.PERSONAL_DEBTS) }
        )

        AppSection.SHOPS, AppSection.TRANSACTIONS -> TransactionsScreen(
            uiState = uiState,
            mediaStorage = viewModel.repository.mediaStorage,
            onSelectTab = { viewModel.setTransactionTab(it) },
            onSelectPurchaseShop = { viewModel.selectPurchaseShop(it) },
            onSelectPaymentShop = { viewModel.selectPaymentShop(it) },
            onQuickPayShop = { viewModel.openQuickPay(it) },
            onOpenShopPurchases = { shopId, showHistoryFirst ->
                viewModel.openPurchaseForShop(shopId, showHistoryFirst)
            },
            onSaveShop = { name, cat, phone, openRaw, due ->
                viewModel.saveShop(name, cat, phone, openRaw, due)
            },
            onEditShop = { viewModel.startEditShop(it) },
            onCancelEditShop = { viewModel.cancelEditShop() },
            onDeleteShop = { viewModel.deleteShop(it) },
            onAddShopCategory = { viewModel.addShopCategory(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onShareShop = { viewModel.shareShopSummary(it) },
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) },
            onConsumePrefilledPayShop = { viewModel.consumePrefilledPayShopId() },
            onConsumePrefilledPurchaseDesc = { viewModel.consumePrefilledPurchaseDesc() },
            onConsumePrefilledExpense = { viewModel.consumePrefilledExpense() },
            onSavePurchase = { shopId, date, desc, amountRaw, paidRaw, removeExisting ->
                viewModel.savePurchase(shopId, date, desc, amountRaw, paidRaw, removeExisting)
            },
            onEditPurchase = { viewModel.startEditPurchase(it) },
            onRepeatPurchase = { viewModel.repeatPurchase(it) },
            onCancelEditPurchase = { viewModel.cancelEditPurchase() },
            onDeletePurchase = { viewModel.deletePurchase(it) },
            onSavePayment = { shopId, date, amountRaw, note, removeExisting ->
                viewModel.savePayment(shopId, date, amountRaw, note, removeExisting)
            },
            onEditPayment = { viewModel.startEditPayment(it) },
            onCancelEditPayment = { viewModel.cancelEditPayment() },
            onDeletePayment = { viewModel.deletePayment(it) },
            onSaveExpense = { cat, date, desc, amountRaw, removeExisting ->
                viewModel.saveExpense(cat, date, desc, amountRaw, removeExisting)
            },
            onEditExpense = { viewModel.startEditExpense(it) },
            onRepeatExpense = { viewModel.repeatExpense(it) },
            onCancelEditExpense = { viewModel.cancelEditExpense() },
            onDeleteExpense = { viewModel.deleteExpense(it) },
            onAddExpenseCategory = { viewModel.addExpenseCategory(it) },
            onSaveRecurringExpense = { id, title, cat, amt, day, active ->
                viewModel.saveRecurringExpense(id, title, cat, amt, day, active)
            },
            onToggleRecurringActive = { id, active -> viewModel.toggleRecurringActive(id, active) },
            onDeleteRecurringExpense = { viewModel.deleteRecurringExpense(it) },
            onPostRecurringExpense = { viewModel.postRecurringExpense(it) },
            onAttachReceipt = { kind, uri -> viewModel.attachReceiptFromUri(kind, uri) },
            onClearDraftReceipt = { viewModel.clearDraftReceipt(it) },
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) },
            onPurchasesSearchChange = { viewModel.setPurchasesSearch(it) },
            onPurchasesFilterChange = { viewModel.setPurchasesFilter(it) },
            onPurchasesShopFilterChange = { viewModel.setPurchasesShopFilter(it) },
            onLoadMorePurchases = { viewModel.loadMorePurchases() },
            onPaymentsSearchChange = { viewModel.setPaymentsSearch(it) },
            onPaymentsFilterChange = { viewModel.setPaymentsFilter(it) },
            onLoadMorePayments = { viewModel.loadMorePayments() },
            onExpensesSearchChange = { viewModel.setExpensesSearch(it) },
            onExpensesFilterChange = { viewModel.setExpensesFilter(it) },
            onExpensesCategoryFilterChange = { viewModel.setExpensesCategoryFilter(it) },
            onLoadMoreExpenses = { viewModel.loadMoreExpenses() }
        )

        AppSection.SHOPPING_LIST -> ShoppingListScreen(
            uiState = uiState,
            onAddItem = { name, qty, price -> viewModel.addShoppingItem(name, qty, price) },
            onToggleItem = { id, done -> viewModel.toggleShoppingItem(id, done) },
            onDeleteItem = { viewModel.deleteShoppingItem(it) },
            onTransferDoneToPurchase = { viewModel.transferDoneItemsToPurchase() },
            onClearDoneItems = { viewModel.clearDoneShoppingItems() },
            onShareShoppingList = { viewModel.shareShoppingListText() }
        )

        AppSection.PERSONAL_DEBTS -> PersonalDebtsScreen(
            uiState = uiState,
            mediaStorage = viewModel.repository.mediaStorage,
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
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) }
        )

        AppSection.REPORTS -> ReportsScreen(
            uiState = uiState,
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
            onViewReceipt = { id, title, sub -> viewModel.openReceiptViewer(id, title, sub) }
        )

        AppSection.ANALYTICS -> AnalyticsScreen(
            uiState = uiState,
            onQuickPay = { viewModel.openQuickPay(it) },
            onOpenShopStatement = { viewModel.openShopStatement(it) },
            onOpenReports = { viewModel.navigateTo(AppSection.REPORTS) },
            onOpenSettings = { viewModel.navigateTo(AppSection.SETTINGS) }
        )

        AppSection.BACKUP -> BackupScreen(
            uiState = uiState,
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
            onCancelRestore = { viewModel.cancelRestore() }
        )

        AppSection.SETTINGS -> SettingsScreen(
            uiState = uiState,
            onSaveGeneralSettings = { cur, budgetRaw -> viewModel.saveGeneralSettings(cur, budgetRaw) },
            onThemeModeChange = { viewModel.setThemeMode(it) },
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
            onShowExtraReportDetailsToggle = { viewModel.setShowExtraReportDetails(it) },
            onLoadSampleData = { viewModel.loadSampleData() },
            onClearAllData = { viewModel.clearAllData() },
            onOpenAbout = { viewModel.navigateTo(AppSection.ABOUT) },
            onSectionVisibilityChange = { sec, visible -> viewModel.setSectionVisible(sec, visible) },
            onShowAllSections = { viewModel.showAllSections() },
            onBottomNavSectionToggle = { sec, visible -> viewModel.setBottomNavSectionVisible(sec, visible) },
            onResetBottomNav = { viewModel.resetBottomNavSections() },
            onNotify = { msg, err -> viewModel.notifyMessage(msg, err) }
        )

        AppSection.ABOUT -> AboutGuideScreen(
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
