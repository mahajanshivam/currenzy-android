package com.currenzy.currency_convertor

import com.currenzy.core.domain.model.Currency
import com.currenzy.core.domain.model.ExchangeRate
import com.currenzy.core.domain.repository.CurrencyRepository
import com.currenzy.core.domain.usecase.ConvertCurrencyUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CurrencyConverterViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun showsCachedOfflineDataEvenWhenRefreshFails() = runTest {
        val repo = FakeCurrencyRepository(
            initialCurrencies = listOf(
                Currency("USD", "United States Dollar"),
                Currency("INR", "Indian Rupee"),
            ),
            initialRates = listOf(
                ExchangeRate("USD", 1.0),
                ExchangeRate("INR", 80.0),
            ),
            refreshResult = Result.failure(IllegalStateException("Offline")),
        )

        val viewModel = CurrencyConverterViewModel(repo, ConvertCurrencyUseCase())
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect() }

        val state = viewModel.uiState.value
        assertEquals(1, state.convertedCurrencies.size)
        assertEquals("INR", state.convertedCurrencies.first().code)
        assertEquals(80.0, state.convertedCurrencies.first().convertedAmount, 0.001)
        assertEquals("Offline", state.errorMessage)

        viewModel.onIntent(CurrencyConverterIntent.DismissError)
        assertNull(viewModel.uiState.value.errorMessage)
        collectJob.cancel()
    }

    @Test
    fun updatesAmountAndIgnoresInvalidDecimalInput() = runTest {
        val repo = FakeCurrencyRepository(
            initialCurrencies = listOf(
                Currency("USD", "United States Dollar"),
                Currency("EUR", "Euro"),
            ),
            initialRates = listOf(
                ExchangeRate("USD", 1.0),
                ExchangeRate("EUR", 0.5),
            ),
        )

        val viewModel = CurrencyConverterViewModel(repo, ConvertCurrencyUseCase())
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect() }

        viewModel.onIntent(CurrencyConverterIntent.AmountChanged("20"))
        assertEquals("20", viewModel.uiState.value.amountInput)
        assertEquals(10.0, viewModel.uiState.value.convertedCurrencies.first().convertedAmount, 0.001)

        viewModel.onIntent(CurrencyConverterIntent.AmountChanged("20.1.2"))
        assertEquals("20", viewModel.uiState.value.amountInput)

        viewModel.onIntent(CurrencyConverterIntent.BaseCurrencySelected("EUR"))
        assertEquals("EUR", viewModel.uiState.value.selectedCurrencyCode)
        assertEquals("USD", viewModel.uiState.value.convertedCurrencies.first().code)
        assertEquals(40.0, viewModel.uiState.value.convertedCurrencies.first().convertedAmount, 0.001)
        collectJob.cancel()
    }

    private class FakeCurrencyRepository(
        initialCurrencies: List<Currency>,
        initialRates: List<ExchangeRate>,
        private val refreshResult: Result<Unit> = Result.success(Unit),
    ) : CurrencyRepository {
        private val currencies = MutableStateFlow(initialCurrencies)
        private val rates = MutableStateFlow(initialRates)

        override fun observeCurrencies(): Flow<List<Currency>> = currencies
        override fun observeExchangeRates(): Flow<List<ExchangeRate>> = rates
        override suspend fun refresh(): Result<Unit> = refreshResult
    }
}
