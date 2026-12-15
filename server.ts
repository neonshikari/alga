import express from 'express';
import { createServer } from 'http';
import path from 'path';
import { fileURLToPath } from 'url';
import {
  buildFallbackBundle,
  computeAverageRate,
  DEFAULT_SOURCES,
  parseCbrJson,
  parseErApiJson,
  parseNbkXml,
  type RatePair,
  type RatesBundle,
  type RateSourceEntry,
} from './src/utils/rateSources.ts';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const CACHE_TTL_MS = 60_000;
let cachedBundle: { data: RatesBundle; fetchedAt: number } | null = null;

async function fetchWithTimeout(url: string, timeoutMs = 5000): Promise<Response> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, {
      signal: controller.signal,
      headers: {
        'User-Agent': 'TengeConverter/1.0',
      },
    });
  } finally {
    clearTimeout(timer);
  }
}

async function fetchMidMarket(): Promise<RatePair | null> {
  const res = await fetchWithTimeout('https://open.er-api.com/v6/latest/KZT');
  if (!res.ok) return null;
  const json: unknown = await res.json();
  return parseErApiJson(json);
}

async function fetchNbk(): Promise<RatePair | null> {
  const res = await fetchWithTimeout('https://nationalbank.kz/rss/rates_all.xml');
  if (!res.ok) return null;
  const xml = await res.text();
  return parseNbkXml(xml);
}

async function fetchCbr(): Promise<RatePair | null> {
  const res = await fetchWithTimeout('https://www.cbr-xml-daily.ru/daily_json.js');
  if (!res.ok) return null;
  const json: unknown = await res.json();
  return parseCbrJson(json);
}

async function collectRatesBundle(): Promise<RatesBundle> {
  const nowIso = new Date().toISOString();
  const [erResult, nbkResult, cbrResult] = await Promise.allSettled([
    fetchMidMarket(),
    fetchNbk(),
    fetchCbr(),
  ]);

  const toEntry = (
    id: 'mid_market' | 'nbk' | 'cbr',
    settled: PromiseSettledResult<RatePair | null>
  ): RateSourceEntry => {
    const fallback = DEFAULT_SOURCES.find((item) => item.id === id) ?? DEFAULT_SOURCES[0];
    if (settled.status === 'fulfilled' && settled.value) {
      return {
        id,
        kztPerUsd: settled.value.kztPerUsd,
        kztPerRub: settled.value.kztPerRub,
        ok: true,
        updatedAt: nowIso,
      };
    }
    return {
      ...fallback,
      ok: false,
      updatedAt: nowIso,
    };
  };

  const sources: RateSourceEntry[] = [
    toEntry('mid_market', erResult),
    toEntry('nbk', nbkResult),
    toEntry('cbr', cbrResult),
  ];

  const average = computeAverageRate(sources);
  if (!average) {
    return buildFallbackBundle();
  }

  return {
    average: {
      kztPerUsd: average.kztPerUsd,
      kztPerRub: average.kztPerRub,
    },
    sources,
    updatedAt: nowIso,
    isFallback: false,
  };
}

async function startServer() {
  const app = express();
  const httpServer = createServer(app);
  const port = Number(process.env.PORT) || 3000;

  app.get('/api/rates', async (req, res) => {
    const force = req.query.force === '1';
    const now = Date.now();

    if (!force && cachedBundle && now - cachedBundle.fetchedAt < CACHE_TTL_MS) {
      res.json(cachedBundle.data);
      return;
    }

    try {
      const bundle = await collectRatesBundle();
      if (!bundle.isFallback) {
        cachedBundle = { data: bundle, fetchedAt: now };
      }
      res.json(bundle);
    } catch {
      res.json(buildFallbackBundle());
    }
  });

  if (process.env.NODE_ENV !== 'production') {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: {
        middlewareMode: true,
        hmr: process.env.DISABLE_HMR === 'true' ? false : { server: httpServer },
      },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  httpServer.listen(port, '0.0.0.0', () => {
    console.log(`Server listening on http://0.0.0.0:${port}`);
  });
}

void startServer();
