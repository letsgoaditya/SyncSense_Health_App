package com.learning.syncsense.screens.insightscreen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.learning.syncsense.data.LifestyleImpact
import com.learning.syncsense.viewmodel.LifestyleImpactDataViewModel

private const val SegmentCount = 9
private val MonthOptions = listOf(1, 2, 3, 4)

@Composable
fun LifestyleImpactCard(
    viewModel: LifestyleImpactDataViewModel = hiltViewModel()
) {
    val selectedMonthCount by viewModel.selectedMonth.collectAsState()
    val impacts by viewModel.impacts.collectAsState()
    val segmentAnimation = remember { Animatable(0f) }

    LaunchedEffect(selectedMonthCount) {
        segmentAnimation.snapTo(0f)
        segmentAnimation.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    CorrelationStrengthCard(
        impacts = impacts,
        selectedMonthCount = selectedMonthCount,
        onMonthCountSelected = { viewModel.updateMonth(it) },
        animationProgress = segmentAnimation.value
    )
}

@Composable
private fun CorrelationStrengthCard(
    impacts: List<LifestyleImpact>,
    modifier: Modifier = Modifier,
    selectedMonthCount: Int,
    onMonthCountSelected: (Int) -> Unit,
    animationProgress: Float
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.78f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Correlation Strength",
                    color = Color(0xFF141219),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                RangeDropdownLabel(
                    selectedMonthCount = selectedMonthCount,
                    onMonthCountSelected = onMonthCountSelected
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                impacts.forEach { impact ->
                    LifestyleImpactRow(
                        impact = impact,
                        animationProgress = animationProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RangeDropdownLabel(
    selectedMonthCount: Int,
    onMonthCountSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFFF8F7F8))
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedMonthCount.monthLabel(),
                color = Color(0xFF6F6A73),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(6.dp))
            DropdownChevron(
                modifier = Modifier
                    .width(12.dp)
                    .height(8.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            MonthOptions.forEach { monthCount ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = monthCount.monthLabel(),
                            color = Color(0xFF25212A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    onClick = {
                        if (monthCount != selectedMonthCount) {
                            onMonthCountSelected(monthCount)
                        }
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DropdownChevron(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.25f)
            lineTo(size.width / 2f, size.height * 0.75f)
            lineTo(size.width, size.height * 0.25f)
        }
        drawPath(
            path = path,
            color = Color(0xFF8F8A91),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun LifestyleImpactRow(
    impact: LifestyleImpact,
    animationProgress: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = impact.category,
            color = Color(0xFF25212A),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(44.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            val gap = 5.dp
            val segmentWidth = ((maxWidth - (gap * (SegmentCount - 1))) / SegmentCount)
                .coerceAtLeast(8.dp)
            val segmentHeight = maxHeight.coerceIn(18.dp, 30.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(segmentHeight),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filledSegments = impact.intensity.coerceIn(0, SegmentCount)
                repeat(SegmentCount) { index ->
                    val segmentIntensity = if (index < filledSegments) index + 1 else 0
                    LifestyleImpactSegment(
                        category = impact.category,
                        intensity = segmentIntensity,
                        animationProgress = animationProgress,
                        modifier = Modifier
                            .width(segmentWidth)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun LifestyleImpactSegment(
    category: String,
    intensity: Int,
    animationProgress: Float,
    modifier: Modifier = Modifier
) {
    val active = intensity > 0
    val colors = categoryGradient(category)
    val activeAlpha = (0.36f + (intensity / SegmentCount.toFloat()) * 0.58f) * animationProgress
    val corner = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .clip(corner)
            .background(Color(0xFFEDEBEB), corner)
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors.map { it.copy(alpha = activeAlpha) }
                        ),
                        shape = corner
                    )
            )
        }
    }
}

private fun categoryGradient(category: String): List<Color> {
    return when (category.lowercase()) {
        "sleep" -> listOf(Color(0xFFD7C8EF), Color(0xFFB19AD9))
        "hydrate" -> listOf(Color(0xFFF6B1B3), Color(0xFFE9878A))
        "caffeine" -> listOf(Color(0xFF9EBAB1), Color(0xFF587C72))
        "exercise" -> listOf(Color(0xFFFFD0D2), Color(0xFFF5A9AC))
        else -> listOf(Color(0xFFD6D1DA), Color(0xFFAAA2B4))
    }
}

private fun Int.monthLabel(): String {
    return if (this == 1) "1 month" else "$this months"
}

