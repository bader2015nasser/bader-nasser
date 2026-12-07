package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.AppSettings
import com.example.data.local.RecurringExpenseEntity
import com.example.data.util.AppLanguage
import com.example.data.util.BiometricAuthHelper
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.AppSection
import com.example.ui.HesabUiState
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DropdownSelector
import com.example.ui.components.HesabLogoMark
import com.example.ui.components.RecurringBillsDialog
import com.example.ui.components.SectionCard
import com.example.ui.theme.HesabTheme
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: HesabUiState,
    onSaveGeneralSettings: (currency: String, budgetRaw: String) -> Unit,
    onThemeModeChange: (String) -> Unit,
    onLanguageCodeChange: (String) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onFontStyleModeChange: (String) -> Unit,
    onSaveCategoryBudget: (category: String, limitRaw: String) -> Boolean,
    onDeleteCategoryBudget: (category: String) -> Unit,
    onSaveRecurringExpense: (String?, String, String, String, String, Boolean) -> Boolean,
    onToggleRecurringActive: (String, Boolean) -> Unit,
    onDeleteRecurringExpense: (String) -> Unit,
    onPostRecurringExpense: (RecurringExpenseEntity) -> Unit,
    onRemoveCustomShopCategory: (String) -> Unit,
    onRemoveCustomExpenseCategory: (String) -> Unit,
    onSavePinSettings: (pin: String, recovery: String) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onDisablePin: () -> Unit,
    onDueNotificationsToggle: (Boolean) -> Unit,
    onAutoDailyBackupToggle: (Boolean) -> Unit,
    onShowExtraReportDetailsToggle: (Boolean) -> Unit,
    onLoadSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onOpenAbout: () -> Unit,
    onSectionVisibilityChange: (AppSection, Boolean) -> Unit,
    onShowAllSections: () -> Unit,
    onBottomNavSectionToggle: (AppSection, Boolean) -> Unit = { _, _ -> },
    onResetBottomNav: () -> Unit = {},
    onNotify: (String, Boolean) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val cur = uiState.settings.currency
    val context = LocalContext.current
    val canUseBiometric = remember(context) { BiometricAuthHelper.canUseBiometric(context) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDueNotificationsToggle(true)
        } else {
            onNotify(str.dueNotificationsDesc, true)
        }
    }
    var currency by remember { mutableStateOf(uiState.settings.currency) }
    var budget by remember {
        mutableStateOf(
            if (uiState.settings.monthlyBudget > 0) FormatUtils.formatInputNumber(uiState.settings.monthlyBudget) else ""
        )
    }
    var selectedBudgetCat by remember(uiState.allExpenseCategories) {
        mutableStateOf(uiState.allExpenseCategories.firstOrNull() ?: "طعام")
    }
    var catLimitInput by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var recoveryPhrase by remember { mutableStateOf("") }
    var showSampleConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showRecurringDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.settings.currency, uiState.settings.monthlyBudget) {
        currency = uiState.settings.currency
        budget = if (uiState.settings.monthlyBudget > 0) {
            FormatUtils.formatInputNumber(uiState.settings.monthlyBudget)
        } else ""
    }

    val segColors = SegmentedButtonDefaults.colors(
        activeContainerColor = hc.gold,
        activeContentColor = hc.onGold,
        activeBorderColor = hc.gold,
        inactiveContainerColor = hc.surfaceElevated,
        inactiveContentColor = hc.textSecondary,
        inactiveBorderColor = hc.cardBorder
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(
                title = str.aboutHubCardTitle,
                trailing = { HesabLogoMark(size = 38.dp) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = str.aboutHubCardDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    Button(
                        onClick = onOpenAbout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.gold,
                            contentColor = hc.onGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_about_hub_button")
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(str.openAboutHubBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SectionCard(
                title = str.languageTitle,
                trailing = {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = hc.gold)
                }
            ) {
                val langs = AppLanguage.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    langs.forEachIndexed { idx, lang ->
                        SegmentedButton(
                            selected = uiState.settings.languageCode.equals(lang.code, ignoreCase = true),
                            onClick = { onLanguageCodeChange(lang.code) },
                            colors = segColors,
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = langs.size),
                            modifier = Modifier
                                .heightIn(min = 46.dp)
                                .testTag("lang_option_${lang.code}")
                        ) {
                            Text(lang.nativeLabel, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        item {
            val density = LocalDensity.current
            val currentScale = uiState.settings.fontScale
            val sliderScale = if (currentScale <= 0f) density.fontScale.coerceIn(0.85f, 1.40f) else currentScale.coerceIn(0.85f, 1.40f)
            val activePercent = (sliderScale * 100f).roundToInt()

            SectionCard(
                title = str.fontSettingsTitle,
                trailing = {
                    Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = hc.gold)
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str.fontSizeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = hc.textPrimary
                        )
                        Text(
                            text = if (currentScale <= 0f) "${str.fontAutoPhone} ($activePercent%)" else "$activePercent%",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = hc.gold
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            0f to str.fontAutoPhone,
                            0.90f to str.fontSmall,
                            1.02f to str.fontMedium,
                            1.18f to str.fontLarge,
                            1.32f to str.fontXLarge
                        )
                        presets.forEachIndexed { idx, (presetVal, presetLabel) ->
                            val isSelected = if (presetVal == 0f) {
                                currentScale <= 0f
                            } else {
                                currentScale > 0f && abs(currentScale - presetVal) < 0.04f
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { onFontScaleChange(presetVal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.gold,
                                    selectedLabelColor = hc.onGold,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                ),
                                label = { Text(presetLabel, textAlign = TextAlign.Center) },
                                modifier = Modifier.testTag("font_preset_$idx")
                            )
                        }
                    }

                    Slider(
                        value = sliderScale,
                        onValueChange = { onFontScaleChange((it * 20f).roundToInt() / 20f) },
                        valueRange = 0.85f..1.40f,
                        steps = 10,
                        colors = SliderDefaults.colors(
                            thumbColor = hc.gold,
                            activeTrackColor = hc.gold,
                            inactiveTrackColor = hc.surfaceElevated
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("font_scale_slider")
                    )

                    HorizontalDivider(color = hc.cardBorder)

                    Text(
                        text = str.fontStyleLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = hc.textPrimary
                    )

                    val fontStyles = listOf(
                        "MODERN" to str.fontStyleModern,
                        "SYSTEM" to str.fontStyleSystem
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        fontStyles.forEachIndexed { idx, (mode, label) ->
                            SegmentedButton(
                                selected = uiState.settings.fontStyleMode.equals(mode, ignoreCase = true),
                                onClick = { onFontStyleModeChange(mode) },
                                colors = segColors,
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = fontStyles.size),
                                modifier = Modifier
                                    .heightIn(min = 46.dp)
                                    .testTag("font_style_${mode.lowercase()}")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = hc.surfaceElevated,
                        border = BorderStroke(1.dp, hc.cardBorder)
                    ) {
                        Text(
                            text = str.fontPreviewSample,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                            color = hc.textPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = str.appearanceCurrencyBudget) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = str.appThemeLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = hc.textPrimary
                    )
                    val themes = listOf(
                        "SYSTEM" to str.themeSystem,
                        "LIGHT" to str.themeLight,
                        "DARK" to str.themeDark
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        themes.forEachIndexed { idx, (mode, label) ->
                            SegmentedButton(
                                selected = uiState.settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                colors = segColors,
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = themes.size),
                                modifier = Modifier
                                    .heightIn(min = 46.dp)
                                    .testTag("theme_mode_${mode.lowercase()}")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                            }
                        }
                    }

                    HorizontalDivider(color = hc.cardBorder)

                    OutlinedTextField(
                        value = currency,
                        onValueChange = { if (it.length <= 12) currency = it },
                        label = { Text(str.currencySymbolLabel) },
                        placeholder = { Text("ر.ي") },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_currency_input")
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormatUtils.CURRENCY_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = currency == preset,
                                onClick = { currency = preset },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.gold,
                                    selectedLabelColor = hc.onGold,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                ),
                                label = { Text(preset) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = budget,
                        onValueChange = { budget = it },
                        label = { Text(str.monthlyBudgetLabel) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_budget_input")
                    )

                    Button(
                        onClick = { onSaveGeneralSettings(currency, budget) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.gold,
                            contentColor = hc.onGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_settings_button")
                    ) {
                        Text(str.saveCurrencyBudgetBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SectionCard(title = str.categoryBudgetsSection) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DropdownSelector(
                        label = str.categoryLabel,
                        items = uiState.allExpenseCategories,
                        selectedItem = selectedBudgetCat.takeIf { it in uiState.allExpenseCategories }
                            ?: uiState.allExpenseCategories.firstOrNull(),
                        itemLabel = FormatUtils::expenseCategoryDisplay,
                        onItemSelected = { selectedBudgetCat = it }
                    )
                    OutlinedTextField(
                        value = catLimitInput,
                        onValueChange = { catLimitInput = it },
                        label = { Text(str.categoryLimitLabel) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("category_budget_limit_input")
                    )
                    Button(
                        onClick = {
                            if (onSaveCategoryBudget(selectedBudgetCat, catLimitInput)) {
                                catLimitInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.gold,
                            contentColor = hc.onGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_category_budget_button")
                    ) {
                        Text(str.saveCategoryLimitBtn, fontWeight = FontWeight.Bold)
                    }

                    if (uiState.categoryBudgets.isEmpty()) {
                        Text(
                            text = str.noCategoryBudgets,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    } else {
                        HorizontalDivider(color = hc.cardBorder)
                        uiState.categoryBudgets.forEach { cb ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${FormatUtils.expenseCategoryDisplay(cb.category)} — ${FormatUtils.money(cb.monthlyLimit, cur)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = hc.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalButton(
                                    onClick = { onDeleteCategoryBudget(cb.category) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = hc.redBadgeBg,
                                        contentColor = hc.red
                                    ),
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text(str.delete, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard(
                title = str.recurringBillsTitle,
                trailing = {
                    FilledTonalButton(
                        onClick = { showRecurringDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = hc.surfaceElevated,
                            contentColor = hc.gold
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Rounded.EventRepeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(str.manageRecurringBtn, style = MaterialTheme.typography.labelMedium)
                    }
                }
            ) {
                Text(
                    text = if (uiState.recurringExpenses.isEmpty()) {
                        str.noRecurringBills
                    } else {
                        "${uiState.recurringExpenses.size} · ${str.dueAlertsTitle}: ${uiState.dueRecurringBills.size}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = hc.textSecondary
                )
            }
        }

        item {
            SectionCard(title = str.customCategoriesTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = str.customShopCatsLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = hc.gold
                    )
                    if (uiState.settings.customShopCategories.isEmpty()) {
                        Text(
                            text = str.noCustomCats,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    } else {
                        uiState.settings.customShopCategories.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cat, style = MaterialTheme.typography.bodyMedium, color = hc.textPrimary)
                                FilledTonalButton(
                                    onClick = { onRemoveCustomShopCategory(cat) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = hc.redBadgeBg,
                                        contentColor = hc.red
                                    ),
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text(str.delete, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = hc.cardBorder)

                    Text(
                        text = str.customExpCatsLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = hc.gold
                    )
                    if (uiState.settings.customExpenseCategories.isEmpty()) {
                        Text(
                            text = str.noCustomCats,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    } else {
                        uiState.settings.customExpenseCategories.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cat, style = MaterialTheme.typography.bodyMedium, color = hc.textPrimary)
                                FilledTonalButton(
                                    onClick = { onRemoveCustomExpenseCategory(cat) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = hc.redBadgeBg,
                                        contentColor = hc.red
                                    ),
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text(str.delete, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = str.pinProtectionTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 16) newPin = it },
                        label = { Text(str.pinInputLabel) },
                        placeholder = { Text("••••") },
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_pin_input")
                    )

                    OutlinedTextField(
                        value = recoveryPhrase,
                        onValueChange = { recoveryPhrase = it },
                        label = { Text(str.recoveryInputLabel) },
                        placeholder = { Text(str.recoveryPlaceholder) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSavePinSettings(newPin, recoveryPhrase)
                                newPin = ""
                                recoveryPhrase = ""
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("save_pin_button")
                        ) {
                            Text(str.savePinBtn, fontWeight = FontWeight.Bold)
                        }

                        if (uiState.settings.pinCode.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = onDisablePin,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = hc.redBadgeBg,
                                    contentColor = hc.red
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(str.disablePinBtn)
                            }
                        }
                    }

                    HorizontalDivider(color = hc.cardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = str.biometricTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = hc.textPrimary
                            )
                            Text(
                                text = when {
                                    uiState.settings.pinCode.isEmpty() -> str.biometricNeedPin
                                    !canUseBiometric -> str.biometricUnavailable
                                    else -> str.biometricDesc
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = hc.textSecondary
                            )
                        }
                        Switch(
                            checked = uiState.settings.biometricEnabled,
                            onCheckedChange = onBiometricToggle,
                            enabled = uiState.settings.pinCode.isNotEmpty() && canUseBiometric,
                            modifier = Modifier.testTag("biometric_switch")
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = str.remindersAutoBackupTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = str.dueNotificationsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = hc.textPrimary
                            )
                            Text(
                                text = str.dueNotificationsDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = hc.textSecondary
                            )
                        }
                        Switch(
                            checked = uiState.settings.dueNotificationsEnabled,
                            onCheckedChange = { enable ->
                                if (!enable) {
                                    onDueNotificationsToggle(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onDueNotificationsToggle(true)
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onDueNotificationsToggle(true)
                                }
                            },
                            modifier = Modifier.testTag("due_notifications_switch")
                        )
                    }

                    HorizontalDivider(color = hc.cardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = str.autoBackupTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = hc.textPrimary
                            )
                            Text(
                                text = str.autoBackupDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = hc.textSecondary
                            )
                        }
                        Switch(
                            checked = uiState.settings.autoDailyBackupEnabled,
                            onCheckedChange = onAutoDailyBackupToggle,
                            modifier = Modifier.testTag("auto_backup_switch")
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = str.reportDisplaySettingsTitle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = str.showExtraReportDetailsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = hc.textPrimary
                        )
                        Text(
                            text = str.showExtraReportDetailsDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.textSecondary
                        )
                    }
                    Switch(
                        checked = uiState.settings.showExtraReportDetails,
                        onCheckedChange = onShowExtraReportDetailsToggle,
                        modifier = Modifier.testTag("show_extra_report_details_switch")
                    )
                }
            }
        }

        item {
            val bottomNavOptions = listOf(
                AppSection.TRANSACTIONS to str.navTransactions,
                AppSection.PERSONAL_DEBTS to str.navPersonalDebtsShort,
                AppSection.REPORTS to str.navReports,
                AppSection.SHOPPING_LIST to str.navShopping,
                AppSection.ANALYTICS to str.navAnalytics,
                AppSection.BACKUP to str.navBackup,
                AppSection.SETTINGS to str.navSettings,
                AppSection.ABOUT to str.navAbout
            )
            val currentBottom = uiState.settings.bottomNavSections
            val isDefaultBottom = currentBottom == AppSettings.DEFAULT_BOTTOM_NAV_SECTIONS
            SectionCard(
                title = str.bottomNavCustomizationTitle,
                trailing = if (!isDefaultBottom) {
                    {
                        TextButton(
                            onClick = onResetBottomNav,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("reset_bottom_nav_button")
                        ) {
                            Text(
                                text = str.resetBottomNavBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = hc.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else null
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = str.bottomNavCustomizationDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    Text(
                        text = str.homeAlwaysVisibleNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = hc.gold
                    )
                    HorizontalDivider(color = hc.cardBorder)
                    bottomNavOptions.forEachIndexed { idx, (sec, label) ->
                        val isInBar = sec.name in currentBottom &&
                            (sec == AppSection.SETTINGS || sec.name !in uiState.settings.hiddenSections)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isInBar) hc.textPrimary else hc.textSecondary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            Switch(
                                checked = isInBar,
                                onCheckedChange = { checked -> onBottomNavSectionToggle(sec, checked) },
                                modifier = Modifier.testTag("bottom_nav_switch_${sec.name.lowercase()}")
                            )
                        }
                        if (idx < bottomNavOptions.lastIndex) {
                            HorizontalDivider(color = hc.cardBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        item {
            val toggleableSections = listOf(
                AppSection.TRANSACTIONS to str.navTransactions,
                AppSection.PERSONAL_DEBTS to str.personalDebtsTitle,
                AppSection.SHOPPING_LIST to str.navShopping,
                AppSection.REPORTS to str.navReports,
                AppSection.ANALYTICS to str.navAnalytics,
                AppSection.BACKUP to str.navBackup,
                AppSection.ABOUT to str.navAbout
            )
            SectionCard(
                title = str.sectionVisibilityTitle,
                trailing = if (uiState.settings.hiddenSections.isNotEmpty()) {
                    {
                        TextButton(
                            onClick = onShowAllSections,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("show_all_sections_button")
                        ) {
                            Text(
                                text = str.showAllSectionsBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = hc.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else null
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = str.sectionVisibilityDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    HorizontalDivider(color = hc.cardBorder)
                    toggleableSections.forEachIndexed { idx, (sec, label) ->
                        val isVisible = sec.name !in uiState.settings.hiddenSections
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isVisible) hc.textPrimary else hc.textSecondary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            Switch(
                                checked = isVisible,
                                onCheckedChange = { checked -> onSectionVisibilityChange(sec, checked) },
                                modifier = Modifier.testTag("section_visibility_switch_${sec.name.lowercase()}")
                            )
                        }
                        if (idx < toggleableSections.lastIndex) {
                            HorizontalDivider(color = hc.cardBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        item {
            SectionCard(
                title = str.dataManagementTitle,
                borderColor = hc.redBadgeBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSampleConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sample_data_button")
                    ) {
                        Text(str.sampleDataBtn, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.red,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("clear_all_button")
                    ) {
                        Text(str.clearAllBtn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SectionCard(title = str.devInfoTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:bm.2026.soft@gmail.com"))
                                )
                            }
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Email: bm.2026.soft@gmail.com", color = hc.gold)
                    }
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/967717806060"))
                                )
                            }
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("WhatsApp: +967717806060", color = hc.green)
                    }
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/BM_2026_SOFT"))
                                )
                            }
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Telegram: @BM_2026_SOFT", color = hc.gold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    BmSoftBrandText(
                        prefix = "${str.devRights.replace("BM-SOFT®", "").trim()} ",
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showRecurringDialog) {
        RecurringBillsDialog(
            recurringExpenses = uiState.recurringExpenses,
            expenseCategories = uiState.allExpenseCategories,
            currency = cur,
            onSaveRecurring = onSaveRecurringExpense,
            onToggleActive = onToggleRecurringActive,
            onDeleteRecurring = onDeleteRecurringExpense,
            onPostNow = onPostRecurringExpense,
            onDismiss = { showRecurringDialog = false }
        )
    }

    if (showSampleConfirm) {
        ConfirmDialog(
            title = str.sampleDataBtn,
            message = str.sampleConfirmMsg,
            confirmText = str.loadBtn,
            isDestructive = false,
            onConfirm = {
                onLoadSampleData()
                showSampleConfirm = false
            },
            onDismiss = { showSampleConfirm = false }
        )
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = str.clearAllBtn,
            message = str.clearConfirmMsg,
            confirmText = str.wipeBtn,
            isDestructive = true,
            onConfirm = {
                onClearAllData()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}
