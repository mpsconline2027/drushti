package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SubjectAnalyticsSummary
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.SuccessGreen

@Composable
fun AccuracyRadialGauge(
    accuracyPercent: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    val safeTarget = accuracyPercent.coerceIn(0, 100) / 100f
    val animatedSweep by animateFloatAsState(
        targetValue = safeTarget * 240f,
        animationSpec = tween(700),
        label = "accuracySweep"
    )
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val activeColor = when {
        accuracyPercent >= 75 -> SuccessGreen
        accuracyPercent >= 45 -> GoldBright
        else -> LiveCrimson
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(136.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val strokePx = 12.dp.toPx()
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = 150f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$accuracyPercent%",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ScoreTrendLineChart(
    accuracyPoints: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotAccent = GoldBright
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val hPad = 16.dp.toPx()
            val vPad = 16.dp.toPx()
            val plotW = (size.width - hPad * 2).coerceAtLeast(1f)
            val plotH = (size.height - vPad * 2).coerceAtLeast(1f)

            // Reference horizontal grid lines (0%, 50%, 100%)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = vPad + plotH * (1f - frac)
                drawLine(
                    color = gridColor,
                    start = Offset(hPad, y),
                    end = Offset(size.width - hPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (accuracyPoints.isEmpty()) return@Canvas

            val stepX = if (accuracyPoints.size == 1) 0f else plotW / (accuracyPoints.size - 1)
            val offsets = accuracyPoints.mapIndexed { idx, pct ->
                val x = if (accuracyPoints.size == 1) size.width / 2f else hPad + idx * stepX
                val y = vPad + plotH * (1f - (pct.coerceIn(0, 100) / 100f))
                Offset(x, y)
            }

            if (offsets.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(offsets.first().x, size.height - vPad)
                    offsets.forEach { lineTo(it.x, it.y) }
                    lineTo(offsets.last().x, size.height - vPad)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.24f),
                            lineColor.copy(alpha = 0.02f)
                        ),
                        startY = vPad,
                        endY = size.height - vPad
                    )
                )

                val strokePath = Path().apply {
                    moveTo(offsets.first().x, offsets.first().y)
                    for (i in 1 until offsets.size) {
                        lineTo(offsets[i].x, offsets[i].y)
                    }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            offsets.forEach { pt ->
                drawCircle(color = dotAccent, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = lineColor, radius = 3.dp.toPx(), center = pt)
            }
        }

        if (labels.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SubjectAccuracyBars(
    subjects: List<SubjectAnalyticsSummary>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        subjects.forEach { item ->
            val pct = item.accuracyPercent
            val barColor = when {
                pct >= 75 -> SuccessGreen
                pct >= 45 -> AmberStreak
                else -> LiveCrimson
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.subject,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$pct%  (${item.correct}/${item.total})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = barColor
                    )
                }
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (pct / 100f).coerceIn(0.02f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}
