// The checked-in release fixture, which builds the site without network, has a file for every download.
// Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { fileURLToPath } from 'node:url';
import { latestRelease } from '../src/lib/release.mjs';

const FIXTURE = fileURLToPath(new URL('fixtures/release.json', import.meta.url));

async function linuxLabels(file) {
  process.env.MICROPOLIS_RELEASE_JSON = file;
  const release = await latestRelease();
  return release.systems.find((system) => system.id === 'linux').files.map((download) => download.label);
}

test('release fixture has an asset for every download pattern', async () => {
  process.env.MICROPOLIS_RELEASE_JSON = FIXTURE;

  await assert.doesNotReject(latestRelease());
});

test('offers the AppImage of a release among the Linux files', async () => {
  assert.ok((await linuxLabels(FIXTURE)).includes('.AppImage'));
});

test('offers the MSI with the version in its name, not its copy with the stable name', async () => {
  const release = JSON.parse(readFileSync(FIXTURE, 'utf8'));
  // first in the list, as GitHub promises no order
  release.assets.unshift({ name: 'Micropolis.msi', size: 1, browser_download_url: 'https://example.invalid/Micropolis.msi' });
  const file = join(mkdtempSync(join(tmpdir(), 'micropolis-release-')), 'release.json');
  writeFileSync(file, JSON.stringify(release));
  process.env.MICROPOLIS_RELEASE_JSON = file;

  const windows = (await latestRelease()).systems.find((system) => system.id === 'windows');

  assert.equal(windows.files[0].name, 'micropolis-0.0.0.msi');
});

test('builds from a release without AppImage, because older releases have none', async () => {
  const release = JSON.parse(readFileSync(FIXTURE, 'utf8'));
  release.assets = release.assets.filter((asset) => !asset.name.endsWith('.AppImage'));
  const file = join(mkdtempSync(join(tmpdir(), 'micropolis-release-')), 'release.json');
  writeFileSync(file, JSON.stringify(release));

  assert.ok(!(await linuxLabels(file)).includes('.AppImage'));
});
