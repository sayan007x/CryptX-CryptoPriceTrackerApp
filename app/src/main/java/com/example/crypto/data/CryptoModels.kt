package com.example.crypto.data

import com.google.gson.annotations.SerializedName

data class CryptoResponse(
    val data: List<CryptoData>
)

data class CryptoData(
    val id: String,
    val symbol: String,
    val name: String,
    val image: String,
    @SerializedName("current_price")
    val currentPrice: Double,
    @SerializedName("market_cap")
    val marketCap: Long,
    @SerializedName("market_cap_rank")
    val marketCapRank: Int,
    @SerializedName("price_change_percentage_24h")
    val priceChangePercentage24h: Double,
    @SerializedName("total_volume")
    val totalVolume: Double, // Changed from Long to Double to handle decimal values
    @SerializedName("high_24h")
    val high24h: Double,
    @SerializedName("low_24h")
    val low24h: Double
)

data class CryptoSearchResult(
    val coins: List<CryptoSearchItem>
)

data class CryptoSearchItem(
    val id: String,
    val name: String,
    val symbol: String,
    @SerializedName("market_cap_rank")
    val marketCapRank: Int,
    val thumb: String
)
