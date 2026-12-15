import test from 'node:test';
import assert from 'node:assert/strict';
import {
  convertFromCurrency,
  formatEditableValue,
  formatFormattedNumber,
  formatGroupedValue,
  getCrossRates,
  parseNumericInput,
  sanitizeTypingInput,
} from './currency';

const SAMPLE_RATES = {
  kztPerUsd: 500,
  kztPerRub: 5,
};

test('convertFromCurrency converts KZT simultaneously to USD and RUB', () => {
  const result = convertFromCurrency(10000, 'KZT', SAMPLE_RATES);
  assert.equal(result.KZT, 10000);
  assert.equal(result.USD, 20);
  assert.equal(result.RUB, 2000);
});

test('convertFromCurrency converts reverse from USD to KZT and RUB simultaneously', () => {
  const result = convertFromCurrency(50, 'USD', SAMPLE_RATES);
  assert.equal(result.USD, 50);
  assert.equal(result.KZT, 25000);
  assert.equal(result.RUB, 5000);
});

test('convertFromCurrency converts reverse from RUB to KZT and USD simultaneously', () => {
  const result = convertFromCurrency(1000, 'RUB', SAMPLE_RATES);
  assert.equal(result.RUB, 1000);
  assert.equal(result.KZT, 5000);
  assert.equal(result.USD, 10);
});

test('convertFromCurrency handles zero and invalid negative amounts cleanly', () => {
  assert.deepEqual(convertFromCurrency(0, 'KZT', SAMPLE_RATES), { KZT: 0, USD: 0, RUB: 0 });
  assert.deepEqual(convertFromCurrency(-50, 'KZT', SAMPLE_RATES), { KZT: 0, USD: 0, RUB: 0 });
  assert.deepEqual(convertFromCurrency(Number.NaN, 'USD', SAMPLE_RATES), { KZT: 0, USD: 0, RUB: 0 });
});

test('parseNumericInput supports spaces, commas, and decimals', () => {
  assert.equal(parseNumericInput('10 000'), 10000);
  assert.equal(parseNumericInput('1250,50'), 1250.5);
  assert.equal(parseNumericInput('0.25'), 0.25);
  assert.equal(parseNumericInput(''), null);
  assert.equal(parseNumericInput('.'), null);
  assert.equal(parseNumericInput('12abc'), null);
});

test('sanitizeTypingInput permits progressive decimal entry and rejects invalid characters', () => {
  assert.equal(sanitizeTypingInput('100,'), '100.');
  assert.equal(sanitizeTypingInput('10 500.25'), '10500.25');
  assert.equal(sanitizeTypingInput('12.345678'), '12.3456');
  assert.equal(sanitizeTypingInput('abc'), null);
  assert.equal(sanitizeTypingInput(''), '');
});

test('formatEditableValue strips trailing zeros on integers', () => {
  assert.equal(formatEditableValue(20.0, 'USD'), '20');
  assert.equal(formatEditableValue(19.5, 'USD'), '19.5');
  assert.equal(formatEditableValue(19.567, 'RUB'), '19.57');
  assert.equal(formatEditableValue(0, 'KZT'), '');
});

test('formatFormattedNumber formats with grouping and consistent dot decimal separator', () => {
  const formatted = formatFormattedNumber(10000.5);
  assert.ok(formatted.includes('10'));
  assert.ok(formatted.endsWith('.50'));
});

test('getCrossRates computes accurate cross rates', () => {
  const cross = getCrossRates(SAMPLE_RATES);
  assert.equal(cross.kztPerUsd, 500);
  assert.equal(cross.kztPerRub, 5);
  assert.equal(cross.usdPer1000Kzt, 2);
  assert.equal(cross.rubPer1000Kzt, 200);
  assert.equal(cross.rubPerUsd, 100);
});

test('formatGroupedValue formats thousands cleanly for non-active currency outputs', () => {
  assert.equal(formatGroupedValue(0), '');
  assert.equal(formatGroupedValue(20), '20');
  assert.ok(formatGroupedValue(1769.57).endsWith('.57'));
  assert.ok(formatGroupedValue(1769.57).includes('1'));
});
