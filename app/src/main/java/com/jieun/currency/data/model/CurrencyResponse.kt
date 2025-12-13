package com.jieun.currency.data.model

data class CurrencyResponse(
    val success: Boolean,
    val timestamp: Long,
    val source: String,
    val quotes: Map<String, Double>,
    val error: Map<String, Any>? = null
)