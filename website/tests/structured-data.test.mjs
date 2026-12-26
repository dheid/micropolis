// The description of the game for search engines and assistants fits every system, not only the first download.
// Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { gameData } from '../src/lib/structuredData.mjs';

const DATA = gameData({
  description: 'A city simulation',
  release: { version: '3.11.0', publishedAt: '2026-12-24T13:14:57Z', url: 'https://example.org/v3.11.0' },
  languages: ['en', 'pt-br', 'zh-cn'],
  screenshot: '/_astro/window.webp',
});

test('links the downloads of all systems instead of the file of one', () => {
  assert.equal(DATA.downloadUrl, 'https://micropolis.daniel-heid.de/#download');
});

test('names the day of the latest release', () => {
  assert.equal(DATA.dateModified, '2026-12-24');
});

test('writes the languages as language tags', () => {
  assert.deepEqual(DATA.inLanguage, ['en', 'pt-BR', 'zh-CN']);
});

test('gives the screenshot an absolute address', () => {
  assert.equal(DATA.screenshot, 'https://micropolis.daniel-heid.de/_astro/window.webp');
});

test('names the repository as the same project', () => {
  assert.ok(DATA.sameAs.includes('https://github.com/dheid/micropolis'));
});

test('names the free release it is based on', () => {
  assert.equal(DATA.isBasedOn, 'https://github.com/SimHacker/micropolis');
});

test('shows the trailer with the address of its player', () => {
  assert.equal(DATA.trailer.embedUrl, 'https://www.youtube-nocookie.com/embed/RXcokwQtdDw');
});
