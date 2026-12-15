import { useState } from 'react';
import { Check, Copy, X } from 'lucide-react';
import { CurrencyCode } from '../utils/currency';

interface CurrencyCardProps {
  currency: CurrencyCode;
  name: string;
  symbol: string;
  inputLabel: string;
  value: string;
  isActive: boolean;
  isPrimary?: boolean;
  rateHint: string;
  copyLabel: string;
  copiedLabel: string;
  clearLabel?: string;
  onChange: (nextRaw: string) => void;
  onFocus: () => void;
  onBlur?: () => void;
  onClear?: () => void;
}

export function CurrencyCard({
  currency,
  name,
  symbol,
  inputLabel,
  value,
  isActive,
  isPrimary = false,
  rateHint,
  copyLabel,
  copiedLabel,
  clearLabel,
  onChange,
  onFocus,
  onBlur,
  onClear,
}: CurrencyCardProps) {
  const [copied, setCopied] = useState(false);
  const inputId = `currency-input-${currency.toLowerCase()}`;

  const handleCopy = async () => {
    const toCopy = value.trim();
    if (!toCopy) {
      return;
    }
    try {
      await navigator.clipboard.writeText(toCopy);
      setCopied(true);
      globalThis.setTimeout(() => setCopied(false), 1600);
    } catch {
      // Clipboard API may be unavailable in restricted contexts; ignore silently
    }
  };

  return (
    <div
      className={`group rounded-2xl bg-white dark:bg-[#0A0A0A] border transition-all duration-150 ${
        isActive
          ? 'border-blue-600 dark:border-blue-500 ring-4 ring-blue-600/8 dark:ring-blue-500/20 shadow-xs dark:shadow-none'
          : 'border-slate-200/90 dark:border-neutral-800/90 hover:border-slate-300 dark:hover:border-neutral-700 shadow-[0_1px_2px_rgba(15,23,42,0.03)] dark:shadow-none'
      } ${isPrimary ? 'p-5 sm:p-6' : 'p-4 sm:p-5'}`}
    >
      <div className="flex items-center justify-between gap-3 mb-2.5">
        <div className="flex items-baseline gap-2 min-w-0">
          <span className="text-sm font-semibold tracking-tight text-slate-900 dark:text-neutral-50 whitespace-nowrap shrink-0">
            {currency}
          </span>
          <span className="text-slate-300 dark:text-neutral-700 select-none" aria-hidden="true">
            ·
          </span>
          <span className="text-sm text-slate-500 dark:text-neutral-400 truncate">{name}</span>
        </div>

        <button
          type="button"
          onClick={handleCopy}
          disabled={!value}
          aria-label={`${copyLabel} ${currency}`}
          className={`inline-flex items-center gap-1.5 min-h-9 px-2.5 rounded-lg text-xs font-medium transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 disabled:opacity-35 disabled:pointer-events-none ${
            copied
              ? 'text-emerald-700 bg-emerald-50 dark:text-emerald-300 dark:bg-emerald-950/60'
              : 'text-slate-500 dark:text-neutral-400 hover:text-slate-900 dark:hover:text-neutral-100 hover:bg-slate-100 dark:hover:bg-neutral-900'
          }`}
        >
          {copied ? (
            <Check className="w-3.5 h-3.5" aria-hidden="true" />
          ) : (
            <Copy className="w-3.5 h-3.5" aria-hidden="true" />
          )}
          <span>{copied ? copiedLabel : copyLabel}</span>
        </button>
      </div>

      <div className="flex items-center gap-3">
        <span
          className={`font-medium text-slate-400 dark:text-neutral-600 select-none shrink-0 ${
            isPrimary ? 'text-2xl sm:text-3xl' : 'text-xl sm:text-2xl'
          }`}
          aria-hidden="true"
        >
          {symbol}
        </span>
        <label htmlFor={inputId} className="sr-only">
          {inputLabel}
        </label>
        <input
          id={inputId}
          type="text"
          inputMode="decimal"
          autoComplete="off"
          spellCheck={false}
          value={value}
          onFocus={onFocus}
          onBlur={onBlur}
          onChange={(e) => onChange(e.target.value)}
          className={`w-full min-w-0 bg-transparent text-slate-900 dark:text-neutral-50 placeholder:text-slate-300 dark:placeholder:text-neutral-700 font-semibold tracking-tight tabular-nums focus:outline-none ${
            isPrimary ? 'text-3xl sm:text-4xl' : 'text-2xl sm:text-3xl'
          }`}
        />
        {isPrimary && value !== '' && onClear && clearLabel && (
          <button
            type="button"
            onClick={onClear}
            aria-label={`${clearLabel} ${currency}`}
            title={clearLabel}
            className="inline-flex items-center justify-center w-9 h-9 rounded-lg text-slate-400 dark:text-neutral-500 hover:text-slate-800 dark:hover:text-neutral-100 hover:bg-slate-100 dark:hover:bg-neutral-900 transition-colors shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500"
          >
            <X className="w-4 h-4" aria-hidden="true" />
          </button>
        )}
      </div>

      <div className="mt-3 pt-2.5 border-t border-slate-100 dark:border-neutral-900 flex items-center justify-between gap-3">
        <p className="font-mono text-xs text-slate-500 dark:text-neutral-400 tabular-nums truncate">
          {rateHint}
        </p>
      </div>
    </div>
  );
}
