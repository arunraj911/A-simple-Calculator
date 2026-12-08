package com.example.ui.currency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurrencyInfo
import com.example.data.CurrencyRepository
import com.example.data.RatesFetchResult
import com.example.data.SupportedCurrencies
import com.example.data.ThemePreferencesRepository
import com.example.domain.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class RateStatus {
    LOADING,
    LIVE,
    CACHED,
    OFFLINE_ERROR
}

data class CurrencyUiState(
    val amountInput: String = "100",
    val fromCode: String = "USD",
    val toCode: String = "EUR",
    val ratesVsUsd: Map<String, Double> = emptyMap(),
    val rateStatus: RateStatus = RateStatus.LOADING,
    val statusLabel: String = "",
    val customRateInput: String = "",
    val useCustomRate: Boolean = false
) {
    val fromCurrency: CurrencyInfo get() = SupportedCurrencies.find(fromCode)
    val toCurrency: CurrencyInfo get() = SupportedCurrencies.find(toCode)

    val availableCurrencies: List<CurrencyInfo>
        get() {
            val catalogCodes = SupportedCurrencies.catalog.map { it.code }.toSet()
            val extraCodes = ratesVsUsd.keys
                .filter { it !in catalogCodes }
                .sorted()
                .map { SupportedCurrencies.find(it) }
            return SupportedCurrencies.catalog + extraCodes
        }

    val effectiveUnitRate: Double?
        get() {
            if (useCustomRate) {
                val parsed = customRateInput.toDoubleOrNull()
                if (parsed != null && parsed > 0.0) return parsed
            }
            val fromRate = ratesVsUsd[fromCode] ?: return null
            val toRate = ratesVsUsd[toCode] ?: return null
            if (fromRate <= 0.0) return null
            return toRate / fromRate
        }

    val convertedFormatted: String
        get() {
            val rate = effectiveUnitRate ?: return "—"
            val amount = amountInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val converted = amount.multiply(BigDecimal.valueOf(rate), MathContext.DECIMAL64)
            return ExpressionEvaluator.formatNumber(converted.setScale(4, RoundingMode.HALF_UP))
        }
}

class CurrencyViewModel(
    private val repository: CurrencyRepository,
    private val prefs: ThemePreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrencyUiState())
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (savedFrom, savedTo) = prefs.currencyPair.first()
            _uiState.update { it.copy(fromCode = savedFrom, toCode = savedTo) }

            val cached = repository.loadCachedRates()
            if (cached != null) {
                _uiState.update {
                    it.copy(
                        ratesVsUsd = cached.rates,
                        rateStatus = RateStatus.CACHED,
                        statusLabel = cached.updatedLabel
                    )
                }
            }
            refreshRates()
        }
    }

    fun refreshRates() {
        viewModelScope.launch {
            _uiState.update { it.copy(rateStatus = RateStatus.LOADING) }
            when (val result = repository.fetchLiveRates()) {
                is RatesFetchResult.Live -> {
                    _uiState.update {
                        it.copy(
                            ratesVsUsd = result.rates,
                            rateStatus = RateStatus.LIVE,
                            statusLabel = result.updatedLabel
                        )
                    }
                }
                is RatesFetchResult.Cached -> {
                    _uiState.update {
                        it.copy(
                            ratesVsUsd = result.rates,
                            rateStatus = RateStatus.CACHED,
                            statusLabel = result.updatedLabel
                        )
                    }
                }
                is RatesFetchResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            rateStatus = RateStatus.OFFLINE_ERROR,
                            statusLabel = result.reason
                        )
                    }
                }
            }
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val current = state.amountInput
            val next = when {
                current == "0" -> digit
                current.length >= 12 -> current
                else -> current + digit
            }
            state.copy(amountInput = next)
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            if (state.amountInput.contains('.')) return@update state
            val next = if (state.amountInput.isEmpty()) "0." else state.amountInput + "."
            state.copy(amountInput = next)
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            val next = if (state.amountInput.length <= 1) "0" else state.amountInput.dropLast(1)
            state.copy(amountInput = next)
        }
    }

    fun onClearAmount() {
        _uiState.update { it.copy(amountInput = "0") }
    }

    fun setQuickAmount(amount: String) {
        _uiState.update { it.copy(amountInput = amount) }
    }

    fun swapCurrencies() {
        _uiState.update { state ->
            val newFrom = state.toCode
            val newTo = state.fromCode
            viewModelScope.launch { prefs.setCurrencyPair(newFrom, newTo) }
            state.copy(fromCode = newFrom, toCode = newTo, useCustomRate = false)
        }
    }

    fun selectFromCurrency(code: String) {
        _uiState.update { state ->
            val newTo = if (code == state.toCode) state.fromCode else state.toCode
            viewModelScope.launch { prefs.setCurrencyPair(code, newTo) }
            state.copy(fromCode = code, toCode = newTo, useCustomRate = false)
        }
    }

    fun selectToCurrency(code: String) {
        _uiState.update { state ->
            val newFrom = if (code == state.fromCode) state.toCode else state.fromCode
            viewModelScope.launch { prefs.setCurrencyPair(newFrom, code) }
            state.copy(fromCode = newFrom, toCode = code, useCustomRate = false)
        }
    }

    fun updateCustomRate(rateText: String) {
        val sanitized = rateText.filter { it.isDigit() || it == '.' }
        _uiState.update { it.copy(customRateInput = sanitized, useCustomRate = sanitized.isNotEmpty()) }
    }

    fun clearCustomRate() {
        _uiState.update { it.copy(customRateInput = "", useCustomRate = false) }
    }
}
