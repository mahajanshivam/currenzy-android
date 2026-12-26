package com.currenzy.currency_convertor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.currenzy.core.domain.model.ConvertedCurrency
import com.currenzy.core.domain.model.Currency
import java.text.NumberFormat
import java.util.Locale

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
            selectedCode = uiState.selectedCurrencyCode,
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
    currencies = listOf(
        Currency("USD", "United States Dollar"),
        Currency("EUR", "Euro"),
        Currency("INR", "Indian Rupee"),
        Currency("GBP", "British Pound Sterling"),
        Currency("JPY", "Japanese Yen"),
    ),
    convertedCurrencies = listOf(
        ConvertedCurrency("EUR", "Euro", 92.15),
        ConvertedCurrency("INR", "Indian Rupee", 8342.50),
        ConvertedCurrency("GBP", "British Pound Sterling", 78.90),
        ConvertedCurrency("JPY", "Japanese Yen", 15480.00),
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
