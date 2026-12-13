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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.AppSection
import com.example.ui.DashboardTile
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
        AppSection.OPERATIONS,
        AppSection.TRANSACTIONS -> RealisticTransactionsIcon(size = size, modifier = modifier)
        AppSection.CREDIT_PURCHASES -> RealisticCreditPurchasesIcon(size = size, modifier = modifier)
        AppSection.PAYMENTS_LOG -> RealisticPaymentsLogIcon(size = size, modifier = modifier)
        AppSection.EXPENSES_LOG -> RealisticExpensesLogIcon(size = size, modifier = modifier)
        AppSection.PERSONAL_DEBTS -> RealisticDebtsWalletIcon(size = size, modifier = modifier)
        AppSection.DEBTS_OWED_TO_ME -> RealisticDebtForYouIcon(size = size, modifier = modifier)
        AppSection.DEBTS_OWED_BY_ME -> RealisticDebtOnYouIcon(size = size, modifier = modifier)
        AppSection.SHOPPING_LIST -> RealisticShoppingBasketIcon(size = size, modifier = modifier)
        AppSection.REPORTS -> RealisticReportsIcon(size = size, modifier = modifier)
        AppSection.ANALYTICS -> RealisticAnalyticsIcon(size = size, modifier = modifier)
        AppSection.BACKUP -> RealisticBackupCloudIcon(size = size, modifier = modifier)
        AppSection.ABOUT -> RealisticAboutShieldIcon(size = size, modifier = modifier)
        AppSection.SETTINGS -> RealisticSettingsGearIcon(size = size, modifier = modifier)
    }
}

@Composable
fun RealisticTileIcon(
    tile: DashboardTile,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    when (tile) {
        DashboardTile.NEW_PURCHASE -> RealisticQuickPurchaseIcon(size = size, modifier = modifier)
        DashboardTile.NEW_PAYMENT -> RealisticQuickPaymentIcon(size = size, modifier = modifier)
        DashboardTile.NEW_EXPENSE -> RealisticQuickExpenseIcon(size = size, modifier = modifier)
        DashboardTile.NEW_DEBT -> RealisticQuickDebtIcon(size = size, modifier = modifier)
        DashboardTile.SHOPS -> RealisticShopIcon(size = size, modifier = modifier)
        DashboardTile.OPERATIONS -> RealisticTransactionsIcon(size = size, modifier = modifier)
        DashboardTile.CREDIT_PURCHASES -> RealisticCreditPurchasesIcon(size = size, modifier = modifier)
        DashboardTile.PAYMENTS_LOG -> RealisticPaymentsLogIcon(size = size, modifier = modifier)
        DashboardTile.EXPENSES_LOG -> RealisticExpensesLogIcon(size = size, modifier = modifier)
        DashboardTile.PERSONAL_DEBTS -> RealisticDebtsWalletIcon(size = size, modifier = modifier)
        DashboardTile.DEBTS_OWED_TO_ME -> RealisticDebtForYouIcon(size = size, modifier = modifier)
        DashboardTile.DEBTS_OWED_BY_ME -> RealisticDebtOnYouIcon(size = size, modifier = modifier)
        DashboardTile.REPORTS -> RealisticReportsIcon(size = size, modifier = modifier)
        DashboardTile.SHOPPING_LIST -> RealisticShoppingBasketIcon(size = size, modifier = modifier)
        DashboardTile.ANALYTICS -> RealisticAnalyticsIcon(size = size, modifier = modifier)
        DashboardTile.BACKUP -> RealisticBackupCloudIcon(size = size, modifier = modifier)
        DashboardTile.SETTINGS -> RealisticSettingsGearIcon(size = size, modifier = modifier)
        DashboardTile.ABOUT -> RealisticAboutShieldIcon(size = size, modifier = modifier)
    }
}

/**
 * Shared 3D shadow + extruded bevel gloss helpers.
 */
private fun DrawScope.draw3DFloorShadow(
    cx: Float = size.width * 0.50f,
    cy: Float = size.height * 0.89f,
    rx: Float = size.width * 0.34f,
    ry: Float = size.height * 0.065f
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.32f), Color.Transparent),
            center = Offset(cx, cy),
            radius = rx * 1.15f
        ),
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f)
    )
}

