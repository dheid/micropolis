// Checks the internal links and fragments of dist/, and that no word is glued to a link or code element.
import { spawnSync } from 'node:child_process';
import { readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { sitePath } from '../site.config.mjs';
import { gluedWords } from './glued-words.mjs';

const base = sitePath('/');
const rewrite = base === '/' ? [] : ['--url-rewrite-search', base, '--url-rewrite-replace', '/'];
const result = spawnSync(
  'linkinator',
  ['dist', '--recurse', '--check-fragments', '--skip', '^https://', ...rewrite],
  { stdio: 'inherit', shell: process.platform === 'win32' },
);

const glued = readdirSync('dist', { recursive: true })
  .filter((file) => file.endsWith('.html'))
  .flatMap((file) => gluedWords(readFileSync(join('dist', file), 'utf8')).map((place) => `${file}: ${place}`));
for (const place of glued) {
  console.error(`Word glued to an inline element in ${place}`);
}
process.exit(glued.length > 0 ? 1 : (result.status ?? 1));
