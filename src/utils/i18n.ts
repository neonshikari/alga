import { CurrencyCode, Language, RateSourceType } from './currency';

export interface CopyDictionary {
  title: string;
  subtitle: string;
  currencies: Record<
    CurrencyCode,
    {
      name: string;
      short: string;
      symbol: string;
      inputLabel: string;
    }
  >;
  quickAmounts: string;
  clear: string;
  copy: string;
  copied: string;
  rateSource: Record<RateSourceType, string>;
  averageLabel: (count: number) => string;
  sourcesTitle: string;
  sourcesSubtitle: string;
  sourceColumnHeader: string;
  sourceNames: {
    average: string;
    mid_market: string;
    nbk: string;
    cbr: string;
  };
  sourceHints: {
    average: (count: number) => string;
    mid_market: string;
    nbk: string;
    cbr: string;
  };
  sourceUnavailable: string;
  refreshRates: string;
  refreshing: string;
  editRates: string;
  closeRates: string;
  resetRates: string;
  customRatesTitle: string;
  customUsdLabel: string;
  customRubLabel: string;
  customRateInvalid: string;
  referenceTitle: string;
  referenceSubtitle: string;
  simultaneousNote: string;
  updatedLabel: string;
  offlineFallbackNotice: string;
  themeLight: string;
  themeDark: string;
  installApp: string;
  installIosTitle: string;
  installIosStep1: string;
  installIosStep2: string;
  installIosClose: string;
  offlineNotice: string;
}

export const COPY: Record<Language, CopyDictionary> = {
  en: {
    title: 'Tenge Converter',
    subtitle: 'Convert Kazakhstani Tenge into US Dollars and Russian Rubles simultaneously.',
    currencies: {
      KZT: {
        name: 'Kazakhstani Tenge',
        short: 'Tenge',
        symbol: '₸',
        inputLabel: 'Amount in Kazakhstani Tenge (KZT)',
      },
      USD: {
        name: 'US Dollar',
        short: 'Dollar',
        symbol: '$',
        inputLabel: 'Amount in US Dollars (USD)',
      },
      RUB: {
        name: 'Russian Ruble',
        short: 'Ruble',
        symbol: '₽',
        inputLabel: 'Amount in Russian Rubles (RUB)',
      },
    },
    quickAmounts: 'Quick amounts',
    clear: 'Clear',
    copy: 'Copy',
    copied: 'Copied',
    rateSource: {
      average: '3-source average',
      mid_market: 'Global mid-market',
      nbk: 'National Bank of Kazakhstan',
      cbr: 'Central Bank of Russia',
      fallback: 'Reference rate',
      custom: 'Custom rate',
    },
    averageLabel: (count: number) =>
      count === 1 ? 'Average (1 source)' : `Average (${count} sources)`,
    sourcesTitle: 'Rate sources',
    sourcesSubtitle: 'Click any row to switch the active rate',
    sourceColumnHeader: 'Source',
    sourceNames: {
      average: 'Combined average',
      mid_market: 'Global mid-market',
      nbk: 'National Bank of Kazakhstan',
      cbr: 'Central Bank of Russia',
    },
    sourceHints: {
      average: (count: number) => `Mean of ${count} sources`,
      mid_market: 'ExchangeRate-API',
      nbk: 'NBK official rate',
      cbr: 'CBR official cross rate',
    },
    sourceUnavailable: 'Unavailable',
    refreshRates: 'Refresh',
    refreshing: 'Updating…',
    editRates: 'Custom rates',
    closeRates: 'Done',
    resetRates: 'Reset to average',
    customRatesTitle: 'Set custom exchange rates',
    customUsdLabel: '1 USD in KZT (₸)',
    customRubLabel: '1 RUB in KZT (₸)',
    customRateInvalid: 'Enter positive numbers for both rates.',
    referenceTitle: 'Common amounts',
    referenceSubtitle: 'Click any row to load into the converter',
    simultaneousNote: 'Simultaneous output · Edit any currency to recalculate',
    updatedLabel: 'Updated',
    offlineFallbackNotice: 'Using built-in reference rates',
    themeLight: 'Light theme',
    themeDark: 'Dark OLED theme',
    installApp: 'Install',
    installIosTitle: 'Install on iPhone / iPad',
    installIosStep1: 'Tap the Share button in Safari.',
    installIosStep2: 'Scroll down and tap Add to Home Screen.',
    installIosClose: 'Close',
    offlineNotice: 'Offline — using saved exchange rates',
  },
  ru: {
    title: 'Конвертер тенге',
    subtitle: 'Одновременный перевод тенге в доллары США и российские рубли.',
    currencies: {
      KZT: {
        name: 'Казахстанский тенге',
        short: 'Тенге',
        symbol: '₸',
        inputLabel: 'Сумма в казахстанских тенге (KZT)',
      },
      USD: {
        name: 'Доллар США',
        short: 'Доллар',
        symbol: '$',
        inputLabel: 'Сумма в долларах США (USD)',
      },
      RUB: {
        name: 'Российский рубль',
        short: 'Рубль',
        symbol: '₽',
        inputLabel: 'Сумма в российских рублях (RUB)',
      },
    },
    quickAmounts: 'Быстрый выбор',
    clear: 'Очистить',
    copy: 'Копировать',
    copied: 'Скопировано',
    rateSource: {
      average: 'Средний курс (3 источника)',
      mid_market: 'Мировой межбанк',
      nbk: 'Нацбанк Казахстана',
      cbr: 'Центробанк России',
      fallback: 'Базовый курс',
      custom: 'Свой курс',
    },
    averageLabel: (count: number) => `Средний курс (${count} источн.)`,
    sourcesTitle: 'Источники курсов',
    sourcesSubtitle: 'Нажмите на строку, чтобы выбрать активный курс',
    sourceColumnHeader: 'Источник',
    sourceNames: {
      average: 'Средний курс',
      mid_market: 'Мировой межбанк',
      nbk: 'Нацбанк Казахстана',
      cbr: 'Центробанк России',
    },
    sourceHints: {
      average: (count: number) => `Среднее по ${count} источникам`,
      mid_market: 'ExchangeRate-API',
      nbk: 'Официальный курс НБ РК',
      cbr: 'Официальный кросс-курс ЦБ РФ',
    },
    sourceUnavailable: 'Недоступен',
    refreshRates: 'Обновить',
    refreshing: 'Обновление…',
    editRates: 'Свой курс',
    closeRates: 'Готово',
    resetRates: 'Сбросить к среднему',
    customRatesTitle: 'Задать свой курс обмена',
    customUsdLabel: '1 USD в тенге (₸)',
    customRubLabel: '1 RUB в тенге (₸)',
    customRateInvalid: 'Введите положительные числа для обоих курсов.',
    referenceTitle: 'Популярные суммы',
    referenceSubtitle: 'Нажмите на строку, чтобы подставить сумму',
    simultaneousNote: 'Одновременный расчёт · Измените любую валюту для пересчёта',
    updatedLabel: 'Обновлено',
    offlineFallbackNotice: 'Используется встроенный базовый курс',
    themeLight: 'Светлая тема',
    themeDark: 'Тёмная OLED-тема',
    installApp: 'Установить',
    installIosTitle: 'Установка на iPhone / iPad',
    installIosStep1: 'Нажмите кнопку «Поделиться» в Safari.',
    installIosStep2: 'Прокрутите вниз и выберите «На экран «Домой»».',
    installIosClose: 'Закрыть',
    offlineNotice: 'Офлайн — используются сохранённые курсы',
  },
};
