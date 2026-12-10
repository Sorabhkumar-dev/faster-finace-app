# FasterFinance

FasterFinance is a Kotlin Multiplatform (KMP) cryptocurrency tracking and charting application built with Compose Multiplatform for Android and iOS.

---

## 🏗️ Project Architecture

FasterFinance follows a clean **MVVM (Model-View-ViewModel)** architecture with Unidirectional Data Flow (UDF) powered by Kotlin Coroutines and `StateFlow`:

1. **Presentation Layer (UI)**: Built with **Compose Multiplatform**. Screens observe immutable UI states emitted by ViewModels.
2. **ViewModel Layer**: Manages UI state, timeframes, and business logic (`CryptoViewModel`, `CryptoDetailViewModel`).
3. **Data & Networking Layer**: Uses **Ktor Client** for REST historical klines and real-time WebSocket ticker/candle streams from Binance (`BinanceCryptoRepositoryImpl`, `KtorWebSocketClient`).
4. **Dependency Injection**: Centrally managed via **Koin** (`koin-core`, `koin-compose`, `koin-compose-viewmodel`).

---

## 📂 Key Files & Components

| Component | File Path | Description |
| :--- | :--- | :--- |
| **Main App Entry** | [`App.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/App.kt) | Root composable setting up navigation, theme, and Koin DI. |
| **Crypto Detail Screen** | [`CryptoDetailScreen.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/ui/CryptoDetailScreen.kt) | Detailed crypto view with live price, OHLC summary, timeframe selectors, and charts. |
| **Crypto Detail ViewModel** | [`CryptoDetailViewModel.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/ui/CryptoDetailViewModel.kt) | Manages historical kline data fetching, WebSocket live price updates, and UI state. |
| **Custom Crypto Chart** | [`CryptoChart.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/ui/components/CryptoChart.kt) | High-performance Jetpack Compose `Canvas` chart supporting **Candlestick** and **Line / Gradient Area** charts. |
| **Binance Repository** | [`BinanceCryptoRepositoryImpl.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/repos/BinanceCryptoRepositoryImpl.kt) | Implements REST historical data retrieval and WebSocket real-time kline streaming. |
| **Repository Interface** | [`BinanceCryptoRepository.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/repos/BinanceCryptoRepository.kt) | Contract for crypto market data, historical klines, and real-time WebSocket streams. |
| **WebSocket Client** | [`KtorWebSocketClient.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/network/KtorWebSocketClient.kt) | Ktor WebSocket client managing session lifecycles, incoming frames, and connection state. |
| **WebSocket Interface** | [`WebSocketClient.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/network/WebSocketClient.kt) | Contract for establishing WebSocket connections, sending messages, and connection state flows. |
| **Data Models** | [`CryptoCandle.kt`](file:///Users/sorabh/AndroidStudioProjects/FasterFinace/shared/src/commonMain/kotlin/com/faster/finace/model/CryptoCandle.kt) | Represents open, high, low, close, volume, and timestamp data for chart rendering. |

---

## 📱 Multiplatform Structure

* [/iosApp](./iosApp/iosApp) contains the iOS application entry point and SwiftUI integration.
* [/shared](./shared/src) contains shared Compose Multiplatform code:
  - [commonMain](./shared/src/commonMain/kotlin) contains shared business logic, UI, models, and repositories.
  - [androidMain](./shared/src/androidMain/kotlin) contains Android-specific implementations.
  - [iosMain](./shared/src/iosMain/kotlin) contains iOS-specific implementations.

### Running the apps

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it.

### Running tests

- Android unit tests: `./gradlew :shared:testAndroidHostTest`
- iOS unit tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
