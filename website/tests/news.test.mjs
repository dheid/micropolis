// The news for players: which entry the start page shows, what the archive page lists, and the check that keeps a release
// from going out without one. Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { NEWS, formatDate, latestNews, missingNews, newsArchive, newsStatus } from '../src/lib/news.mjs';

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

const CHANGELOG = [
  '## [2.10.0](https://github.com/o/r/compare/v2.9.0...v2.10.0) (2026-03-02)',
  '* feat: something that names (2020-01-01)',
  '## [2.9.0](https://github.com/o/r/compare/v2.8.0...v2.9.0) (2026-02-01)',
  '## [3.2.0](https://github.com/o/r/compare/v3.1.0...v3.2.0) (2026-12-20)',
].join('\n');

function archived(releasedVersion, version) {
  return newsArchive(releasedVersion, CHANGELOG, [...ENTRIES, { version: '3.2.0', title: 'Draft', points: [POINT] }]).find(
    (entry) => entry.version === version,
  );
}

test('archives only released versions with news for players', () => {
  assert.deepEqual(
    newsArchive('2.9.5', CHANGELOG, ENTRIES).map((entry) => entry.version),
    ['2.8.0'],
  );
});

test('lists the archive newest version first', () => {
  assert.deepEqual(
    newsArchive('2.10.0', CHANGELOG, [...ENTRIES].reverse()).map((entry) => entry.version),
    ['2.10.0', '2.8.0'],
  );
});

test('dates an archived version as the changelog does', () => {
  assert.equal(archived('2.10.0', '2.10.0').date, '2026-03-02');
});

test('archives a version that the changelog does not name without a date', () => {
  assert.equal(archived('2.10.0', '2.8.0').date, undefined);
});

test('links the technical release notes of a version', () => {
  assert.equal(archived('2.10.0', '2.10.0').notes.href, 'https://github.com/dheid/micropolis/releases/tag/v2.10.0');
});

test('links the changelog for a version whose release was never published', () => {
  assert.equal(
    archived('3.2.0', '3.2.0').notes.href,
    'https://github.com/dheid/micropolis/blob/main/CHANGELOG.md#320-2026-12-20',
  );
});

test('links the changelog for 3.9.0, whose release stayed a draft', () => {
  const changelog = '## [3.9.0](https://github.com/o/r/compare/v3.8.0...v3.9.0) (2026-12-24)';
  assert.equal(
    newsArchive('3.9.1', changelog, [{ version: '3.9.0', title: 'Draft', points: [POINT] }])[0].notes.href,
    'https://github.com/dheid/micropolis/blob/main/CHANGELOG.md#390-2026-12-24',
  );
});

test('links nothing for an unpublished release that the changelog does not name', () => {
  assert.equal(newsArchive('3.2.0', '', [{ version: '3.2.0', title: 'Draft', points: [POINT] }])[0].notes, undefined);
});

test('writes a date in words whatever the time zone', () => {
  assert.equal(formatDate('2026-03-02'), 'March 2, 2026');
});
