import test from 'node:test';
import assert from 'node:assert/strict';
import {
  buildFallbackBundle,
  computeAverageRate,
  isValidRatesBundle,
  parseCbrJson,
  parseErApiJson,
  parseNbkXml,
  RateSourceEntry,
} from './rateSources';

test('parseErApiJson converts KZT-based rates into kztPerUsd and kztPerRub', () => {
  const parsed = parseErApiJson({
    result: 'success',
    rates: {
      USD: 0.002,
      RUB: 0.2,
    },
  });
  assert.deepEqual(parsed, { kztPerUsd: 500, kztPerRub: 5 });
});

test('parseNbkXml extracts USD and RUB rates accounting for quant', () => {
  const sampleXml = `
    <rss version="2.0">
      <channel>
        <item>
          <title>USD</title>
          <pubDate>15.12.2026</pubDate>
          <description>470.41</description>
          <quant>1</quant>
        </item>
        <item>
          <title>RUB</title>
          <pubDate>15.12.2026</pubDate>
          <description>56.60</description>
          <quant>10</quant>
        </item>
      </channel>
    </rss>
  `;
  const parsed = parseNbkXml(sampleXml);
  assert.deepEqual(parsed, { kztPerUsd: 470.41, kztPerRub: 5.66 });
});

test('parseCbrJson computes KZT cross rates using Nominal and Value', () => {
  const parsed = parseCbrJson({
    Valute: {
      USD: { Nominal: 1, Value: 80 },
      KZT: { Nominal: 100, Value: 20 },
    },
  });
  // 100 KZT = 20 RUB => 1 RUB = 5 KZT; 1 USD = 80 RUB => 1 USD = 400 KZT
  assert.deepEqual(parsed, { kztPerUsd: 400, kztPerRub: 5 });
});

test('computeAverageRate averages all active sources accurately', () => {
  const sources: RateSourceEntry[] = [
    { id: 'mid_market', kztPerUsd: 471, kztPerRub: 5.65, ok: true, updatedAt: '' },
    { id: 'nbk', kztPerUsd: 470, kztPerRub: 5.67, ok: true, updatedAt: '' },
    { id: 'cbr', kztPerUsd: 469, kztPerRub: 5.63, ok: true, updatedAt: '' },
  ];
  const avg = computeAverageRate(sources);
  assert.deepEqual(avg, { kztPerUsd: 470, kztPerRub: 5.65, activeCount: 3 });
});

test('computeAverageRate ignores failed sources and returns null if all fail', () => {
  const partial: RateSourceEntry[] = [
    { id: 'mid_market', kztPerUsd: 470, kztPerRub: 5.6, ok: true, updatedAt: '' },
    { id: 'nbk', kztPerUsd: 999, kztPerRub: 99, ok: false, updatedAt: '' },
    { id: 'cbr', kztPerUsd: 480, kztPerRub: 5.8, ok: true, updatedAt: '' },
  ];
  assert.deepEqual(computeAverageRate(partial), {
    kztPerUsd: 475,
    kztPerRub: 5.7,
    activeCount: 2,
  });

  const noneOk = partial.map((s) => ({ ...s, ok: false }));
  assert.equal(computeAverageRate(noneOk), null);
});

test('isValidRatesBundle validates fallback and rejects invalid payloads', () => {
  const bundle = buildFallbackBundle();
  assert.equal(isValidRatesBundle(bundle), true);
  assert.equal(isValidRatesBundle({ average: { kztPerUsd: -1, kztPerRub: 5 }, sources: [] }), false);
});
