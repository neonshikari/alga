package com.tengeconverter.app.data

data class CurrencyLabels(
    val name: String,
    val short: String,
    val symbol: String,
    val inputLabel: String
)

data class CopyDictionary(
    val title: String,
    val subtitle: String,
    val currencies: Map<CurrencyCode, CurrencyLabels>,
    val quickAmounts: String,
    val clear: String,
    val copy: String,
    val copied: String,
    val rateSource: Map<RateSourceType, String>,
    val averageLabel: (Int) -> String,
    val sourcesTitle: String,
    val sourcesSubtitle: String,
    val sourceColumnHeader: String,
    val sourceNames: Map<FeedId, String>,
    val averageSourceName: String,
    val sourceHints: Map<FeedId, String>,
    val averageSourceHint: (Int) -> String,
    val sourceUnavailable: String,
    val refreshRates: String,
    val refreshing: String,
    val editRates: String,
    val closeRates: String,
    val resetRates: String,
    val customRatesTitle: String,
    val customUsdLabel: String,
    val customRubLabel: String,
    val customRateInvalid: String,
    val referenceTitle: String,
    val referenceSubtitle: String,
    val simultaneousNote: String,
    val offlineFallbackNotice: String,
    val themeLight: String,
    val themeDark: String
)

object Strings {
    private val en = CopyDictionary(
        title = "Tenge Converter",
        subtitle = "Convert Kazakhstani Tenge into US Dollars and Russian Rubles simultaneously.",
        currencies = mapOf(
            CurrencyCode.KZT to CurrencyLabels(
                name = "Kazakhstani Tenge",
                short = "Tenge",
                symbol = "₸",
                inputLabel = "Amount in Kazakhstani Tenge (KZT)"
            ),
            CurrencyCode.USD to CurrencyLabels(
                name = "US Dollar",
                short = "Dollar",
                symbol = "$",
                inputLabel = "Amount in US Dollars (USD)"
            ),
            CurrencyCode.RUB to CurrencyLabels(
                name = "Russian Ruble",
                short = "Ruble",
                symbol = "₽",
                inputLabel = "Amount in Russian Rubles (RUB)"
            )
        ),
        quickAmounts = "Quick amounts",
        clear = "Clear",
        copy = "Copy",
        copied = "Copied",
        rateSource = mapOf(
            RateSourceType.AVERAGE to "3-source average",
            RateSourceType.MID_MARKET to "Global mid-market",
            RateSourceType.NBK to "National Bank of Kazakhstan",
            RateSourceType.CBR to "Central Bank of Russia",
            RateSourceType.FALLBACK to "Reference rate",
            RateSourceType.CUSTOM to "Custom rate"
        ),
        averageLabel = { count -> if (count == 1) "Average (1 source)" else "Average ($count sources)" },
        sourcesTitle = "Rate sources",
        sourcesSubtitle = "Tap any row to switch the active rate",
        sourceColumnHeader = "Source",
        sourceNames = mapOf(
            FeedId.MID_MARKET to "Global mid-market",
            FeedId.NBK to "National Bank of Kazakhstan",
            FeedId.CBR to "Central Bank of Russia"
        ),
        averageSourceName = "Combined average",
        sourceHints = mapOf(
            FeedId.MID_MARKET to "ExchangeRate-API",
            FeedId.NBK to "NBK official rate",
            FeedId.CBR to "CBR official cross rate"
        ),
        averageSourceHint = { count -> "Mean of $count sources" },
        sourceUnavailable = "Unavailable",
        refreshRates = "Refresh",
        refreshing = "Updating…",
        editRates = "Custom rates",
        closeRates = "Done",
        resetRates = "Reset to average",
        customRatesTitle = "Set custom exchange rates",
        customUsdLabel = "1 USD in KZT (₸)",
        customRubLabel = "1 RUB in KZT (₸)",
        customRateInvalid = "Enter positive numbers for both rates.",
        referenceTitle = "Common amounts",
        referenceSubtitle = "Tap any row to load into the converter",
        simultaneousNote = "Simultaneous output · Edit any currency to recalculate",
        offlineFallbackNotice = "Using built-in reference rates",
        themeLight = "Light theme",
        themeDark = "Dark OLED theme"
    )

    private val ru = CopyDictionary(
        title = "Конвертер тенге",
        subtitle = "Одновременный перевод тенге в доллары США и российские рубли.",
        currencies = mapOf(
            CurrencyCode.KZT to CurrencyLabels(
                name = "Казахстанский тенге",
                short = "Тенге",
                symbol = "₸",
                inputLabel = "Сумма в казахстанских тенге (KZT)"
            ),
            CurrencyCode.USD to CurrencyLabels(
                name = "Доллар США",
                short = "Доллар",
                symbol = "$",
                inputLabel = "Сумма в долларах США (USD)"
            ),
            CurrencyCode.RUB to CurrencyLabels(
                name = "Российский рубль",
                short = "Рубль",
                symbol = "₽",
                inputLabel = "Сумма в российских рублях (RUB)"
            )
        ),
        quickAmounts = "Быстрый выбор",
        clear = "Очистить",
        copy = "Копировать",
        copied = "Скопировано",
        rateSource = mapOf(
            RateSourceType.AVERAGE to "Средний курс (3 источника)",
            RateSourceType.MID_MARKET to "Мировой межбанк",
            RateSourceType.NBK to "Нацбанк Казахстана",
            RateSourceType.CBR to "Центробанк России",
            RateSourceType.FALLBACK to "Базовый курс",
            RateSourceType.CUSTOM to "Свой курс"
        ),
        averageLabel = { count -> "Средний курс ($count источн.)" },
        sourcesTitle = "Источники курсов",
        sourcesSubtitle = "Нажмите на строку, чтобы выбрать активный курс",
        sourceColumnHeader = "Источник",
        sourceNames = mapOf(
            FeedId.MID_MARKET to "Мировой межбанк",
            FeedId.NBK to "Нацбанк Казахстана",
            FeedId.CBR to "Центробанк России"
        ),
        averageSourceName = "Средний курс",
        sourceHints = mapOf(
            FeedId.MID_MARKET to "ExchangeRate-API",
            FeedId.NBK to "Официальный курс НБ РК",
            FeedId.CBR to "Официальный кросс-курс ЦБ РФ"
        ),
        averageSourceHint = { count -> "Среднее по $count источникам" },
        sourceUnavailable = "Недоступен",
        refreshRates = "Обновить",
        refreshing = "Обновление…",
        editRates = "Свой курс",
        closeRates = "Готово",
        resetRates = "Сбросить к среднему",
        customRatesTitle = "Задать свой курс обмена",
        customUsdLabel = "1 USD в тенге (₸)",
        customRubLabel = "1 RUB в тенге (₸)",
        customRateInvalid = "Введите положительные числа для обоих курсов.",
        referenceTitle = "Популярные суммы",
        referenceSubtitle = "Нажмите на строку, чтобы подставить сумму",
        simultaneousNote = "Одновременный расчёт · Измените любую валюту для пересчёта",
        offlineFallbackNotice = "Используется встроенный базовый курс",
        themeLight = "Светлая тема",
        themeDark = "Тёмная OLED-тема"
    )

    fun forLanguage(lang: Language): CopyDictionary = if (lang == Language.RU) ru else en
}
