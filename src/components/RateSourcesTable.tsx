import { formatFormattedNumber, RateSourceType } from '../utils/currency';
import { CopyDictionary } from '../utils/i18n';
import { RatesBundle } from '../utils/rateSources';

interface RateSourcesTableProps {
  bundle: RatesBundle;
  selectedSource: RateSourceType;
  copy: CopyDictionary;
  onSelectSource: (source: 'average' | 'mid_market' | 'nbk' | 'cbr') => void;
}

export function RateSourcesTable({
  bundle,
  selectedSource,
  copy,
  onSelectSource,
}: RateSourcesTableProps) {
  const activeCount = bundle.sources.filter((s) => s.ok).length;
  const displayCount = activeCount > 0 ? activeCount : bundle.sources.length;

  const rows: Array<{
    id: 'average' | 'mid_market' | 'nbk' | 'cbr';
    name: string;
    hint: string;
    kztPerUsd: number;
    kztPerRub: number;
    available: boolean;
  }> = [
    {
      id: 'average',
      name: copy.sourceNames.average,
      hint: copy.sourceHints.average(displayCount),
      kztPerUsd: bundle.average.kztPerUsd,
      kztPerRub: bundle.average.kztPerRub,
      available: true,
    },
    ...bundle.sources.map((src) => ({
      id: src.id,
      name: copy.sourceNames[src.id],
      hint: copy.sourceHints[src.id],
      kztPerUsd: src.kztPerUsd,
      kztPerRub: src.kztPerRub,
      available: src.ok || bundle.isFallback,
    })),
  ];

  return (
    <section aria-labelledby="rate-sources-heading" className="pt-1">
      <div className="flex flex-wrap items-baseline justify-between gap-2 mb-3">
        <h2
          id="rate-sources-heading"
          className="text-sm font-semibold text-slate-900 dark:text-neutral-50"
        >
          {copy.sourcesTitle}
        </h2>
        <p className="text-xs text-slate-500 dark:text-neutral-400">{copy.sourcesSubtitle}</p>
      </div>

      <div className="rounded-2xl bg-white dark:bg-[#0A0A0A] border border-slate-200/90 dark:border-neutral-800/90 overflow-hidden shadow-[0_1px_2px_rgba(15,23,42,0.03)] dark:shadow-none">
        <div
          className="grid grid-cols-[1.5fr_1fr_1fr] px-4 sm:px-6 py-2.5 border-b border-slate-100 dark:border-neutral-900 text-xs font-medium text-slate-500 dark:text-neutral-400"
          aria-hidden="true"
        >
          <span>{copy.sourceColumnHeader}</span>
          <span className="text-right">1 USD</span>
          <span className="text-right">1 RUB</span>
        </div>

        <div className="divide-y divide-slate-100 dark:divide-neutral-900">
          {rows.map((row) => {
            const isSelected = selectedSource === row.id;

            return (
              <button
                key={row.id}
                type="button"
                disabled={!row.available}
                onClick={() => onSelectSource(row.id)}
                aria-pressed={isSelected}
                className={`w-full grid grid-cols-[1.5fr_1fr_1fr] items-center gap-2 px-4 sm:px-6 min-h-11 py-2.5 text-left transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-blue-600 dark:focus-visible:ring-blue-500 disabled:opacity-50 disabled:pointer-events-none ${
                  isSelected
                    ? 'bg-blue-50/60 dark:bg-blue-950/35 text-blue-900 dark:text-blue-200'
                    : 'text-slate-700 dark:text-neutral-200 hover:bg-slate-50 dark:hover:bg-neutral-900/60'
                }`}
              >
                <div className="min-w-0">
                  <div
                    className={`text-sm truncate ${
                      isSelected
                        ? 'font-semibold text-blue-950 dark:text-blue-100'
                        : 'font-medium text-slate-900 dark:text-neutral-100'
                    }`}
                  >
                    {row.name}
                  </div>
                  <div className="text-xs text-slate-500 dark:text-neutral-400 truncate">
                    {row.hint}
                  </div>
                </div>

                {row.available ? (
                  <>
                    <span className="text-right font-mono text-sm tabular-nums whitespace-nowrap">
                      {formatFormattedNumber(row.kztPerUsd)}{' '}
                      <span className="text-slate-400 dark:text-neutral-500">₸</span>
                    </span>
                    <span className="text-right font-mono text-sm tabular-nums whitespace-nowrap">
                      {formatFormattedNumber(row.kztPerRub)}{' '}
                      <span className="text-slate-400 dark:text-neutral-500">₸</span>
                    </span>
                  </>
                ) : (
                  <span className="col-span-2 text-right text-xs text-slate-400 dark:text-neutral-500">
                    {copy.sourceUnavailable}
                  </span>
                )}
              </button>
            );
          })}
        </div>
      </div>
    </section>
  );
}
