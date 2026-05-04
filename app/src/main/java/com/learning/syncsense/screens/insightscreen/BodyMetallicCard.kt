package com.learning.syncsense.screens.insightscreen

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.learning.syncsense.data.BodyWeightTrend
import com.learning.syncsense.viewmodel.BodyMetabolicWeightDataViewModel
import kotlin.math.max

enum class WeightRange {
    Monthly,
    Weekly
}

@Composable
fun BodyMetallicCard(
    viewModel: BodyMetabolicWeightDataViewModel = hiltViewModel()
) {
    val data by viewModel.data.collectAsState()
    val selectedRange by viewModel.selectedRange.collectAsState()
    LaunchedEffect(selectedRange) {
        viewModel.updateRange(
            if (selectedRange == WeightRange.Monthly) WeightRange.Monthly else WeightRange.Weekly
        )
    }
    BodyWeightChartCard(
        data = data,
        selectedRange = selectedRange,
        onRangeSelected = { viewModel.updateRange(it) }
    )
}

@Composable
private fun BodyWeightChartCard(
    data: List<BodyWeightTrend>,
    selectedRange: WeightRange,
    onRangeSelected: (WeightRange) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.25f)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .padding(horizontal = 22.dp, vertical = 22.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Your weight",
                        color = Color(0xFF111111),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "in kg",
                        color = Color(0xFF6D6877),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                WeightRangeToggle(
                    selectedRange = selectedRange,
                    onRangeSelected = onRangeSelected
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            BodyWeightLineChart(
                data = data,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun WeightRangeToggle(
    selectedRange: WeightRange,
    onRangeSelected: (WeightRange) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WeightToggleButton(
            text = "Monthly",
            selected = selectedRange == WeightRange.Monthly,
            onClick = { onRangeSelected(WeightRange.Monthly) }
        )
        WeightToggleButton(
            text = "Weekly",
            selected = selectedRange == WeightRange.Weekly,
            onClick = { onRangeSelected(WeightRange.Weekly) }
        )
    }
}

@Composable
private fun WeightToggleButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color.Black else Color(0xFFF7F5F6))
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Color(0xFF74707A),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BodyWeightLineChart(
    data: List<BodyWeightTrend>,
    modifier: Modifier = Modifier,
    referenceLines: List<Float> = listOf(25f, 50f, 75f)
) {
    val animation = remember { Animatable(0f) }
    val density = LocalDensity.current

    LaunchedEffect(data) {
        animation.snapTo(0f)
        animation.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas

        val leftPadding = with(density) { 25.dp.toPx() }
        val rightPadding = with(density) { 18.dp.toPx() }
        val topPadding = with(density) { 10.dp.toPx() }
        val bottomPadding = with(density) { 34.dp.toPx() }
        val chartWidth = size.width - leftPadding - rightPadding
        val chartHeight = size.height - topPadding - bottomPadding
        val lineColor = Color(0xFFF08C8F)
        val gridColor = Color(0xFFE9E2E2)
        val labelColor = Color(0xFF1E1B22)

        val minValue = 25f
        val maxValue = 75f
        val valueRange = max(maxValue - minValue, 1f)

        fun yFor(value: Float): Float {
            val normalized = (value - minValue) / valueRange
            return topPadding + chartHeight - (normalized * chartHeight)
        }

        val points = data.mapIndexed { index, item ->
            val x = leftPadding + (chartWidth * index / (data.lastIndex.coerceAtLeast(1)).toFloat())
            Offset(x, yFor(item.weight.coerceIn(minValue, maxValue)))
        }
        val linePath = smoothPath(points)
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, topPadding + chartHeight)
            lineTo(points.first().x, topPadding + chartHeight)
            close()
        }
        val revealRight = leftPadding + (chartWidth * animation.value)

        referenceLines.forEach { value ->
            val y = yFor(value)
            drawLine(
                color = gridColor,
                start = Offset(leftPadding, y),
                end = Offset(size.width - rightPadding, y),
                strokeWidth = with(density) { 1.dp.toPx() },
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 9f), 0f)
            )
            drawIntoCanvas { canvas ->
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = labelColor.toArgb()
                    textSize = with(density) { 10.sp.toPx() }
                    textAlign = Paint.Align.RIGHT
                }
                canvas.nativeCanvas.drawText(
                    value.toInt().toString(),
                    leftPadding - with(density) { 20.dp.toPx() },
                    y + with(density) { 5.dp.toPx() },
                    paint
                )
            }
        }

        clipRect(left = leftPadding, top = 0f, right = revealRight, bottom = size.height) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.36f),
                        lineColor.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.02f)
                    ),
                    startY = topPadding,
                    endY = topPadding + chartHeight
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(
                    width = with(density) { 2.3.dp.toPx() },
                    cap = StrokeCap.Round
                )
            )
        }

        points.forEach { point ->
            if (point.x <= revealRight + with(density) { 2.dp.toPx() }) {
                drawCircle(
                    color = lineColor.copy(alpha = 0.22f),
                    radius = with(density) { 18.dp.toPx() },
                    center = Offset(point.x, point.y + with(density) { 6.dp.toPx() })
                )
                drawCircle(
                    color = Color.White,
                    radius = with(density) { 7.dp.toPx() },
                    center = point
                )
                drawCircle(
                    color = lineColor,
                    radius = with(density) { 7.dp.toPx() },
                    center = point,
                    style = Stroke(width = with(density) { 3.dp.toPx() })
                )
            }
        }

        data.forEachIndexed { index, item ->
            val point = points[index]
            drawIntoCanvas { canvas ->
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = labelColor.toArgb()
                    textSize = with(density) { 14.sp.toPx() }
                    textAlign = Paint.Align.CENTER
                }
                canvas.nativeCanvas.drawText(
                    item.month,
                    point.x,
                    size.height - with(density) { 8.dp.toPx() },
                    paint
                )
            }
        }
    }
}

private fun smoothPath(points: List<Offset>): Path {
    return Path().apply {
        if (points.isEmpty()) return@apply
        moveTo(points.first().x, points.first().y)

        for (i in 0 until points.lastIndex) {
            val previous = points.getOrNull(i - 1) ?: points[i]
            val current = points[i]
            val next = points[i + 1]
            val afterNext = points.getOrNull(i + 2) ?: next

            val controlPointOne = Offset(
                x = current.x + (next.x - previous.x) / 6f,
                y = current.y + (next.y - previous.y) / 6f
            )
            val controlPointTwo = Offset(
                x = next.x - (afterNext.x - current.x) / 6f,
                y = next.y - (afterNext.y - current.y) / 6f
            )

            cubicTo(
                controlPointOne.x,
                controlPointOne.y,
                controlPointTwo.x,
                controlPointTwo.y,
                next.x,
                next.y
            )
        }
    }
}
