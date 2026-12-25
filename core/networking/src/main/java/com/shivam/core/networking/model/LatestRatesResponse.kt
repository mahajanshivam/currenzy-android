package com.shivam.core.networking.model

import kotlinx.serialization.Serializable

@Serializable
data class LatestRatesResponse(
    val timestamp: Long,
    val base: String,
    val rates: Map<String, Double>,
)