import { readFileSync } from 'node:fs';
import path from 'node:path';
import { Marked } from 'marked';
import { REPOSITORY_URL, sitePath } from '../../site.config.mjs';

// The build runs in website/, and the bundled modules have no usable location of their own.
const repository = path.resolve(process.cwd(), '..');
const readme = readFileSync(path.join(repository, 'README.md'), 'utf8');

/** README anchors that have a page on the site. */
const PAGES = { '#-code-signing-policy': sitePath('/code-signing-policy/') };

const marked = new Marked({
  walkTokens(token) {
    if (token.type === 'link') {
      if (PAGES[token.href]) {
        token.href = PAGES[token.href];
      } else if (!/^(https?:|mailto:|#)/.test(token.href)) {
        token.href = `${REPOSITORY_URL}/blob/main/${token.href}`;
      }
    }
  },
});

const sections = readme.split(/^(?=## )/m).slice(1);

/** A level 2 section of the README: the title without its emoji, and the rendered body. */
export function readmeSection(title) {
  const section = sections.find((candidate) => candidate.startsWith('## ') && candidate.split('\n')[0].includes(title));
  if (!section) {
    throw new Error(`The README has no section "${title}"`);
  }
  const [heading, ...body] = section.split('\n');
  return {
    title: heading.replace(/^##\s+\P{L}*/u, '').trim(),
    html: marked.parse(body.join('\n').replace(/^###/gm, '####').trim()),
  };
}

/** One paragraph of the README, found by its first words. */
export function readmeParagraph(start) {
  const paragraph = readme.split(/\n\n/).find((candidate) => candidate.startsWith(start));
  if (!paragraph) {
    throw new Error(`The README has no paragraph starting with "${start}"`);
  }
  return marked.parseInline(paragraph.replace(/\n/g, ' '));
}
