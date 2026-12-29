package com.currenzy.core.data.repository

import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import com.currenzy.core.domain.repository.CurrencyRepository
import com.currenzy.database.dao.CurrencyDao
import com.currenzy.database.model.CurrencyEntity
import com.currenzy.database.model.ExchangeRateEntity
import com.shivam.core.networking.api.ExchangeRatesApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class CurrencyRepositoryImpl @Inject constructor(
    private val api: ExchangeRatesApi,
    private val dao: CurrencyDao,
) : CurrencyRepository {

    override fun observeCurrencies(): Flow<List<Currency>> =
        dao.observeCurrencies().map { entities ->
            entities.map { Currency(code = it.code, name = it.name) }
        }

    override fun observeExchangeRates(): Flow<List<ExchangeRate>> =
        dao.observeExchangeRates().map { entities ->
            entities.map { ExchangeRate(code = it.code, rateFromUsd = it.rateFromUsd) }
        }

    override suspend fun refresh(forceRefresh: Boolean): Result<Unit> = try {
        val cacheControl = if (forceRefresh) "no-cache" else null
        coroutineScope {
            val currenciesDeferred = async { api.getCurrencies(cacheControl = cacheControl) }
            val ratesDeferred = async { api.getLatestRates(cacheControl = cacheControl) }

            val currencies = currenciesDeferred.await()
            val ratesResponse = ratesDeferred.await()

            dao.upsertCurrencies(
                currencies.map { (code, name) -> CurrencyEntity(code = code, name = name) },
            )
            dao.upsertExchangeRates(
                ratesResponse.rates.map { (code, rate) ->
                    ExchangeRateEntity(
                        code = code,
                        rateFromUsd = rate,
                        updatedAt = ratesResponse.timestamp,
                    )
                },
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
