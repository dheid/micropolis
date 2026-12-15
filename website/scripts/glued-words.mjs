// Finds words glued to an inline element, as in `see<a href="…">`, which browsers show as one word.
// Only Latin letters count: Chinese and Japanese write without spaces, Bengali attaches particles.
const INLINE = 'a|code|em|kbd|strong';
const GLUED_BEFORE = new RegExp(`\\p{Script=Latin}+<(?:${INLINE})\\b[^>]*>[^<]*`, 'gu');
const GLUED_AFTER = new RegExp(`[^>]*</(?:${INLINE})>\\p{Script=Latin}+`, 'gu');

/** Returns the glued places of an HTML text, each with the word and the element text. */
export function gluedWords(html) {
  return [...html.matchAll(GLUED_BEFORE), ...html.matchAll(GLUED_AFTER)].map(([place]) => place);
}
