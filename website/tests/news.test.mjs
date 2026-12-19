// The news for players: which entry the start page shows, and the check that keeps a release from going out without one.
// Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { NEWS, latestNews, missingNews, newsStatus } from '../src/lib/news.mjs';

const POINT = { benefit: 'Undo', text: 'take back a mistake.' };
const ENTRIES = [
  { version: '2.10.0', title: 'Ten', points: [POINT] },
  { version: '2.9.0', points: [] },
  { version: '2.8.0', title: 'Eight', points: [POINT] },
];

test('shows the news of the released version', () => {
  assert.equal(latestNews('2.10.0', ENTRIES).title, 'Ten');
});

test('does not show news of a version that is not released yet', () => {
  assert.equal(latestNews('2.8.1', ENTRIES).title, 'Eight');
});

test('skips a release without news for players', () => {
  assert.equal(latestNews('2.9.3', ENTRIES).title, 'Eight');
});

test('has no news before the first entry', () => {
  assert.equal(latestNews('1.0.0', ENTRIES), undefined);
});

test('reports a release without an entry', () => {
  assert.match(missingNews('chore(main): release 3.0.0', ENTRIES), /no entry for 3\.0\.0/);
});

test('accepts a release with an entry', () => {
  assert.equal(missingNews('chore(main): release 2.10.0', ENTRIES), undefined);
});

test('accepts a release that is marked as having no news for players', () => {
  assert.equal(missingNews('chore(main): release 2.9.0', ENTRIES), undefined);
});

test('needs no entry for a patch release', () => {
  assert.equal(missingNews('chore(main): release 2.10.1', ENTRIES), undefined);
});

test('reports a release title without a version instead of passing it', () => {
  assert.match(missingNews('chore(main): release', ENTRIES), /no version/);
});

for (const entry of NEWS) {
  test(`news of ${entry.version} are short enough for the start page`, () => {
    assert.ok(entry.points.length <= 3 && entry.points.every(({ benefit, text }) => benefit && text && text.length <= 120));
  });

  test(`news of ${entry.version} have a version and, with points, a title`, () => {
    assert.ok(/^\d+\.\d+\.\d+$/.test(entry.version) && (entry.points.length === 0 || entry.title));
  });
}

test('keeps a release without an entry pending instead of failed', () => {
  assert.equal(newsStatus('chore(main): release 3.0.0', ENTRIES).state, 'pending');
});

test('marks a release with an entry as successful', () => {
  assert.equal(newsStatus('chore(main): release 2.10.0', ENTRIES).state, 'success');
});
