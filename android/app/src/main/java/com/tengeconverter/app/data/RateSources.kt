package com.tengeconverter.app.data

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToLong

enum class FeedId(val wireId: String) {
    MID_MARKET("mid_market"),
    NBK("nbk"),
    CBR("cbr");

    companion object {
        fun fromWireId(id: String): FeedId? = entries.firstOrNull { it.wireId == id }
    }
}

data class RatePair(
    val kztPerUsd: Double,
    val kztPerRub: Double
)

data class RateSourceEntry(
    val id: FeedId,
    val kztPerUsd: Double,
    val kztPerRub: Double,
    val ok: Boolean,
    val updatedAt: String
)

data class RatesBundle(
    val average: RatePair,
    val sources: List<RateSourceEntry>,
    val updatedAt: String,
    val isFallback: Boolean
)

object RateSources {
    const val FALLBACK_TIMESTAMP = "2026-12-14T18:00:00Z"

    val DEFAULT_SOURCES = listOf(
        RateSourceEntry(
            id = FeedId.MID_MARKET,
            kztPerUsd = 524.5,
            kztPerRub = 5.12,
            ok = false,
            updatedAt = FALLBACK_TIMESTAMP
        ),
        RateSourceEntry(
            id = FeedId.NBK,
            kztPerUsd = 524.2,
            kztPerRub = 5.13,
            ok = false,
            updatedAt = FALLBACK_TIMESTAMP
        ),
        RateSourceEntry(
            id = FeedId.CBR,
            kztPerUsd = 524.8,
            kztPerRub = 5.11,
            ok = false,
            updatedAt = FALLBACK_TIMESTAMP
        )
    )

    private val itemRegex = Regex("<item>([\\s\\S]*?)</item>", RegexOption.IGNORE_CASE)
    private val titleRegex = Regex("<title>\\s*([A-Z]{3})\\s*</title>", RegexOption.IGNORE_CASE)
    private val descRegex = Regex("<description>\\s*([0-9]+(?:[.,][0-9]+)?)\\s*</description>", RegexOption.IGNORE_CASE)
    private val quantRegex = Regex("<quant>\\s*([0-9]+(?:[.,][0-9]+)?)\\s*</quant>", RegexOption.IGNORE_CASE)

    private fun roundRate(value: Double): Double =
        (value * 10000.0).roundToLong() / 10000.0

