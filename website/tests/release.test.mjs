// The checked-in release fixture, which builds the site without network, has a file for every download.
// Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { fileURLToPath } from 'node:url';
import { latestRelease } from '../src/lib/release.mjs';

test('release fixture has an asset for every download pattern', async () => {
  process.env.MICROPOLIS_RELEASE_JSON = fileURLToPath(new URL('fixtures/release.json', import.meta.url));

  await assert.doesNotReject(latestRelease());
});
