package com.luisdev.divisape.domain.usecase

import com.luisdev.divisape.domain.model.ExchangeRate
import com.luisdev.divisape.domain.repository.ExchangeRepository
import javax.inject.Inject

class GetExchangeRatesUseCase @Inject constructor(
    private val repository: ExchangeRepository
) {
    suspend operator fun invoke(base: String): Result<ExchangeRate> {
        return repository.getExchangeRates(base)
    }
}
