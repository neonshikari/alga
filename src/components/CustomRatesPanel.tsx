import { useEffect, useState } from 'react';
import { RotateCcw } from 'lucide-react';
import { ExchangeRates, parseNumericInput, sanitizeTypingInput } from '../utils/currency';
import { CopyDictionary } from '../utils/i18n';

interface CustomRatesPanelProps {
  rates: ExchangeRates;
  copy: CopyDictionary;
  onApplyCustomRates: (kztPerUsd: number, kztPerRub: number) => void;
  onResetToMarket: () => void;
}

export function CustomRatesPanel({
  rates,
  copy,
  onApplyCustomRates,
  onResetToMarket,
}: CustomRatesPanelProps) {
  const [usdInput, setUsdInput] = useState(String(rates.kztPerUsd));
  const [rubInput, setRubInput] = useState(String(rates.kztPerRub));
  const [error, setError] = useState(false);

  useEffect(() => {
    setUsdInput(String(rates.kztPerUsd));
    setRubInput(String(rates.kztPerRub));
    setError(false);
  }, [rates.kztPerUsd, rates.kztPerRub]);

  const handleUsdChange = (raw: string) => {
    const sanitized = sanitizeTypingInput(raw);
    if (sanitized === null) return;
    setUsdInput(sanitized);

    const parsedUsd = parseNumericInput(sanitized);
    const parsedRub = parseNumericInput(rubInput);
    if (parsedUsd && parsedUsd > 0 && parsedRub && parsedRub > 0) {
      setError(false);
      onApplyCustomRates(parsedUsd, parsedRub);
    } else {
      setError(true);
    }
  };

  const handleRubChange = (raw: string) => {
    const sanitized = sanitizeTypingInput(raw);
    if (sanitized === null) return;
    setRubInput(sanitized);

    const parsedUsd = parseNumericInput(usdInput);
    const parsedRub = parseNumericInput(sanitized);
    if (parsedUsd && parsedUsd > 0 && parsedRub && parsedRub > 0) {
      setError(false);
      onApplyCustomRates(parsedUsd, parsedRub);
    } else {
      setError(true);
    }
  };

  return (
    <section
      aria-label={copy.customRatesTitle}
      className="rounded-2xl bg-white dark:bg-[#0A0A0A] border border-slate-200/90 dark:border-neutral-800/90 p-5 shadow-[0_1px_2px_rgba(15,23,42,0.03)] dark:shadow-none"
    >
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
        <h2 className="text-sm font-semibold text-slate-900 dark:text-neutral-50">
          {copy.customRatesTitle}
        </h2>
        {rates.source === 'custom' && (
          <button
            type="button"
            onClick={onResetToMarket}
            className="inline-flex items-center gap-1.5 min-h-9 px-3 rounded-lg text-xs font-medium text-slate-600 dark:text-neutral-300 hover:text-slate-900 dark:hover:text-neutral-50 hover:bg-slate-100 dark:hover:bg-neutral-900 transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500"
          >
            <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
            <span>{copy.resetRates}</span>
          </button>
        )}
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label
            htmlFor="custom-rate-usd"
            className="block text-xs font-medium text-slate-600 dark:text-neutral-400 mb-1.5"
          >
            {copy.customUsdLabel}
          </label>
          <input
            id="custom-rate-usd"
            type="text"
            inputMode="decimal"
            value={usdInput}
            onChange={(e) => handleUsdChange(e.target.value)}
            className="w-full h-10 px-3 rounded-lg border border-slate-200 dark:border-neutral-800 bg-slate-50/50 dark:bg-black text-sm font-mono font-medium text-slate-900 dark:text-neutral-50 tabular-nums focus:bg-white dark:focus:bg-neutral-950 focus:border-blue-600 dark:focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-600/15 dark:focus:ring-blue-500/20"
          />
        </div>

        <div>
          <label
            htmlFor="custom-rate-rub"
            className="block text-xs font-medium text-slate-600 dark:text-neutral-400 mb-1.5"
          >
            {copy.customRubLabel}
          </label>
          <input
            id="custom-rate-rub"
            type="text"
            inputMode="decimal"
            value={rubInput}
            onChange={(e) => handleRubChange(e.target.value)}
            className="w-full h-10 px-3 rounded-lg border border-slate-200 dark:border-neutral-800 bg-slate-50/50 dark:bg-black text-sm font-mono font-medium text-slate-900 dark:text-neutral-50 tabular-nums focus:bg-white dark:focus:bg-neutral-950 focus:border-blue-600 dark:focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-600/15 dark:focus:ring-blue-500/20"
          />
        </div>
      </div>

      {error && (
        <p role="alert" className="mt-3 text-xs text-rose-600 dark:text-rose-400">
          {copy.customRateInvalid}
        </p>
      )}
    </section>
  );
}
