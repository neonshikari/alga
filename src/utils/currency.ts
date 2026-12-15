export type CurrencyCode = 'KZT' | 'USD' | 'RUB';
export type Language = 'en' | 'ru';

export type RateSourceType = 'average' | 'mid_market' | 'nbk' | 'cbr' | 'fallback' | 'custom';

export interface ExchangeRates {
  /** How many KZT equal 1 USD (e.g. 524.5) */
  kztPerUsd: number;
  /** How many KZT equal 1 RUB (e.g. 5.12) */
  kztPerRub: number;
  source: RateSourceType;
  activeSourceCount?: number;
  updatedAt: string;
}

export const DEFAULT_RATES: ExchangeRates = {
  kztPerUsd: 524.5,
  kztPerRub: 5.12,
  source: 'fallback',
  updatedAt: '2026-12-14T18:00:00Z',
};

export const QUICK_KZT_AMOUNTS = [1000, 5000, 10000, 50000, 100000, 500000] as const;

/**
 * Sanitizes and parses user-entered currency strings.
 * Supports spaces/narrow no-break spaces as thousands separators and comma or dot as decimal separator.
 */
export function parseNumericInput(raw: string): number | null {
  const trimmed = raw.trim();
  if (trimmed === '') {
    return null;
  }

  // Remove spaces and common thousands separators while normalizing comma decimals
  const withoutSpaces = trimmed.replace(/[\s\u00A0\u202F_']/g, '');
  const normalized = withoutSpaces.replace(/,/g, '.');

  // Reject multiple decimal points or non-numeric characters
  if (!/^\d*\.?\d*$/.test(normalized) || normalized === '.') {
    return null;
  }

  const parsed = Number(normalized);
  if (!Number.isFinite(parsed) || parsed < 0) {
    return null;
  }

  return parsed;
}

/**
 * Sanitizes a raw input string while typing so the user keeps their cursor-friendly formatting
 * (e.g. trailing dot "100." or "0.05") without allowing invalid characters.
 */
export function sanitizeTypingInput(raw: string): string | null {
  const normalized = raw.replace(/,/g, '.').replace(/[\s\u00A0\u202F]/g, '');
  if (normalized === '') {
    return '';
  }
  if (!/^\d*\.?\d*$/.test(normalized)) {
    return null;
  }
  // Limit decimal places to 4 during typing for sanity
  const parts = normalized.split('.');
  if (parts.length === 2 && parts[1].length > 4) {
    return `${parts[0]}.${parts[1].slice(0, 4)}`;
  }
  return normalized;
}

/**
 * Converts a non-negative amount in any of KZT, USD, or RUB into all three currencies simultaneously.
 */
export function convertFromCurrency(
  amount: number,
  source: CurrencyCode,
  rates: Pick<ExchangeRates, 'kztPerUsd' | 'kztPerRub'>
): Record<CurrencyCode, number> {
  if (!Number.isFinite(amount) || amount <= 0) {
    return { KZT: 0, USD: 0, RUB: 0 };
  }

  const safeUsdRate = rates.kztPerUsd > 0 ? rates.kztPerUsd : DEFAULT_RATES.kztPerUsd;
  const safeRubRate = rates.kztPerRub > 0 ? rates.kztPerRub : DEFAULT_RATES.kztPerRub;

  let kztAmount: number;
  if (source === 'KZT') {
    kztAmount = amount;
  } else if (source === 'USD') {
    kztAmount = amount * safeUsdRate;
  } else {
    kztAmount = amount * safeRubRate;
  }

  return {
    KZT: kztAmount,
    USD: kztAmount / safeUsdRate,
    RUB: kztAmount / safeRubRate,
  };
}

/**
 * Formats a numeric value cleanly for display inside an editable input field (dot decimal, no grouping).
 */
export function formatEditableValue(value: number, currency: CurrencyCode): string {
  if (!Number.isFinite(value) || value === 0) {
    return '';
  }
  const decimals = currency === 'KZT' ? 2 : 2;
  const factor = Math.pow(10, decimals);
  const rounded = Math.round(value * factor) / factor;
  // Remove trailing .00 for clean whole numbers
  return Number.isInteger(rounded) ? String(rounded) : rounded.toFixed(decimals).replace(/\.?0+$/, '');
}

/**
 * Formats a numeric value with thin space thousands grouping for readable non-active outputs.
 */
export function formatGroupedValue(value: number): string {
  if (!Number.isFinite(value) || value === 0) {
    return '';
  }
  const rounded = Math.round(value * 100) / 100;
  const isWhole = Number.isInteger(rounded);
  return new Intl.NumberFormat('ru-RU', {
    minimumFractionDigits: isWhole ? 0 : 2,
    maximumFractionDigits: 2,
  })
    .format(rounded)
    .replace(/,/g, '.');
}

/**
 * Formats a currency number with thin spaces for thousands and 2 decimal places (or custom precision).
 */
export function formatFormattedNumber(
  value: number,
  options: { minimumFractionDigits?: number; maximumFractionDigits?: number } = {}
): string {
  const { minimumFractionDigits = 2, maximumFractionDigits = 2 } = options;
  if (!Number.isFinite(value)) {
    return '0.00';
  }
  return new Intl.NumberFormat('ru-RU', {
    minimumFractionDigits,
    maximumFractionDigits,
  })
    .format(value)
    .replace(/,/g, '.');
}

export interface CrossRates {
  kztPerUsd: number;
  kztPerRub: number;
  usdPer1000Kzt: number;
  rubPer1000Kzt: number;
  rubPerUsd: number;
}

export function getCrossRates(rates: Pick<ExchangeRates, 'kztPerUsd' | 'kztPerRub'>): CrossRates {
  const kztPerUsd = rates.kztPerUsd > 0 ? rates.kztPerUsd : DEFAULT_RATES.kztPerUsd;
  const kztPerRub = rates.kztPerRub > 0 ? rates.kztPerRub : DEFAULT_RATES.kztPerRub;

  return {
    kztPerUsd,
    kztPerRub,
    usdPer1000Kzt: 1000 / kztPerUsd,
    rubPer1000Kzt: 1000 / kztPerRub,
    rubPerUsd: kztPerUsd / kztPerRub,
  };
}
