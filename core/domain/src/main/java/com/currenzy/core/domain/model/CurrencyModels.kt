package com.currenzy.core.domain.model

data class Currency(
    val code: String,
    val name: String,
)

data class ExchangeRate(
    val code: String,
    val rateFromUsd: Double,
)

data class ConvertedCurrency(
    val code: String,
    val name: String,
    val convertedAmount: Double,
)
