import { sitePath } from '../../site.config.mjs';
import bn from '../manual/bn/meta.mjs';
import de from '../manual/de/meta.mjs';
import en from '../manual/en/meta.mjs';
import es from '../manual/es/meta.mjs';
import fr from '../manual/fr/meta.mjs';
import hi from '../manual/hi/meta.mjs';
import ja from '../manual/ja/meta.mjs';
import ptBr from '../manual/pt-br/meta.mjs';
import sv from '../manual/sv/meta.mjs';
import zhCn from '../manual/zh-cn/meta.mjs';

/** The chapters in reading order; the names of the files in src/manual/<language>/ and of the pages. */
export const CHAPTER_SLUGS = ['getting-started', 'controls', 'mechanics', 'world', 'modern-mode', 'how-it-thinks', 'tips'];

/** The language of the source text and the fallback of every other one; its pages have no language prefix. */
export const SOURCE_LANGUAGE = 'en';

const METAS = { en, bn, de, es, fr, hi, ja, 'pt-br': ptBr, sv, 'zh-cn': zhCn };

/** The folders of the languages (src/manual/<folder>/ and the first part of the address), the source language first. */
export const LANGUAGES = Object.keys(METAS);

/** The languages of the translations, without the source language. */
export const TRANSLATED_LANGUAGES = LANGUAGES.filter((language) => language !== SOURCE_LANGUAGE);

/** The texts around the chapters of a language. */
export function manualMeta(language) {
  return METAS[language];
}

/** The absolute path of a page of the manual in a language; the path starts with a slash, e.g. '/mechanics/#tools'. */
export function manualPath(language, path) {
  const prefix = language === SOURCE_LANGUAGE ? '' : `/${language}`;
  return sitePath(`${prefix}/manual${path}`);
}

/** The chapters of a language in reading order, each with address, title and summary. */
export function chaptersOf(language) {
  return CHAPTER_SLUGS.map((slug) => ({
    slug,
    href: manualPath(language, `/${slug}/`),
    ...manualMeta(language).chapters[slug],
  }));
}
