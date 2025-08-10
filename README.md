# Crypto Live Price Tracker

A modern Android application built with Jetpack Compose that provides real-time cryptocurrency price tracking with a beautiful Material 3 UI design.

## Features

### 🚀 Real-time Price Tracking
- **Auto-refresh every 10 seconds** for live cryptocurrency prices
- Fetches live market data from CoinGecko API
- Displays current price, market cap, and 24h price changes

### 🔍 Advanced Search
- **Instant search bar** with real-time filtering
- Search cryptocurrencies by name or symbol
- Debounced search with 300ms delay for optimal performance
- Dropdown search results with market cap rankings

### 🎨 Modern UI/UX
- **Material 3 design** with dynamic color theming
- **Smooth animations** and transitions throughout the app
- **Responsive layout** that adapts to all screen sizes
- Pull-to-refresh functionality
- Beautiful card-based design for cryptocurrency items

### 📊 Comprehensive Data Display
- Cryptocurrency icons loaded with Coil
- Current price with proper formatting
- 24-hour price change percentage with color coding (green for positive, red for negative)
- Market cap with smart formatting (K, M, B, T)
- Market cap rankings
- High/low 24h prices

## Technical Architecture

### 🏗️ Architecture Pattern
- **MVVM (Model-View-ViewModel)** architecture
- **Repository pattern** for data management
- **Single Activity** with Jetpack Compose UI

### 📱 UI Framework
- **Jetpack Compose** for modern declarative UI
- **Material 3** components and theming
- **Compose Animation** for smooth transitions
- **LazyColumn** for efficient list rendering

### 🌐 Networking
- **Retrofit 2** for API communication
- **OkHttp** with logging interceptor
- **Gson** for JSON parsing
- **Coroutines** for asynchronous operations

### 🔄 State Management
- **StateFlow** for reactive UI updates
- **ViewModel** for UI state management
- **Lifecycle-aware** state collection

## API Integration

### CoinGecko API
- **Base URL**: `https://api.coingecko.com/`
- **Endpoints**:
  - `/api/v3/coins/markets` - Get top cryptocurrencies
  - `/api/v3/search` - Search cryptocurrencies
- **Rate Limiting**: Free tier with reasonable limits
- **Data**: Real-time market data, prices, market caps, and rankings

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 26+ (API level 26)
- Kotlin 2.0.21+

### Installation
1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Build and run the application

### Dependencies
The app automatically includes all necessary dependencies:
- **Networking**: Retrofit, OkHttp, Gson
- **Image Loading**: Coil
- **UI**: Jetpack Compose, Material 3
- **Coroutines**: Kotlin Coroutines
- **Lifecycle**: ViewModel, LiveData

## Project Structure

```
app/src/main/java/com/example/crypto/
├── data/
│   └── CryptoModels.kt          # Data classes for API responses
├── network/
│   ├── CoinGeckoApi.kt          # API interface
│   └── NetworkModule.kt         # Retrofit configuration
├── repository/
│   └── CryptoRepository.kt      # Data repository
├── ui/
│   ├── components/
│   │   ├── CryptoItem.kt        # Individual crypto item UI
│   │   └── SearchBar.kt         # Search functionality UI
│   ├── screens/
│   │   └── CryptoScreen.kt      # Main screen composable
│   └── theme/                   # Material 3 theming
├── utils/
│   └── FormatUtils.kt           # Number formatting utilities
├── viewmodel/
│   └── CryptoViewModel.kt       # UI state management
└── MainActivity.kt               # Main activity
```

## Key Features Implementation

### Auto-refresh System
```kotlin
private fun startAutoRefresh() {
    refreshJob?.cancel()
    refreshJob = viewModelScope.launch {
        while (true) {
            fetchTopCryptos()
            delay(10000) // 10 seconds
        }
    }
}
```

### Debounced Search
```kotlin
fun searchCryptos(query: String) {
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
        delay(300) // Debounce search
        val results = repository.searchCryptos(query)
        // Update UI state
    }
}
```

### Smooth Animations
```kotlin
AnimatedVisibility(
    visible = true,
    enter = fadeIn(animationSpec = tween(300)) + 
            expandVertically(animationSpec = tween(300)),
    exit = fadeOut(animationSpec = tween(300)) + 
           shrinkVertically(animationSpec = tween(300))
) {
    // Content with animations
}
```

## Performance Optimizations

- **LazyColumn** with proper item keys for efficient list rendering
- **Debounced search** to prevent excessive API calls
- **Image caching** with Coil for fast loading
- **Coroutine job management** to prevent memory leaks
- **StateFlow** for efficient UI updates

## Future Enhancements

- [ ] Portfolio tracking functionality
- [ ] Price alerts and notifications
- [ ] Historical price charts
- [ ] Multiple currency support
- [ ] Offline data caching
- [ ] Dark/Light theme toggle
- [ ] Widget support

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- **CoinGecko** for providing the cryptocurrency API
- **Google** for Jetpack Compose and Material 3
- **Android community** for excellent libraries and tools

---

Built with ❤️ using modern Android development practices
