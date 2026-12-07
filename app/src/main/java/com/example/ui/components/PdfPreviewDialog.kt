package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.util.LocalAppStrings
import com.example.ui.theme.HesabTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

object PdfZoomConfig {
    const val MIN_ZOOM = 0.5f
    const val MAX_ZOOM = 3.0f
    const val DEFAULT_ZOOM = 1.0f
    const val STEP = 0.25f

    fun clampZoom(value: Float): Float = value.coerceIn(MIN_ZOOM, MAX_ZOOM)

    fun zoomIn(current: Float): Float = clampZoom(((current / STEP).roundToInt() + 1) * STEP)

    fun zoomOut(current: Float): Float = clampZoom(((current / STEP).roundToInt() - 1) * STEP)
}

@Composable
fun PdfPreviewDialog(
    filePath: String,
    title: String,
    onSharePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors

    var renderedPages by remember(filePath) { mutableStateOf<List<Bitmap>?>(null) }
    var loadError by remember(filePath) { mutableStateOf(false) }
    var zoomScale by remember(filePath) { mutableFloatStateOf(PdfZoomConfig.DEFAULT_ZOOM) }
    val animatedZoom by animateFloatAsState(
        targetValue = zoomScale,
        animationSpec = spring(),
        label = "pdf_preview_zoom"
    )

    LaunchedEffect(filePath) {
        loadError = false
        renderedPages = null
        val bitmaps = withContext(Dispatchers.IO) {
            runCatching { renderPdfPagesToBitmaps(File(filePath)) }.getOrNull()
        }
        if (bitmaps.isNullOrEmpty()) {
            loadError = true
        } else {
            renderedPages = bitmaps
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(hc.bg),
            color = hc.bg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
                Surface(
                    color = Color(0xFF0B131E),
                    tonalElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = hc.goldBadgeBg,
                                    border = BorderStroke(1.dp, hc.goldBadgeBorder)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PictureAsPdf,
                                        contentDescription = null,
                                        tint = hc.gold,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = title.ifBlank { str.pdfPreviewTitle },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF8FAFC),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val pagesCount = renderedPages?.size ?: 0
                                    if (pagesCount > 0) {
                                        Text(
                                            text = str.pdfPageLabel(1, pagesCount),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pdf_preview_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = str.close,
                                    tint = Color(0xFFF8FAFC)
                                )
                            }
                        }

                        // Dedicated Zoom Controls Toolbar (-  100%  +  Reset)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(
                                onClick = { zoomScale = PdfZoomConfig.zoomOut(zoomScale) },
                                enabled = zoomScale > PdfZoomConfig.MIN_ZOOM + 0.01f,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = Color(0xFF1E293B),
                                    contentColor = Color(0xFFF8FAFC),
                                    disabledContainerColor = Color(0xFF111827),
                                    disabledContentColor = Color(0xFF64748B)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pdf_zoom_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomOut,
                                    contentDescription = str.pdfZoomOutDesc
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF1E293B),
                                border = BorderStroke(1.dp, hc.gold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { zoomScale = PdfZoomConfig.DEFAULT_ZOOM }
                                    .testTag("pdf_zoom_reset_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${(animatedZoom * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hc.gold
                                    )
                                    if (kotlin.math.abs(zoomScale - PdfZoomConfig.DEFAULT_ZOOM) > 0.02f) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = str.pdfResetZoomDesc,
                                            tint = Color(0xFFE2E8F0),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            FilledTonalIconButton(
                                onClick = { zoomScale = PdfZoomConfig.zoomIn(zoomScale) },
                                enabled = zoomScale < PdfZoomConfig.MAX_ZOOM - 0.01f,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = Color(0xFF1E293B),
                                    contentColor = Color(0xFFF8FAFC),
                                    disabledContainerColor = Color(0xFF111827),
                                    disabledContentColor = Color(0xFF64748B)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pdf_zoom_in_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomIn,
                                    contentDescription = str.pdfZoomInDesc
                                )
                            }
                        }
                        HorizontalDivider(color = hc.gold.copy(alpha = 0.65f), thickness = 1.5.dp)
                    }
                }

                // Scrollable & Pinch-Zoomable PDF Viewport
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(if (hc.isDark) Color(0xFF0F172A) else Color(0xFFE2E8F0))
                        .pointerInput(filePath) {
                            awaitEachGesture {
                                do {
                                    val event = awaitPointerEvent()
                                    val pressedCount = event.changes.count { it.pressed }
                                    if (pressedCount >= 2) {
                                        val zoomChange = event.calculateZoom()
                                        if (zoomChange != 1f) {
                                            zoomScale = PdfZoomConfig.clampZoom(zoomScale * zoomChange)
                                            event.changes.forEach { it.consume() }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        }
                        .pointerInput(filePath) {
                            detectTapGestures(
                                onDoubleTap = {
                                    zoomScale = if (zoomScale > 1.25f) {
                                        PdfZoomConfig.DEFAULT_ZOOM
                                    } else {
                                        2.0f
                                    }
                                }
                            )
                        }
                ) {
                    val pages = renderedPages
                    when {
                        loadError -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    tint = hc.red,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = str.pdfRenderError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = hc.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        pages == null -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = hc.gold)
                            }
                        }
                        else -> {
                            val viewportWidth = maxWidth
                            val basePageWidth = (viewportWidth - 24.dp).coerceAtLeast(220.dp)
                            val pageDisplayWidth = basePageWidth * animatedZoom
                            val verticalScroll = rememberScrollState()
                            val horizontalScroll = rememberScrollState()

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(verticalScroll)
                                    .horizontalScroll(horizontalScroll)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(min = viewportWidth)
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    pages.forEachIndexed { idx, bitmap ->
                                        val aspect = bitmap.height.toFloat() / bitmap.width.coerceAtLeast(1).toFloat()
                                        val pageDisplayHeight = pageDisplayWidth * aspect

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White,
                                                shadowElevation = 4.dp,
                                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                            ) {
                                                Image(
                                                    bitmap = bitmap.asImageBitmap(),
                                                    contentDescription = str.pdfPageLabel(idx + 1, pages.size),
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .width(pageDisplayWidth)
                                                        .height(pageDisplayHeight)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = hc.surfaceElevated,
                                                border = BorderStroke(1.dp, hc.cardBorder)
                                            ) {
                                                Text(
                                                    text = str.pdfPageLabel(idx + 1, pages.size),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = hc.textSecondary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Action Bar
                Surface(
                    color = hc.card,
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        HorizontalDivider(color = hc.cardBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onSharePdf,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = hc.gold,
                                    contentColor = hc.onGold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pdf_preview_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = str.sharePdfBtn,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onPrintPdf,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pdf_preview_print_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Print,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = str.printPdfBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun renderPdfPagesToBitmaps(file: File): List<Bitmap> {
    if (!file.exists()) return emptyList()
    var pfd: ParcelFileDescriptor? = null
    var renderer: PdfRenderer? = null
    return try {
        pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        renderer = PdfRenderer(pfd)
        val count = renderer.pageCount
        if (count <= 0) return emptyList()
        val targetWidthPx = if (count <= 4) 1350 else 1050
        buildList(count) {
            for (index in 0 until count) {
                renderer.openPage(index).use { page ->
                    val ratio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                    val widthPx = targetWidthPx
                    val heightPx = (widthPx * ratio).roundToInt().coerceAtLeast(100)
                    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(android.graphics.Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    add(bitmap)
                }
            }
        }
    } finally {
        runCatching { renderer?.close() }
        runCatching { pfd?.close() }
    }
}
