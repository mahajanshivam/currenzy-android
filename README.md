# Currenzy

A simple Android currency converter app built with Kotlin and Jetpack Compose.

## Running the app

The Open Exchange Rates free App ID is set in `gradle.properties` (`OPEN_EXCHANGE_RATES_APP_ID`).
Just open the project in Android Studio, let Gradle sync, and run the `app` module.

## Functional requirements and how they are handled

1. **Fetching data from Open Exchange Rates (free account)**
   - Uses Retrofit and OkHttp in `:core:networking` (`ExchangeRatesApi`) to call `latest.json` (with the free `app_id`) and `currencies.json`.

2. **Offline support (local persistence)**
   - Both the currency list and exchange rates are saved in a local Room database (`:core:database`).
   - The UI always reads from Room (`Flow`), so once data is fetched, the app keeps working even without internet.

3. **30-minute refresh limit**
   - OkHttp is configured with a local disk cache and `CacheControlInterceptor` (`:core:networking`), which caches successful GET responses for 30 minutes (`max-age=1800`).
   - Normal launches within 30 minutes are served from the HTTP cache without hitting the API again, while tapping the Refresh button passes `Cache-Control: no-cache` to force a fresh fetch on demand.

4. **Picking a currency, entering an amount, and showing converted values**
   - The screen (`:feature:currency-convertor`) lets the user type an amount, choose any base currency from a searchable bottom sheet, and see all converted currencies in an adaptive grid.
   - The layout adjusts for portrait, landscape, tablets, and foldables.

5. **Client-side conversion for non-USD currencies**
   - Since the free Open Exchange Rates account only returns USD-based rates, conversions between any two currencies are done on the device in `ConvertCurrencyUseCase` (`:core:domain`).
   - It converts the entered amount into USD first and then into each target currency: `amount * (targetRate / baseRate)`.

## Tech stack and design highlights

- Multi-module setup with `build-logic`: Split into `:app`, `:feature:currency-convertor`, and `:core:*` modules (`domain`, `data`, `database`, `networking`). Common Gradle config (Android, Compose, Hilt, JVM) is shared via custom convention plugins in `build-logic` instead of repeating build scripts.
- MVVM with MVI: `CurrencyConverterViewModel` acts as the single state holder. It exposes one `StateFlow<CurrencyConverterUiState>` and handles all user actions (`AmountChanged`, `BaseCurrencySelected`, `Refresh`, `DismissError`) through a single `onIntent()` function.
- Clean separation with a domain layer: `:core:domain` is a pure Kotlin JVM module with no Android dependencies. It holds the domain models, `CurrencyRepository` interface, and `ConvertCurrencyUseCase`.
- Offline-first with Room: Room (`:core:database`) is the single source of truth. The UI observes database `Flow`s directly, while `CurrencyRepositoryImpl` fetches fresh data from the network and writes it to Room.
- UI models and mappers: Domain models are mapped to `CurrencyUiModel` and `ConvertedCurrencyUiModel` in the ViewModel so number formatting and display strings happen once outside Compose.
- Dependency injection with Hilt: Uses Hilt (with KSP) across modules for wiring Retrofit, OkHttp, Room, repositories, and the ViewModel.
- Jetpack Compose and adaptive layout: Built fully in Compose with Material 3. Switches between a stacked layout on phones and a side-by-side layout on wider screens (landscape, tablets, foldables), with an adaptive grid and saved scroll/picker state across rotations.
- Networking and caching: Uses Retrofit, OkHttp, and Kotlinx Serialization, with lazy OkHttp initialization (so disk cache setup does not run on the main thread) and a 30-minute HTTP cache interceptor.

## Project modules

- `:app` - entry point (`MainActivity`, `CurrenzyApplication`) and theme
- `:feature:currency-convertor` - Compose UI, UI models, MVI state/intents, and ViewModel
- `:core:domain` - plain Kotlin models, repository interface, and `ConvertCurrencyUseCase`
- `:core:data` - `CurrencyRepositoryImpl` (coordinates API calls and Room)
- `:core:database` - Room database, entities, and DAO
- `:core:networking` - Retrofit, OkHttp, and 30-minute HTTP caching
- `:build-logic` - shared Gradle convention plugins

## Unit tests

Run all unit tests with:

```bash
./gradlew :core:domain:test :core:data:testDebugUnitTest :feature:currency-convertor:testDebugUnitTest
```

What is tested:

- **`ConvertCurrencyUseCaseTest`** (`:core:domain`)
  - Checks converting from USD to other currencies and makes sure the selected base currency is excluded from the result.
  - Checks converting between two non-USD currencies (for example EUR to INR and USD).
  - Checks edge cases like a missing base currency rate or a negative amount, returning an empty list instead of crashing.

- **`CurrencyRepositoryImplTest`** (`:core:data`)
  - Checks that `refresh()` calls both APIs and saves the currencies and rates into the local database.
  - Checks that if the API call fails, `refresh()` returns a failure without wiping out previously saved offline data.

- **`CurrencyConverterViewModelTest`** (`:feature:currency-convertor`)
  - Checks that cached offline data is still shown when a refresh fails, and that dismissing the error clears the error message.
  - Checks that valid amount changes update the converted values, invalid inputs (like `20.1.2`) are ignored, and changing the base currency recalculates everything.

- **`CurrencyUiModelsTest`** (`:feature:currency-convertor`)
  - Checks that currencies format their display label (`USD — United States Dollar`) and selection state properly.
  - Checks that converted numbers are formatted to 2 decimal places (`8,342.50`).
