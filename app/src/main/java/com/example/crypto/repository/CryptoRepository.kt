package com.example.crypto.repository

import com.example.crypto.data.CryptoData
import com.example.crypto.data.CryptoSearchItem
import com.example.crypto.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class CryptoRepository {
    
    private val api = NetworkModule.coinGeckoApi
    
    // Simple in-memory cache
    private var cachedCryptos: List<CryptoData> = emptyList()
    private var lastCacheTime = 0L
    private val cacheValidityDuration = TimeUnit.MINUTES.toMillis(5) // 5 minutes cache
    
    // Filter out Wrapped and Staking assets
    private fun filterExcludedAssets(cryptos: List<CryptoData>): List<CryptoData> {
        return cryptos.filter { crypto ->
            val name = crypto.name.lowercase()
            val symbol = crypto.symbol.lowercase()
            
            // Exclude cryptocurrencies with these keywords in name or symbol
            !name.contains("wrapped") &&
            !name.contains("staking") &&
            !name.contains("staked") &&
            !symbol.contains("w") && // Common pattern for wrapped tokens
            !symbol.contains("st") && // Common pattern for staking tokens
            !name.contains("liquid staking") &&
            !name.contains("liquid staked") &&
            !name.contains("staked ") &&
            !name.contains(" staking") &&
            !name.contains("wrapped ") &&
            !name.contains(" wrapped")
        }
    }
    
    suspend fun getTopCryptos(perPage: Int = 100, page: Int = 1): List<CryptoData> = withContext(Dispatchers.IO) {
        try {
            // Check cache first
            val currentTime = System.currentTimeMillis()
            if (cachedCryptos.isNotEmpty() && (currentTime - lastCacheTime) < cacheValidityDuration) {
                return@withContext filterExcludedAssets(cachedCryptos).take(perPage)
            }
            
            // If cache is expired or empty, fetch from API
            val response = api.getTopCryptos(perPage = perPage, page = page)
            if (response.isNotEmpty()) {
                // Filter out excluded assets before caching
                val filteredResponse = filterExcludedAssets(response)
                cachedCryptos = filteredResponse
                lastCacheTime = currentTime
                filteredResponse
            } else {
                throw Exception("API returned empty response")
            }
        } catch (e: Exception) {
            when (e) {
                is java.net.SocketTimeoutException -> throw Exception("Connection timeout. Please check your internet connection.")
                is java.net.UnknownHostException -> throw Exception("No internet connection. Please check your network.")
                is retrofit2.HttpException -> {
                    when (e.code()) {
                        429 -> {
                            // Rate limit exceeded - return cached data if available
                            if (cachedCryptos.isNotEmpty()) {
                                filterExcludedAssets(cachedCryptos).take(perPage)
                            } else {
                                throw Exception("Rate limit exceeded. Using cached data if available.")
                            }
                        }
                        500, 502, 503, 504 -> throw Exception("Server error. Please try again later.")
                        404 -> throw Exception("API endpoint not found. Please check your connection.")
                        else -> throw Exception("Network error: ${e.code()}")
                    }
                }
                else -> {
                    // Try to return cached data if available
                    if (cachedCryptos.isNotEmpty()) {
                        filterExcludedAssets(cachedCryptos).take(perPage)
                    } else {
                        throw Exception("Failed to fetch data: ${e.message}")
                    }
                }
            }
        }
    }
    
    suspend fun searchCryptos(query: String): List<CryptoSearchItem> = withContext(Dispatchers.IO) {
        try {
            if (query.isBlank()) {
                emptyList()
            } else {
                // For search, we can use cached data to reduce API calls
                if (cachedCryptos.isNotEmpty()) {
                    val filteredResults = filterExcludedAssets(cachedCryptos).filter { crypto ->
                        crypto.name.contains(query, ignoreCase = true) ||
                        crypto.symbol.contains(query, ignoreCase = true)
                    }.map { crypto ->
                        CryptoSearchItem(
                            id = crypto.id,
                            name = crypto.name,
                            symbol = crypto.symbol,
                            marketCapRank = crypto.marketCapRank,
                            thumb = crypto.image
                        )
                    }
                    
                    if (filteredResults.isNotEmpty()) {
                        filteredResults
                    } else {
                        // If no results in cache, try API and filter results
                        val apiResults = api.searchCryptos(query).coins
                        // Filter API results as well to maintain consistency
                        apiResults.filter { item ->
                            val name = item.name.lowercase()
                            val symbol = item.symbol.lowercase()
                            
                            !name.contains("wrapped") &&
                            !name.contains("staking") &&
                            !name.contains("staked") &&
                            !symbol.contains("w") &&
                            !symbol.contains("st") &&
                            !name.contains("liquid staking") &&
                            !name.contains("liquid staked") &&
                            !name.contains("staked ") &&
                            !name.contains(" staking") &&
                            !name.contains("wrapped ") &&
                            !name.contains(" wrapped")
                        }
                    }
                } else {
                    // Filter API results
                    val apiResults = api.searchCryptos(query).coins
                    apiResults.filter { item ->
                        val name = item.name.lowercase()
                        val symbol = item.symbol.lowercase()
                        
                        !name.contains("wrapped") &&
                        !name.contains("staking") &&
                        !name.contains("staked") &&
                        !symbol.contains("w") &&
                        !symbol.contains("st") &&
                        !name.contains("liquid staking") &&
                        !name.contains("liquid staked") &&
                        !name.contains("staked ") &&
                        !name.contains(" staking") &&
                        !name.contains("wrapped ") &&
                        !name.contains(" wrapped")
                    }
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    // Method to get cached data without API call
    fun getCachedCryptos(): List<CryptoData> = cachedCryptos
    
    // Method to check if cache is valid
    fun isCacheValid(): Boolean {
        val currentTime = System.currentTimeMillis()
        return cachedCryptos.isNotEmpty() && (currentTime - lastCacheTime) < cacheValidityDuration
    }
}
