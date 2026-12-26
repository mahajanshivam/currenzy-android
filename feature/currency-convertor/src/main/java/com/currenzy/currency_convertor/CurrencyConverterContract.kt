package com.currenzy.currency_convertor

import com.currenzy.core.domain.model.ConvertedCurrency
import com.currenzy.core.domain.model.Currency

data class CurrencyConverterUiState(
    val amountInput: String = "1",
    val selectedCurrencyCode: String = "USD",
    val currencies: List<Currency> = emptyList(),
    val convertedCurrencies: List<ConvertedCurrency> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface CurrencyConverterIntent {
    data class AmountChanged(val amount: String) : CurrencyConverterIntent
    data class BaseCurrencySelected(val code: String) : CurrencyConverterIntent
    data object Refresh : CurrencyConverterIntent
    data object DismissError : CurrencyConverterIntent
}
