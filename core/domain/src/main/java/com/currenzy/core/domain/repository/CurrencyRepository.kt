package com.currenzy.core.domain.repository

import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import kotlinx.coroutines.flow.Flow

interface CurrencyRepository {
    fun observeCurrencies(): Flow<List<Currency>>
    fun observeExchangeRates(): Flow<List<ExchangeRate>>
    suspend fun refresh(forceRefresh: Boolean = false): Result<Unit>
}
