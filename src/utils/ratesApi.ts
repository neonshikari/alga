import { buildFallbackBundle, isValidRatesBundle, type RatesBundle } from './rateSources';

export interface RatesFetchResult {
  ok: boolean;
  bundle: RatesBundle;
}

const STORAGE_CACHED_BUNDLE_KEY = 'tenge_converter_cached_bundle';

export function loadCachedRatesBundle(): RatesBundle | null {
  try {
    const raw = globalThis.localStorage?.getItem(STORAGE_CACHED_BUNDLE_KEY);
    if (!raw) return null;
    const parsed: unknown = JSON.parse(raw);
    if (isValidRatesBundle(parsed)) {
      return parsed;
    }
  } catch {
    // Ignore storage read/parse failures
  }
  return null;
}

function saveCachedRatesBundle(bundle: RatesBundle): void {
  if (bundle.isFallback) return;
  try {
    globalThis.localStorage?.setItem(STORAGE_CACHED_BUNDLE_KEY, JSON.stringify(bundle));
  } catch {
    // Ignore storage write failures
  }
}

/**
 * Fetches aggregated KZT rates from the backend /api/rates endpoint
 * (combining Mid-market, National Bank of Kazakhstan, and Central Bank of Russia),
 * falling back to the last cached live bundle in localStorage when offline,
 * or to built-in reference rates on first offline launch.
 */
export async function fetchRatesBundle(force = false, timeoutMs = 6000): Promise<RatesFetchResult> {
  const controller = new AbortController();
  const timeoutId = globalThis.setTimeout(() => controller.abort(), timeoutMs);

  try {
    const endpoint = force ? '/api/rates?force=1' : '/api/rates';
    const response = await fetch(endpoint, {
      signal: controller.signal,
      headers: {
        Accept: 'application/json',
      },
    });

    if (response.ok) {
      const data: unknown = await response.json();
      if (isValidRatesBundle(data) && !data.isFallback) {
        saveCachedRatesBundle(data);
        return { ok: true, bundle: data };
      }
    }
  } catch {
    // Fall through to cached/reference fallback when offline
  } finally {
    globalThis.clearTimeout(timeoutId);
  }

  const cached = loadCachedRatesBundle();
  if (cached) {
    return { ok: false, bundle: cached };
  }

  return { ok: false, bundle: buildFallbackBundle() };
}
