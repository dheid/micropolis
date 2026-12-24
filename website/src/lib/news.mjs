import { REPOSITORY_URL } from '../../site.config.mjs';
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

/** The releases that stayed a draft on GitHub, whose page there shows only the tag, without notes. */
const UNPUBLISHED = ['3.2.0', '3.9.0'];

/** The day of each release as the changelog names it, by version. */
function releaseDates(changelog) {
  const headings = changelog.matchAll(/^## \[?(\d+\.\d+\.\d+)\b.*\((\d{4}-\d{2}-\d{2})\)\s*$/gm);
  return new Map([...headings].map(([, version, date]) => [version, date]));
}

/** Where the technical list of a version's changes is, or undefined if there is none to link. */
function technicalNotes(version, date) {
  if (!UNPUBLISHED.includes(version)) {
    return { href: `${REPOSITORY_URL}/releases/tag/v${version}`, isChangelog: false };
  }
  if (!date) {
    return undefined;
  }
  // GitHub's anchor of the heading "3.2.0 (2026-12-20)"
  return { href: `${REPOSITORY_URL}/blob/main/CHANGELOG.md#${version.replaceAll('.', '')}-${date}`, isChangelog: true };
}

/**
 * The released versions with news for players, newest first, each with its day and technical notes. A version that the
 * changelog does not name (those before 2.1.0) has no day, rather than one typed by hand.
 */
export function newsArchive(releasedVersion, changelog, news = NEWS) {
  const dates = releaseDates(changelog);
  return news
    .filter((entry) => entry.points.length > 0 && isAtMost(entry.version, releasedVersion))
    .toSorted((first, second) => (isAtMost(first.version, second.version) ? 1 : -1))
    .map((entry) => {
      const date = dates.get(entry.version);
      return { ...entry, date, notes: technicalNotes(entry.version, date) };
    });
}

const DATE_IN_WORDS = new Intl.DateTimeFormat('en-US', { dateStyle: 'long', timeZone: 'UTC' });

/** A day such as "2026-03-02" as the archive shows it: "March 2, 2026". */
export function formatDate(date) {
  return DATE_IN_WORDS.format(new Date(date));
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

/**
 * The commit status of a release pull request for its news: pending, not failed, while they are missing, so that the
 * wait neither turns the pull request red nor sends a failure mail with every push to main, but still blocks the merge
 * once the status is a required check.
 */
export function newsStatus(releaseTitle, news = NEWS) {
  const problem = missingNews(releaseTitle, news);
  if (problem) {
    return { state: 'pending', description: problem.slice(0, 140) };
  }
  return { state: 'success', description: 'The news for players are written.' };
}
