// Checks the internal links and fragments of dist/.
import { spawnSync } from 'node:child_process';
import { sitePath } from '../site.config.mjs';

const base = sitePath('/');
const rewrite = base === '/' ? [] : ['--url-rewrite-search', base, '--url-rewrite-replace', '/'];
const result = spawnSync(
  'linkinator',
  ['dist', '--recurse', '--check-fragments', '--skip', '^https://', ...rewrite],
  { stdio: 'inherit', shell: process.platform === 'win32' },
);
process.exit(result.status ?? 1);
