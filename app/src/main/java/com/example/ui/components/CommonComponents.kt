package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ReceiptEntity
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.data.util.MediaStorage
import com.example.ui.DraftReceipt
import com.example.ui.theme.HesabTheme
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun HesabLogoMark(
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.24f),
        color = hc.bg,
        border = BorderStroke(1.dp, hc.gold.copy(alpha = 0.55f)),
        shadowElevation = 3.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_daftar_icon),
            contentDescription = str.appName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size)
        )
    }
}

fun formatBmSoftAnnotated(
    text: String,
    brandColor: Color,
    baseFontSize: TextUnit = 13.sp,
    highlightBrandColor: Boolean = false
): AnnotatedString {
    val supSize = (baseFontSize.value * 0.54f).coerceAtLeast(6.5f).sp
    return buildAnnotatedString {
        var cursor = 0
        while (true) {
            val idx = text.indexOf("BM-SOFT", startIndex = cursor)
            if (idx < 0) {
                append(text.substring(cursor))
                break
            }
            if (idx > cursor) {
                append(text.substring(cursor, idx))
            }
            val afterBrand = idx + "BM-SOFT".length
            val hasReg = afterBrand < text.length && text[afterBrand] == '®'
            append('\u2066')
            if (highlightBrandColor) {
                withStyle(SpanStyle(color = brandColor, fontWeight = FontWeight.Bold)) {
                    append("BM-SOFT")
                }
            } else {
                append("BM-SOFT")
            }
            withStyle(
                SpanStyle(
                    fontSize = supSize,
                    baselineShift = BaselineShift.Superscript,
                    fontWeight = FontWeight.SemiBold,
                    color = if (highlightBrandColor) brandColor else Color.Unspecified
                )
            ) {
                append("®")
            }
            append('\u2069')
            cursor = if (hasReg) afterBrand + 1 else afterBrand
        }
    }
}

