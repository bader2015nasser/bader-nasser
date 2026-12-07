package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.AppSection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RealisticSectionIcon(
    section: AppSection,
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    when (section) {
        AppSection.DASHBOARD -> RealisticHomeIcon(size = size, modifier = modifier)
        AppSection.SHOPS -> RealisticShopIcon(size = size, modifier = modifier)
        AppSection.TRANSACTIONS -> RealisticTransactionsIcon(size = size, modifier = modifier)
        AppSection.PERSONAL_DEBTS -> RealisticDebtsWalletIcon(size = size, modifier = modifier)
        AppSection.SHOPPING_LIST -> RealisticShoppingBasketIcon(size = size, modifier = modifier)
        AppSection.REPORTS -> RealisticReportsIcon(size = size, modifier = modifier)
        AppSection.ANALYTICS -> RealisticAnalyticsIcon(size = size, modifier = modifier)
        AppSection.BACKUP -> RealisticBackupCloudIcon(size = size, modifier = modifier)
        AppSection.ABOUT -> RealisticAboutShieldIcon(size = size, modifier = modifier)
        AppSection.SETTINGS -> RealisticSettingsGearIcon(size = size, modifier = modifier)
    }
}

@Composable
fun RealisticHomeIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // House body (warm ivory/cream)
        val wallLeft = w * 0.18f
        val wallTop = h * 0.44f
        val wallW = w * 0.64f
        val wallH = h * 0.44f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A)),
                startY = wallTop,
                endY = wallTop + wallH
            ),
            topLeft = Offset(wallLeft, wallTop),
            size = Size(wallW, wallH),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = Color(0xFFD97706),
            topLeft = Offset(wallLeft, wallTop),
            size = Size(wallW, wallH),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = w * 0.035f)
        )

        // Chimney
        drawRoundRect(
            color = Color(0xFFDC2626),
            topLeft = Offset(w * 0.65f, h * 0.17f),
            size = Size(w * 0.12f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Warm terracotta-gold pitched roof
        val roofPath = Path().apply {
            moveTo(w * 0.08f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.92f, h * 0.48f)
            close()
        }
        drawPath(
            path = roofPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFEA580C), Color(0xFFF59E0B)),
                start = Offset(w * 0.1f, h * 0.1f),
                end = Offset(w * 0.9f, h * 0.5f)
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.08f, h * 0.48f)
                lineTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.92f, h * 0.48f)
            },
            color = Color(0xFF9A3412),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Emerald front door with gold knob
        val doorLeft = w * 0.41f
        val doorTop = h * 0.56f
        val doorW = w * 0.20f
        val doorH = h * 0.32f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF047857))
            ),
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawCircle(
            color = Color(0xFFFACC15),
            radius = w * 0.028f,
            center = Offset(doorLeft + doorW * 0.72f, doorTop + doorH * 0.54f)
        )

        // Glowing sky-blue window
        val winX = w * 0.23f
        val winY = h * 0.56f
        val winS = w * 0.13f
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(winX, winY),
            size = Size(winS, winS),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFF0284C7),
            topLeft = Offset(winX, winY),
            size = Size(winS, winS),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(width = w * 0.025f)
        )
    }
}

