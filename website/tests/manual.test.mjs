// The manual has the same chapters, headings, tables and pictures in every language (issue #129).
// Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { readFileSync, readdirSync } from 'node:fs';
import { test } from 'node:test';
import { fileURLToPath } from 'node:url';
import { CHAPTER_SLUGS, LANGUAGES, SOURCE_LANGUAGE, TRANSLATED_LANGUAGES, manualMeta } from '../src/lib/manual.mjs';

const manualFolder = new URL('../src/manual/', import.meta.url);
// New chapters that show the English text until issue #1362 translates them.
const UNTRANSLATED = ['how-it-thinks'];
const pages = ['index', ...CHAPTER_SLUGS.filter((slug) => !UNTRANSLATED.includes(slug))];

const read = (language, page) => readFileSync(new URL(`${language}/${page}.astro`, manualFolder), 'utf8');
const all = (pattern, text) => [...text.matchAll(pattern)].map((match) => match[1] ?? match[0]);

/** What a translation must keep: anchors, links between chapters, tool icons, tables, pictures and keys. */
function skeleton(text) {
  return {
    anchors: all(/\bid="([^"]+)"/g, text),
    chapterLinks: all(/manual\('([^']*)'\)/g, text),
    toolIcons: all(/<ToolIcon tool="([^"]+)"/g, text),
    pictures: all(/<Picture[\s\S]*?src=\{([^}]+)\}/g, text),
    tables: all(/<table/g, text).length,
    rows: all(/<tr[ >]/g, text).length,
    keys: all(/<kbd>([^<]*)<\/kbd>/g, text),
    contentsEntries: all(/<li><a href="(#[^"]+)"/g, text),
  };
}

test('the manual folders are exactly the languages', () => {
  const folders = readdirSync(manualFolder, { withFileTypes: true }).filter((e) => e.isDirectory()).map((e) => e.name);
  assert.deepEqual(folders.sort(), [...LANGUAGES].sort());
});

for (const language of LANGUAGES) {
  test(`${language} has the texts around the chapters`, () => {
    const meta = manualMeta(language);
    const source = manualMeta(SOURCE_LANGUAGE);
    assert.deepEqual(Object.keys(meta).sort(), Object.keys(source).sort());
    assert.deepEqual(Object.keys(meta.chapters), CHAPTER_SLUGS);
    for (const slug of CHAPTER_SLUGS) {
      assert.deepEqual(Object.keys(meta.chapters[slug]).sort(), ['description', 'summary', 'title']);
    }
  });

  for (const page of pages) {
    test(`${language}/${page} has the structure of the English page`, () => {
      assert.deepEqual(skeleton(read(language, page)), skeleton(read(SOURCE_LANGUAGE, page)));
    });
  }
}

for (const language of TRANSLATED_LANGUAGES) {
  for (const page of pages) {
    test(`${language}/${page} is translated`, () => {
      assert.notEqual(read(language, page), read(SOURCE_LANGUAGE, page));
    });
  }
  test(`${language} translates the titles`, () => {
    const english = manualMeta(SOURCE_LANGUAGE);
    const meta = manualMeta(language);
    assert.notEqual(meta.hubTitle, english.hubTitle);
    for (const slug of CHAPTER_SLUGS) {
      assert.notEqual(meta.chapters[slug].title, english.chapters[slug].title);
    }
  });
}
