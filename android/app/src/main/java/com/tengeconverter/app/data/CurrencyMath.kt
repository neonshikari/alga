package com.tengeconverter.app.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

enum class CurrencyCode {
    KZT,
    USD,
    RUB
}

enum class Language(val code: String) {
    EN("en"),
    RU("ru")
}

enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark")
}

enum class RateSourceType {
    AVERAGE,
    MID_MARKET,
    NBK,
    CBR,
    FALLBACK,
    CUSTOM
}

data class ExchangeRates(
    val kztPerUsd: Double,
    val kztPerRub: Double,
    val source: RateSourceType,
    val activeSourceCount: Int? = null,
    val updatedAt: String
)

data class CrossRates(
    val kztPerUsd: Double,
    val kztPerRub: Double,
    val usdPer1000Kzt: Double,
    val rubPer1000Kzt: Double,
    val rubPerUsd: Double
)

object CurrencyMath {
    val DEFAULT_RATES = ExchangeRates(
        kztPerUsd = 524.5,
        kztPerRub = 5.12,
        source = RateSourceType.FALLBACK,
        updatedAt = "2026-12-14T18:00:00Z"
    )

    val HERO_PRESETS = listOf(1000.0, 10000.0, 50000.0, 100000.0, 500000.0)
    val QUICK_KZT_AMOUNTS = listOf(1000.0, 5000.0, 10000.0, 50000.0, 100000.0, 500000.0)

    private val spaceSeparatorRegex = Regex("[\\s\\u00A0\\u202F_']")
    private val validNumberRegex = Regex("^\\d*\\.?\\d*$")

    fun parseNumericInput(raw: String): Double? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        val withoutSpaces = trimmed.replace(spaceSeparatorRegex, "")
        val normalized = withoutSpaces.replace(',', '.')

        if (!validNumberRegex.matches(normalized) || normalized == ".") {
            return null
        }

        val parsed = normalized.toDoubleOrNull() ?: return null
        if (!parsed.isFinite() || parsed < 0.0) return null
        return parsed
    }

    fun sanitizeTypingInput(raw: String): String? {
        val normalized = raw
            .replace(',', '.')
            .replace(Regex("[\\s\\u00A0\\u202F]"), "")

        if (normalized.isEmpty()) return ""
        if (!validNumberRegex.matches(normalized)) return null

        val dotIndex = normalized.indexOf('.')
        if (dotIndex >= 0) {
            val decimals = normalized.substring(dotIndex + 1)
            if (decimals.length > 4) {
                return normalized.substring(0, dotIndex + 1 + 4)
            }
        }
        return normalized
    }

    fun convertFromCurrency(
        amount: Double,
        source: CurrencyCode,
        rates: ExchangeRates
    ): Map<CurrencyCode, Double> {
        if (!amount.isFinite() || amount <= 0.0) {
            return mapOf(
                CurrencyCode.KZT to 0.0,
                CurrencyCode.USD to 0.0,
                CurrencyCode.RUB to 0.0
            )
        }

        val safeUsdRate = if (rates.kztPerUsd > 0.0) rates.kztPerUsd else DEFAULT_RATES.kztPerUsd
        val safeRubRate = if (rates.kztPerRub > 0.0) rates.kztPerRub else DEFAULT_RATES.kztPerRub

        val kztAmount = when (source) {
            CurrencyCode.KZT -> amount
            CurrencyCode.USD -> amount * safeUsdRate
            CurrencyCode.RUB -> amount * safeRubRate
        }

        return mapOf(
            CurrencyCode.KZT to kztAmount,
            CurrencyCode.USD to kztAmount / safeUsdRate,
            CurrencyCode.RUB to kztAmount / safeRubRate
        )
    }

    fun formatEditableValue(value: Double): String {
        if (!value.isFinite() || value == 0.0) return ""
        val factor = 100.0
        val rounded = (value * factor).roundToLong() / factor
        val isWhole = abs(rounded - rounded.roundToLong().toDouble()) < 1e-9
        return if (isWhole) {
            rounded.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.2f", rounded)
                .replace(Regex("\\.?0+$"), "")
        }
    }

    fun formatGroupedValue(value: Double): String {
        if (!value.isFinite() || value == 0.0) return ""
        val rounded = (value * 100.0).roundToLong() / 100.0
        val isWhole = abs(rounded - rounded.roundToLong().toDouble()) < 1e-9
        return if (isWhole) {
            formatFormattedNumber(rounded, minDecimals = 0, maxDecimals = 0)
        } else {
            formatFormattedNumber(rounded, minDecimals = 2, maxDecimals = 2)
        }
    }

    fun formatFormattedNumber(
        value: Double,
        minDecimals: Int = 2,
        maxDecimals: Int = 2
    ): String {
        if (!value.isFinite()) return "0.00"
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ' '
            decimalSeparator = '.'
        }
        val pattern = buildString {
            append("#,##0")
            if (maxDecimals > 0) {
                append('.')
                repeat(minDecimals) { append('0') }
                repeat((maxDecimals - minDecimals).coerceAtLeast(0)) { append('#') }
            }
        }
        val formatter = DecimalFormat(pattern, symbols).apply {
            isGroupingUsed = true
        }
        val factor = 10.0.pow(maxDecimals)
        val safeValue = (value * factor).roundToLong() / factor
        return formatter.format(safeValue)
    }

    fun getCrossRates(rates: ExchangeRates): CrossRates {
        val kztPerUsd = if (rates.kztPerUsd > 0.0) rates.kztPerUsd else DEFAULT_RATES.kztPerUsd
        val kztPerRub = if (rates.kztPerRub > 0.0) rates.kztPerRub else DEFAULT_RATES.kztPerRub

        return CrossRates(
            kztPerUsd = kztPerUsd,
            kztPerRub = kztPerRub,
            usdPer1000Kzt = 1000.0 / kztPerUsd,
            rubPer1000Kzt = 1000.0 / kztPerRub,
            rubPerUsd = kztPerUsd / kztPerRub
        )
    }
}
