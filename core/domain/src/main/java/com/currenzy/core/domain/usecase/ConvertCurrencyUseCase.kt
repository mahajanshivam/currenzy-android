package com.currenzy.core.domain.usecase

import com.currenzy.core.domain.model.ConvertedCurrency
import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import javax.inject.Inject

class ConvertCurrencyUseCase @Inject constructor() {

    operator fun invoke(
        amount: Double,
        baseCurrencyCode: String,
        currencies: List<Currency>,
        rates: List<ExchangeRate>,
    ): List<ConvertedCurrency> {
        if (amount < 0.0) return emptyList()
        val ratesByCode = rates.associateBy { it.code }
        val baseRate = ratesByCode[baseCurrencyCode]?.rateFromUsd ?: return emptyList()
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
