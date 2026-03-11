package com.luisdev.divisape.presentation.ui.screens.convert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luisdev.divisape.domain.usecase.ConvertCurrencyUseCase
import com.luisdev.divisape.domain.usecase.GetCurrencyCodesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ConvertViewModel @Inject constructor(
    private val convertCurrencyUseCase: ConvertCurrencyUseCase,
    private val getCurrencyCodesUseCase: GetCurrencyCodesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ConvertState())
    val state = _state.asStateFlow()

    init {
        loadCurrencies()
        convert()
    }

    private fun loadCurrencies() {
        viewModelScope.launch {
            getCurrencyCodesUseCase().onSuccess { codes ->
                _state.value = _state.value.copy(currencies = codes)
            }
        }
    }

    fun onAmountChange(amount: String) {
        _state.value = _state.value.copy(fromAmount = amount)
        convert()
    }

    fun onFromCurrencyChange(code: String) {
        _state.value = _state.value.copy(fromCurrency = code)
        convert()
    }

    fun onToCurrencyChange(code: String) {
        _state.value = _state.value.copy(toCurrency = code)
        convert()
    }

    fun onSwapCurrencies() {
        val from = _state.value.fromCurrency
        val to = _state.value.toCurrency
        _state.value = _state.value.copy(fromCurrency = to, toCurrency = from)
        convert()
    }

    private fun convert() {
        val amount = _state.value.fromAmount
        if (amount.isEmpty() || amount == ".") {
            _state.value = _state.value.copy(toAmount = "0.00", currentRate = 0.0)
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            convertCurrencyUseCase(
                _state.value.fromCurrency,
                _state.value.toCurrency,
                amount
            ).onSuccess { result ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    toAmount = String.format(Locale.US, "%.2f", result.result),
                    currentRate = result.rate,
                    error = null
                )
            }.onFailure {
                _state.value = _state.value.copy(isLoading = false, error = it.message)
            }
        }
    }
}

data class ConvertState(
    val fromAmount: String = "1000",
    val toAmount: String = "0.00",
    val fromCurrency: String = "PEN",
    val toCurrency: String = "USD",
    val currentRate: Double = 0.0,
    val currencies: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null
)
