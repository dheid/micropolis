// Fails while the release of the given pull request title has no news for players (CONTRIBUTING.md, section 6):
//   node scripts/check-release-news.mjs 'chore(main): release 3.0.0'
import { missingNews } from '../src/lib/news.mjs';

const problem = missingNews(process.argv[2] ?? '');
if (problem) {
  console.error(
    `::error::${problem} Add one to main in a pull request of its own (CONTRIBUTING.md, section 6), then use "Re-run failed jobs" here.`,
  );
  process.exitCode = 1;
}