private fun DrawScope.draw3DCoinBadge(
    center: Offset,
    radius: Float,
    topColor: Color = Color(0xFFFEF08A),
    midColor: Color = Color(0xFFF59E0B),
    rimColor: Color = Color(0xFF92400E)
) {
    // 3D coin thickness
    drawCircle(
        color = rimColor,
        radius = radius,
        center = Offset(center.x, center.y + radius * 0.14f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(topColor, midColor, rimColor),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color(0xFFFEF9C3).copy(alpha = 0.85f),
        radius = radius * 0.68f,
        center = center,
        style = Stroke(width = radius * 0.13f)
    )
}

private fun DrawScope.draw3DBadgePlus(center: Offset, radius: Float, bgTop: Color, bgBottom: Color) {
    drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = radius, center = Offset(center.x, center.y + radius * 0.16f))
    drawCircle(
        brush = Brush.verticalGradient(listOf(bgTop, bgBottom)),
        radius = radius,
        center = center
    )
    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = radius, center = center, style = Stroke(width = radius * 0.14f))
    val arm = radius * 0.48f
    drawLine(Color.White, Offset(center.x - arm, center.y), Offset(center.x + arm, center.y), strokeWidth = radius * 0.24f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(center.x, center.y - arm), Offset(center.x, center.y + arm), strokeWidth = radius * 0.24f, cap = StrokeCap.Round)
}

@Composable
fun RealisticHomeIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D side extrusion of house wall
        drawRoundRect(
            color = Color(0xFFB45309),
            topLeft = Offset(w * 0.18f, h * 0.46f),
            size = Size(w * 0.66f, h * 0.43f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // House front wall (warm ivory/cream)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A)),
                startY = h * 0.42f,
                endY = h * 0.87f
            ),
            topLeft = Offset(w * 0.16f, h * 0.43f),
            size = Size(w * 0.65f, h * 0.43f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = Color(0xFFD97706),
            topLeft = Offset(w * 0.16f, h * 0.43f),
            size = Size(w * 0.65f, h * 0.43f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = w * 0.032f)
        )

        // 3D Chimney
        drawRoundRect(
            color = Color(0xFF991B1B),
            topLeft = Offset(w * 0.66f, h * 0.17f),
            size = Size(w * 0.13f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(w * 0.64f, h * 0.16f),
            size = Size(w * 0.11f, h * 0.21f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Roof shadow + 3D terracotta-gold pitched roof
        val roofShadow = Path().apply {
            moveTo(w * 0.08f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.15f)
            lineTo(w * 0.92f, h * 0.50f)
            close()
        }
        drawPath(path = roofShadow, color = Color(0xFF7C2D12).copy(alpha = 0.55f))

        val roofPath = Path().apply {
            moveTo(w * 0.07f, h * 0.47f)
            lineTo(w * 0.49f, h * 0.11f)
            lineTo(w * 0.91f, h * 0.47f)
            close()
        }
        drawPath(
            path = roofPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF97316), Color(0xFFF59E0B), Color(0xFFDC2626)),
                start = Offset(w * 0.1f, h * 0.1f),
                end = Offset(w * 0.9f, h * 0.5f)
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.08f, h * 0.47f)
                lineTo(w * 0.49f, h * 0.11f)
                lineTo(w * 0.90f, h * 0.47f)
            },
            color = Color(0xFFFFEDD5).copy(alpha = 0.7f),
            style = Stroke(width = w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Recessed 3D door
        val doorLeft = w * 0.41f
        val doorTop = h * 0.54f
        val doorW = w * 0.20f
        val doorH = h * 0.32f
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF10B981), Color(0xFF047857))),
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawCircle(
            color = Color(0xFFFACC15),
            radius = w * 0.028f,
            center = Offset(doorLeft + doorW * 0.72f, doorTop + doorH * 0.54f)
        )

        // Glossy sky-blue window
        val winX = w * 0.22f
        val winY = h * 0.55f
        val winS = w * 0.14f
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFBAE6FD), Color(0xFF0284C7))),
            topLeft = Offset(winX, winY),
            size = Size(winS, winS),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFF0369A1),
            topLeft = Offset(winX, winY),
            size = Size(winS, winS),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(width = w * 0.022f)
        )
    }
}

