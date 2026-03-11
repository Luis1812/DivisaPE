package com.luisdev.divisape.data.repository

import com.luisdev.divisape.data.remote.ExchangeApi
import com.luisdev.divisape.domain.model.ExchangeRate
import com.luisdev.divisape.domain.repository.ExchangeRepository
import com.luisdev.divisape.domain.repository.PairResult
import javax.inject.Inject

class ExchangeRepositoryImpl @Inject constructor(
    private val api: ExchangeApi
) : ExchangeRepository {
    override suspend fun getExchangeRates(base: String): Result<ExchangeRate> {
        return try {
            val response = api.getExchangeRates(base)
            Result.success(ExchangeRate(response.baseCode, response.conversionRates))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrencyCodes(): Result<Map<String, String>> {
        return try {
            val response = api.getCurrencyCodes()
            val codesMap = response.supportedCodes.associate { it[0] to it[1] }
            Result.success(codesMap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPairConversion(base: String, target: String, amount: String): Result<PairResult> {
        return try {
            val response = api.getPairConversion(base, target, amount)
            Result.success(PairResult(response.conversionRate, response.conversionResult))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
