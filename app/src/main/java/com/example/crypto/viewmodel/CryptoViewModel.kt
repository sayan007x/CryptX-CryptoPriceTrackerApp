package com.example.crypto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crypto.data.CryptoData
import com.example.crypto.data.CryptoSearchItem
import com.example.crypto.repository.CryptoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class CryptoViewModel : ViewModel() {
    
    private val repository = CryptoRepository()
    
    private val _uiState = MutableStateFlow(CryptoUiState())
    val uiState: StateFlow<CryptoUiState> = _uiState.asStateFlow()
    
    private var refreshJob: Job? = null
    private var searchJob: Job? = null
    
    // Store the original list for filtering
    private var allCryptos: List<CryptoData> = emptyList()
    
    init {
        startAutoRefresh()
    }
    
    // Test function to debug API connection
    fun testApiConnection() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    error = null
                )
                
                // Try with a smaller request first
                val testCryptos = repository.getTopCryptos(perPage = 10, page = 1)
                if (testCryptos.isNotEmpty()) {
                    // If test succeeds, fetch full data
                    fetchTopCryptos()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Test connection failed. Please check your internet connection."
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Connection test failed: ${e.message}"
                )
            }
        }
    }
    
    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            // Initial fetch
            fetchTopCryptos()
            
            while (true) {
                delay(30000) // 30 seconds instead of 10 to reduce API calls
                fetchTopCryptos()
            }
        }
    }
    
    fun fetchTopCryptos() {
        viewModelScope.launch {
            try {
                // Only show loading on initial load
                if (allCryptos.isEmpty()) {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                
                val cryptos = repository.getTopCryptos(perPage = 100, page = 1)
                if (cryptos.isNotEmpty()) {
                    allCryptos = cryptos // Store the original list
                    _uiState.value = _uiState.value.copy(
                        cryptos = cryptos,
                        isLoading = false,
                        error = null,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "No cryptocurrencies found. Please try again."
                    )
                }
            } catch (e: Exception) {
                // Check if we have cached data available
                val cachedData = repository.getCachedCryptos()
                if (cachedData.isNotEmpty()) {
                    allCryptos = cachedData
                    _uiState.value = _uiState.value.copy(
                        cryptos = cachedData,
                        isLoading = false,
                        error = "Using cached data due to: ${e.message}",
                        lastUpdateTime = System.currentTimeMillis()
                    )
                } else if (allCryptos.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to fetch cryptocurrencies. Please check your internet connection and try again."
                    )
                } else {
                    // Just update the timestamp for failed refresh
                    _uiState.value = _uiState.value.copy(
                        lastUpdateTime = System.currentTimeMillis()
                    )
                }
            }
        }
    }
    
    fun searchCryptos(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(searchQuery = query)
            
            if (query.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    searchResults = emptyList(),
                    cryptos = allCryptos // Show all cryptos when search is cleared
                )
                return@launch
            }
            
            delay(300) // Debounce search
            
            try {
                val results = repository.searchCryptos(query)
                _uiState.value = _uiState.value.copy(
                    searchResults = results,
                    searchError = null
                )
                
                // Filter the main crypto list based on search query
                filterCryptosBySearch(query)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    searchError = e.message ?: "Search failed"
                )
            }
        }
    }
    
    private fun filterCryptosBySearch(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(cryptos = allCryptos)
            return
        }
        
        val filteredCryptos = allCryptos.filter { crypto ->
            crypto.name.contains(query, ignoreCase = true) ||
            crypto.symbol.contains(query, ignoreCase = true)
        }
        
        // Ensure we always show something if we have data
        if (filteredCryptos.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(cryptos = filteredCryptos)
        } else {
            // If no search results but we have data, show all cryptos
            _uiState.value = _uiState.value.copy(cryptos = allCryptos)
        }
    }
    
    fun selectCryptoFromSearch(searchItem: CryptoSearchItem) {
        // Find the full crypto data for the selected search item
        val selectedCrypto = allCryptos.find { it.id == searchItem.id }
        
        if (selectedCrypto != null) {
            // Filter to show only the selected crypto
            _uiState.value = _uiState.value.copy(
                cryptos = listOf(selectedCrypto),
                searchQuery = searchItem.name,
                searchResults = emptyList()
            )
        } else {
            // If not found in current list, try to fetch it specifically
            viewModelScope.launch {
                try {
                    val cryptos = repository.getTopCryptos(perPage = 250) // Get more results
                    allCryptos = cryptos
                    val foundCrypto = cryptos.find { it.id == searchItem.id }
                    if (foundCrypto != null) {
                        _uiState.value = _uiState.value.copy(
                            cryptos = listOf(foundCrypto),
                            searchQuery = searchItem.name,
                            searchResults = emptyList()
                        )
                    }
                } catch (e: Exception) {
                    // If still not found, show error
                    _uiState.value = _uiState.value.copy(
                        searchError = "Could not find ${searchItem.name} in current data"
                    )
                }
            }
        }
    }
    
    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            searchResults = emptyList(),
            searchError = null,
            cryptos = allCryptos // Restore the full list
        )
    }
    
    fun refreshData() {
        // Check cache first before making API call
        viewModelScope.launch {
            try {
                if (repository.isCacheValid()) {
                    // Use cached data if it's still valid
                    val cachedData = repository.getCachedCryptos()
                    allCryptos = cachedData
                    _uiState.value = _uiState.value.copy(
                        cryptos = cachedData,
                        isLoading = false,
                        error = null,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                } else {
                    // Only fetch if cache is expired
                    val cryptos = repository.getTopCryptos(perPage = 100, page = 1)
                    if (cryptos.isNotEmpty()) {
                        allCryptos = cryptos
                        _uiState.value = _uiState.value.copy(
                            cryptos = cryptos,
                            isLoading = false,
                            error = null,
                            lastUpdateTime = System.currentTimeMillis()
                        )
                    }
                }
            } catch (e: Exception) {
                // Keep existing data on error
                if (allCryptos.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        refreshJob?.cancel()
        searchJob?.cancel()
    }
}

data class CryptoUiState(
    val cryptos: List<CryptoData> = emptyList(),
    val searchResults: List<CryptoSearchItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchError: String? = null,
    val lastUpdateTime: Long = System.currentTimeMillis()
)
