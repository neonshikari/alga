package com.tengeconverter.app.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class RatesFetchResult(
    val ok: Boolean,
    val bundle: RatesBundle
)

class RatesRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadInitialLanguage(): Language {
        val code = prefs.getString(KEY_LANG, null)
        return if (code == Language.RU.code) Language.RU else Language.EN
    }

    fun saveLanguage(lang: Language) {
        prefs.edit().putString(KEY_LANG, lang.code).apply()
    }

    fun loadInitialTheme(): ThemeMode {
        val key = prefs.getString(KEY_THEME, null)
        return if (key == ThemeMode.DARK.key) ThemeMode.DARK else ThemeMode.LIGHT
    }

    fun saveTheme(theme: ThemeMode) {
        prefs.edit().putString(KEY_THEME, theme.key).apply()
    }

    fun loadSavedCustomRates(): ExchangeRates? {
        val raw = prefs.getString(KEY_CUSTOM_RATES, null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val usd = obj.optDouble("kztPerUsd", Double.NaN)
            val rub = obj.optDouble("kztPerRub", Double.NaN)
            if (usd.isFinite() && rub.isFinite() && usd > 0.0 && rub > 0.0) {
                ExchangeRates(
                    kztPerUsd = usd,
                    kztPerRub = rub,
                    source = RateSourceType.CUSTOM,
                    updatedAt = obj.optString("updatedAt", currentIsoUtc())
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun saveCustomRates(rates: ExchangeRates) {
        val obj = JSONObject().apply {
            put("kztPerUsd", rates.kztPerUsd)
            put("kztPerRub", rates.kztPerRub)
            put("updatedAt", rates.updatedAt)
        }
        prefs.edit().putString(KEY_CUSTOM_RATES, obj.toString()).apply()
    }

    fun clearCustomRates() {
        prefs.edit().remove(KEY_CUSTOM_RATES).apply()
    }

    fun loadCachedRatesBundle(): RatesBundle? {
        val raw = prefs.getString(KEY_CACHED_BUNDLE, null) ?: return null
        return RateSources.deserializeBundleJson(raw)
    }

    private fun saveCachedRatesBundle(bundle: RatesBundle) {
        if (bundle.isFallback) return
        prefs.edit().putString(KEY_CACHED_BUNDLE, RateSources.serializeBundleJson(bundle)).apply()
    }

    private fun hasNetworkConnection(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchRatesBundle(): RatesFetchResult = withContext(Dispatchers.IO) {
        if (!hasNetworkConnection()) {
            val cached = loadCachedRatesBundle()
            return@withContext RatesFetchResult(
                ok = false,
                bundle = cached ?: RateSources.buildFallbackBundle()
            )
        }

        val nowIso = currentIsoUtc()
        val (erPair, nbkPair, cbrPair) = coroutineScope {
            val erDeferred = async {
                fetchText("https://open.er-api.com/v6/latest/KZT")?.let { RateSources.parseErApiJson(it) }
            }
            val nbkDeferred = async {
                fetchText("https://nationalbank.kz/rss/rates_all.xml")?.let { RateSources.parseNbkXml(it) }
            }
            val cbrDeferred = async {
                fetchText("https://www.cbr-xml-daily.ru/daily_json.js")?.let { RateSources.parseCbrJson(it) }
            }
            Triple(erDeferred.await(), nbkDeferred.await(), cbrDeferred.await())
        }

        fun toEntry(id: FeedId, pair: RatePair?): RateSourceEntry {
            val fallback = RateSources.DEFAULT_SOURCES.first { it.id == id }
            return if (pair != null) {
                RateSourceEntry(
                    id = id,
                    kztPerUsd = pair.kztPerUsd,
                    kztPerRub = pair.kztPerRub,
                    ok = true,
                    updatedAt = nowIso
                )
            } else {
                fallback.copy(ok = false, updatedAt = nowIso)
            }
        }

        val sources = listOf(
            toEntry(FeedId.MID_MARKET, erPair),
            toEntry(FeedId.NBK, nbkPair),
            toEntry(FeedId.CBR, cbrPair)
        )

        val avgResult = RateSources.computeAverageRate(sources)
        if (avgResult == null) {
            val cached = loadCachedRatesBundle()
            return@withContext RatesFetchResult(
                ok = false,
                bundle = cached ?: RateSources.buildFallbackBundle()
            )
        }

        val liveBundle = RatesBundle(
            average = avgResult.first,
            sources = sources,
            updatedAt = nowIso,
            isFallback = false
        )
        saveCachedRatesBundle(liveBundle)
        RatesFetchResult(ok = true, bundle = liveBundle)
    }

    private fun fetchText(urlString: String, timeoutMs: Int = 5000): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                requestMethod = "GET"
                setRequestProperty("User-Agent", "TengeConverter/1.0")
            }
            if (conn.responseCode !in 200..299) {
                null
            } else {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        private const val PREFS_NAME = "tenge_converter_prefs"
        private const val KEY_LANG = "tenge_converter_lang"
        private const val KEY_THEME = "tenge_converter_theme"
        private const val KEY_CUSTOM_RATES = "tenge_converter_custom_rates"
        private const val KEY_CACHED_BUNDLE = "tenge_converter_cached_bundle"

        fun currentIsoUtc(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date())
        }
    }
}
