package com.example.crypto.utils

import java.text.NumberFormat
import java.util.*

object FormatUtils {
    
    private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)
    private val numberFormatter = NumberFormat.getNumberInstance(Locale.US)
    
    fun formatCurrency(amount: Double): String {
        return currencyFormatter.format(amount)
    }
    
    fun formatCurrency(amount: Long): String {
        return currencyFormatter.format(amount)
    }
    
    fun formatNumber(number: Long): String {
        return numberFormatter.format(number)
    }
    
    fun formatPercentage(percentage: Double): String {
        val sign = if (percentage >= 0) "+" else ""
        return "$sign${String.format("%.2f", percentage)}%"
    }
    
    fun formatCompactNumber(number: Long): String {
        return when {
            number >= 1_000_000_000_000 -> String.format("%.1fT", number / 1_000_000_000_000.0)
            number >= 1_000_000_000 -> String.format("%.1fB", number / 1_000_000_000.0)
            number >= 1_000_000 -> String.format("%.1fM", number / 1_000_000.0)
            number >= 1_000 -> String.format("%.1fK", number / 1_000.0)
            else -> number.toString()
        }
    }
    
    fun formatPrice(price: Double): String {
        return when {
            price >= 1000 -> String.format("%.2f", price)
            price >= 1 -> String.format("%.4f", price)
            price >= 0.01 -> String.format("%.6f", price)
            else -> String.format("%.8f", price)
        }
    }
}
