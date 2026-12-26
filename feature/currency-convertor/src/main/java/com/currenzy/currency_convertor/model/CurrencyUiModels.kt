package com.currenzy.currency_convertor.model

import com.currenzy.core.domain.model.ConvertedCurrency
import com.currenzy.core.domain.model.Currency
import java.text.NumberFormat
import java.util.Locale

data class CurrencyUiModel(
    val code: String,
    val name: String,
    val displayLabel: String = "$code — $name",
    val isSelected: Boolean = false,
)

data class ConvertedCurrencyUiModel(
    val code: String,
    val name: String,
    val formattedAmount: String,
)

internal fun Currency.toUiModel(isSelected: Boolean): CurrencyUiModel = CurrencyUiModel(
    code = code,
    name = name,
    displayLabel = "$code — $name",
    isSelected = isSelected,
)

internal fun ConvertedCurrency.toUiModel(
    formatter: NumberFormat = defaultAmountFormatter(),
): ConvertedCurrencyUiModel = ConvertedCurrencyUiModel(
    code = code,
    name = name,
    formattedAmount = formatter.format(convertedAmount),
)

internal fun defaultAmountFormatter(locale: Locale = Locale.getDefault()): NumberFormat =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }