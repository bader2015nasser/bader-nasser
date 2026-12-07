package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.MonthlyTrendPoint
import com.example.ui.theme.HesabTheme

@Composable
fun MonthlyAnalyticsChart(
    trends: List<MonthlyTrendPoint>,
    currency: String,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val hasAnyActivity = trends.any { it.purchases > 0 || it.payments > 0 || it.expenses > 0 }
    var selectedIdx by remember(trends.size) {
        mutableIntStateOf((trends.size - 1).coerceAtLeast(0))
    }

    SectionCard(
        title = str.analyticsTitle,
        modifier = modifier
    ) {
        if (!hasAnyActivity || trends.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Rounded.BarChart,
                message = str.analyticsEmpty
            )
            return@SectionCard
        }

        val maxVal = remember(trends) {
            trends.maxOf { maxOf(it.purchases, it.payments, it.expenses) }.coerceAtLeast(1.0)
        }
        val purchaseColor = hc.red
        val paymentColor = hc.green
        val expenseColor = hc.red.copy(alpha = 0.65f)
        val gridColor = hc.cardBorder

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(label = str.purchasesWord, color = purchaseColor)
            LegendDot(label = str.paymentsWord, color = paymentColor)
            LegendDot(label = str.expensesWord, color = expenseColor)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val w = size.width
            val h = size.height
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val gy = h - (h * i / gridSteps.toFloat())
                drawLine(
                    color = gridColor.copy(alpha = 0.7f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val groupCount = trends.size.coerceAtLeast(1)
            val groupWidth = w / groupCount
            val barWidth = (groupWidth * 0.2f).coerceIn(6.dp.toPx(), 16.dp.toPx())
            val gap = (barWidth * 0.25f).coerceAtLeast(2.dp.toPx())
            val totalBarsWidth = barWidth * 3 + gap * 2
            val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

            trends.forEachIndexed { idx, point ->
                val groupCenter = groupWidth * idx + groupWidth / 2f
                val startX = groupCenter - totalBarsWidth / 2f

                if (idx == selectedIdx) {
                    drawRoundRect(
                        color = hc.gold.copy(alpha = 0.12f),
                        topLeft = Offset(groupWidth * idx + 4.dp.toPx(), 0f),
                        size = Size(groupWidth - 8.dp.toPx(), h),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }

                val values = listOf(
                    point.purchases to purchaseColor,
                    point.payments to paymentColor,
                    point.expenses to expenseColor
                )
                values.forEachIndexed { barIdx, (value, color) ->
                    val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                    val barHeight = if (value > 0) (ratio * (h - 8.dp.toPx())).coerceAtLeast(4.dp.toPx()) else 0f
                    if (barHeight > 0f) {
                        val bx = startX + barIdx * (barWidth + gap)
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(bx, h - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(trends) { idx, pt ->
                val selected = idx == selectedIdx
                FilterChip(
                    selected = selected,
                    onClick = { selectedIdx = idx },
                    label = {
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = hc.gold,
                        selectedLabelColor = hc.onGold,
                        containerColor = hc.surfaceElevated,
                        labelColor = hc.textSecondary
                    ),
                    modifier = Modifier.heightIn(min = 42.dp)
                )
            }
        }

        val selected = trends.getOrNull(selectedIdx)
        if (selected != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = hc.surfaceElevated,
                border = BorderStroke(1.dp, hc.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricMini(
                        label = "${str.purchasesWord} (${selected.label})",
                        value = FormatUtils.money(selected.purchases, currency),
                        color = hc.red
                    )
                    MetricMini(
                        label = str.paymentsWord,
                        value = FormatUtils.money(selected.payments, currency),
                        color = hc.green
                    )
                    MetricMini(
                        label = str.expensesWord,
                        value = FormatUtils.money(selected.expenses, currency),
                        color = hc.red
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val hc = HesabTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = hc.textSecondary
        )
    }
}

@Composable
private fun MetricMini(label: String, value: String, color: Color) {
    val hc = HesabTheme.colors
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = hc.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
