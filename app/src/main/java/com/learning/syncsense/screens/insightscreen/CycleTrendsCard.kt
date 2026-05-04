package com.learning.syncsense.screens.insightscreen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.learning.syncsense.R
import com.learning.syncsense.data.CycleTrendData
import com.learning.syncsense.viewmodel.CycleTrendDataViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CycleTrendsCard(viewModel: CycleTrendDataViewModel = hiltViewModel()) {
    val cycleData by viewModel.data.collectAsState()
    CycleTrendChartCard(data = cycleData)
}

@Composable
private fun CycleTrendChartCard(
    data: List<CycleTrendData>,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.42f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        val visibleBarCount = if (maxWidth < 360.dp) 5 else 6
        val barSlotWidth = ((maxWidth - 68.dp) / visibleBarCount).coerceIn(42.dp, 58.dp)
        val chartHeight = (maxHeight - 48.dp).coerceAtLeast(150.dp)
        val scrollStepPx = with(LocalDensity.current) {
            (barSlotWidth * 3).toPx().roundToInt()
        }

        CycleGridLines(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .align(Alignment.Center)
                .padding(horizontal = 26.dp, vertical = 28.dp)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CycleArrowButton(
                direction = ArrowDirection.Left,
                onClick = {
                    coroutineScope.launch {
                        scrollState.animateScrollTo((scrollState.value - scrollStepPx).coerceAtLeast(0))
                    }
                }
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                data.forEach { item ->
                    CycleTrendBarColumn(
                        data = item,
                        maxCycleLength = data.maxOf { it.cycleLength },
                        slotWidth = barSlotWidth,
                        chartHeight = chartHeight
                    )
                }
            }

            CycleArrowButton(
                direction = ArrowDirection.Right,
                onClick = {
                    coroutineScope.launch {
                        scrollState.animateScrollTo(
                            (scrollState.value + scrollStepPx).coerceAtMost(scrollState.maxValue)
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun CycleTrendBarColumn(
    data: CycleTrendData,
    maxCycleLength: Int,
    slotWidth: Dp,
    chartHeight: Dp
) {
    val animation = remember(data) { Animatable(0f) }
    val remainingDays = (data.cycleLength - data.periodDays - data.fertileDays).coerceAtLeast(0)
    val fertileStartDay = ((data.cycleLength * 0.46f).roundToInt() - (data.fertileDays / 2))
        .coerceIn(data.periodDays, data.cycleLength - data.fertileDays)
    val remainingBeforeFertile = (fertileStartDay - data.periodDays).coerceAtLeast(0)
    val remainingAfterFertile = (remainingDays - remainingBeforeFertile).coerceAtLeast(0)
    val hasPeriod = data.periodDays > 0
    val hasFertileWindow = data.fertileDays > 0
    val availableBarHeight = chartHeight - 48.dp
    val barHeight = (availableBarHeight * (data.cycleLength / maxCycleLength.toFloat()))
        .coerceAtLeast(118.dp)

    LaunchedEffect(data) {
        animation.snapTo(0f)
        animation.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
    }

    Column(
        modifier = Modifier
            .width(slotWidth)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = data.cycleLength.toString(),
            color = Color.Black,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .width((slotWidth * 0.30f).coerceIn(14.dp, 19.dp))
                .height(barHeight * animation.value)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFB6A7DA)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                CycleSegment(
                    color = Color(0xFFB6A7DA),
                    weight = remainingAfterFertile.toFloat(),
                    icon = SegmentIcon.None
                )
                CycleSegment(
                    color = Color(0xFF6E9083),
                    weight = data.fertileDays.toFloat(),
                    icon = if (hasFertileWindow) SegmentIcon.Fertile else SegmentIcon.None
                )
                CycleSegment(
                    color = Color(0xFFB6A7DA),
                    weight = remainingBeforeFertile.toFloat(),
                    icon = SegmentIcon.None
                )
                CycleSegment(
                    color = Color(0xFFF59B9C),
                    weight = data.periodDays.toFloat(),
                    icon = if (hasPeriod) SegmentIcon.Drop else SegmentIcon.None
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = data.month,
            color = Color.Black,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ColumnScope.CycleSegment(
    color: Color,
    weight: Float,
    icon: SegmentIcon
) {
    if (weight <= 0f) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(weight)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        when (icon) {
            SegmentIcon.Drop -> PeriodDropIcon(modifier = Modifier.size(8.dp))
            SegmentIcon.Fertile -> FertileCycleIcon(modifier = Modifier.size(11.dp))
            SegmentIcon.None -> Unit
        }
    }
}

@Composable
private fun CycleGridLines(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val lineColor = Color(0xFFE8E2E2)
        val yValues = listOf(size.height * 0.26f, size.height * 0.62f, size.height * 0.92f)

        yValues.forEach { y ->
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
        }
    }
}

private enum class ArrowDirection {
    Left,
    Right
}

private enum class SegmentIcon {
    None,
    Drop,
    Fertile
}

@Composable
private fun CycleArrowButton(
    direction: ArrowDirection,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(12.dp)) {
            val left = direction == ArrowDirection.Left
            val path = Path().apply {
                if (left) {
                    moveTo(size.width * 0.65f, size.height * 0.18f)
                    lineTo(size.width * 0.35f, size.height * 0.50f)
                    lineTo(size.width * 0.65f, size.height * 0.82f)
                } else {
                    moveTo(size.width * 0.35f, size.height * 0.18f)
                    lineTo(size.width * 0.65f, size.height * 0.50f)
                    lineTo(size.width * 0.35f, size.height * 0.82f)
                }
            }
            drawPath(
                path = path,
                color = Color(0xFFA694DE),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )
            drawCircle(
                color = Color(0xFFA694DE),
                radius = size.minDimension * 0.48f,
                style = Stroke(width = 1.4f)
            )
        }
    }
}

@Composable
private fun PeriodDropIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width / 2f, 0f)
            cubicTo(size.width, size.height * 0.42f, size.width * 0.88f, size.height, size.width / 2f, size.height)
            cubicTo(size.width * 0.12f, size.height, 0f, size.height * 0.42f, size.width / 2f, 0f)
            close()
        }
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.58f),
            style = Stroke(width = 1.2f)
        )
    }
}

@Composable
private fun FertileCycleIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.cycletrendicon),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}
