import { REPOSITORY_URL, SITE_ORIGIN, SITE_URL, TRAILER_ID, sitePath } from '../../site.config.mjs';

/** The release of the original source that every version of Micropolis comes from. */
const FREE_RELEASE_URL = 'https://github.com/SimHacker/micropolis';
/** Pages elsewhere about exactly this version, not about Micropolis in general. */
const SAME_PROJECT = [REPOSITORY_URL, 'https://snapcraft.io/micropolis-java', 'https://openhub.net/p/micropolis-java'];

const TRAILER = {
  '@type': 'VideoObject',
  name: 'Micropolis – Free Open Source City Building Game (Official Trailer)',
  description: 'The city simulation Micropolis in 55 seconds',
  thumbnailUrl: `https://i.ytimg.com/vi/${TRAILER_ID}/maxresdefault.jpg`,
  uploadDate: '2026-12-26T01:52:05-08:00',
  duration: 'PT55S',
  embedUrl: `https://www.youtube-nocookie.com/embed/${TRAILER_ID}`,
};

function absoluteUrl(path) {
  return new URL(path, SITE_ORIGIN).href;
}

/** What search engines and assistants read about the game (schema.org, JSON-LD). */
export function gameData({ description, release, languages, screenshot }) {
  return {
    '@context': 'https://schema.org',
    '@type': ['SoftwareApplication', 'VideoGame'],
    name: 'Micropolis',
    description,
    applicationCategory: 'GameApplication',
    genre: 'City-building simulation',
    playMode: 'SinglePlayer',
    operatingSystem: 'Windows, macOS, Linux',
    softwareVersion: release.version,
    dateModified: release.publishedAt.slice(0, 'YYYY-MM-DD'.length),
    releaseNotes: release.url,
    inLanguage: languages.map((language) => Intl.getCanonicalLocales(language)[0]),
    license: 'https://www.gnu.org/licenses/gpl-3.0.html',
    isAccessibleForFree: true,
    url: SITE_URL,
    // The section with the files of all systems: a single file would send everybody to the package of one system.
    downloadUrl: absoluteUrl(sitePath('/#download')),
    image: absoluteUrl(sitePath('/preview.png')),
    screenshot: absoluteUrl(screenshot),
    trailer: TRAILER,
    sameAs: SAME_PROJECT,
    isBasedOn: FREE_RELEASE_URL,
    offers: { '@type': 'Offer', price: '0', priceCurrency: 'EUR' },
  };
}
