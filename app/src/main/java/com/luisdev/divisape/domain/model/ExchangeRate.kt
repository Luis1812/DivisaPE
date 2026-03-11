package com.luisdev.divisape.domain.model

data class ExchangeRate(
    val baseCode: String,
    val rates: Map<String, Double>
)
