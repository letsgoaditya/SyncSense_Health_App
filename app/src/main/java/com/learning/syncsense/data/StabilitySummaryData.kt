package com.learning.syncsense.data

data class StabilitySummaryData(
    val score: Int,
    val trend: List<StabilityPoint>
)

data class StabilityPoint(
    val month: String,
    val value: Float
)
