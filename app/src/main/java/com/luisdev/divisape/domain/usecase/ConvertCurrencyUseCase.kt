package com.luisdev.divisape.domain.usecase

import com.luisdev.divisape.domain.repository.ExchangeRepository
import com.luisdev.divisape.domain.repository.PairResult
import javax.inject.Inject

class ConvertCurrencyUseCase @Inject constructor(
    private val repository: ExchangeRepository
) {
    suspend operator fun invoke(base: String, target: String, amount: String): Result<PairResult> {
        return repository.getPairConversion(base, target, amount)
    }
}
