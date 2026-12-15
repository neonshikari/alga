export type RateSourceId = 'average' | 'mid_market' | 'nbk' | 'cbr' | 'custom' | 'fallback';

export interface RatePair {
  kztPerUsd: number;
  kztPerRub: number;
}

export interface RateSourceEntry {
  id: 'mid_market' | 'nbk' | 'cbr';
  kztPerUsd: number;
  kztPerRub: number;
  ok: boolean;
  updatedAt: string;
}

export interface RatesBundle {
  average: RatePair;
  sources: RateSourceEntry[];
  updatedAt: string;
  isFallback: boolean;
}

export const DEFAULT_SOURCES: RateSourceEntry[] = [
  {
    id: 'mid_market',
    kztPerUsd: 524.5,
    kztPerRub: 5.12,
    ok: false,
    updatedAt: '2026-12-14T18:00:00Z',
  },
  {
    id: 'nbk',
    kztPerUsd: 524.2,
    kztPerRub: 5.13,
    ok: false,
    updatedAt: '2026-12-14T18:00:00Z',
  },
  {
    id: 'cbr',
    kztPerUsd: 524.8,
    kztPerRub: 5.11,
    ok: false,
    updatedAt: '2026-12-14T18:00:00Z',
  },
];

function roundRate(value: number): number {
  return Number(value.toFixed(4));
}

/**
 * Parses ExchangeRate-API JSON payload (https://open.er-api.com/v6/latest/KZT).
 */
export function parseErApiJson(data: unknown): RatePair | null {
  if (!data || typeof data !== 'object') return null;
  const record = data as { rates?: Record<string, unknown> };
  const usdPerKzt = record.rates?.USD;
  const rubPerKzt = record.rates?.RUB;

  if (
    typeof usdPerKzt !== 'number' ||
    typeof rubPerKzt !== 'number' ||
    !Number.isFinite(usdPerKzt) ||
    !Number.isFinite(rubPerKzt) ||
    usdPerKzt <= 0 ||
    rubPerKzt <= 0
  ) {
    return null;
  }

  return {
    kztPerUsd: roundRate(1 / usdPerKzt),
    kztPerRub: roundRate(1 / rubPerKzt),
  };
}

/**
 * Parses National Bank of Kazakhstan XML RSS feed (https://nationalbank.kz/rss/rates_all.xml).
 */
export function parseNbkXml(xml: string): RatePair | null {
  if (typeof xml !== 'string' || xml.trim() === '') return null;

  const itemRegex = /<item>([\s\S]*?)<\/item>/gi;
  let kztPerUsd: number | null = null;
  let kztPerRub: number | null = null;

  let match: RegExpExecArray | null;
  while ((match = itemRegex.exec(xml)) !== null) {
    const block = match[1];
    const titleMatch = block.match(/<title>\s*([A-Z]{3})\s*<\/title>/i);
    const descMatch = block.match(/<description>\s*([0-9]+(?:[.,][0-9]+)?)\s*<\/description>/i);
    const quantMatch = block.match(/<quant>\s*([0-9]+(?:[.,][0-9]+)?)\s*<\/quant>/i);

    if (!titleMatch || !descMatch) continue;
    const code = titleMatch[1].toUpperCase();
    const value = Number(descMatch[1].replace(',', '.'));
    const quant = quantMatch ? Number(quantMatch[1].replace(',', '.')) : 1;

    if (!Number.isFinite(value) || !Number.isFinite(quant) || value <= 0 || quant <= 0) {
      continue;
    }

    const perUnit = roundRate(value / quant);
    if (code === 'USD') kztPerUsd = perUnit;
    if (code === 'RUB') kztPerRub = perUnit;
  }

  if (kztPerUsd === null || kztPerRub === null) {
    return null;
  }

  return { kztPerUsd, kztPerRub };
}

/**
 * Parses Central Bank of Russia daily JSON feed (https://www.cbr-xml-daily.ru/daily_json.js).
 */
