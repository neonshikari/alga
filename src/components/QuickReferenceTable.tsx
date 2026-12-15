import {
  convertFromCurrency,
  ExchangeRates,
  formatFormattedNumber,
  QUICK_KZT_AMOUNTS,
} from '../utils/currency';
import { CopyDictionary } from '../utils/i18n';

interface QuickReferenceTableProps {
  rates: ExchangeRates;
  copy: CopyDictionary;
  activeKzt: number | null;
  onSelectAmount: (amountKzt: number) => void;
}

export function QuickReferenceTable({
  rates,
  copy,
  activeKzt,
  onSelectAmount,
}: QuickReferenceTableProps) {
  return (
    <section aria-labelledby="reference-table-heading" className="pt-2">
      <div className="flex flex-wrap items-baseline justify-between gap-2 mb-3">
        <h2
          id="reference-table-heading"
          className="text-sm font-semibold text-slate-900 dark:text-neutral-50"
        >
          {copy.referenceTitle}
        </h2>
        <p className="text-xs text-slate-500 dark:text-neutral-400">{copy.referenceSubtitle}</p>
      </div>

      <div className="rounded-2xl bg-white dark:bg-[#0A0A0A] border border-slate-200/90 dark:border-neutral-800/90 overflow-hidden shadow-[0_1px_2px_rgba(15,23,42,0.03)] dark:shadow-none">
        <div
          className="grid grid-cols-3 px-4 sm:px-6 py-2.5 border-b border-slate-100 dark:border-neutral-900 text-xs font-medium text-slate-500 dark:text-neutral-400"
          aria-hidden="true"
        >
          <span>KZT · ₸</span>
          <span className="text-right">USD · $</span>
          <span className="text-right">RUB · ₽</span>
        </div>

        <div className="divide-y divide-slate-100 dark:divide-neutral-900">
          {QUICK_KZT_AMOUNTS.map((amount) => {
            const converted = convertFromCurrency(amount, 'KZT', rates);
            const isSelected = activeKzt !== null && Math.abs(activeKzt - amount) < 0.01;

            return (
              <button
                key={amount}
                type="button"
                onClick={() => onSelectAmount(amount)}
                aria-label={`${formatFormattedNumber(amount, {
                  minimumFractionDigits: 0,
                  maximumFractionDigits: 0,
                })} KZT`}
                className={`w-full grid grid-cols-3 items-center px-4 sm:px-6 min-h-10 py-2 text-left font-mono text-sm tabular-nums transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 ${
                  isSelected
                    ? 'bg-blue-50/60 dark:bg-blue-950/35 text-blue-900 dark:text-blue-200 font-medium'
                    : 'text-slate-700 dark:text-neutral-200 hover:bg-slate-50 dark:hover:bg-neutral-900/60'
                }`}
              >
                <span
                  className={`font-medium ${
                    isSelected
                      ? 'text-blue-950 dark:text-blue-100'
                      : 'text-slate-900 dark:text-neutral-100'
                  }`}
                >
                  {formatFormattedNumber(amount, {
                    minimumFractionDigits: 0,
                    maximumFractionDigits: 0,
                  })}{' '}
                  <span className="text-slate-400 dark:text-neutral-500 font-normal">₸</span>
                </span>
                <span className="text-right">
                  <span className="text-slate-400 dark:text-neutral-500">$</span>
                  {formatFormattedNumber(converted.USD)}
                </span>
                <span className="text-right">
                  {formatFormattedNumber(converted.RUB)}{' '}
                  <span className="text-slate-400 dark:text-neutral-500">₽</span>
                </span>
              </button>
            );
          })}
        </div>
      </div>
    </section>
  );
}
