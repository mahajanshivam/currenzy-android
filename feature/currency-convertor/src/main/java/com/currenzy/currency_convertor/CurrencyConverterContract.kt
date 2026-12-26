package com.currenzy.currency_convertor

import com.currenzy.currency_convertor.model.ConvertedCurrencyUiModel
import com.currenzy.currency_convertor.model.CurrencyUiModel

data class CurrencyConverterUiState(
    val amountInput: String = "1",
    val selectedCurrencyCode: String = "USD",
    val selectedCurrencyLabel: String = "USD",
    val currencies: List<CurrencyUiModel> = emptyList(),
    val convertedCurrencies: List<ConvertedCurrencyUiModel> = emptyList(),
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
