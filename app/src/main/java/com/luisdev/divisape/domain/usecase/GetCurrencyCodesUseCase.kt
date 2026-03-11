package com.luisdev.divisape.domain.usecase

import com.luisdev.divisape.domain.repository.ExchangeRepository
import javax.inject.Inject

class GetCurrencyCodesUseCase @Inject constructor(
    private val repository: ExchangeRepository
) {
    suspend operator fun invoke(): Result<Map<String, String>> {
        return repository.getCurrencyCodes()
    }
}
