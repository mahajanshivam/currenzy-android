package com.currenzy.currency_convertor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.currenzy.currency_convertor.CurrencyConverterIntent
import com.currenzy.currency_convertor.CurrencyConverterUiState
import com.currenzy.currency_convertor.CurrencyConverterViewModel
import com.currenzy.currency_convertor.ConvertedCurrencyUiModel
import com.currenzy.currency_convertor.CurrencyUiModel

@Composable
fun CurrencyConverterRoute(
    modifier: Modifier = Modifier,
    viewModel: CurrencyConverterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CurrencyConverterScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen(
    uiState: CurrencyConverterUiState,
    onIntent: (CurrencyConverterIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCurrencyPicker by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val gridState = rememberLazyGridState()

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onIntent(CurrencyConverterIntent.DismissError)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Currenzy") },
                actions = {
                    if (uiState.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(22.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        // Refresh button top right corner - in top app bar
                        // Can be done using swipe refresh, but that is not visible upfront
                        // this is visible
                        IconButton(onClick = { onIntent(CurrencyConverterIntent.Refresh) }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh currency rates",
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            val isExpandedLayout = maxWidth >= 600.dp

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.currencies.isEmpty() -> {
                    EmptyState(
                        onRetry = { onIntent(CurrencyConverterIntent.Refresh) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                isExpandedLayout -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CurrencyInputPanel(
                            uiState = uiState,
                            onAmountChange = { onIntent(CurrencyConverterIntent.AmountChanged(it)) },
                            onOpenPicker = { showCurrencyPicker = true },
                            modifier = Modifier
                                .width(320.dp)
                                .padding(vertical = 8.dp),
                        )
                        ConvertedCurrencyGrid(
                            items = uiState.convertedCurrencies,
                            gridState = gridState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CurrencyInputPanel(
                            uiState = uiState,
                            onAmountChange = { onIntent(CurrencyConverterIntent.AmountChanged(it)) },
                            onOpenPicker = { showCurrencyPicker = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        )
                        ConvertedCurrencyGrid(
                            items = uiState.convertedCurrencies,
                            gridState = gridState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerSheet(
            currencies = uiState.currencies,
            onSelect = { code ->
                onIntent(CurrencyConverterIntent.BaseCurrencySelected(code))
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false },
        )
    }
}

private val previewState = CurrencyConverterUiState(
    amountInput = "100",
    selectedCurrencyCode = "USD",
    selectedCurrencyLabel = "USD — United States Dollar",
    currencies = listOf(
        CurrencyUiModel("USD", "United States Dollar", isSelected = true),
        CurrencyUiModel("EUR", "Euro"),
        CurrencyUiModel("INR", "Indian Rupee"),
        CurrencyUiModel("GBP", "British Pound Sterling"),
        CurrencyUiModel("JPY", "Japanese Yen"),
    ),
    convertedCurrencies = listOf(
        ConvertedCurrencyUiModel("EUR", "Euro", "92.15"),
        ConvertedCurrencyUiModel("INR", "Indian Rupee", "8,342.50"),
        ConvertedCurrencyUiModel("GBP", "British Pound Sterling", "78.90"),
        ConvertedCurrencyUiModel("JPY", "Japanese Yen", "15,480.00"),
    ),
    isLoading = false,
)

@Preview(name = "Phone", device = Devices.PHONE, showSystemUi = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showSystemUi = true)
@Preview(name = "Tablet", device = Devices.TABLET, showSystemUi = true)
@Composable
private fun CurrencyConverterScreenPreview() {
    MaterialTheme {
        CurrencyConverterScreen(
            uiState = previewState,
            onIntent = {},
        )
    }
}