@Composable
fun RealisticShopIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Storefront wall (warm golden amber/cream)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFCD34D))
            ),
            topLeft = Offset(w * 0.15f, h * 0.42f),
            size = Size(w * 0.70f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        drawRoundRect(
            color = Color(0xFFB45309),
            topLeft = Offset(w * 0.15f, h * 0.42f),
            size = Size(w * 0.70f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
            style = Stroke(width = w * 0.035f)
        )

        // Sky-blue display window with highlight
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(w * 0.22f, h * 0.52f),
            size = Size(w * 0.30f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawLine(
            color = Color(0xFFE0F2FE),
            start = Offset(w * 0.26f, h * 0.69f),
            end = Offset(w * 0.37f, h * 0.55f),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round
        )

        // Emerald shop door
        drawRoundRect(
            color = Color(0xFF059669),
            topLeft = Offset(w * 0.58f, h * 0.52f),
            size = Size(w * 0.20f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawCircle(
            color = Color(0xFFFACC15),
            radius = w * 0.024f,
            center = Offset(w * 0.63f, h * 0.71f)
        )

        // Striped red & cream awning roof
        val awningTop = h * 0.16f
        val awningBottom = h * 0.45f
        val roofPath = Path().apply {
            moveTo(w * 0.14f, awningTop)
            lineTo(w * 0.86f, awningTop)
            lineTo(w * 0.92f, awningBottom)
            lineTo(w * 0.08f, awningBottom)
            close()
        }
        drawPath(path = roofPath, color = Color(0xFFEF4444))

        // White awning stripes + scalloped tips
        val stripeCount = 5
        val stripeW = (w * 0.84f) / stripeCount
        for (i in 0 until stripeCount) {
            val sx = w * 0.08f + i * stripeW
            val isLight = i % 2 == 1
            if (isLight) {
                drawRect(
                    color = Color(0xFFFFFBEB),
                    topLeft = Offset(sx + stripeW * 0.1f, awningTop + h * 0.02f),
                    size = Size(stripeW * 0.8f, awningBottom - awningTop - h * 0.02f)
                )
            }
            drawCircle(
                color = if (isLight) Color(0xFFFFFBEB) else Color(0xFFDC2626),
                radius = stripeW * 0.48f,
                center = Offset(sx + stripeW * 0.5f, awningBottom)
            )
        }
        drawLine(
            color = Color(0xFF991B1B),
            start = Offset(w * 0.14f, awningTop),
            end = Offset(w * 0.86f, awningTop),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun RealisticTransactionsIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Crisp white receipt ledger sheet
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))
            ),
            topLeft = Offset(w * 0.12f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        drawRoundRect(
            color = Color(0xFF64748B),
            topLeft = Offset(w * 0.12f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = Stroke(width = w * 0.035f)
        )

        // Header bar (sky blue)
        drawLine(
            color = Color(0xFF0284C7),
            start = Offset(w * 0.23f, h * 0.25f),
            end = Offset(w * 0.65f, h * 0.25f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )
        // Red debit row
        drawCircle(color = Color(0xFFEF4444), radius = w * 0.04f, center = Offset(w * 0.25f, h * 0.41f))
        drawLine(
            color = Color(0xFFEF4444),
            start = Offset(w * 0.34f, h * 0.41f),
            end = Offset(w * 0.64f, h * 0.41f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )
        // Green payment row
        drawCircle(color = Color(0xFF22C55E), radius = w * 0.04f, center = Offset(w * 0.25f, h * 0.56f))
        drawLine(
            color = Color(0xFF22C55E),
            start = Offset(w * 0.34f, h * 0.56f),
            end = Offset(w * 0.60f, h * 0.56f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )
        // Slate line
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.23f, h * 0.70f),
            end = Offset(w * 0.50f, h * 0.70f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )

        // Shiny gold coin overlapping bottom right/end
        val coinCenter = Offset(w * 0.72f, h * 0.69f)
        val coinR = w * 0.21f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309)),
                center = Offset(coinCenter.x - coinR * 0.25f, coinCenter.y - coinR * 0.25f),
                radius = coinR * 1.3f
            ),
            radius = coinR,
            center = coinCenter
        )
        drawCircle(
            color = Color(0xFF92400E),
            radius = coinR,
            center = coinCenter,
            style = Stroke(width = w * 0.032f)
        )
        drawCircle(
            color = Color(0xFFFEF9C3),
            radius = coinR * 0.62f,
            center = coinCenter,
            style = Stroke(width = w * 0.025f)
        )
    }
}

@Composable
fun RealisticDebtsWalletIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Green banknote peeking out at top
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF22C55E), Color(0xFF15803D))
            ),
            topLeft = Offset(w * 0.19f, h * 0.14f),
            size = Size(w * 0.62f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = Color(0xFF86EFAC),
            topLeft = Offset(w * 0.25f, h * 0.20f),
            size = Size(w * 0.50f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(width = w * 0.022f)
        )

        // Rich amber/leather wallet body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFD97706), Color(0xFF92400E))
            ),
            topLeft = Offset(w * 0.10f, h * 0.31f),
            size = Size(w * 0.78f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawRoundRect(
            color = Color(0xFFFBBF24),
            topLeft = Offset(w * 0.10f, h * 0.31f),
            size = Size(w * 0.78f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = w * 0.035f)
        )

        // Golden wallet strap + snap clasp
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFFDE047), Color(0xFFE5B54B))
            ),
            topLeft = Offset(w * 0.60f, h * 0.49f),
            size = Size(w * 0.32f, h * 0.21f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(
            color = Color(0xFF78350F),
            radius = w * 0.042f,
            center = Offset(w * 0.71f, h * 0.595f)
        )
    }
}