export function parseCbrJson(data: unknown): RatePair | null {
  if (!data || typeof data !== 'object') return null;
  const record = data as {
    Valute?: Record<
      string,
      {
        Nominal?: unknown;
        Value?: unknown;
      }
    >;
  };

  const usd = record.Valute?.USD;
  const kzt = record.Valute?.KZT;
  if (!usd || !kzt) return null;

  const usdVal = Number(usd.Value);
  const usdNom = Number(usd.Nominal ?? 1);
  const kztVal = Number(kzt.Value);
  const kztNom = Number(kzt.Nominal ?? 1);

  if (
    !Number.isFinite(usdVal) ||
    !Number.isFinite(usdNom) ||
    !Number.isFinite(kztVal) ||
    !Number.isFinite(kztNom) ||
    usdVal <= 0 ||
    usdNom <= 0 ||
    kztVal <= 0 ||
    kztNom <= 0
  ) {
    return null;
  }

  const rubPerUsd = usdVal / usdNom;
  const rubPerKzt = kztVal / kztNom;
  const kztPerRub = 1 / rubPerKzt;
  const kztPerUsd = rubPerUsd * kztPerRub;

  return {
    kztPerUsd: roundRate(kztPerUsd),
    kztPerRub: roundRate(kztPerRub),
  };
}

/**
 * Computes the arithmetic mean of KZT/USD and KZT/RUB across all successful sources.
 */
export function computeAverageRate(
  sources: RateSourceEntry[]
): (RatePair & { activeCount: number }) | null {
  const valid = sources.filter(
    (s) =>
      s.ok &&
      Number.isFinite(s.kztPerUsd) &&
      Number.isFinite(s.kztPerRub) &&
      s.kztPerUsd > 0 &&
      s.kztPerRub > 0
  );

  if (valid.length === 0) {
    return null;
  }

  const usdSum = valid.reduce((acc, item) => acc + item.kztPerUsd, 0);
  const rubSum = valid.reduce((acc, item) => acc + item.kztPerRub, 0);

  return {
    kztPerUsd: roundRate(usdSum / valid.length),
    kztPerRub: roundRate(rubSum / valid.length),
    activeCount: valid.length,
  };
}

export function buildFallbackBundle(): RatesBundle {
  const usdAvg =
    DEFAULT_SOURCES.reduce((acc, s) => acc + s.kztPerUsd, 0) / DEFAULT_SOURCES.length;
  const rubAvg =
    DEFAULT_SOURCES.reduce((acc, s) => acc + s.kztPerRub, 0) / DEFAULT_SOURCES.length;

  return {
    average: {
      kztPerUsd: roundRate(usdAvg),
      kztPerRub: roundRate(rubAvg),
    },
    sources: DEFAULT_SOURCES,
    updatedAt: '2026-12-14T18:00:00Z',
    isFallback: true,
  };
}

export function isValidRatesBundle(data: unknown): data is RatesBundle {
  if (!data || typeof data !== 'object') return false;
  const record = data as Partial<RatesBundle>;
  if (
    !record.average ||
    typeof record.average.kztPerUsd !== 'number' ||
    typeof record.average.kztPerRub !== 'number' ||
    !Number.isFinite(record.average.kztPerUsd) ||
    !Number.isFinite(record.average.kztPerRub) ||
    record.average.kztPerUsd <= 0 ||
    record.average.kztPerRub <= 0 ||
    !Array.isArray(record.sources) ||
    record.sources.length === 0
  ) {
    return false;
  }

  return record.sources.every(
    (entry) =>
      entry &&
      (entry.id === 'mid_market' || entry.id === 'nbk' || entry.id === 'cbr') &&
      typeof entry.kztPerUsd === 'number' &&
      typeof entry.kztPerRub === 'number' &&
      Number.isFinite(entry.kztPerUsd) &&
      Number.isFinite(entry.kztPerRub) &&
      entry.kztPerUsd > 0 &&
      entry.kztPerRub > 0 &&
      typeof entry.ok === 'boolean'
  );
}
