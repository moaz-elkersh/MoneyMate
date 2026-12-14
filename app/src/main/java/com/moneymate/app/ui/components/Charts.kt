package com.moneymate.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.moneymate.app.data.remote.CashflowPointDto
import com.moneymate.app.data.remote.CategoryBreakdownDto
import com.moneymate.app.ui.theme.BrightBlue
import com.moneymate.app.ui.theme.EmeraldGreen
import java.util.Locale
import kotlin.math.max

fun parseHexColor(hex: String, fallback: Color = BrightBlue): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

fun formatMoney(amount: Double, currency: String = "EGP"): String {
    val formatted = String.format(Locale.US, "%,.0f", amount)
    return "$currency $formatted"
}

@Composable
fun CashflowLineChart(
    points: List<CashflowPointDto>,
    currency: String = "EGP",
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    var selectedIndex by remember(points) { mutableIntStateOf((points.size / 2).coerceIn(0, points.lastIndex)) }
    val selectedPoint = points[selectedIndex.coerceIn(0, points.lastIndex)]

    Column(modifier = modifier.fillMaxWidth()) {
        // Interactive Floating Tooltip Box (matching Page 3 screenshot)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedPoint.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Income: ${formatMoney(selectedPoint.income, currency)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BrightBlue)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Expense: ${formatMoney(selectedPoint.expense, currency)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            val maxVal = max(
                points.maxOfOrNull { max(it.income, it.expense) } ?: 1000.0,
                100.0
            ) * 1.15

            val paddingHorizontal = 16.dp.toPx()
            val paddingVertical = 14.dp.toPx()
            val chartWidth = size.width - paddingHorizontal * 2
            val chartHeight = size.height - paddingVertical * 2

            // Draw subtle horizontal gridlines
            for (i in 0..3) {
                val y = paddingVertical + (chartHeight / 3f) * i
                drawLine(
                    color = gridColor,
                    start = Offset(paddingHorizontal, y),
                    end = Offset(size.width - paddingHorizontal, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val stepX = if (points.size > 1) chartWidth / (points.size - 1) else chartWidth / 2f

            fun buildOffsets(values: List<Double>): List<Offset> {
                return values.mapIndexed { index, value ->
                    val x = paddingHorizontal + stepX * index
                    val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                    val y = paddingVertical + chartHeight * (1f - ratio)
                    Offset(x, y)
                }
            }

            val incomeOffsets = buildOffsets(points.map { it.income })
            val expenseOffsets = buildOffsets(points.map { it.expense })

            fun drawSmoothCurve(offsets: List<Offset>, lineColor: Color, fillTopColor: Color) {
                if (offsets.size < 2) return
                val path = Path().apply {
                    moveTo(offsets.first().x, offsets.first().y)
                    for (i in 0 until offsets.size - 1) {
                        val p0 = offsets[i]
                        val p1 = offsets[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(offsets.last().x, paddingVertical + chartHeight)
                    lineTo(offsets.first().x, paddingVertical + chartHeight)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(fillTopColor.copy(alpha = 0.22f), Color.Transparent),
                        startY = paddingVertical,
                        endY = paddingVertical + chartHeight
                    )
                )

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            drawSmoothCurve(incomeOffsets, EmeraldGreen, EmeraldGreen)
            drawSmoothCurve(expenseOffsets, BrightBlue, BrightBlue)

            // Vertical indicator at selected index
            val selIdx = selectedIndex.coerceIn(0, incomeOffsets.lastIndex)
            val selX = incomeOffsets[selIdx].x
            drawLine(
                color = BrightBlue.copy(alpha = 0.35f),
                start = Offset(selX, paddingVertical),
                end = Offset(selX, paddingVertical + chartHeight),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            )

            // Draw nodes
            incomeOffsets.forEachIndexed { idx, pt ->
                drawCircle(
                    color = Color.White,
                    radius = if (idx == selIdx) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = EmeraldGreen,
                    radius = if (idx == selIdx) 4.dp.toPx() else 2.5.dp.toPx(),
                    center = pt
                )
            }
            expenseOffsets.forEachIndexed { idx, pt ->
                drawCircle(
                    color = Color.White,
                    radius = if (idx == selIdx) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = BrightBlue,
                    radius = if (idx == selIdx) 4.dp.toPx() else 2.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive Month/Day Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { index, pt ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .clickable { selectedIndex = index }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    categories: List<CategoryBreakdownDto>,
    centerLabel: String,
    centerAmount: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(190.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val strokeWidth = 24.dp.toPx()
                val total = categories.sumOf { it.amount }
                if (total <= 0.0 || categories.isEmpty()) {
                    drawArc(
                        color = Color(0xFFE2E8F0),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    var startAngle = -90f
                    val gapDegrees = if (categories.size > 1) 4f else 0f
                    categories.forEach { item ->
                        val sweep = ((item.amount / total) * 360.0).toFloat()
                        if (sweep > 0f) {
                            drawArc(
                                color = parseHexColor(item.colorHex),
                                startAngle = startAngle + gapDegrees / 2f,
                                sweepAngle = (sweep - gapDegrees).coerceAtLeast(2f),
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = centerAmount,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Legend Chips matching Page 4 & 5
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { cat ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(cat.colorHex))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${cat.category} (${cat.percentage.toInt()}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeExpenseBarChart(
    points: List<CashflowPointDto>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val maxVal = max(points.maxOfOrNull { max(it.income, it.expense) } ?: 1000.0, 100.0) * 1.15
            val groupWidth = size.width / points.size
            val barWidth = (groupWidth * 0.26f).coerceIn(8.dp.toPx(), 18.dp.toPx())
            val spacing = 4.dp.toPx()

            points.forEachIndexed { idx, pt ->
                val centerX = groupWidth * idx + groupWidth / 2f
                val incHeight = ((pt.income / maxVal).toFloat().coerceIn(0f, 1f)) * (size.height - 12.dp.toPx())
                val expHeight = ((pt.expense / maxVal).toFloat().coerceIn(0f, 1f)) * (size.height - 12.dp.toPx())

                drawRoundRect(
                    color = EmeraldGreen,
                    topLeft = Offset(centerX - barWidth - spacing / 2f, size.height - incHeight),
                    size = Size(barWidth, incHeight.coerceAtLeast(4.dp.toPx())),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                )

                drawRoundRect(
                    color = BrightBlue,
                    topLeft = Offset(centerX + spacing / 2f, size.height - expHeight),
                    size = Size(barWidth, expHeight.coerceAtLeast(4.dp.toPx())),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
