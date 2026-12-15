import { useCallback, useEffect, useMemo, useState } from 'react';
import { Moon, RefreshCw, SlidersHorizontal, Sun } from 'lucide-react';
import { CurrencyCard } from './components/CurrencyCard';
import { CustomRatesPanel } from './components/CustomRatesPanel';
import { QuickReferenceTable } from './components/QuickReferenceTable';
import { RateSourcesTable } from './components/RateSourcesTable';
import {
  convertFromCurrency,
  CurrencyCode,
  ExchangeRates,
  formatEditableValue,
  formatFormattedNumber,
  formatGroupedValue,
  getCrossRates,
  Language,
  parseNumericInput,
  sanitizeTypingInput,
} from './utils/currency';
import { COPY } from './utils/i18n';
import { fetchRatesBundle, loadCachedRatesBundle } from './utils/ratesApi';
import { buildFallbackBundle, type RatesBundle } from './utils/rateSources';

type ThemeMode = 'light' | 'dark';

const STORAGE_LANG_KEY = 'tenge_converter_lang';
const STORAGE_THEME_KEY = 'tenge_converter_theme';
const STORAGE_CUSTOM_RATES_KEY = 'tenge_converter_custom_rates';
const HERO_PRESETS = [1000, 10000, 50000, 100000, 500000] as const;

function loadInitialTheme(): ThemeMode {
  try {
    const saved = globalThis.localStorage?.getItem(STORAGE_THEME_KEY);
    if (saved === 'dark' || saved === 'light') return saved;
  } catch {
    // Ignore storage access failures
  }
  return 'light';
}

function loadInitialLanguage(): Language {
  try {
    const saved = globalThis.localStorage?.getItem(STORAGE_LANG_KEY);
    if (saved === 'en' || saved === 'ru') return saved;
  } catch {
    // Ignore storage access failures
  }
  return 'en';
}

