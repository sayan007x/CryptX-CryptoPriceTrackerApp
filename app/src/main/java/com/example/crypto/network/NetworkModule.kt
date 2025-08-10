package com.example.crypto.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    
    private const val BASE_URL = "https://api.coingecko.com/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    // Add rate limiting interceptor
    private val rateLimitInterceptor = object : okhttp3.Interceptor {
        private var lastRequestTime = 0L
        private val minInterval = 1200L // 1.2 seconds between requests (50 requests per minute limit)
        
        override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
            val currentTime = System.currentTimeMillis()
            val timeSinceLastRequest = currentTime - lastRequestTime
            
            if (timeSinceLastRequest < minInterval) {
                val delay = minInterval - timeSinceLastRequest
                Thread.sleep(delay)
            }
            
            lastRequestTime = System.currentTimeMillis()
            return chain.proceed(chain.request())
        }
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(rateLimitInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val coinGeckoApi: CoinGeckoApi = retrofit.create(CoinGeckoApi::class.java)
}
