package com.currenzy.core.data.repository

import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import com.currenzy.database.dao.CurrencyDao
import com.currenzy.database.model.CurrencyEntity
import com.currenzy.database.model.ExchangeRateEntity
import com.shivam.core.networking.api.ExchangeRatesApi
import com.shivam.core.networking.model.LatestRatesResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CurrencyRepositoryImplTest {

    // Fetches currencies and rates from the API, saves them to Room, and passes no-cache on forceRefresh.
    @Test
    fun refresh_fetchesFromApiAndSavesToDao() = runTest {
        val api = FakeExchangeRatesApi()
        val dao = FakeCurrencyDao()
        val repository = CurrencyRepositoryImpl(api, dao)

        val result = repository.refresh()

        assertTrue(result.isSuccess)
        assertEquals(1, api.currenciesCalls)
        assertEquals(1, api.ratesCalls)
        assertEquals(null, api.lastCacheControl)

        repository.refresh(forceRefresh = true)
        assertEquals("no-cache", api.lastCacheControl)
        assertEquals(
            listOf(Currency("EUR", "Euro"), Currency("USD", "United States Dollar")),
            repository.observeCurrencies().first(),
        )
        assertEquals(
            listOf(ExchangeRate("EUR", 0.9), ExchangeRate("USD", 1.0)),
            repository.observeExchangeRates().first(),
        )
    }

    // Returns a failure when the API throws an error without wiping previously saved offline data.
    @Test
    fun refresh_returnsFailureAndPreservesCachedDataWhenApiFails() = runTest {
        val api = FakeExchangeRatesApi(shouldFail = true)
        val dao = FakeCurrencyDao(
            initialCurrencies = listOf(CurrencyEntity("USD", "United States Dollar")),
            initialRates = listOf(ExchangeRateEntity("USD", 1.0, updatedAt = 0L)),
        )
        val repository = CurrencyRepositoryImpl(api, dao)

        val result = repository.refresh()

        assertTrue(result.isFailure)
        assertEquals(
            listOf(Currency("USD", "United States Dollar")),
            repository.observeCurrencies().first(),
        )
    }

    private class FakeExchangeRatesApi(
        private val shouldFail: Boolean = false,
    ) : ExchangeRatesApi {
        var currenciesCalls = 0
        var ratesCalls = 0
        var lastCacheControl: String? = null

        override suspend fun getLatestRates(appId: String, cacheControl: String?): LatestRatesResponse {
            ratesCalls++
            lastCacheControl = cacheControl
            if (shouldFail) throw IOException("Network error")
            return LatestRatesResponse(
                timestamp = 1_700_000_000L,
                base = "USD",
                rates = mapOf("EUR" to 0.9, "USD" to 1.0),
            )
        }

        override suspend fun getCurrencies(cacheControl: String?): Map<String, String> {
            currenciesCalls++
            lastCacheControl = cacheControl
            if (shouldFail) throw IOException("Network error")
            return mapOf("EUR" to "Euro", "USD" to "United States Dollar")
        }
    }

    private class FakeCurrencyDao(
        initialCurrencies: List<CurrencyEntity> = emptyList(),
        initialRates: List<ExchangeRateEntity> = emptyList(),
    ) : CurrencyDao {
        private val currencies = MutableStateFlow(initialCurrencies)
        private val rates = MutableStateFlow(initialRates)

        override fun observeCurrencies(): Flow<List<CurrencyEntity>> = currencies
        override fun observeExchangeRates(): Flow<List<ExchangeRateEntity>> = rates
        override suspend fun upsertCurrencies(currencies: List<CurrencyEntity>) {
            this.currencies.value = currencies.sortedBy { it.code }
        }
        override suspend fun upsertExchangeRates(rates: List<ExchangeRateEntity>) {
            this.rates.value = rates.sortedBy { it.code }
        }
    }
}