@Composable
fun RealisticShopIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D depth edge
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(w * 0.16f, h * 0.44f),
            size = Size(w * 0.71f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Storefront front wall
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFFEF3C7), Color(0xFFFCD34D))),
            topLeft = Offset(w * 0.14f, h * 0.41f),
            size = Size(w * 0.70f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        drawRoundRect(
            color = Color(0xFFB45309),
            topLeft = Offset(w * 0.14f, h * 0.41f),
            size = Size(w * 0.70f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
            style = Stroke(width = w * 0.03f)
        )

        // Glossy glass display window
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7))),
            topLeft = Offset(w * 0.21f, h * 0.51f),
            size = Size(w * 0.30f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(w * 0.25f, h * 0.68f),
            end = Offset(w * 0.36f, h * 0.54f),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round
        )

        // Emerald shop door
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
            topLeft = Offset(w * 0.57f, h * 0.51f),
            size = Size(w * 0.20f, h * 0.35f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawCircle(color = Color(0xFFFACC15), radius = w * 0.025f, center = Offset(w * 0.62f, h * 0.69f))

        // 3D striped awning roof
        val awningTop = h * 0.14f
        val awningBottom = h * 0.43f
        val roofPath = Path().apply {
            moveTo(w * 0.13f, awningTop)
            lineTo(w * 0.87f, awningTop)
            lineTo(w * 0.93f, awningBottom)
            lineTo(w * 0.07f, awningBottom)
            close()
        }
        drawPath(
            path = roofPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFF87171), Color(0xFFDC2626)))
        )

        val stripeCount = 5
        val stripeW = (w * 0.86f) / stripeCount
        for (i in 0 until stripeCount) {
            val sx = w * 0.07f + i * stripeW
            val isLight = i % 2 == 1
            if (isLight) {
                drawRect(
                    color = Color(0xFFFFFBEB),
                    topLeft = Offset(sx + stripeW * 0.1f, awningTop + h * 0.02f),
                    size = Size(stripeW * 0.8f, awningBottom - awningTop - h * 0.02f)
                )
            }
            drawCircle(
                color = if (isLight) Color(0xFFFEF3C7) else Color(0xFFB91C1C),
                radius = stripeW * 0.48f,
                center = Offset(sx + stripeW * 0.5f, awningBottom)
            )
        }
        drawLine(
            color = Color(0xFF7F1D1D),
            start = Offset(w * 0.13f, awningTop),
            end = Offset(w * 0.87f, awningTop),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun RealisticQuickPurchaseIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // Back 3D extruded depth of shopping bag
        drawRoundRect(
            color = Color(0xFF3730A3),
            topLeft = Offset(w * 0.21f, h * 0.30f),
            size = Size(w * 0.58f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        // Bag handle loop
        drawArc(
            color = Color(0xFFFBBF24),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.12f),
            size = Size(w * 0.30f, h * 0.30f),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
        )
        // Glossy receipt peeking inside bag
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFEF3C7))),
            topLeft = Offset(w * 0.30f, h * 0.18f),
            size = Size(w * 0.38f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        // Main 3D indigo bag body
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF818CF8), Color(0xFF4F46E5), Color(0xFF312E81)),
                start = Offset(w * 0.15f, h * 0.26f),
                end = Offset(w * 0.80f, h * 0.86f)
            ),
            topLeft = Offset(w * 0.17f, h * 0.27f),
            size = Size(w * 0.58f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawRoundRect(
            color = Color(0xFFC7D2FE).copy(alpha = 0.7f),
            topLeft = Offset(w * 0.17f, h * 0.27f),
            size = Size(w * 0.58f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Stroke(width = w * 0.025f)
        )
        // Invoice lines on bag front
        drawLine(Color.White.copy(alpha = 0.9f), Offset(w * 0.28f, h * 0.45f), Offset(w * 0.60f, h * 0.45f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFDE047), Offset(w * 0.28f, h * 0.58f), Offset(w * 0.52f, h * 0.58f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)

        // Glowing 3D emerald + badge
        draw3DBadgePlus(
            center = Offset(w * 0.75f, h * 0.70f),
            radius = w * 0.17f,
            bgTop = Color(0xFF34D399),
            bgBottom = Color(0xFF059669)
        )
    }
}

@Composable
fun RealisticQuickPaymentIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D banknote base extrusion
        drawRoundRect(
            color = Color(0xFF065F46),
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Crisp emerald cash banknote
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF10B981), Color(0xFF047857))),
            topLeft = Offset(w * 0.12f, h * 0.20f),
            size = Size(w * 0.68f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFFA7F3D0),
            topLeft = Offset(w * 0.18f, h * 0.26f),
            size = Size(w * 0.56f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = w * 0.025f)
        )
        // Center emblem on bill
        drawCircle(color = Color(0xFFD1FAE5), radius = w * 0.10f, center = Offset(w * 0.46f, h * 0.43f))

        // Overlapping 3D gold coins
        draw3DCoinBadge(center = Offset(w * 0.72f, h * 0.70f), radius = w * 0.17f)
        draw3DCoinBadge(center = Offset(w * 0.55f, h * 0.74f), radius = w * 0.13f)
    }
}

