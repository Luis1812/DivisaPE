package com.luisdev.divisape.domain.repository

import com.luisdev.divisape.domain.model.ExchangeRate

interface ExchangeRepository {
    suspend fun getExchangeRates(base: String): Result<ExchangeRate>
    suspend fun getCurrencyCodes(): Result<Map<String, String>>
    suspend fun getPairConversion(base: String, target: String, amount: String): Result<PairResult>
}

data class PairResult(
    val rate: Double,
    val result: Double
)