@Composable
fun BmSoftBrandText(
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    fontSize: TextUnit = 13.sp,
    fontWeight: FontWeight = FontWeight.Bold
) {
    val hc = HesabTheme.colors
    Text(
        text = formatBmSoftAnnotated(
            text = "${prefix}BM-SOFT®${suffix}",
            brandColor = hc.gold,
            baseFontSize = fontSize,
            highlightBrandColor = false
        ),
        color = hc.gold,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun SearchToggleIconButton(
    expanded: Boolean,
    hasActiveFilter: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val hc = HesabTheme.colors
    val isHighlighted = expanded || hasActiveFilter
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = if (isHighlighted) hc.gold.copy(alpha = 0.2f) else hc.surfaceElevated,
            border = BorderStroke(
                width = 1.dp,
                color = if (isHighlighted) hc.gold else hc.cardBorder
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = contentDescription,
                    tint = if (isHighlighted) hc.gold else hc.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun StatusBadgePill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = contentColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val hc = HesabTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = hc.card),
        elevation = CardDefaults.cardElevation(defaultElevation = if (hc.isDark) 0.dp else 2.dp),
        border = BorderStroke(1.dp, borderColor ?: hc.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (title != null || trailing != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (title != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(hc.gold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val styledTitle = if (title.contains("BM-SOFT")) {
                                formatBmSoftAnnotated(
                                    text = title,
                                    brandColor = hc.gold,
                                    baseFontSize = 16.sp,
                                    highlightBrandColor = true
                                )
                            } else null
                            if (styledTitle != null) {
                                Text(
                                    text = styledTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.textPrimary
                                )
                            } else {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.textPrimary
                                )
                            }
                        }
                    }
                    trailing?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        it()
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            content()
        }
    }
}

enum class NoticeTone { WARN, ERROR, OK }

@Composable
fun NoticeBanner(
    text: String,
    tone: NoticeTone,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val hc = HesabTheme.colors
    val bg = when (tone) {
        NoticeTone.WARN -> hc.goldBadgeBg
        NoticeTone.ERROR -> hc.redBadgeBg
        NoticeTone.OK -> hc.greenBadgeBg
    }
    val border = when (tone) {
        NoticeTone.WARN -> hc.goldBadgeBorder
        NoticeTone.ERROR -> hc.redBadgeBorder
        NoticeTone.OK -> hc.greenBadgeBorder
    }
    val fg = when (tone) {
        NoticeTone.WARN -> if (hc.isDark) hc.gold else Color(0xFF785C1D)
        NoticeTone.ERROR -> hc.red
        NoticeTone.OK -> hc.green
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (hc.isDark) hc.textPrimary else fg,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onAction,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = fg.copy(alpha = 0.18f),
                        contentColor = fg
                    )
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
    testTag: String = "date_picker_field"
) {
    val str = LocalAppStrings.current
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    val displayValue = remember(value, str.lang.code) {
        if (value.isBlank()) "" else FormatUtils.formatPhoneDate(value, context, str.lang.code, value)
    }
    val todayFormatted = remember(str.lang.code) {
        FormatUtils.formatPhoneDate(FormatUtils.todayISO(), context, str.lang.code, "")
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            maxLines = 1,
            label = {
                Text(text = label)
            },
            placeholder = {
                Text(text = todayFormatted)
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = str.dateLabel,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = if (allowClear && value.isNotBlank()) {
                {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = str.cancel,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag(testTag)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showDialog = true }
        )
    }

    if (showDialog) {
        val initialMillis = remember(value) {
            if (FormatUtils.isISODate(value)) {
                try {
                    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }.parse(value)?.time
                } catch (_: Exception) {
                    null
                }
            } else null
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onValueChange(sdf.format(Date(millis)))
                        }
                        showDialog = false
                    }
                ) {
                    Text(str.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(str.cancel)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelector(
    label: String,
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    emptyLabel: String = "",
    testTag: String = "dropdown_selector"
) {
    val str = LocalAppStrings.current
    val resolvedEmpty = emptyLabel.ifBlank { str.noCustomCats }
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (items.isNotEmpty()) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedItem?.let(itemLabel) ?: resolvedEmpty,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            textStyle = MaterialTheme.typography.bodyLarge,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag(testTag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(itemLabel(item)) },
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun CategorySelectorWithAdd(
    label: String,
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onAddCategory: (String) -> Unit,
    dialogTitle: String,
    modifier: Modifier = Modifier,
    categoryDisplay: (String) -> String = { it }
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    var showAddDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DropdownSelector(
            label = label,
            items = categories,
            selectedItem = selectedCategory.takeIf { it in categories } ?: categories.firstOrNull(),
            itemLabel = categoryDisplay,
            onItemSelected = onCategorySelected,
            modifier = Modifier.weight(1f)
        )
        FilledTonalButton(
            onClick = {
                newCategoryName = ""
                showAddDialog = true
            },
            modifier = Modifier.heightIn(min = 50.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = hc.surfaceElevated,
                contentColor = hc.gold
            )
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(str.addCategoryChip, textAlign = TextAlign.Center)
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = hc.card,
            title = { Text(dialogTitle, color = hc.textPrimary) },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text(str.categoryNameLabel) },
                    placeholder = { Text(str.categoryNameHint) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newCategoryName.trim()
                        if (trimmed.isNotEmpty()) {
                            onAddCategory(trimmed)
                            onCategorySelected(trimmed)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.add, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(str.cancel)
                }
            }
        )
    }
}

@Composable
fun ReceiptAttachmentBox(
    label: String,
    draftReceipt: DraftReceipt?,
    mediaStorage: MediaStorage,
    onImageUriPicked: (Uri) -> Unit,
    onClearDraft: () -> Unit,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(onImageUriPicked)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let(onImageUriPicked)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = hc.surfaceElevated.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.AttachFile,
                    contentDescription = null,
                    tint = hc.gold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = hc.textSecondary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val file = mediaStorage.createCameraTempFile()
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        pendingCameraUri = uri
                        cameraLauncher.launch(uri)
                    },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str.cameraBtn,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
                FilledTonalButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str.galleryBtn,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (draftReceipt != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, hc.cardBorder, RoundedCornerShape(10.dp))
                        .background(hc.card, RoundedCornerShape(10.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = draftReceipt.file,
                        contentDescription = str.viewReceipt,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draftReceipt.fileName,
                            style = MaterialTheme.typography.labelLarge,
                            color = hc.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = str.readyToAttach,
                            style = MaterialTheme.typography.bodySmall,
                            color = hc.green
                        )
                    }
                    IconButton(onClick = onClearDraft) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = str.removeReceipt,
                            tint = hc.red
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptViewerDialog(
    receipt: ReceiptEntity,
    title: String,
    subtitle: String,
    onShareImage: () -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = hc.card,
        title = {
            Text(
                text = "${str.receiptViewerPrefix}: $title",
                style = MaterialTheme.typography.titleMedium,
                color = hc.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(hc.surfaceElevated)
                        .border(1.dp, hc.cardBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = File(receipt.filePath),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp)
                    )
                }
                Text(
                    text = "${str.dateLabel}: ${FormatUtils.formatDateTimeArabic(receipt.createdAt, str.lang.code, str.neverBackedUp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = hc.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(str.close, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onShareImage,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(str.share)
            }
        }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = hc.card,
        title = { Text(title, style = MaterialTheme.typography.titleMedium, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = hc.textSecondary) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = hc.red, contentColor = Color.White)
                } else {
                    ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold)
                }
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(str.cancel, color = hc.textSecondary)
            }
        }
    )
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier
) {
    val hc = HesabTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = hc.textSecondary.copy(alpha = 0.65f),
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = hc.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}
