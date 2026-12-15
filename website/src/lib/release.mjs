import { readFileSync } from 'node:fs';
import { REPOSITORY } from '../../site.config.mjs';

/** What the download cards offer per system, in the order of the cards; the first file is the main one. */
const SYSTEMS = [
  {
    id: 'linux',
    name: 'Linux',
    summary: 'DEB · RPM · AppImage · portable tar.gz',
    requirement: '64-bit, glibc 2.39 or newer',
    files: [
      { label: '.deb', match: /_amd64\.deb$/ },
      { label: '.rpm', match: /\.x86_64\.rpm$/ },
      // optional: releases up to 2.6 have none
      { label: '.AppImage', match: /-x86_64\.AppImage$/, optional: true },
      { label: 'portable .tar.gz', match: /-linux-portable\.tar\.gz$/ },
    ],
  },
  {
    id: 'windows',
    name: 'Windows',
    summary: 'MSI installer · portable ZIP',
    requirement: 'Windows 10 or newer',
    files: [
      // with the version: releases also carry a copy named Micropolis.msi for installers like Ninite
      { label: '.msi', match: /-[\d.]+\.msi$/ },
      { label: 'portable .zip', match: /-windows-portable\.zip$/ },
    ],
  },
  {
    id: 'macos',
    name: 'macOS',
    summary: 'DMG · portable ZIP',
    requirement: 'Apple Silicon, macOS 14 or newer',
    files: [
      { label: '.dmg', match: /\.dmg$/ },
      { label: 'portable .zip', match: /-macos-portable\.zip$/ },
    ],
  },
  {
    id: 'java',
    name: 'Any system',
    summary: 'Platform-independent JAR',
    requirement: 'needs Java 25 or newer',
    files: [{ label: '.jar', match: /^micropolis-[\d.]+\.jar$/ }],
  },
];

function megabytes(bytes) {
  return `${Math.round(bytes / 1_000_000)} MB`;
}

async function readLatestRelease() {
  // MICROPOLIS_RELEASE_JSON lets a build without network use a saved answer of the API.
  const saved = process.env.MICROPOLIS_RELEASE_JSON;
  if (saved) {
    return JSON.parse(readFileSync(saved, 'utf8'));
  }
  const headers = { Accept: 'application/vnd.github+json', 'X-GitHub-Api-Version': '2022-11-28' };
  if (process.env.GITHUB_TOKEN) {
    headers.Authorization = `Bearer ${process.env.GITHUB_TOKEN}`;
  }
  const response = await fetch(`https://api.github.com/repos/${REPOSITORY}/releases/latest`, { headers });
  if (!response.ok) {
    throw new Error(`Cannot read the latest release: HTTP ${response.status}`);
  }
  return response.json();
}

/** One bullet of the release notes, without the links of release-please. */
function plainBullets(notes) {
  return (notes ?? '')
    .split('\n')
    .filter((line) => line.startsWith('* '))
    .map((line) =>
      line
        .slice(2)
        .replace(/\s*\(\[[^\]]*\]\([^)]*\)\)/g, '')
        .replace(/\[([^\]]*)\]\([^)]*\)/g, '$1')
        .trim(),
    )
    .filter(Boolean)
    .map((note) => note.charAt(0).toUpperCase() + note.slice(1));
}

/** The latest release as the site shows it. Fails the build if a download is missing, so no button is dead. */
export async function latestRelease() {
  const release = await readLatestRelease();
  const version = release.tag_name.replace(/^v/, '');
  const systems = SYSTEMS.map((system) => ({
    ...system,
    files: system.files.flatMap((file) => {
      const asset = release.assets.find((candidate) => file.match.test(candidate.name));
      if (!asset && file.optional) {
        return [];
      }
      if (!asset) {
        throw new Error(`Release ${release.tag_name} has no file for ${system.name} ${file.label}`);
      }
      return { label: file.label, name: asset.name, url: asset.browser_download_url, size: megabytes(asset.size) };
    }),
  }));
  return {
    version,
    tag: release.tag_name,
    url: release.html_url,
    publishedAt: release.published_at,
    notes: plainBullets(release.body),
    systems,
  };
}