@Composable
fun RealisticShoppingBasketIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Produce peeking out (leafy green, orange fruit, golden loaf)
        drawCircle(color = Color(0xFF22C55E), radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.35f))
        drawCircle(color = Color(0xFFF97316), radius = w * 0.12f, center = Offset(w * 0.55f, h * 0.33f))
        drawCircle(color = Color(0xFFEF4444), radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.38f))

        // Basket body (sky-blue / ocean teal)
        val basketPath = Path().apply {
            moveTo(w * 0.12f, h * 0.42f)
            lineTo(w * 0.88f, h * 0.42f)
            lineTo(w * 0.78f, h * 0.84f)
            lineTo(w * 0.22f, h * 0.84f)
            close()
        }
        drawPath(
            path = basketPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
            )
        )
        drawPath(
            path = basketPath,
            color = Color(0xFF0369A1),
            style = Stroke(width = w * 0.04f, join = StrokeJoin.Round)
        )

        // Basket rim
        drawRoundRect(
            color = Color(0xFFE5B54B),
            topLeft = Offset(w * 0.08f, h * 0.38f),
            size = Size(w * 0.84f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // Handles
        drawLine(
            color = Color(0xFFF59E0B),
            start = Offset(w * 0.30f, h * 0.38f),
            end = Offset(w * 0.42f, h * 0.15f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFF59E0B),
            start = Offset(w * 0.70f, h * 0.38f),
            end = Offset(w * 0.58f, h * 0.15f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )

        // Vertical ribs inside basket
        listOf(0.36f, 0.50f, 0.64f).forEach { rx ->
            drawLine(
                color = Color(0xFFBAE6FD),
                start = Offset(w * rx, h * 0.54f),
                end = Offset(w * rx, h * 0.75f),
                strokeWidth = w * 0.035f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun RealisticReportsIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Crisp report paper
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9))
            ),
            topLeft = Offset(w * 0.14f, h * 0.10f),
            size = Size(w * 0.72f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(w * 0.14f, h * 0.10f),
            size = Size(w * 0.72f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = w * 0.035f)
        )

        // Gold header strip
        drawLine(
            color = Color(0xFFE5B54B),
            start = Offset(w * 0.25f, h * 0.24f),
            end = Offset(w * 0.65f, h * 0.24f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )

        // Three colorful chart bars (red, blue, green)
        drawRoundRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(w * 0.25f, h * 0.54f),
            size = Size(w * 0.12f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFF3B82F6),
            topLeft = Offset(w * 0.44f, h * 0.42f),
            size = Size(w * 0.12f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFF22C55E),
            topLeft = Offset(w * 0.63f, h * 0.32f),
            size = Size(w * 0.12f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
    }
}

@Composable
fun RealisticAnalyticsIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.14f
        val diameter = w - pad * 2f
        val stroke = Stroke(width = w * 0.15f, cap = StrokeCap.Round)

        drawArc(
            color = Color(0xFF22C55E),
            startAngle = -90f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(diameter, diameter),
            style = stroke
        )
        drawArc(
            color = Color(0xFFF59E0B),
            startAngle = 58f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(diameter, diameter),
            style = stroke
        )
        drawArc(
            color = Color(0xFF38BDF8),
            startAngle = 171f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(diameter, diameter),
            style = stroke
        )

        // Upward sparkle / trend line inside
        val trend = Path().apply {
            moveTo(w * 0.34f, h * 0.58f)
            lineTo(w * 0.48f, h * 0.46f)
            lineTo(w * 0.56f, h * 0.53f)
            lineTo(w * 0.68f, h * 0.38f)
        }
        drawPath(
            path = trend,
            color = Color(0xFFE5B54B),
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticBackupCloudIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Sky-blue cloud puffs
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF7DD3FC), Color(0xFF0284C7))),
            topLeft = Offset(w * 0.12f, h * 0.38f),
            size = Size(w * 0.76f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawCircle(
            color = Color(0xFF38BDF8),
            radius = w * 0.22f,
            center = Offset(w * 0.44f, h * 0.36f)
        )
        drawCircle(
            color = Color(0xFF7DD3FC),
            radius = w * 0.16f,
            center = Offset(w * 0.64f, h * 0.42f)
        )

        // Emerald upload arrow
        drawLine(
            color = Color(0xFF22C55E),
            start = Offset(w * 0.50f, h * 0.84f),
            end = Offset(w * 0.50f, h * 0.50f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.37f, h * 0.61f)
                lineTo(w * 0.50f, h * 0.47f)
                lineTo(w * 0.63f, h * 0.61f)
            },
            color = Color(0xFF22C55E),
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticAboutShieldIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.84f, h * 0.24f)
            quadraticTo(w * 0.83f, h * 0.66f, w * 0.50f, h * 0.90f)
            quadraticTo(w * 0.17f, h * 0.66f, w * 0.16f, h * 0.24f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF10B981), Color(0xFF047857)))
        )
        drawPath(
            path = shield,
            color = Color(0xFFE5B54B),
            style = Stroke(width = w * 0.06f, join = StrokeJoin.Round)
        )
        // Gold check/shield mark inside
        drawPath(
            path = Path().apply {
                moveTo(w * 0.34f, h * 0.50f)
                lineTo(w * 0.46f, h * 0.62f)
                lineTo(w * 0.68f, h * 0.38f)
            },
            color = Color(0xFFFDE047),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticSettingsGearIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        val teeth = 8
        for (i in 0 until teeth) {
            val angle = i * (2.0 * PI / teeth)
            val tx = cx + (w * 0.34f * cos(angle)).toFloat()
            val ty = cy + (h * 0.34f * sin(angle)).toFloat()
            drawCircle(
                color = Color(0xFF94A3B8),
                radius = w * 0.095f,
                center = Offset(tx, ty)
            )
        }
        drawCircle(
            brush = Brush.radialGradient(colors = listOf(Color(0xFFE2E8F0), Color(0xFF64748B))),
            radius = w * 0.31f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFFE5B54B),
            radius = w * 0.15f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFF1E293B),
            radius = w * 0.065f,
            center = Offset(cx, cy)
        )
    }
}

@Composable
fun RealisticLockIcon(size: Dp = 26.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Steel shackle
        drawArc(
            color = Color(0xFFCBD5E1),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.12f),
            size = Size(w * 0.44f, h * 0.44f),
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        )
        // Golden lock body
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFFDE047), Color(0xFFD97706))),
            topLeft = Offset(w * 0.20f, h * 0.40f),
            size = Size(w * 0.60f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawCircle(
            color = Color(0xFF78350F),
            radius = w * 0.065f,
            center = Offset(w * 0.50f, h * 0.62f)
        )
    }
}
