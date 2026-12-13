package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.data.util.DriveBackupFile
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.theme.HesabTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoogleDriveBackupCard(
    settings: AppSettings,
    driveBackups: List<DriveBackupFile>,
    isDriveBusy: Boolean,
    searchQuery: String,
    onConnectDrive: () -> Unit,
    onSwitchAccount: () -> Unit,
    onDisconnectDrive: () -> Unit,
    onAutoDailyToggle: (Boolean) -> Unit,
    onDeleteOldToggle: (Boolean) -> Unit,
    onBackupNow: () -> Unit,
    onRefreshList: () -> Unit,
    onRestoreDriveFile: (DriveBackupFile) -> Unit,
    onRequestDeleteDriveFile: (DriveBackupFile) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val isConnected = settings.googleDriveEmail.isNotBlank()
    val trimmedQuery = searchQuery.trim().lowercase()
    val visibleFiles = if (trimmedQuery.isEmpty()) {
        driveBackups
    } else {
        driveBackups.filter { df ->
            df.name.lowercase().contains(trimmedQuery) ||
                df.modifiedTime.lowercase().contains(trimmedQuery)
        }
    }

    SectionCard(
        title = str.googleDriveTitle,
        borderColor = hc.goldBadgeBorder,
        trailing = {
            if (isDriveBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    color = hc.gold
                )
            } else {
                Icon(
                    imageVector = if (isConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload,
                    contentDescription = str.googleDriveTitle,
                    tint = if (isConnected) hc.green else hc.gold
                )
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = str.googleDriveDesc,
                style = MaterialTheme.typography.bodySmall,
                color = hc.textSecondary
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = hc.surfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (isConnected) hc.green.copy(alpha = 0.45f) else hc.cardBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isConnected) Icons.Rounded.AccountCircle else Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = if (isConnected) hc.green else hc.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isConnected) str.driveConnectedAsLabel else str.driveNotConnectedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = hc.textSecondary
                            )
                            if (isConnected) {
                                Text(
                                    text = settings.googleDriveEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.gold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (isConnected && settings.lastDriveBackupAt.isNotBlank()) {
                        Text(
                            text = "${str.lastDriveBackupLabel}: ${
                                FormatUtils.formatDateTimeArabic(
                                    settings.lastDriveBackupAt,
                                    str.lang.code,
                                    str.neverBackedUp
                                )
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = hc.green
                        )
                    }

                    if (isConnected) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onSwitchAccount,
                                enabled = !isDriveBusy,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .testTag("switch_google_drive_account_button")
                            ) {
                                Text(str.switchGoogleAccountBtn, style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(
                                onClick = onDisconnectDrive,
                                enabled = !isDriveBusy,
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("disconnect_google_drive_button")
                            ) {
                                Text(
                                    text = str.disconnectGoogleDriveBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = hc.red,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onConnectDrive,
                            enabled = !isDriveBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("connect_google_drive_button")
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.connectGoogleDriveBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (settings.lastDriveSyncStatus.isNotBlank()) {
                NoticeBanner(
                    text = settings.lastDriveSyncStatus,
                    tone = NoticeTone.WARN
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
                        text = str.driveAutoDailyTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = hc.textPrimary
                    )
                    Text(
                        text = str.driveAutoDailyDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                }
                Switch(
                    checked = settings.googleDriveBackupEnabled,
                    onCheckedChange = onAutoDailyToggle,
                    enabled = !isDriveBusy,
                    modifier = Modifier.testTag("drive_auto_daily_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = str.driveDeleteOldTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = hc.textPrimary
                    )
                    Text(
                        text = str.driveDeleteOldDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                }
                Switch(
                    checked = settings.googleDriveDeleteOldEnabled,
                    onCheckedChange = onDeleteOldToggle,
                    enabled = !isDriveBusy,
                    modifier = Modifier.testTag("drive_delete_old_switch")
                )
            }

            if (isConnected) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onBackupNow,
                        enabled = !isDriveBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.gold,
                            contentColor = hc.onGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("drive_backup_now_button")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str.driveBackupNowBtn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    FilledTonalButton(
                        onClick = onRefreshList,
                        enabled = !isDriveBusy,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = hc.surfaceElevated,
                            contentColor = hc.gold
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("drive_refresh_list_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = str.driveRefreshListBtn, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = hc.cardBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str.driveBackupsListTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = hc.textPrimary
                    )
                    Text(
                        text = "${visibleFiles.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = hc.gold
                    )
                }

                if (visibleFiles.isEmpty()) {
                    Text(
                        text = if (trimmedQuery.isNotEmpty() && driveBackups.isNotEmpty()) str.noSearchResults else str.driveBackupsEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleFiles.forEach { df ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = hc.surfaceElevated,
                                border = BorderStroke(1.dp, hc.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = df.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
                                        color = hc.gold
                                    )
                                    val metaParts = buildList {
                                        if (df.modifiedTime.isNotBlank()) {
                                            add(FormatUtils.formatDateTimeArabic(df.modifiedTime, str.lang.code, str.neverBackedUp))
                                        }
                                        if (df.sizeBytes > 0L) {
                                            add(FormatUtils.formatBytes(df.sizeBytes, str.bytesUnit, str.kbUnit, str.mbUnit))
                                        }
                                    }
                                    if (metaParts.isNotEmpty()) {
                                        Text(
                                            text = metaParts.joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = hc.textSecondary
                                        )
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onRestoreDriveFile(df) },
                                            enabled = !isDriveBusy,
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = hc.greenBadgeBg,
                                                contentColor = hc.green
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 44.dp)
                                                .testTag("restore_drive_backup_${df.id}")
                                        ) {
                                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(str.restoreBtn, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onRequestDeleteDriveFile(df) },
                                            enabled = !isDriveBusy,
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = hc.red),
                                            border = BorderStroke(1.dp, hc.red.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .heightIn(min = 44.dp)
                                                .testTag("delete_drive_backup_${df.id}")
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(str.delete, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
