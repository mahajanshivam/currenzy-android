package com.currenzy.currency_convertor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.currenzy.core.domain.repository.CurrencyRepository
import com.currenzy.core.domain.usecase.ConvertCurrencyUseCase
import com.currenzy.currency_convertor.model.defaultAmountFormatter
import com.currenzy.currency_convertor.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyConverterViewModel @Inject constructor(
    private val repository: CurrencyRepository,
    private val convertCurrency: ConvertCurrencyUseCase,
) : ViewModel() {

    private val inputState = MutableStateFlow(InputState())

    val uiState: StateFlow<CurrencyConverterUiState> = combine(
        repository.observeCurrencies(),
        repository.observeExchangeRates(),
        inputState,
    ) { currencies, rates, input ->
        val amount = input.amountInput.toDoubleOrNull() ?: 0.0
        val formatter = defaultAmountFormatter()
        val currencyUiModels = currencies.map { currency ->
            currency.toUiModel(isSelected = currency.code == input.selectedCurrencyCode)
        }
        val selectedLabel = currencyUiModels
            .firstOrNull { it.isSelected }
            ?.displayLabel
            ?: input.selectedCurrencyCode
        val convertedUiModels = convertCurrency(
            amount = amount,
            baseCurrencyCode = input.selectedCurrencyCode,
            currencies = currencies,
            rates = rates,
        ).map { it.toUiModel(formatter) }

        CurrencyConverterUiState(
            amountInput = input.amountInput,
            selectedCurrencyCode = input.selectedCurrencyCode,
            selectedCurrencyLabel = selectedLabel,
            currencies = currencyUiModels,
            convertedCurrencies = convertedUiModels,
            isLoading = currencies.isEmpty() && input.isRefreshing,
            isRefreshing = input.isRefreshing,
            errorMessage = input.errorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CurrencyConverterUiState(),
    )

    init {
        refresh()
    }

    fun onIntent(intent: CurrencyConverterIntent) {
        when (intent) {
            is CurrencyConverterIntent.AmountChanged -> onAmountChanged(intent.amount)
            is CurrencyConverterIntent.BaseCurrencySelected -> {
                inputState.update { it.copy(selectedCurrencyCode = intent.code) }
            }
            CurrencyConverterIntent.Refresh -> refresh()
            CurrencyConverterIntent.DismissError -> {
                inputState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun onAmountChanged(raw: String) {
        if (raw.isEmpty() || raw.matches(DECIMAL_INPUT_REGEX)) {
            inputState.update { it.copy(amountInput = raw) }
        }
    }

    private fun refresh() {
        if (inputState.value.isRefreshing) return
        viewModelScope.launch {
            inputState.update { it.copy(isRefreshing = true, errorMessage = null) }
            repository.refresh()
                .onFailure { error ->
                    inputState.update {
                        it.copy(errorMessage = error.message ?: "Unable to refresh exchange rates")
                    }
                }
            inputState.update { it.copy(isRefreshing = false) }
        }
    }

    private data class InputState(
        val amountInput: String = "1",
        val selectedCurrencyCode: String = "USD",
        val isRefreshing: Boolean = false,
        val errorMessage: String? = null,
    )

    companion object {
        private val DECIMAL_INPUT_REGEX = Regex("^\\d*\\.?\\d*$")
    }
}
