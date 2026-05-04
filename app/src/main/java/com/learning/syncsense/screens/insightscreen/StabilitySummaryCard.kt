package com.learning.syncsense.screens.insightscreen

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.learning.syncsense.data.StabilityPoint
import com.learning.syncsense.data.StabilitySummaryData
import com.learning.syncsense.viewmodel.StabilitySummaryDataViewModel
import kotlin.math.max

@Composable
fun StabilitySummaryCard(    viewModel: StabilitySummaryDataViewModel = hiltViewModel()
) {
    val summary by viewModel.summary.collectAsState()
    StabilityScoreCard(summary = summary)
}

@Composable
private fun StabilityScoreCard(
    summary: StabilitySummaryData,
    modifier: Modifier = Modifier,
    highlightedMonth: String = "Mar"
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.12f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFBFEFC))
            .padding(horizontal = 14.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Based on your recent logs and symptom\npatterns.",
                color = Color(0xFF6E6877),
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Stability Score",
                color = Color(0xFF111111),
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${summary.score}%",
                color = Color.Black,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            StabilityAreaChart(
                points = summary.trend,
                highlightedMonth = highlightedMonth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
        }
    }
}

@Composable
private fun StabilityAreaChart(
    points: List<StabilityPoint>,
    highlightedMonth: String,
    modifier: Modifier = Modifier,
    axisValues: List<Float> = listOf(24f, 28f, 32f)
) {
    val animation = remember { Animatable(0f) }
    val density = LocalDensity.current

    LaunchedEffect(points, highlightedMonth) {
        animation.snapTo(0f)
        animation.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas

        val leftPadding = with(density) { 38.dp.toPx() }
        val rightPadding = with(density) { 4.dp.toPx() }
        val topPadding = with(density) { 8.dp.toPx() }
        val bottomPadding = with(density) { 28.dp.toPx() }
        val chartWidth = size.width - leftPadding - rightPadding
        val chartHeight = size.height - topPadding - bottomPadding
        val minValue = axisValues.minOrNull() ?: 24f
        val maxValue = axisValues.maxOrNull() ?: 32f
        val valueRange = max(maxValue - minValue, 1f)
        val revealRight = leftPadding + (chartWidth * animation.value)
        val labelColor = Color(0xFF55515F)
        val highlightIndex = points.indexOfFirst { it.month == highlightedMonth }
            .takeIf { it >= 0 } ?: (points.size / 2)

        fun yFor(value: Float): Float {
            val normalized = (value - minValue) / valueRange
            return topPadding + chartHeight - (normalized * chartHeight)
        }

        val trendPoints = points.mapIndexed { index, point ->
            val x = leftPadding + (chartWidth * index / points.lastIndex.toFloat())
            Offset(x, yFor(point.value.coerceIn(minValue, maxValue)))
        }
        val upperPoints = trendPoints.mapIndexed { index, point ->
            val progress = index / points.lastIndex.toFloat()
            Offset(point.x, (point.y - (chartHeight * (0.06f + progress * 0.26f))).coerceAtLeast(topPadding))
        }
        val lowerPoints = trendPoints.mapIndexed { index, point ->
            val progress = index / points.lastIndex.toFloat()
            Offset(point.x, (point.y + (chartHeight * (0.02f + progress * 0.20f))).coerceAtMost(topPadding + chartHeight))
        }

        val trendPath = smoothStabilityPath(trendPoints)
        val upperPath = smoothStabilityPath(upperPoints)
        val lowerPath = smoothStabilityPath(lowerPoints)

        drawAxisLabels(axisValues, leftPadding, density, labelColor) { value -> yFor(value) }

        clipRect(left = leftPadding, top = 0f, right = revealRight, bottom = size.height) {
            drawPath(
                path = areaPath(upperPath, upperPoints, topPadding + chartHeight),
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFCBB8FF).copy(alpha = 0.42f),
                        Color(0xFFE9E0FF).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    startY = topPadding,
                    endY = topPadding + chartHeight
                )
            )
            drawPath(
                path = areaPath(trendPath, trendPoints, topPadding + chartHeight),
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFB79DFF).copy(alpha = 0.36f),
                        Color(0xFFD8CBFF).copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    startY = topPadding + chartHeight * 0.20f,
                    endY = topPadding + chartHeight
                )
            )
            drawPath(
                path = areaPath(lowerPath, lowerPoints, topPadding + chartHeight),
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF8F78D4).copy(alpha = 0.24f),
                        Color(0xFFB9A8EC).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    startY = topPadding + chartHeight * 0.35f,
                    endY = topPadding + chartHeight
                )
            )
            drawPath(
                path = trendPath,
                color = Color(0xFFB497FF).copy(alpha = 0.92f),
                style = Stroke(
                    width = with(density) { 4.dp.toPx() },
                    cap = StrokeCap.Round
                )
            )
        }

        drawMonthLabels(points, trendPoints, highlightIndex, density, labelColor)

        val highlightedPoint = trendPoints[highlightIndex]
        if (highlightedPoint.x <= revealRight + with(density) { 2.dp.toPx() }) {
            drawLine(
                color = Color(0xFF6B8B7F),
                start = Offset(highlightedPoint.x, highlightedPoint.y + with(density) { 8.dp.toPx() }),
                end = Offset(highlightedPoint.x, topPadding + chartHeight),
                strokeWidth = with(density) { 1.5.dp.toPx() },
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
            drawCircle(
                color = Color(0xFF6F8D83),
                radius = with(density) { 6.dp.toPx() },
                center = highlightedPoint
            )
            drawTooltip(
                anchor = highlightedPoint,
                density = density,
                topLimit = topPadding
            )
        }
    }
}

