import entries from '../news.json' with { type: 'json' };

/** What is new for players, newest version first; an entry without points marks a release without news for them. */
export const NEWS = entries;

function isAtMost(version, limit) {
  return version.localeCompare(limit, 'en', { numeric: true }) <= 0;
}

/** The newest news that the released version contains, because the entry of the next release is written before it. */
export function latestNews(releasedVersion, news = NEWS) {
  return news.find((entry) => entry.points.length > 0 && isAtMost(entry.version, releasedVersion));
}

/** Why the release of this pull request title must wait for its news, or undefined if it need not. */
export function missingNews(releaseTitle, news = NEWS) {
  const version = releaseTitle.match(/\d+\.\d+\.\d+/)?.[0];
  if (!version) {
    return `The title "${releaseTitle}" names no version.`;
  }
  const isPatchRelease = !version.endsWith('.0');
  if (isPatchRelease || news.some((entry) => entry.version === version)) {
    return undefined;
  }
  return `website/src/news.json has no entry for ${version}.`;
}
