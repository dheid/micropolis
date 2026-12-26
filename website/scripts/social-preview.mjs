// Draws the picture that GitHub and link cards show for the repository: a night scene of the game with the logo and the
// name. GitHub has no interface to upload it, so the maintainer chooses the file in Settings → General → Social preview.
// Chrome draws it (CHROME names another browser of its kind), because sharp cannot read the web font of the site.
import { execFileSync } from 'node:child_process';
import { writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import sharp from 'sharp';

const website = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const LOGO = path.join(website, '..', 'packaging', 'icons', 'micropolis.svg');
const FONT = path.join(website, 'node_modules/@fontsource/press-start-2p/files/press-start-2p-latin-400-normal.woff2');
const CHROME = process.env.CHROME ?? 'google-chrome';

/** The size GitHub recommends. */
const WIDTH = 1280;
const HEIGHT = 640;

function page(scene) {
  return `<!doctype html>
<style>
  @font-face { font-family: Display; src: url("${pathToFileURL(FONT)}"); }
  body {
    margin: 0; width: ${WIDTH}px; height: ${HEIGHT}px; box-sizing: border-box; padding-top: 88px; text-align: center;
    font-family: Display; color: #fff; text-shadow: 0 4px 0 #0b0d16;
    background: radial-gradient(ellipse 58% 62% at center, #0b0d16e6 45%, #0b0d1600), url("${pathToFileURL(scene)}");
  }
  img { width: 176px; image-rendering: pixelated; }
  h1 { margin: 36px 0 32px; font-size: 80px; font-weight: 400; }
  p { margin: 0 0 24px; font-size: 26px; }
  .claim { color: #f2b233; }
</style>
<img src="${pathToFileURL(LOGO)}" alt="">
<h1>MICROPOLIS</h1>
<p class="claim">Free open source city builder</p>
<p>Linux · Windows · macOS</p>`;
}

/** Draws the preview over the scene, a PNG of 1280 × 640 pixels, and leaves its page beside the scene. */
export async function drawSocialPreview(scene, file) {
  const html = `${scene}.html`;
  const drawn = `${scene}.drawn.png`;
  writeFileSync(html, page(scene));
  const options = ['--headless', '--hide-scrollbars', '--force-device-scale-factor=1', '--virtual-time-budget=5000'];
  execFileSync(CHROME, [...options, `--window-size=${WIDTH},${HEIGHT}`, `--screenshot=${drawn}`, pathToFileURL(html).href], { stdio: 'ignore' });
  await sharp(drawn).png({ compressionLevel: 9, palette: true, quality: 90 }).toFile(file);
}
