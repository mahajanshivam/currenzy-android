package com.currenzy.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "currencies")
data class CurrencyEntity(

    @PrimaryKey
    val code: String,

    val name: String,
)

@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey
    val code: String,

    val rateFromUsd: Double,

    val updatedAt: Long,
)
