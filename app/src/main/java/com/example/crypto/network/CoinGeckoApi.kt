package com.example.crypto.network

import com.example.crypto.data.CryptoData
import com.example.crypto.data.CryptoSearchResult
import retrofit2.http.GET
import retrofit2.http.Query

interface CoinGeckoApi {
    
    @GET("api/v3/coins/markets")
    suspend fun getTopCryptos(
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("order") order: String = "market_cap_desc",
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1,
        @Query("sparkline") sparkline: Boolean = false,
        @Query("price_change_percentage") priceChangePercentage: String = "24h",
        @Query("locale") locale: String = "en",
        @Query("precision") precision: Int = 2
    ): List<CryptoData>
    
    @GET("api/v3/search")
    suspend fun searchCryptos(
        @Query("query") query: String
    ): CryptoSearchResult
}
