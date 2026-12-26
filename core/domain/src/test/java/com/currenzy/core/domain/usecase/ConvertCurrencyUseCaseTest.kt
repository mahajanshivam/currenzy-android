package com.currenzy.core.domain.usecase

import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConvertCurrencyUseCaseTest {

    private val useCase = ConvertCurrencyUseCase()

    private val currencies = listOf(
        Currency("EUR", "Euro"),
        Currency("INR", "Indian Rupee"),
        Currency("USD", "United States Dollar"),
    )

    private val rates = listOf(
        ExchangeRate("EUR", 0.5),
        ExchangeRate("INR", 80.0),
        ExchangeRate("USD", 1.0),
    )

    @Test
    fun convertsFromUsdAndExcludesBaseCurrency() {
        val result = useCase(
            amount = 10.0,
            baseCurrencyCode = "USD",
            currencies = currencies,
            rates = rates,
        )

        assertEquals(listOf("EUR", "INR"), result.map { it.code })
        assertEquals(5.0, result[0].convertedAmount, 0.001)
        assertEquals(800.0, result[1].convertedAmount, 0.001)
    }

    @Test
    fun convertsCrossRatesFromNonUsdBase() {
        val result = useCase(
            amount = 10.0,
            baseCurrencyCode = "EUR",
            currencies = currencies,
            rates = rates,
        )

        assertEquals(listOf("INR", "USD"), result.map { it.code })
        assertEquals(1600.0, result[0].convertedAmount, 0.001)
        assertEquals(20.0, result[1].convertedAmount, 0.001)
    }

    @Test
    fun returnsEmptyWhenBaseRateMissingOrAmountNegative() {
        assertTrue(useCase(10.0, "GBP", currencies, rates).isEmpty())
        assertTrue(useCase(-5.0, "USD", currencies, rates).isEmpty())
    }
}
