package com.currenzy.currency_convertor.model

import com.currenzy.core.domain.model.ConvertedCurrency
import com.currenzy.core.domain.model.Currency
import com.currenzy.currency_convertor.defaultAmountFormatter
import com.currenzy.currency_convertor.toUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CurrencyUiModelsTest {

    // Maps a domain Currency into a UI model with formatted display label and selection flag.
    @Test
    fun currencyToUiModel_setsDisplayLabelAndSelection() {
        val usd = Currency("USD", "United States Dollar").toUiModel(isSelected = true)
        val eur = Currency("EUR", "Euro").toUiModel(isSelected = false)

        assertEquals("USD — United States Dollar", usd.displayLabel)
        assertTrue(usd.isSelected)
        assertEquals("EUR — Euro", eur.displayLabel)
        assertFalse(eur.isSelected)
    }

    // Formats converted amounts to 2 decimal places with grouping separators.
    @Test
    fun convertedCurrencyToUiModel_formatsAmountToTwoDecimals() {
        val formatter = defaultAmountFormatter(Locale.US)
        val converted = ConvertedCurrency("INR", "Indian Rupee", 8342.5).toUiModel(formatter)

        assertEquals("INR", converted.code)
        assertEquals("Indian Rupee", converted.name)
        assertEquals("8,342.50", converted.formattedAmount)
    }
}