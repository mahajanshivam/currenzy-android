package com.currenzy.core.domain.usecase

import com.currenzy.core.domain.model.ConvertedCurrency
import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import javax.inject.Inject

/**
 * Converts a given amount from the user's chosen currency into every other currency.
 *
 * All exchange rates we receive in the API are compared to 1 (USD).
 * To convert from any currency to another, we first find how much the entered amount
 * is worth in USD, and then convert that USD value into each target currency.
 *
 * Example: If 1 USD = 0.5 EUR and 1 USD = 80 INR,
 * then 10 EUR is worth 20 USD (10 / 0.5), which equals 1,600 INR (20 * 80).
 */
class ConvertCurrencyUseCase @Inject constructor() {

    operator fun invoke(
        amount: Double,
        baseCurrencyCode: String,
        currencies: List<Currency>,
        rates: List<ExchangeRate>,
    ): List<ConvertedCurrency> {
        if (amount < 0.0) return emptyList()
        val ratesByCode = rates.associateBy { it.code }

        val baseRate = ratesByCode[baseCurrencyCode]?.rateFromUsd
            ?: return emptyList() // how many units of baseCurrency equal 1 USD

        if (baseRate == 0.0) return emptyList()

        return currencies
            .filter { it.code != baseCurrencyCode }
            .mapNotNull { currency ->
                val targetRate = ratesByCode[currency.code]?.rateFromUsd ?: return@mapNotNull null
                ConvertedCurrency(
                    code = currency.code,
                    name = currency.name,
                    convertedAmount = amount * (targetRate / baseRate),
                )
            }
    }
}