private fun DrawScope.drawAxisLabels(
    values: List<Float>,
    leftPadding: Float,
    density: Density,
    color: Color,
    yFor: (Float) -> Float
) {
    values.forEach { value ->
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color.toArgb()
                textSize = with(density) { 12.sp.toPx() }
                textAlign = Paint.Align.LEFT
            }
            canvas.nativeCanvas.drawText(
                "${value.toInt()}d",
                0f,
                yFor(value) + with(density) { 4.dp.toPx() },
                paint
            )
        }
    }
}

private fun DrawScope.drawMonthLabels(
    points: List<StabilityPoint>,
    offsets: List<Offset>,
    highlightIndex: Int,
    density: Density,
    color: Color
) {
    points.forEachIndexed { index, point ->
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = if (index == highlightIndex) Color.Black.toArgb() else color.toArgb()
                textSize = with(density) { 13.sp.toPx() }
                isFakeBoldText = index == highlightIndex
                textAlign = Paint.Align.CENTER
            }
            canvas.nativeCanvas.drawText(
                point.month,
                offsets[index].x,
                size.height - with(density) { 4.dp.toPx() },
                paint
            )
        }
    }
}

private fun DrawScope.drawTooltip(
    anchor: Offset,
    density: Density,
    topLimit: Float
) {
    val bubbleWidth = with(density) { 96.dp.toPx() }
    val bubbleHeight = with(density) { 48.dp.toPx() }
    val pointerHeight = with(density) { 9.dp.toPx() }
    val bubbleTop = (anchor.y - bubbleHeight - pointerHeight - with(density) { 18.dp.toPx() })
        .coerceAtLeast(topLimit)
    val bubbleLeft = (anchor.x - bubbleWidth / 2f).coerceIn(0f, size.width - bubbleWidth)
    val cornerRadius = with(density) { 8.dp.toPx() }
    val pointerCenterX = anchor.x.coerceIn(bubbleLeft + 14f, bubbleLeft + bubbleWidth - 14f)

    drawRoundRect(
        color = Color.Black,
        topLeft = Offset(bubbleLeft, bubbleTop),
        size = Size(bubbleWidth, bubbleHeight),
        cornerRadius = CornerRadius(cornerRadius, cornerRadius)
    )
    drawPath(
        path = Path().apply {
            moveTo(pointerCenterX - with(density) { 8.dp.toPx() }, bubbleTop + bubbleHeight)
            lineTo(pointerCenterX + with(density) { 8.dp.toPx() }, bubbleTop + bubbleHeight)
            lineTo(anchor.x, bubbleTop + bubbleHeight + pointerHeight)
            close()
        },
        color = Color.Black
    )

    drawIntoCanvas { canvas ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.White.toArgb()
            textSize = with(density) { 12.sp.toPx() }
            textAlign = Paint.Align.CENTER
        }
        canvas.nativeCanvas.drawText(
            "Stability",
            bubbleLeft + bubbleWidth / 2f,
            bubbleTop + with(density) { 20.dp.toPx() },
            paint
        )
        canvas.nativeCanvas.drawText(
            "Improving",
            bubbleLeft + bubbleWidth / 2f,
            bubbleTop + with(density) { 37.dp.toPx() },
            paint
        )
    }
}

private fun areaPath(linePath: Path, points: List<Offset>, baseline: Float): Path {
    return Path().apply {
        addPath(linePath)
        lineTo(points.last().x, baseline)
        lineTo(points.first().x, baseline)
        close()
    }
}

private fun smoothStabilityPath(points: List<Offset>): Path {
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
