package com.luisdev.divisape.presentation.ui.screens.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luisdev.divisape.domain.usecase.GetCurrencyCodesUseCase
import com.luisdev.divisape.domain.usecase.GetExchangeRatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RatesViewModel @Inject constructor(
    private val getExchangeRatesUseCase: GetExchangeRatesUseCase,
    private val getCurrencyCodesUseCase: GetCurrencyCodesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RatesState())
    val state = _state.asStateFlow()

    init {
        loadCurrencyNames()
        fetchRates("PEN")
    }

    private fun loadCurrencyNames() {
        viewModelScope.launch {
            getCurrencyCodesUseCase().onSuccess { codes ->
                _state.value = _state.value.copy(currencies = codes)
            }
        }
    }

    fun onAmountChange(amount: String) {
        _state.value = _state.value.copy(amount = amount)
    }

    fun onCurrencyChange(base: String) {
        fetchRates(base)
    }

    fun getCurrencyName(code: String): String {
        return _state.value.currencies[code] ?: code
    }

    fun fetchRates(base: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            getExchangeRatesUseCase(base).onSuccess { rate ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    baseCurrency = rate.baseCode,
                    rates = rate.rates
                )
            }.onFailure {
                _state.value = _state.value.copy(isLoading = false, error = it.message)
            }
        }
    }
}

data class RatesState(
    val baseCurrency: String = "PEN",
    val amount: String = "1000.00",
    val rates: Map<String, Double> = emptyMap(),
    val currencies: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null
)