@Composable
fun RealisticQuickExpenseIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D pouch depth
        drawRoundRect(
            color = Color(0xFF881337),
            topLeft = Offset(w * 0.18f, h * 0.26f),
            size = Size(w * 0.64f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
        )
        // Coral-rose cash card/wallet
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF9F1239))),
            topLeft = Offset(w * 0.15f, h * 0.22f),
            size = Size(w * 0.64f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
        )
        drawRoundRect(
            color = Color(0xFFFECDD3).copy(alpha = 0.75f),
            topLeft = Offset(w * 0.15f, h * 0.22f),
            size = Size(w * 0.64f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f),
            style = Stroke(width = w * 0.025f)
        )
        // Outgoing white arrow inside
        drawLine(Color.White, Offset(w * 0.47f, h * 0.36f), Offset(w * 0.47f, h * 0.64f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawPath(
            path = Path().apply {
                moveTo(w * 0.34f, h * 0.53f)
                lineTo(w * 0.47f, h * 0.66f)
                lineTo(w * 0.60f, h * 0.53f)
            },
            color = Color.White,
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        draw3DCoinBadge(center = Offset(w * 0.76f, h * 0.70f), radius = w * 0.15f)
    }
}

@Composable
fun RealisticQuickDebtIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D card depth
        drawRoundRect(
            color = Color(0xFF581C87),
            topLeft = Offset(w * 0.17f, h * 0.20f),
            size = Size(w * 0.64f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        // Royal purple promissory ledger card
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFC084FC), Color(0xFF9333EA), Color(0xFF6B21A8))),
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.64f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawRoundRect(
            color = Color(0xFFF3E8FF).copy(alpha = 0.75f),
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.64f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Stroke(width = w * 0.025f)
        )
        // Two bidirectional lines + seal
        drawLine(Color(0xFFFDE047), Offset(w * 0.26f, h * 0.34f), Offset(w * 0.62f, h * 0.34f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.26f, h * 0.50f), Offset(w * 0.56f, h * 0.50f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.65f), Offset(w * 0.26f, h * 0.63f), Offset(w * 0.46f, h * 0.63f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)

        draw3DBadgePlus(
            center = Offset(w * 0.75f, h * 0.70f),
            radius = w * 0.17f,
            bgTop = Color(0xFFFBBF24),
            bgBottom = Color(0xFFD97706)
        )
    }
}

