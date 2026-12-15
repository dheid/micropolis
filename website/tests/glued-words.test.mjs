// A word that touches a link or code element is reported; the check of the built site depends on it.
// Run with `npm test`; it needs no build.
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { gluedWords } from '../scripts/glued-words.mjs';

test('reports a word glued to the start of a link', () => {
  assert.deepEqual(gluedWords('<p>see<a href="/x/">the tools</a>.</p>'), ['see<a href="/x/">the tools']);
});

test('reports a word glued to the end of a code element', () => {
  assert.deepEqual(gluedWords('<p>run <code>npm</code>now</p>'), ['npm</code>now']);
});

test('accepts spaces and punctuation around inline elements', () => {
  assert.deepEqual(gluedWords('<p>see <a href="/x/">the tools</a>, (<code>npm</code>).</p>'), []);
});

test('accepts scripts that write words without spaces or attach particles', () => {
  assert.deepEqual(gluedWords('<p>詳しくは<a href="/x/">道具</a>を見る。(<kbd>Enter</kbd>ও)</p>'), []);
});
