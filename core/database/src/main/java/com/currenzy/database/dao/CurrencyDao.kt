package com.currenzy.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.currenzy.database.model.CurrencyEntity
import com.currenzy.database.model.ExchangeRateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyDao {

    @Query("SELECT * FROM currencies ORDER BY code ASC")
    fun observeCurrencies(): Flow<List<CurrencyEntity>>

    @Query("SELECT * FROM exchange_rates ORDER BY code ASC")
    fun observeExchangeRates(): Flow<List<ExchangeRateEntity>>

    @Upsert
    suspend fun upsertCurrencies(currencies: List<CurrencyEntity>)

    @Upsert
    suspend fun upsertExchangeRates(rates: List<ExchangeRateEntity>)
}