function loadSavedCustomRates(): ExchangeRates | null {
  try {
    const raw = globalThis.localStorage?.getItem(STORAGE_CUSTOM_RATES_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as Partial<ExchangeRates>;
    if (
      typeof parsed.kztPerUsd === 'number' &&
      typeof parsed.kztPerRub === 'number' &&
      parsed.kztPerUsd > 0 &&
      parsed.kztPerRub > 0
    ) {
      return {
        kztPerUsd: parsed.kztPerUsd,
        kztPerRub: parsed.kztPerRub,
        source: 'custom',
        updatedAt: parsed.updatedAt ?? new Date().toISOString(),
      };
    }
  } catch {
    // Ignore malformed storage data
  }
  return null;
}

function toExchangeRates(
  bundle: RatesBundle,
  sourceId: 'average' | 'mid_market' | 'nbk' | 'cbr'
): ExchangeRates {
  if (bundle.isFallback && sourceId === 'average') {
    return {
      kztPerUsd: bundle.average.kztPerUsd,
      kztPerRub: bundle.average.kztPerRub,
      source: 'fallback',
      activeSourceCount: bundle.sources.length,
      updatedAt: bundle.updatedAt,
    };
  }

  if (sourceId === 'average') {
    const activeCount = bundle.sources.filter((s) => s.ok).length;
    return {
      kztPerUsd: bundle.average.kztPerUsd,
      kztPerRub: bundle.average.kztPerRub,
      source: 'average',
      activeSourceCount: activeCount > 0 ? activeCount : bundle.sources.length,
      updatedAt: bundle.updatedAt,
    };
  }

  const found = bundle.sources.find((s) => s.id === sourceId);
  if (found && (found.ok || bundle.isFallback)) {
    return {
      kztPerUsd: found.kztPerUsd,
      kztPerRub: found.kztPerRub,
      source: bundle.isFallback ? 'fallback' : found.id,
      updatedAt: found.updatedAt,
    };
  }

  return {
    kztPerUsd: bundle.average.kztPerUsd,
    kztPerRub: bundle.average.kztPerRub,
    source: bundle.isFallback ? 'fallback' : 'average',
    updatedAt: bundle.updatedAt,
  };
}

export default function App() {
  const [lang, setLang] = useState<Language>(loadInitialLanguage);
  const [theme, setTheme] = useState<ThemeMode>(loadInitialTheme);
  const [bundle, setBundle] = useState<RatesBundle>(
    () => loadCachedRatesBundle() ?? buildFallbackBundle()
  );
  const [selectedSource, setSelectedSource] = useState<'average' | 'mid_market' | 'nbk' | 'cbr'>(
    'average'
  );
  const [rates, setRates] = useState<ExchangeRates>(
    () =>
      loadSavedCustomRates() ??
      toExchangeRates(loadCachedRatesBundle() ?? buildFallbackBundle(), 'average')
  );
  const [sourceCurrency, setSourceCurrency] = useState<CurrencyCode>('KZT');
  const [focusedCurrency, setFocusedCurrency] = useState<CurrencyCode | null>(null);
  const [rawInput, setRawInput] = useState<string>('');
  const [isRefreshing, setIsRefreshing] = useState<boolean>(false);
  const [isEditingRates, setIsEditingRates] = useState<boolean>(false);

  const copy = COPY[lang];

  const refreshMarketRates = useCallback(
    async (
      applyToActive: boolean,
      force: boolean,
      targetSource: 'average' | 'mid_market' | 'nbk' | 'cbr'
    ) => {
      setIsRefreshing(true);
      const result = await fetchRatesBundle(force);
      setBundle(result.bundle);
      if (applyToActive) {
        setRates(toExchangeRates(result.bundle, targetSource));
      }
      setIsRefreshing(false);
    },
    []
  );

  useEffect(() => {
    const hasCustom = loadSavedCustomRates() !== null;
    void refreshMarketRates(!hasCustom, false, 'average');
  }, [refreshMarketRates]);

  useEffect(() => {
    try {
      globalThis.localStorage?.setItem(STORAGE_LANG_KEY, lang);
    } catch {
      // Ignore storage access failures
    }
  }, [lang]);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', theme === 'dark');
    try {
      globalThis.localStorage?.setItem(STORAGE_THEME_KEY, theme);
    } catch {
      // Ignore storage access failures
    }
  }, [theme]);

  const parsedAmount = useMemo(() => parseNumericInput(rawInput) ?? 0, [rawInput]);

  const converted = useMemo(
    () => convertFromCurrency(parsedAmount, sourceCurrency, rates),
    [parsedAmount, sourceCurrency, rates]
  );

  const cross = useMemo(() => getCrossRates(rates), [rates]);

  const getFieldValue = (currency: CurrencyCode): string => {
    if (sourceCurrency === currency) {
      return rawInput;
    }
    if (focusedCurrency === currency) {
      return formatEditableValue(converted[currency], currency);
    }
    return formatGroupedValue(converted[currency]);
  };

  const handleFieldFocus = (currency: CurrencyCode) => {
    setFocusedCurrency(currency);
  };

  const handleFieldBlur = () => {
    setFocusedCurrency(null);
  };

  const handleFieldChange = (currency: CurrencyCode, nextRaw: string) => {
    const sanitized = sanitizeTypingInput(nextRaw);
    if (sanitized === null) return;
    if (sourceCurrency !== currency) {
      setSourceCurrency(currency);
    }
    setRawInput(sanitized);
  };

  const handleSelectKztPreset = (amount: number) => {
    setSourceCurrency('KZT');
    setRawInput(String(amount));
  };

  const handleClear = () => {
    setSourceCurrency('KZT');
    setRawInput('');
  };

  const handleApplyCustomRates = (kztPerUsd: number, kztPerRub: number) => {
    const nextRates: ExchangeRates = {
      kztPerUsd,
      kztPerRub,
      source: 'custom',
      updatedAt: new Date().toISOString(),
    };
    setRates(nextRates);
    try {
      globalThis.localStorage?.setItem(STORAGE_CUSTOM_RATES_KEY, JSON.stringify(nextRates));
    } catch {
      // Ignore storage failures
    }
  };

  const handleResetToMarket = () => {
    try {
      globalThis.localStorage?.removeItem(STORAGE_CUSTOM_RATES_KEY);
    } catch {
      // Ignore storage failures
    }
    setSelectedSource('average');
    setRates(toExchangeRates(bundle, 'average'));
  };

  const handleSelectSource = (sourceId: 'average' | 'mid_market' | 'nbk' | 'cbr') => {
    if (rates.source === 'custom') {
      try {
        globalThis.localStorage?.removeItem(STORAGE_CUSTOM_RATES_KEY);
      } catch {
        // Ignore storage failures
      }
    }
    setSelectedSource(sourceId);
    setRates(toExchangeRates(bundle, sourceId));
  };

  const handleManualRefresh = () => {
    const target = rates.source === 'custom' ? 'average' : selectedSource;
    if (rates.source === 'custom') {
      try {
        globalThis.localStorage?.removeItem(STORAGE_CUSTOM_RATES_KEY);
      } catch {
        // Ignore storage failures
      }
      setSelectedSource('average');
    }
    void refreshMarketRates(true, true, target);
  };

  const formattedUpdatedTime = useMemo(() => {
    try {
      const date = new Date(rates.updatedAt);
      if (Number.isNaN(date.getTime())) return '';
      return date.toLocaleTimeString(lang === 'ru' ? 'ru-RU' : 'en-US', {
        hour: '2-digit',
        minute: '2-digit',
      });
    } catch {
      return '';
    }
  }, [rates.updatedAt, lang]);

  const activeKztNumeric = converted.KZT > 0 ? converted.KZT : null;

  return (
    <div className="min-h-screen bg-[#F8FAFC] dark:bg-black text-slate-900 dark:text-neutral-50 transition-colors duration-150">
      <main className="mx-auto max-w-3xl px-4 sm:px-6 py-7 sm:py-10 space-y-6">
        {/* Clean single-row header */}
        <header className="flex items-start justify-between gap-4 sm:gap-6">
          <div className="space-y-1.5 min-w-0">
            <h1 className="text-2xl sm:text-3xl font-semibold tracking-tight text-slate-900 dark:text-neutral-50 text-balance">
              {copy.title}
            </h1>
            <p className="text-sm sm:text-[15px] text-slate-500 dark:text-neutral-400 leading-relaxed max-w-xl">
              {copy.subtitle}
            </p>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            <div
              role="group"
              aria-label="Theme"
              className="inline-flex items-center gap-1 p-1 bg-slate-200/70 dark:bg-neutral-900 border border-transparent dark:border-neutral-800 rounded-xl shrink-0"
            >
              <button
                type="button"
                onClick={() => setTheme('light')}
                aria-label={copy.themeLight}
                aria-pressed={theme === 'light'}
                className={`inline-flex items-center justify-center min-h-9 w-9 rounded-lg transition-colors shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                  theme === 'light'
                    ? 'bg-white text-slate-900 shadow-xs'
                    : 'text-slate-600 dark:text-neutral-400 hover:text-slate-900 dark:hover:text-neutral-100'
                }`}
              >
                <Sun className="w-4 h-4" aria-hidden="true" />
              </button>
              <button
                type="button"
                onClick={() => setTheme('dark')}
                aria-label={copy.themeDark}
                aria-pressed={theme === 'dark'}
                className={`inline-flex items-center justify-center min-h-9 w-9 rounded-lg transition-colors shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                  theme === 'dark'
                    ? 'bg-neutral-800 text-neutral-50'
                    : 'text-slate-600 dark:text-neutral-400 hover:text-slate-900 dark:hover:text-neutral-100'
                }`}
              >
                <Moon className="w-4 h-4" aria-hidden="true" />
              </button>
            </div>

            <div
              role="group"
              aria-label="Language"
              className="inline-flex items-center gap-1 p-1 bg-slate-200/70 dark:bg-neutral-900 border border-transparent dark:border-neutral-800 rounded-xl shrink-0"
            >
              <button
                type="button"
                onClick={() => setLang('en')}
                aria-pressed={lang === 'en'}
                className={`min-h-9 px-3 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                  lang === 'en'
                    ? 'bg-white dark:bg-neutral-800 text-slate-900 dark:text-neutral-50 shadow-xs dark:shadow-none'
                    : 'text-slate-600 dark:text-neutral-400 hover:text-slate-900 dark:hover:text-neutral-100'
                }`}
              >
                EN
              </button>
              <button
                type="button"
                onClick={() => setLang('ru')}
                aria-pressed={lang === 'ru'}
                className={`min-h-9 px-3 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                  lang === 'ru'
                    ? 'bg-white dark:bg-neutral-800 text-slate-900 dark:text-neutral-50 shadow-xs dark:shadow-none'
                    : 'text-slate-600 dark:text-neutral-400 hover:text-slate-900 dark:hover:text-neutral-100'
                }`}
              >
                RU
              </button>
            </div>
          </div>
        </header>

        {/* Primary Converter Workspace */}
        <section aria-label={copy.title} className="space-y-4">
          {/* Primary KZT Input Card */}
          <CurrencyCard
            currency="KZT"
            name={copy.currencies.KZT.name}
            symbol={copy.currencies.KZT.symbol}
            inputLabel={copy.currencies.KZT.inputLabel}
            value={getFieldValue('KZT')}
            isActive={(focusedCurrency ?? sourceCurrency) === 'KZT'}
            isPrimary
            rateHint={`1 000 ₸ = $${formatFormattedNumber(cross.usdPer1000Kzt)} · ${formatFormattedNumber(
              cross.rubPer1000Kzt
            )} ₽`}
            copyLabel={copy.copy}
            copiedLabel={copy.copied}
            clearLabel={copy.clear}
            onFocus={() => handleFieldFocus('KZT')}
            onBlur={handleFieldBlur}
            onChange={(val) => handleFieldChange('KZT', val)}
            onClear={handleClear}
          />

          {/* Quick Amount Presets */}
          <div className="flex flex-wrap items-center gap-2">
            <span className="text-xs text-slate-500 dark:text-neutral-400 mr-1 whitespace-nowrap">
              {copy.quickAmounts}
            </span>
            {HERO_PRESETS.map((amount) => {
              const isSelected =
                activeKztNumeric !== null && Math.abs(activeKztNumeric - amount) < 0.01;
              return (
                <button
                  key={amount}
                  type="button"
                  onClick={() => handleSelectKztPreset(amount)}
                  className={`min-h-9 px-3 rounded-lg border text-xs font-mono tabular-nums transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                    isSelected
                      ? 'bg-slate-900 text-white border-slate-900 dark:bg-neutral-100 dark:text-black dark:border-neutral-100'
                      : 'bg-white dark:bg-[#0A0A0A] text-slate-700 dark:text-neutral-300 border-slate-200 dark:border-neutral-800 hover:border-slate-300 dark:hover:border-neutral-700 hover:bg-slate-50 dark:hover:bg-neutral-900'
                  }`}
                >
                  {formatFormattedNumber(amount, {
                    minimumFractionDigits: 0,
                    maximumFractionDigits: 0,
                  })}{' '}
                  ₸
                </button>
              );
            })}
          </div>

          {/* Simultaneous USD & RUB Output Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <CurrencyCard
              currency="USD"
              name={copy.currencies.USD.name}
              symbol={copy.currencies.USD.symbol}
              inputLabel={copy.currencies.USD.inputLabel}
              value={getFieldValue('USD')}
              isActive={(focusedCurrency ?? sourceCurrency) === 'USD'}
              rateHint={`1 USD = ${formatFormattedNumber(cross.kztPerUsd)} ₸ · ${formatFormattedNumber(
                cross.rubPerUsd
              )} ₽`}
              copyLabel={copy.copy}
              copiedLabel={copy.copied}
              onFocus={() => handleFieldFocus('USD')}
              onBlur={handleFieldBlur}
              onChange={(val) => handleFieldChange('USD', val)}
            />

            <CurrencyCard
              currency="RUB"
              name={copy.currencies.RUB.name}
              symbol={copy.currencies.RUB.symbol}
              inputLabel={copy.currencies.RUB.inputLabel}
              value={getFieldValue('RUB')}
              isActive={(focusedCurrency ?? sourceCurrency) === 'RUB'}
              rateHint={`1 RUB = ${formatFormattedNumber(cross.kztPerRub)} ₸ · 100 ₽ = ${formatFormattedNumber(
                cross.kztPerRub * 100
              )} ₸`}
              copyLabel={copy.copy}
              copiedLabel={copy.copied}
              onFocus={() => handleFieldFocus('RUB')}
              onBlur={handleFieldBlur}
              onChange={(val) => handleFieldChange('RUB', val)}
            />
          </div>

          {/* Rate Metadata & Controls Bar */}
          <div className="pt-1 flex flex-wrap items-center justify-between gap-3 text-xs text-slate-500 dark:text-neutral-400">
            <div className="flex flex-wrap items-center gap-x-2 gap-y-1 font-mono tabular-nums">
              <span className="font-sans font-medium text-slate-600 dark:text-neutral-300">
                {rates.source === 'average' && rates.activeSourceCount
                  ? copy.averageLabel(rates.activeSourceCount)
                  : copy.rateSource[rates.source]}
              </span>
              {formattedUpdatedTime &&
                rates.source !== 'fallback' &&
                rates.source !== 'custom' && (
                  <>
                    <span aria-hidden="true">·</span>
                    <span className="font-sans">{formattedUpdatedTime}</span>
                  </>
                )}
              <span aria-hidden="true">·</span>
              <span>1 USD = {formatFormattedNumber(cross.kztPerUsd)} ₸</span>
              <span aria-hidden="true">·</span>
              <span>1 RUB = {formatFormattedNumber(cross.kztPerRub)} ₸</span>
            </div>

            <div className="flex items-center gap-1.5 shrink-0">
              <button
                type="button"
                onClick={handleManualRefresh}
                disabled={isRefreshing}
                className="inline-flex items-center gap-1.5 min-h-9 px-3 rounded-lg text-xs font-medium text-slate-600 dark:text-neutral-300 hover:text-slate-900 dark:hover:text-neutral-50 hover:bg-slate-200/60 dark:hover:bg-neutral-900 transition-colors whitespace-nowrap shrink-0 disabled:opacity-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500"
              >
                <RefreshCw
                  className={`w-3.5 h-3.5 ${isRefreshing ? 'animate-spin' : ''}`}
                  aria-hidden="true"
                />
                <span>{isRefreshing ? copy.refreshing : copy.refreshRates}</span>
              </button>

              <button
                type="button"
                onClick={() => setIsEditingRates((prev) => !prev)}
                aria-expanded={isEditingRates}
                className={`inline-flex items-center gap-1.5 min-h-9 px-3 rounded-lg text-xs font-medium transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                  isEditingRates || rates.source === 'custom'
                    ? 'bg-slate-900 text-white hover:bg-slate-800 dark:bg-neutral-100 dark:text-black dark:hover:bg-neutral-200'
                    : 'text-slate-600 dark:text-neutral-300 hover:text-slate-900 dark:hover:text-neutral-50 hover:bg-slate-200/60 dark:hover:bg-neutral-900'
                }`}
              >
                <SlidersHorizontal className="w-3.5 h-3.5" aria-hidden="true" />
                <span>{isEditingRates ? copy.closeRates : copy.editRates}</span>
              </button>
            </div>
          </div>

          {isEditingRates && (
            <CustomRatesPanel
              rates={rates}
              copy={copy}
              onApplyCustomRates={handleApplyCustomRates}
              onResetToMarket={handleResetToMarket}
            />
          )}
        </section>

        {/* Rate Sources Breakdown & Selector */}
        <RateSourcesTable
          bundle={bundle}
          selectedSource={rates.source === 'custom' ? 'custom' : selectedSource}
          copy={copy}
          onSelectSource={handleSelectSource}
        />

        {/* Quick Reference Conversions */}
        <QuickReferenceTable
          rates={rates}
          copy={copy}
          activeKzt={activeKztNumeric}
          onSelectAmount={handleSelectKztPreset}
        />

        <footer className="pt-2 border-t border-slate-200/70 dark:border-neutral-900 flex flex-wrap items-center justify-between gap-2 text-xs text-slate-400 dark:text-neutral-500">
          <span>{copy.simultaneousNote}</span>
          {rates.source === 'fallback' && <span>{copy.offlineFallbackNotice}</span>}
        </footer>
      </main>
    </div>
  );
}