@Composable
fun RealisticTransactionsIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D back sheet offset
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(w * 0.16f, h * 0.13f),
            size = Size(w * 0.64f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        // Crisp front white receipt ledger sheet
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))),
            topLeft = Offset(w * 0.12f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        drawRoundRect(
            color = Color(0xFF64748B),
            topLeft = Offset(w * 0.12f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = Stroke(width = w * 0.03f)
        )

        drawLine(Color(0xFF0284C7), Offset(w * 0.23f, h * 0.25f), Offset(w * 0.65f, h * 0.25f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFEF4444), radius = w * 0.04f, center = Offset(w * 0.25f, h * 0.41f))
        drawLine(Color(0xFFEF4444), Offset(w * 0.34f, h * 0.41f), Offset(w * 0.64f, h * 0.41f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
        drawCircle(Color(0xFF22C55E), radius = w * 0.04f, center = Offset(w * 0.25f, h * 0.56f))
        drawLine(Color(0xFF22C55E), Offset(w * 0.34f, h * 0.56f), Offset(w * 0.60f, h * 0.56f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.23f, h * 0.70f), Offset(w * 0.50f, h * 0.70f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)

        draw3DCoinBadge(center = Offset(w * 0.72f, h * 0.69f), radius = w * 0.20f)
    }
}

@Composable
fun RealisticCreditPurchasesIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D depth layer
        drawRoundRect(
            color = Color(0xFF9A3412),
            topLeft = Offset(w * 0.17f, h * 0.14f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Warm amber-orange invoice sheet
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFEDD5), Color(0xFFFDBA74))),
            topLeft = Offset(w * 0.14f, h * 0.11f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFFEA580C),
            topLeft = Offset(w * 0.14f, h * 0.11f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = w * 0.03f)
        )
        // Orange invoice rows
        drawLine(Color(0xFFEA580C), Offset(w * 0.25f, h * 0.27f), Offset(w * 0.64f, h * 0.27f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color(0xFFC2410C), Offset(w * 0.25f, h * 0.43f), Offset(w * 0.58f, h * 0.43f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
        drawLine(Color(0xFF9A3412), Offset(w * 0.25f, h * 0.58f), Offset(w * 0.50f, h * 0.58f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)

        // 3D Clock/Credit badge
        val badgeCenter = Offset(w * 0.72f, h * 0.68f)
        val r = w * 0.19f
        drawCircle(color = Color(0xFF7C2D12), radius = r, center = Offset(badgeCenter.x, badgeCenter.y + r * 0.14f))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFB923C), Color(0xFFEA580C))),
            radius = r,
            center = badgeCenter
        )
        drawLine(Color.White, badgeCenter, Offset(badgeCenter.x, badgeCenter.y - r * 0.52f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
        drawLine(Color.White, badgeCenter, Offset(badgeCenter.x + r * 0.45f, badgeCenter.y + r * 0.15f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    }
}

@Composable
fun RealisticPaymentsLogIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D depth card
        drawRoundRect(
            color = Color(0xFF115E59),
            topLeft = Offset(w * 0.16f, h * 0.15f),
            size = Size(w * 0.64f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Teal-mint receipt
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFCCFBF1), Color(0xFF5EEAD4))),
            topLeft = Offset(w * 0.13f, h * 0.12f),
            size = Size(w * 0.64f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFF0D9488),
            topLeft = Offset(w * 0.13f, h * 0.12f),
            size = Size(w * 0.64f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = w * 0.03f)
        )
        drawLine(Color(0xFF0F766E), Offset(w * 0.24f, h * 0.29f), Offset(w * 0.62f, h * 0.29f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color(0xFF14B8A6), Offset(w * 0.24f, h * 0.45f), Offset(w * 0.54f, h * 0.45f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)

        // Emerald verified check seal
        val c = Offset(w * 0.72f, h * 0.68f)
        val r = w * 0.19f
        drawCircle(color = Color(0xFF065F46), radius = r, center = Offset(c.x, c.y + r * 0.14f))
        drawCircle(brush = Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF059669))), radius = r, center = c)
        drawPath(
            path = Path().apply {
                moveTo(c.x - r * 0.42f, c.y + r * 0.04f)
                lineTo(c.x - r * 0.10f, c.y + r * 0.36f)
                lineTo(c.x + r * 0.46f, c.y - r * 0.30f)
            },
            color = Color.White,
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticExpensesLogIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D depth card
        drawRoundRect(
            color = Color(0xFF991B1B),
            topLeft = Offset(w * 0.19f, h * 0.14f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Light rose cash expense slip
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF1F2), Color(0xFFFECDD3))),
            topLeft = Offset(w * 0.16f, h * 0.11f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(w * 0.16f, h * 0.11f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = w * 0.03f)
        )
        drawLine(Color(0xFFDC2626), Offset(w * 0.27f, h * 0.28f), Offset(w * 0.66f, h * 0.28f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color(0xFFF43F5E), Offset(w * 0.27f, h * 0.44f), Offset(w * 0.58f, h * 0.44f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFB7185), Offset(w * 0.27f, h * 0.60f), Offset(w * 0.50f, h * 0.60f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)

        draw3DCoinBadge(center = Offset(w * 0.73f, h * 0.68f), radius = w * 0.17f, topColor = Color(0xFFFCA5A5), midColor = Color(0xFFEF4444), rimColor = Color(0xFF991B1B))
    }
}