    fun parseErApiJson(jsonString: String): RatePair? {
        return try {
            val root = JSONObject(jsonString)
            val rates = root.optJSONObject("rates") ?: return null
            val usdPerKzt = rates.optDouble("USD", Double.NaN)
            val rubPerKzt = rates.optDouble("RUB", Double.NaN)
            if (!usdPerKzt.isFinite() || !rubPerKzt.isFinite() || usdPerKzt <= 0.0 || rubPerKzt <= 0.0) {
                return null
            }
            RatePair(
                kztPerUsd = roundRate(1.0 / usdPerKzt),
                kztPerRub = roundRate(1.0 / rubPerKzt)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseNbkXml(xml: String): RatePair? {
        if (xml.isBlank()) return null

        var kztPerUsd: Double? = null
        var kztPerRub: Double? = null

        for (match in itemRegex.findAll(xml)) {
            val block = match.groupValues[1]
            val titleMatch = titleRegex.find(block) ?: continue
            val descMatch = descRegex.find(block) ?: continue
            val quantMatch = quantRegex.find(block)

            val code = titleMatch.groupValues[1].uppercase()
            val value = descMatch.groupValues[1].replace(',', '.').toDoubleOrNull() ?: continue
            val quant = quantMatch?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull() ?: 1.0

            if (!value.isFinite() || !quant.isFinite() || value <= 0.0 || quant <= 0.0) {
                continue
            }

            val perUnit = roundRate(value / quant)
            if (code == "USD") kztPerUsd = perUnit
            if (code == "RUB") kztPerRub = perUnit
        }

        val usd = kztPerUsd ?: return null
        val rub = kztPerRub ?: return null
        return RatePair(kztPerUsd = usd, kztPerRub = rub)
    }

    fun parseCbrJson(jsonString: String): RatePair? {
        return try {
            val root = JSONObject(jsonString)
            val valute = root.optJSONObject("Valute") ?: return null
            val usd = valute.optJSONObject("USD") ?: return null
            val kzt = valute.optJSONObject("KZT") ?: return null

            val usdVal = usd.optDouble("Value", Double.NaN)
            val usdNom = usd.optDouble("Nominal", 1.0)
            val kztVal = kzt.optDouble("Value", Double.NaN)
            val kztNom = kzt.optDouble("Nominal", 1.0)

            if (
                !usdVal.isFinite() || !usdNom.isFinite() ||
                !kztVal.isFinite() || !kztNom.isFinite() ||
                usdVal <= 0.0 || usdNom <= 0.0 || kztVal <= 0.0 || kztNom <= 0.0
            ) {
                return null
            }

            val rubPerUsd = usdVal / usdNom
            val rubPerKzt = kztVal / kztNom
            val kztPerRub = 1.0 / rubPerKzt
            val kztPerUsd = rubPerUsd * kztPerRub

            RatePair(
                kztPerUsd = roundRate(kztPerUsd),
                kztPerRub = roundRate(kztPerRub)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun computeAverageRate(sources: List<RateSourceEntry>): Pair<RatePair, Int>? {
        val valid = sources.filter {
            it.ok &&
                it.kztPerUsd.isFinite() && it.kztPerRub.isFinite() &&
                it.kztPerUsd > 0.0 && it.kztPerRub > 0.0
        }
        if (valid.isEmpty()) return null

        val usdAvg = valid.sumOf { it.kztPerUsd } / valid.size
        val rubAvg = valid.sumOf { it.kztPerRub } / valid.size

        return Pair(
            RatePair(
                kztPerUsd = roundRate(usdAvg),
                kztPerRub = roundRate(rubAvg)
            ),
            valid.size
        )
    }

    fun buildFallbackBundle(): RatesBundle {
        val usdAvg = DEFAULT_SOURCES.sumOf { it.kztPerUsd } / DEFAULT_SOURCES.size
        val rubAvg = DEFAULT_SOURCES.sumOf { it.kztPerRub } / DEFAULT_SOURCES.size
        return RatesBundle(
            average = RatePair(
                kztPerUsd = roundRate(usdAvg),
                kztPerRub = roundRate(rubAvg)
            ),
            sources = DEFAULT_SOURCES,
            updatedAt = FALLBACK_TIMESTAMP,
            isFallback = true
        )
    }

    fun serializeBundleJson(bundle: RatesBundle): String {
        val root = JSONObject()
        val avg = JSONObject().apply {
            put("kztPerUsd", bundle.average.kztPerUsd)
            put("kztPerRub", bundle.average.kztPerRub)
        }
        val arr = JSONArray()
        for (src in bundle.sources) {
            arr.put(
                JSONObject().apply {
                    put("id", src.id.wireId)
                    put("kztPerUsd", src.kztPerUsd)
                    put("kztPerRub", src.kztPerRub)
                    put("ok", src.ok)
                    put("updatedAt", src.updatedAt)
                }
            )
        }
        root.put("average", avg)
        root.put("sources", arr)
        root.put("updatedAt", bundle.updatedAt)
        root.put("isFallback", bundle.isFallback)
        return root.toString()
    }

    fun deserializeBundleJson(raw: String): RatesBundle? {
        return try {
            val root = JSONObject(raw)
            val avgObj = root.optJSONObject("average") ?: return null
            val avgUsd = avgObj.optDouble("kztPerUsd", Double.NaN)
            val avgRub = avgObj.optDouble("kztPerRub", Double.NaN)
            if (!avgUsd.isFinite() || !avgRub.isFinite() || avgUsd <= 0.0 || avgRub <= 0.0) {
                return null
            }

            val arr = root.optJSONArray("sources") ?: return null
            if (arr.length() == 0) return null
            val entries = mutableListOf<RateSourceEntry>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: return null
                val feedId = FeedId.fromWireId(item.optString("id")) ?: return null
                val usd = item.optDouble("kztPerUsd", Double.NaN)
                val rub = item.optDouble("kztPerRub", Double.NaN)
                if (!usd.isFinite() || !rub.isFinite() || usd <= 0.0 || rub <= 0.0) {
                    return null
                }
                entries.add(
                    RateSourceEntry(
                        id = feedId,
                        kztPerUsd = usd,
                        kztPerRub = rub,
                        ok = item.optBoolean("ok", false),
                        updatedAt = item.optString("updatedAt", FALLBACK_TIMESTAMP)
                    )
                )
            }

            RatesBundle(
                average = RatePair(kztPerUsd = avgUsd, kztPerRub = avgRub),
                sources = entries,
                updatedAt = root.optString("updatedAt", FALLBACK_TIMESTAMP),
                isFallback = root.optBoolean("isFallback", false)
            )
        } catch (_: Exception) {
            null
        }
    }
}
