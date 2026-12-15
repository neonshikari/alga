package com.tengeconverter.app

import com.tengeconverter.app.data.CurrencyCode
import com.tengeconverter.app.data.CurrencyMath
import com.tengeconverter.app.data.ExchangeRates
import com.tengeconverter.app.data.FeedId
import com.tengeconverter.app.data.RateSourceEntry
import com.tengeconverter.app.data.RateSourceType
import com.tengeconverter.app.data.RateSources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyAndRatesTest {

    private val sampleRates = ExchangeRates(
        kztPerUsd = 500.0,
        kztPerRub = 5.0,
        source = RateSourceType.AVERAGE,
        updatedAt = "2026-12-14T18:00:00Z"
    )

    @Test
    fun convertsSimultaneouslyFromKztUsdAndRub() {
        val fromKzt = CurrencyMath.convertFromCurrency(10000.0, CurrencyCode.KZT, sampleRates)
        assertEquals(10000.0, fromKzt.getValue(CurrencyCode.KZT), 0.001)
        assertEquals(20.0, fromKzt.getValue(CurrencyCode.USD), 0.001)
        assertEquals(2000.0, fromKzt.getValue(CurrencyCode.RUB), 0.001)

        val fromUsd = CurrencyMath.convertFromCurrency(50.0, CurrencyCode.USD, sampleRates)
        assertEquals(25000.0, fromUsd.getValue(CurrencyCode.KZT), 0.001)
        assertEquals(5000.0, fromUsd.getValue(CurrencyCode.RUB), 0.001)

        val fromRub = CurrencyMath.convertFromCurrency(1000.0, CurrencyCode.RUB, sampleRates)
        assertEquals(5000.0, fromRub.getValue(CurrencyCode.KZT), 0.001)
        assertEquals(10.0, fromRub.getValue(CurrencyCode.USD), 0.001)
    }

    @Test
    fun parsesAndFormatsInputsCleanly() {
        assertEquals(10000.0, CurrencyMath.parseNumericInput("10 000")!!, 0.001)
        assertEquals(1250.5, CurrencyMath.parseNumericInput("1250,50")!!, 0.001)
        assertNull(CurrencyMath.parseNumericInput(""))
        assertNull(CurrencyMath.parseNumericInput("."))

        assertEquals("100.", CurrencyMath.sanitizeTypingInput("100,"))
        assertEquals("12.3456", CurrencyMath.sanitizeTypingInput("12.345678"))
        assertNull(CurrencyMath.sanitizeTypingInput("abc"))

        assertEquals("", CurrencyMath.formatGroupedValue(0.0))
        assertEquals("20", CurrencyMath.formatGroupedValue(20.0))
        assertEquals("1 769.57", CurrencyMath.formatGroupedValue(1769.57))
    }

    @Test
    fun parsesErApiNbkAndCbrFeeds() {
        val er = RateSources.parseErApiJson("""{"rates":{"USD":0.002,"RUB":0.2}}""")
        assertNotNull(er)
        assertEquals(500.0, er!!.kztPerUsd, 0.001)
        assertEquals(5.0, er.kztPerRub, 0.001)

        val nbkXml = """
            <rss><channel>
              <item><title>USD</title><description>470.41</description><quant>1</quant></item>
              <item><title>RUB</title><description>56.60</description><quant>10</quant></item>
            </channel></rss>
        """.trimIndent()
        val nbk = RateSources.parseNbkXml(nbkXml)
        assertNotNull(nbk)
        assertEquals(470.41, nbk!!.kztPerUsd, 0.001)
        assertEquals(5.66, nbk.kztPerRub, 0.001)

        val cbr = RateSources.parseCbrJson("""{"Valute":{"USD":{"Nominal":1,"Value":80},"KZT":{"Nominal":100,"Value":20}}}""")
        assertNotNull(cbr)
        assertEquals(400.0, cbr!!.kztPerUsd, 0.001)
        assertEquals(5.0, cbr.kztPerRub, 0.001)
    }

    @Test
    fun serializesAndDeserializesOfflineCachedBundle() {
        val bundle = RateSources.buildFallbackBundle().copy(
            sources = listOf(
                RateSourceEntry(FeedId.MID_MARKET, 471.0, 5.65, true, "2026-12-15T00:00:00Z"),
                RateSourceEntry(FeedId.NBK, 470.0, 5.66, true, "2026-12-15T00:00:00Z"),
                RateSourceEntry(FeedId.CBR, 469.0, 5.62, true, "2026-12-15T00:00:00Z")
            ),
            isFallback = false
        )
        val json = RateSources.serializeBundleJson(bundle)
        val restored = RateSources.deserializeBundleJson(json)
        assertNotNull(restored)
        assertEquals(bundle, restored)
    }
}
