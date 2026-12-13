package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BackupRecordEntity
import com.example.data.util.DriveBackupFile
import com.example.data.util.FormatUtils
import com.example.data.util.DateFilterPreset
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GoogleDriveBackupCard
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.SectionCard
import com.example.ui.theme.HesabTheme

private enum class EncryptActionMode { DOWNLOAD, SHARE, EMAIL }

@Composable
fun BackupScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onCreateBackup: (alsoDownload: Boolean, encryptionPassword: String?, replaceOlderLocalCopies: Boolean) -> Unit,
    onShareLatestBackup: (encryptionPassword: String?) -> Unit,
    onSaveBackupEmail: (email: String) -> Boolean,
    onSendBackupToEmail: (email: String, encryptionPassword: String?) -> Unit,
    onEmailFolderBackup: (record: BackupRecordEntity, email: String) -> Unit,
    onPrepareRestoreFromFolder: (BackupRecordEntity) -> Unit,
    onDownloadFolderBackup: (BackupRecordEntity) -> Unit,
    onShareFolderBackup: (BackupRecordEntity) -> Unit,
    onDeleteFolderBackup: (BackupRecordEntity) -> Unit,
    onPickExternalBackupUri: (Uri) -> Unit,
    onDecryptAndPrepareRestore: (String) -> Unit,
    onCancelEncryptedRestore: () -> Unit,
    onConfirmRestore: () -> Unit,
    onCancelRestore: () -> Unit,
    onConnectGoogleDrive: () -> Unit = {},
    onSwitchGoogleDriveAccount: () -> Unit = {},
    onDisconnectGoogleDrive: () -> Unit = {},
    onGoogleDriveAutoDailyToggle: (Boolean) -> Unit = {},
    onGoogleDriveDeleteOldToggle: (Boolean) -> Unit = {},
    onUploadToGoogleDriveNow: () -> Unit = {},
    onRefreshGoogleDriveBackups: () -> Unit = {},
    onRestoreFromGoogleDrive: (DriveBackupFile) -> Unit = {},
    onDeleteFromGoogleDrive: (DriveBackupFile) -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    var encryptDialogMode by remember { mutableStateOf<EncryptActionMode?>(null) }
    var showExternalRestoreWarning by remember { mutableStateOf(false) }
    var backupPendingDelete by remember { mutableStateOf<BackupRecordEntity?>(null) }
    var driveFilePendingDelete by remember { mutableStateOf<DriveBackupFile?>(null) }
    var emailInput by remember { mutableStateOf(uiState.settings.backupEmail) }

    val bq = uiState.screenSearchQuery.trim().lowercase()
    val preset = uiState.dateFilterPreset
    val specificIso = uiState.specificDateIso
    val filteredBackups = remember(uiState.backups, bq, preset, specificIso, str.lang.code, str.neverBackedUp) {
        uiState.backups.filter { record ->
            val matchesQ = bq.isEmpty() ||
                record.fileName.lowercase().contains(bq) ||
                record.createdAt.lowercase().contains(bq) ||
                FormatUtils.formatDateTimeArabic(record.createdAt, str.lang.code, str.neverBackedUp).lowercase().contains(bq)
            val matchesD = preset == DateFilterPreset.ALL ||
                FormatUtils.matchesDatePreset(record.createdAt.take(10), preset, specificIso)
            matchesQ && matchesD
        }
    }

    LaunchedEffect(uiState.settings.backupEmail) {
        emailInput = uiState.settings.backupEmail
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onPickExternalBackupUri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "backup_search_bar") {
            AnimatedVisibility(
                visible = searchExpanded,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
            ) {
                CompactDateSearchBar(
                    query = uiState.screenSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    datePreset = uiState.dateFilterPreset,
                    specificDateIso = uiState.specificDateIso,
                    onPresetChange = onDatePresetChange,
                    onClearAll = onClearSearchAndDate,
                    placeholder = str.searchScreenHint,
                    testTagPrefix = "backup",
                    onDismissSearch = onDismissSearch
                )
            }
        }
        item {
            SectionCard(title = str.backupSectionTitle) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NoticeBanner(
                        text = str.backupInfoBanner,
                        tone = NoticeTone.WARN
                    )

                    Text(
                        text = "${str.lastBackupLabel}: ${
                            FormatUtils.formatDateTimeArabic(
                                uiState.settings.lastBackupAt,
                                str.lang.code,
                                str.neverBackedUp
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = hc.gold
                    )

                    Button(
                        onClick = { onCreateBackup(false, null, false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.surfaceElevated,
                            contentColor = hc.textPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("create_backup_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, tint = hc.gold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str.saveBackupInFolder, fontWeight = FontWeight.Bold)
                    }

                    FilledTonalButton(
                        onClick = { onCreateBackup(false, null, true) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = hc.goldBadgeBg,
                            contentColor = hc.gold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("update_single_backup_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str.saveAndReplaceOldBtn, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onCreateBackup(true, null, false) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.saveDownloadJson, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { onShareLatestBackup(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.shareBackupBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { encryptDialogMode = EncryptActionMode.DOWNLOAD },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = hc.surfaceElevated,
                                contentColor = hc.textPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_encrypted_backup_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = hc.gold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.exportEncryptedBtn, style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = { encryptDialogMode = EncryptActionMode.SHARE },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = hc.surfaceElevated,
                                contentColor = hc.textPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("share_encrypted_backup_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = hc.gold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.shareEncryptedBtn, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        item(key = "google_drive_backup_section") {
            GoogleDriveBackupCard(
                settings = uiState.settings,
                driveBackups = uiState.driveBackups,
                isDriveBusy = uiState.isDriveBusy,
                searchQuery = uiState.screenSearchQuery,
                onConnectDrive = onConnectGoogleDrive,
                onSwitchAccount = onSwitchGoogleDriveAccount,
                onDisconnectDrive = onDisconnectGoogleDrive,
                onAutoDailyToggle = onGoogleDriveAutoDailyToggle,
                onDeleteOldToggle = onGoogleDriveDeleteOldToggle,
                onBackupNow = onUploadToGoogleDriveNow,
                onRefreshList = onRefreshGoogleDriveBackups,
                onRestoreDriveFile = onRestoreFromGoogleDrive,
                onRequestDeleteDriveFile = { driveFilePendingDelete = it }
            )
        }

        item {
            SectionCard(
                title = str.emailBackupTitle,
                borderColor = hc.goldBadgeBorder,
                trailing = { Icon(Icons.Rounded.Email, contentDescription = null, tint = hc.gold) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = str.emailBackupDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { if (it.length <= 120) emailInput = it },
                            label = { Text(str.backupEmailLabel) },
                            placeholder = { Text(str.backupEmailHint) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("backup_email_input")
                        )
                        FilledTonalButton(
                            onClick = { onSaveBackupEmail(emailInput) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = hc.surfaceElevated,
                                contentColor = hc.gold
                            ),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("save_backup_email_button")
                        ) {
                            Text(str.saveEmailBtn, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSendBackupToEmail(emailInput, null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("send_backup_email_button")
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.sendBackupEmailBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = { encryptDialogMode = EncryptActionMode.EMAIL },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = hc.surfaceElevated,
                                contentColor = hc.textPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("send_encrypted_email_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = hc.gold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.sendEncryptedEmailBtn, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    NoticeBanner(
                        text = str.emailRestoreHint,
                        tone = NoticeTone.OK
                    )
                }
            }
        }

        item {
            SectionCard(
                title = str.restoreExternalTitle,
                borderColor = hc.redBadgeBorder
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = str.restoreExternalDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    Button(
                        onClick = { showExternalRestoreWarning = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.red,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("restore_external_button")
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str.pickJsonRestoreBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SectionCard(title = str.backupFolderTitle) {
                if (uiState.backups.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Rounded.Backup,
                        message = str.folderEmpty
                    )
                } else if (filteredBackups.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Rounded.Search,
                        message = str.noSearchResults
                    )
                } else {
                    Text(
                        text = if (filteredBackups.size == uiState.backups.size) {
                            "${uiState.backups.size}"
                        } else {
                            "${filteredBackups.size} / ${uiState.backups.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = hc.gold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(filteredBackups, key = { it.id }) { record ->
            var showRecordMenu by remember(record.id) { mutableStateOf(false) }

            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.fileName,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
                                color = hc.gold
                            )
                            Text(
                                text = FormatUtils.formatDateTimeArabic(record.createdAt, str.lang.code, str.neverBackedUp),
                                style = MaterialTheme.typography.bodySmall,
                                color = hc.textSecondary
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showRecordMenu = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = str.delete, tint = hc.textSecondary)
                            }
                            DropdownMenu(
                                expanded = showRecordMenu,
                                onDismissRequest = { showRecordMenu = false },
                                containerColor = hc.card
                            ) {
                                DropdownMenuItem(
                                    text = { Text(str.delete, color = hc.red, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        showRecordMenu = false
                                        backupPendingDelete = record
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "${record.shopsCount} ${str.navShops} · ${record.transactionsCount} ${str.navTransactions} · ${record.receiptsCount} ${str.receiptShort} · ${FormatUtils.formatBytes(record.sizeBytes, str.bytesUnit, str.kbUnit, str.mbUnit)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = hc.textPrimary
                    )

                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onPrepareRestoreFromFolder(record) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = hc.greenBadgeBg,
                                contentColor = hc.green
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.restoreBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onEmailFolderBackup(record, emailInput) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(str.emailBtn, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onDownloadFolderBackup(record) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(str.downloadBtn, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onShareFolderBackup(record) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(str.share, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    if (showExternalRestoreWarning) {
        ConfirmDialog(
            title = str.restoreExternalTitle,
            message = str.externalRestoreWarningMsg,
            confirmText = str.continueBtn,
            isDestructive = true,
            onConfirm = {
                showExternalRestoreWarning = false
                openJsonLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
            },
            onDismiss = { showExternalRestoreWarning = false }
        )
    }

    backupPendingDelete?.let { record ->
        ConfirmDialog(
            title = str.deleteBackupTitle,
            message = "${record.fileName}\n${str.deleteBackupMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeleteFolderBackup(record)
                backupPendingDelete = null
            },
            onDismiss = { backupPendingDelete = null }
        )
    }

    driveFilePendingDelete?.let { driveFile ->
        ConfirmDialog(
            title = str.deleteBackupTitle,
            message = "${driveFile.name}\n${str.driveDeleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeleteFromGoogleDrive(driveFile)
                driveFilePendingDelete = null
            },
            onDismiss = { driveFilePendingDelete = null }
        )
    }

    encryptDialogMode?.let { mode ->
        var pass1 by remember { mutableStateOf("") }
        var pass2 by remember { mutableStateOf("") }
        var passErr by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { encryptDialogMode = null },
            containerColor = hc.card,
            title = { Text(str.encryptDialogTitle, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = str.encryptDialogDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    OutlinedTextField(
                        value = pass1,
                        onValueChange = {
                            pass1 = it
                            passErr = ""
                        },
                        label = { Text(str.passwordLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    )
                    OutlinedTextField(
                        value = pass2,
                        onValueChange = {
                            pass2 = it
                            passErr = ""
                        },
                        label = { Text(str.confirmPasswordLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    )
                    if (passErr.isNotBlank()) {
                        Text(passErr, color = hc.red, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            pass1.length < 4 -> passErr = str.passTooShort
                            pass1 != pass2 -> passErr = str.passMismatch
                            else -> {
                                val chosen = pass1
                                encryptDialogMode = null
                                when (mode) {
                                    EncryptActionMode.DOWNLOAD -> onCreateBackup(true, chosen, false)
                                    EncryptActionMode.SHARE -> onShareLatestBackup(chosen)
                                    EncryptActionMode.EMAIL -> onSendBackupToEmail(emailInput, chosen)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.continueBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { encryptDialogMode = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.cancel, color = hc.textSecondary)
                }
            }
        )
    }

    if (uiState.pendingEncryptedRestoreFilePath != null) {
        var decryptPassword by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onCancelEncryptedRestore,
            containerColor = hc.card,
            title = { Text(str.encryptedBackupTitle, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = str.encryptedBackupPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    OutlinedTextField(
                        value = decryptPassword,
                        onValueChange = { decryptPassword = it },
                        label = { Text(str.decryptPassLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onDecryptAndPrepareRestore(decryptPassword) },
                    enabled = decryptPassword.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.decryptBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelEncryptedRestore,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.cancel, color = hc.textSecondary)
                }
            }
        )
    }

    uiState.pendingRestore?.let { pending ->
        AlertDialog(
            onDismissRequest = onCancelRestore,
            containerColor = hc.card,
            title = { Text(str.confirmRestoreTitle, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(str.confirmRestoreDesc, color = hc.textSecondary)
                    NoticeBanner(
                        text = buildString {
                            append("${str.navShops}: ${pending.shops.size} · ")
                            append("${str.purchasesWord}: ${pending.purchases.size} · ")
                            append("${str.paymentsWord}: ${pending.payments.size} · ")
                            append("${str.expensesWord}: ${pending.expenses.size} · ")
                            append("${str.receiptShort}: ${pending.receipts.size}")
                            if (pending.personalDebts.isNotEmpty()) {
                                append(" · ${str.navPersonalDebts}: ${pending.personalDebts.size}")
                            }
                            if (pending.recurringExpenses.isNotEmpty()) {
                                append(" · ${str.healthDueBillsCount}: ${pending.recurringExpenses.size}")
                            }
                        },
                        tone = NoticeTone.WARN
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmRestore,
                    colors = ButtonDefaults.buttonColors(containerColor = hc.red, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.restoreAndReplaceBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelRestore,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.cancel, color = hc.textSecondary)
                }
            }
        )
    }
}