@Composable
fun RealisticDebtsWalletIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // Crisp green banknote peeking out at top
        drawRoundRect(
            brush = Brush.linearGradient(colors = listOf(Color(0xFF4ADE80), Color(0xFF15803D))),
            topLeft = Offset(w * 0.19f, h * 0.12f),
            size = Size(w * 0.62f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = Color(0xFFBBF7D0),
            topLeft = Offset(w * 0.25f, h * 0.18f),
            size = Size(w * 0.50f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(width = w * 0.022f)
        )

        // 3D wallet extrusion
        drawRoundRect(
            color = Color(0xFF451A03),
            topLeft = Offset(w * 0.12f, h * 0.34f),
            size = Size(w * 0.78f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        // Rich leather wallet front
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFF78350F))),
            topLeft = Offset(w * 0.10f, h * 0.30f),
            size = Size(w * 0.78f, h * 0.55f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawRoundRect(
            color = Color(0xFFFDE047).copy(alpha = 0.75f),
            topLeft = Offset(w * 0.10f, h * 0.30f),
            size = Size(w * 0.78f, h * 0.55f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = w * 0.03f)
        )

        // Golden strap + snap clasp
        drawRoundRect(
            brush = Brush.horizontalGradient(colors = listOf(Color(0xFFFEF08A), Color(0xFFE5B54B))),
            topLeft = Offset(w * 0.60f, h * 0.48f),
            size = Size(w * 0.32f, h * 0.21f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(color = Color(0xFF78350F), radius = w * 0.042f, center = Offset(w * 0.71f, h * 0.585f))
    }
}

@Composable
fun RealisticDebtForYouIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D green stacked cylinder/coin + upward green shield arrow
        draw3DCoinBadge(center = Offset(w * 0.42f, h * 0.64f), radius = w * 0.25f, topColor = Color(0xFFBBF7D0), midColor = Color(0xFF22C55E), rimColor = Color(0xFF14532D))
        draw3DCoinBadge(center = Offset(w * 0.42f, h * 0.50f), radius = w * 0.25f, topColor = Color(0xFFDCFCE7), midColor = Color(0xFF16A34A), rimColor = Color(0xFF14532D))

        // Upward crisp white-gold arrow
        drawLine(Color(0xFFFEF08A), Offset(w * 0.72f, h * 0.66f), Offset(w * 0.72f, h * 0.22f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
        drawPath(
            path = Path().apply {
                moveTo(w * 0.56f, h * 0.37f)
                lineTo(w * 0.72f, h * 0.19f)
                lineTo(w * 0.88f, h * 0.37f)
            },
            color = Color(0xFF22C55E),
            style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticDebtOnYouIcon(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D crimson stacked obligation coin
        draw3DCoinBadge(center = Offset(w * 0.42f, h * 0.64f), radius = w * 0.25f, topColor = Color(0xFFFECACA), midColor = Color(0xFFEF4444), rimColor = Color(0xFF7F1D1D))
        draw3DCoinBadge(center = Offset(w * 0.42f, h * 0.50f), radius = w * 0.25f, topColor = Color(0xFFFEE2E2), midColor = Color(0xFFDC2626), rimColor = Color(0xFF7F1D1D))

        // Downward alert arrow
        drawLine(Color(0xFFFCA5A5), Offset(w * 0.72f, h * 0.22f), Offset(w * 0.72f, h * 0.66f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
        drawPath(
            path = Path().apply {
                moveTo(w * 0.56f, h * 0.51f)
                lineTo(w * 0.72f, h * 0.69f)
                lineTo(w * 0.88f, h * 0.51f)
            },
            color = Color(0xFFDC2626),
            style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticShoppingBasketIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D produce with highlight spheres
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF86EFAC), Color(0xFF16A34A)), center = Offset(w * 0.30f, h * 0.31f)), radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.35f))
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFDBA74), Color(0xFFEA580C)), center = Offset(w * 0.51f, h * 0.29f)), radius = w * 0.12f, center = Offset(w * 0.55f, h * 0.33f))
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFCA5A5), Color(0xFFDC2626)), center = Offset(w * 0.64f, h * 0.34f)), radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.38f))

        // 3D Basket base shadow
        val basketDepth = Path().apply {
            moveTo(w * 0.14f, h * 0.45f)
            lineTo(w * 0.90f, h * 0.45f)
            lineTo(w * 0.80f, h * 0.87f)
            lineTo(w * 0.24f, h * 0.87f)
            close()
        }
        drawPath(path = basketDepth, color = Color(0xFF075985))

        val basketPath = Path().apply {
            moveTo(w * 0.12f, h * 0.42f)
            lineTo(w * 0.88f, h * 0.42f)
            lineTo(w * 0.78f, h * 0.84f)
            lineTo(w * 0.22f, h * 0.84f)
            close()
        }
        drawPath(
            path = basketPath,
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)))
        )
        drawPath(
            path = basketPath,
            color = Color(0xFF0369A1),
            style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
        )

        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))),
            topLeft = Offset(w * 0.08f, h * 0.38f),
            size = Size(w * 0.84f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        drawLine(Color(0xFFF59E0B), Offset(w * 0.30f, h * 0.38f), Offset(w * 0.42f, h * 0.15f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawLine(Color(0xFFF59E0B), Offset(w * 0.70f, h * 0.38f), Offset(w * 0.58f, h * 0.15f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)

        listOf(0.36f, 0.50f, 0.64f).forEach { rx ->
            drawLine(Color(0xFFBAE6FD), Offset(w * rx, h * 0.54f), Offset(w * rx, h * 0.75f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun RealisticReportsIcon(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D depth card
        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(w * 0.18f, h * 0.13f),
            size = Size(w * 0.72f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Report folio front
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))),
            topLeft = Offset(w * 0.14f, h * 0.10f),
            size = Size(w * 0.72f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(w * 0.14f, h * 0.10f),
            size = Size(w * 0.72f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = w * 0.032f)
        )

        drawLine(Color(0xFFE5B54B), Offset(w * 0.25f, h * 0.24f), Offset(w * 0.65f, h * 0.24f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)

        // 3D Bar Columns (extruded shade + glossy top)
        drawRoundRect(color = Color(0xFFB91C1C), topLeft = Offset(w * 0.27f, h * 0.55f), size = Size(w * 0.12f, h * 0.24f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))
        drawRoundRect(brush = Brush.verticalGradient(listOf(Color(0xFFFCA5A5), Color(0xFFEF4444))), topLeft = Offset(w * 0.25f, h * 0.53f), size = Size(w * 0.12f, h * 0.24f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))

        drawRoundRect(color = Color(0xFF1D4ED8), topLeft = Offset(w * 0.46f, h * 0.43f), size = Size(w * 0.12f, h * 0.36f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))
        drawRoundRect(brush = Brush.verticalGradient(listOf(Color(0xFF93C5FD), Color(0xFF3B82F6))), topLeft = Offset(w * 0.44f, h * 0.41f), size = Size(w * 0.12f, h * 0.36f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))

        drawRoundRect(color = Color(0xFF15803D), topLeft = Offset(w * 0.65f, h * 0.33f), size = Size(w * 0.12f, h * 0.46f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))
        drawRoundRect(brush = Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF22C55E))), topLeft = Offset(w * 0.63f, h * 0.31f), size = Size(w * 0.12f, h * 0.46f), cornerRadius = CornerRadius(w * 0.03f, w * 0.03f))
    }
}

@Composable
fun RealisticAnalyticsIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        val pad = w * 0.14f
        val diameter = w - pad * 2f
        val stroke = Stroke(width = w * 0.15f, cap = StrokeCap.Round)

        // 3D ring base shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.22f),
            radius = diameter * 0.5f,
            center = Offset(w * 0.5f, h * 0.54f),
            style = stroke
        )
        drawArc(Color(0xFF22C55E), -90f, 140f, false, Offset(pad, pad), Size(diameter, diameter), style = stroke)
        drawArc(Color(0xFFF59E0B), 58f, 105f, false, Offset(pad, pad), Size(diameter, diameter), style = stroke)
        drawArc(Color(0xFF38BDF8), 171f, 90f, false, Offset(pad, pad), Size(diameter, diameter), style = stroke)

        val trend = Path().apply {
            moveTo(w * 0.32f, h * 0.60f)
            lineTo(w * 0.47f, h * 0.47f)
            lineTo(w * 0.56f, h * 0.54f)
            lineTo(w * 0.70f, h * 0.37f)
        }
        drawPath(
            path = trend,
            color = Color(0xFFE5B54B),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticBackupCloudIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        // 3D Cloud bottom extrusion
        drawRoundRect(
            color = Color(0xFF075985),
            topLeft = Offset(w * 0.14f, h * 0.42f),
            size = Size(w * 0.76f, h * 0.35f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFBAE6FD), Color(0xFF0284C7))),
            topLeft = Offset(w * 0.12f, h * 0.37f),
            size = Size(w * 0.76f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawCircle(brush = Brush.radialGradient(listOf(Color.White, Color(0xFF38BDF8))), radius = w * 0.22f, center = Offset(w * 0.44f, h * 0.35f))
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFE0F2FE), Color(0xFF7DD3FC))), radius = w * 0.16f, center = Offset(w * 0.64f, h * 0.41f))

        drawLine(Color(0xFF22C55E), Offset(w * 0.50f, h * 0.85f), Offset(w * 0.50f, h * 0.49f), strokeWidth = w * 0.095f, cap = StrokeCap.Round)
        drawPath(
            path = Path().apply {
                moveTo(w * 0.36f, h * 0.61f)
                lineTo(w * 0.50f, h * 0.46f)
                lineTo(w * 0.64f, h * 0.61f)
            },
            color = Color(0xFF22C55E),
            style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticAboutShieldIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        val shieldBack = Path().apply {
            moveTo(w * 0.52f, h * 0.13f)
            lineTo(w * 0.86f, h * 0.27f)
            quadraticTo(w * 0.85f, h * 0.69f, w * 0.52f, h * 0.92f)
            quadraticTo(w * 0.19f, h * 0.69f, w * 0.18f, h * 0.27f)
            close()
        }
        drawPath(path = shieldBack, color = Color(0xFF064E3B))

        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.09f)
            lineTo(w * 0.84f, h * 0.23f)
            quadraticTo(w * 0.83f, h * 0.65f, w * 0.50f, h * 0.89f)
            quadraticTo(w * 0.17f, h * 0.65f, w * 0.16f, h * 0.23f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF34D399), Color(0xFF059669), Color(0xFF047857)))
        )
        drawPath(path = shield, color = Color(0xFFE5B54B), style = Stroke(width = w * 0.055f, join = StrokeJoin.Round))
        drawPath(
            path = Path().apply {
                moveTo(w * 0.34f, h * 0.49f)
                lineTo(w * 0.46f, h * 0.61f)
                lineTo(w * 0.68f, h * 0.37f)
            },
            color = Color(0xFFFEF08A),
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RealisticSettingsGearIcon(size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.48f
        draw3DFloorShadow()

        val teeth = 8
        // 3D gear bottom thickness
        for (i in 0 until teeth) {
            val angle = i * (2.0 * PI / teeth)
            val tx = cx + (w * 0.34f * cos(angle)).toFloat()
            val ty = cy + h * 0.04f + (h * 0.34f * sin(angle)).toFloat()
            drawCircle(color = Color(0xFF475569), radius = w * 0.095f, center = Offset(tx, ty))
        }
        drawCircle(color = Color(0xFF475569), radius = w * 0.31f, center = Offset(cx, cy + h * 0.04f))

        for (i in 0 until teeth) {
            val angle = i * (2.0 * PI / teeth)
            val tx = cx + (w * 0.34f * cos(angle)).toFloat()
            val ty = cy + (h * 0.34f * sin(angle)).toFloat()
            drawCircle(color = Color(0xFFCBD5E1), radius = w * 0.095f, center = Offset(tx, ty))
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF64748B)),
                center = Offset(cx - w * 0.09f, cy - h * 0.09f)
            ),
            radius = w * 0.31f,
            center = Offset(cx, cy)
        )
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))), radius = w * 0.16f, center = Offset(cx, cy))
        drawCircle(color = Color(0xFF1E293B), radius = w * 0.068f, center = Offset(cx, cy))
    }
}

@Composable
fun RealisticLockIcon(size: Dp = 26.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        draw3DFloorShadow()

        drawArc(
            color = Color(0xFFE2E8F0),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.12f),
            size = Size(w * 0.44f, h * 0.44f),
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(w * 0.21f, h * 0.43f),
            size = Size(w * 0.60f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFD97706))),
            topLeft = Offset(w * 0.19f, h * 0.39f),
            size = Size(w * 0.60f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawCircle(color = Color(0xFF78350F), radius = w * 0.065f, center = Offset(w * 0.49f, h * 0.61f))
    }
}
