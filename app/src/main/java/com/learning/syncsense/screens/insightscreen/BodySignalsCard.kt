package com.learning.syncsense.screens.insightscreen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.learning.syncsense.data.SymptomData
import com.learning.syncsense.viewmodel.SymptomDataViewModel
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun BodySignalsCard(viewModel: SymptomDataViewModel = hiltViewModel()) {
    val symptoms  by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.08f)
            .background(Color.White, shape = RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Symptom Trends",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A2E)
            )
            Text(
                "Compared to last cycle",
                fontSize = 13.sp,
                color = Color(0xFF6B6B8A)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                SymptomDonutChart(
                    symptoms = symptoms,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun SymptomDonutChart(
    symptoms: List<SymptomData>,
    modifier: Modifier = Modifier,
    strokeRatio: Float = 0.20f,
    animDurationMs: Int = 1200
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(symptoms) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = animDurationMs,
                easing = FastOutSlowInEasing
            )
        )
    }

    val total = symptoms.sumOf { it.percentage }.coerceAtLeast(1).toFloat()
    val sweeps = symptoms.map { (it.percentage / total) * 360f }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val labelRoom = minDim * 0.15f
            val centerLineDiameter = minDim - labelRoom
            val strokeWidth = centerLineDiameter * strokeRatio
            val arcSize = Size(centerLineDiameter, centerLineDiameter)
            val topLeft = Offset(
                (size.width - centerLineDiameter) / 2f,
                (size.height - centerLineDiameter) / 2f
            )

            var startAngle = -90f // Start from the top (12 o'clock)
            var remainingSweep = 360f * animProgress.value
            symptoms.forEachIndexed { i, s ->
                val sweep = sweeps[i]
                val visibleSweep = min(sweep, remainingSweep).coerceAtLeast(0f)
                if (visibleSweep > 0f) {
                    val fadeSteps = max(72, (visibleSweep * 1.8f).toInt())
                    val stepSweep = visibleSweep / fadeSteps
                    repeat(fadeSteps) { step ->
                        val progress = step / (fadeSteps - 1f)
                        val fadeToWhite = progress * progress

                        drawArc(
                            color = lerp(s.color, Color.White, fadeToWhite * 0.78f),
                            startAngle = startAngle + (stepSweep * step),
                            sweepAngle = stepSweep + 0.9f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            topLeft = topLeft,
                            size = arcSize
                        )
                    }
                }
                startAngle += sweep
                remainingSweep -= visibleSweep
            }
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()
            val minDim = minOf(widthPx, heightPx)
            val labelDiameter = (minOf(maxWidth, maxHeight) * 0.23f).coerceIn(62.dp, 82.dp)
            val labelDiameterPx = with(density) { labelDiameter.toPx() }
            val centerLineDiameter = minDim - (minDim * 0.15f)
            val labelRadiusPx = (centerLineDiameter / 2f) + (labelDiameterPx * 0.20f)

            var startAngle = -90f
            symptoms.forEachIndexed { i, s ->
                val sweep = sweeps[i]
                val midAngle = startAngle + sweep / 2f
                val rad = Math.toRadians(midAngle.toDouble())

                val centerX = widthPx / 2 + labelRadiusPx * cos(rad).toFloat()
                val centerY = heightPx / 2 + labelRadiusPx * sin(rad).toFloat()

                val xDp = with(density) { centerX.toDp() }
                val yDp = with(density) { centerY.toDp() }
                val scale = 0.82f + (0.18f * animProgress.value)

                Box(
                    modifier = Modifier
                        .offset(
                            x = xDp - (labelDiameter / 2),
                            y = yDp - (labelDiameter / 2)
                        )
                        .size(labelDiameter)
                        .graphicsLayer {
                            alpha = animProgress.value
                            scaleX = scale
                            scaleY = scale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SymptomLabelCircle(
                        percentage = "${s.percentage}%",
                        label = s.label,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                startAngle += sweep
            }
        }
    }
}

@Composable
fun SymptomLabelCircle(
    percentage: String,
    label: String,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .shadow(14.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val percentageSize = if (maxWidth < 68.dp) 14.sp else 15.sp
        val labelSize = if (maxWidth < 68.dp) 10.sp else 11.sp

        Column(
            modifier = Modifier.padding(horizontal = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = percentage,
                fontSize = percentageSize,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = labelSize,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}
