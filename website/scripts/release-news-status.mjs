// Prints the commit status of a release pull request title for its news for players as JSON (CONTRIBUTING.md, section 6):
//   node scripts/release-news-status.mjs 'chore(main): release 3.0.0'
import { newsStatus } from '../src/lib/news.mjs';

console.log(JSON.stringify(newsStatus(process.argv[2] ?? '')));
