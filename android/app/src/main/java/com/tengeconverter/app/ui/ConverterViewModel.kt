package com.tengeconverter.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tengeconverter.app.data.CurrencyCode
import com.tengeconverter.app.data.CurrencyMath
import com.tengeconverter.app.data.ExchangeRates
import com.tengeconverter.app.data.FeedId
import com.tengeconverter.app.data.Language
import com.tengeconverter.app.data.RateSourceType
import com.tengeconverter.app.data.RateSources
import com.tengeconverter.app.data.RatesBundle
import com.tengeconverter.app.data.RatesRepository
import com.tengeconverter.app.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveSourceSelection {
    AVERAGE,
    MID_MARKET,
    NBK,
    CBR
}

data class ConverterUiState(
    val lang: Language,
    val theme: ThemeMode,
    val bundle: RatesBundle,
    val selectedSource: ActiveSourceSelection,
    val rates: ExchangeRates,
    val sourceCurrency: CurrencyCode = CurrencyCode.KZT,
    val focusedCurrency: CurrencyCode? = null,
    val rawInput: String = "",
    val isRefreshing: Boolean = false,
    val isEditingRates: Boolean = false
) {
    val parsedAmount: Double
        get() = CurrencyMath.parseNumericInput(rawInput) ?: 0.0

    val converted: Map<CurrencyCode, Double>
        get() = CurrencyMath.convertFromCurrency(parsedAmount, sourceCurrency, rates)

    val activeKztNumeric: Double?
        get() {
            val kzt = converted[CurrencyCode.KZT] ?: 0.0
            return if (kzt > 0.0) kzt else null
        }

    fun getFieldValue(currency: CurrencyCode): String {
        if (sourceCurrency == currency) return rawInput
        val value = converted[currency] ?: 0.0
        return if (focusedCurrency == currency) {
            CurrencyMath.formatEditableValue(value)
        } else {
            CurrencyMath.formatGroupedValue(value)
        }
    }
}

class ConverterViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = RatesRepository(application.applicationContext)

    private val initialBundle = repo.loadCachedRatesBundle() ?: RateSources.buildFallbackBundle()
    private val initialCustomRates = repo.loadSavedCustomRates()
    private val initialRates = initialCustomRates ?: toExchangeRates(initialBundle, ActiveSourceSelection.AVERAGE)

    private val _uiState = MutableStateFlow(
        ConverterUiState(
            lang = repo.loadInitialLanguage(),
            theme = repo.loadInitialTheme(),
            bundle = initialBundle,
            selectedSource = ActiveSourceSelection.AVERAGE,
            rates = initialRates
        )
    )
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    init {
        val hasCustom = initialCustomRates != null
        refreshMarketRates(applyToActive = !hasCustom, targetSource = ActiveSourceSelection.AVERAGE)
    }

    fun setLanguage(lang: Language) {
        repo.saveLanguage(lang)
        _uiState.update { it.copy(lang = lang) }
    }

    fun setTheme(theme: ThemeMode) {
        repo.saveTheme(theme)
        _uiState.update { it.copy(theme = theme) }
    }

    fun onFieldFocus(currency: CurrencyCode) {
        _uiState.update { it.copy(focusedCurrency = currency) }
    }

    fun onFieldBlur() {
        _uiState.update { it.copy(focusedCurrency = null) }
    }

    fun onFieldChange(currency: CurrencyCode, nextRaw: String) {
        val sanitized = CurrencyMath.sanitizeTypingInput(nextRaw) ?: return
        _uiState.update { state ->
            state.copy(
                sourceCurrency = currency,
                rawInput = sanitized
            )
        }
    }

    fun selectKztPreset(amount: Double) {
        val text = CurrencyMath.formatEditableValue(amount)
        _uiState.update {
            it.copy(
                sourceCurrency = CurrencyCode.KZT,
                rawInput = text
            )
        }
    }

    fun clear() {
        _uiState.update {
            it.copy(
                sourceCurrency = CurrencyCode.KZT,
                rawInput = ""
            )
        }
    }

    fun toggleEditingRates() {
        _uiState.update { it.copy(isEditingRates = !it.isEditingRates) }
    }

    fun applyCustomRates(kztPerUsd: Double, kztPerRub: Double) {
        val nextRates = ExchangeRates(
            kztPerUsd = kztPerUsd,
            kztPerRub = kztPerRub,
            source = RateSourceType.CUSTOM,
            updatedAt = RatesRepository.currentIsoUtc()
        )
        repo.saveCustomRates(nextRates)
        _uiState.update { it.copy(rates = nextRates) }
    }

    fun resetToMarket() {
        repo.clearCustomRates()
        _uiState.update { state ->
            state.copy(
                selectedSource = ActiveSourceSelection.AVERAGE,
                rates = toExchangeRates(state.bundle, ActiveSourceSelection.AVERAGE)
            )
        }
    }

    fun selectSource(selection: ActiveSourceSelection) {
        if (_uiState.value.rates.source == RateSourceType.CUSTOM) {
            repo.clearCustomRates()
        }
        _uiState.update { state ->
            state.copy(
                selectedSource = selection,
                rates = toExchangeRates(state.bundle, selection)
            )
        }
    }

    fun manualRefresh() {
        val current = _uiState.value
        val target = if (current.rates.source == RateSourceType.CUSTOM) {
            repo.clearCustomRates()
            _uiState.update { it.copy(selectedSource = ActiveSourceSelection.AVERAGE) }
            ActiveSourceSelection.AVERAGE
        } else {
            current.selectedSource
        }
        refreshMarketRates(applyToActive = true, targetSource = target)
    }

    private fun refreshMarketRates(
        applyToActive: Boolean,
        targetSource: ActiveSourceSelection
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = repo.fetchRatesBundle()
            _uiState.update { state ->
                state.copy(
                    bundle = result.bundle,
                    rates = if (applyToActive) toExchangeRates(result.bundle, targetSource) else state.rates,
                    isRefreshing = false
                )
            }
        }
    }

    private fun toExchangeRates(
        bundle: RatesBundle,
        selection: ActiveSourceSelection
    ): ExchangeRates {
        if (bundle.isFallback && selection == ActiveSourceSelection.AVERAGE) {
            return ExchangeRates(
                kztPerUsd = bundle.average.kztPerUsd,
                kztPerRub = bundle.average.kztPerRub,
                source = RateSourceType.FALLBACK,
                activeSourceCount = bundle.sources.size,
                updatedAt = bundle.updatedAt
            )
        }

        if (selection == ActiveSourceSelection.AVERAGE) {
            val activeCount = bundle.sources.count { it.ok }
            return ExchangeRates(
                kztPerUsd = bundle.average.kztPerUsd,
                kztPerRub = bundle.average.kztPerRub,
                source = RateSourceType.AVERAGE,
                activeSourceCount = if (activeCount > 0) activeCount else bundle.sources.size,
                updatedAt = bundle.updatedAt
            )
        }

        val feedId = when (selection) {
            ActiveSourceSelection.MID_MARKET -> FeedId.MID_MARKET
            ActiveSourceSelection.NBK -> FeedId.NBK
            ActiveSourceSelection.CBR -> FeedId.CBR
            ActiveSourceSelection.AVERAGE -> null
        }

        val found = feedId?.let { id -> bundle.sources.firstOrNull { it.id == id } }
        if (found != null && (found.ok || bundle.isFallback)) {
            val sourceType = when (found.id) {
                FeedId.MID_MARKET -> RateSourceType.MID_MARKET
                FeedId.NBK -> RateSourceType.NBK
                FeedId.CBR -> RateSourceType.CBR
            }
            return ExchangeRates(
                kztPerUsd = found.kztPerUsd,
                kztPerRub = found.kztPerRub,
                source = if (bundle.isFallback) RateSourceType.FALLBACK else sourceType,
                updatedAt = found.updatedAt
            )
        }

        return ExchangeRates(
            kztPerUsd = bundle.average.kztPerUsd,
            kztPerRub = bundle.average.kztPerRub,
            source = if (bundle.isFallback) RateSourceType.FALLBACK else RateSourceType.AVERAGE,
            updatedAt = bundle.updatedAt
        )
    }
}
