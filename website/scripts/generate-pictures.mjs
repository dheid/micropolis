// Draws the pictures of the site with the headless playtest of the game (docs/PLAYTESTING.md,
// section Pictures), so that they always match the code of the release and no image is committed.
//
// Usage: node scripts/generate-pictures.mjs [path/to/micropolis.jar | --placeholders]
// Without an argument it takes the newest build/libs/micropolis-*.jar of the repository; the workflow gives the JAR of
// the latest release, so that the pictures show the game that the site offers.
// --placeholders writes plain grey pictures of the same names and sizes without Java, so that the check of a pull
// request can build the site and its links without a game.
import { spawnSync } from 'node:child_process';
import { copyFileSync, mkdirSync, mkdtempSync, readdirSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import sharp from 'sharp';
import { MARKERS } from '../src/lib/windowMarkers.mjs';

const repository = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const outputFolder = path.join(repository, 'website', 'src', 'generated', 'pictures');
const SAMPLE_CITIES = 'micropolis-presentation-client/src/main/resources/cities';
const SCENARIOS = 'micropolis-presentation-client/src/main/resources/scenarios';

// The screenshots come at the resolution of the game. Enlarged by whole pixels here, the browser can shrink them
// smoothly to any display size; scaled by the browser from the original size, they would look ragged.
const UPSCALE = 2;
// Shown in tile size, or only the source of the preview picture.
const UNSCALED = ['footer-strip', 'og-source'];

const placeholders = process.argv.includes('--placeholders');
const jarArgument = process.argv.slice(2).find((argument) => !argument.startsWith('--'));

function findJar() {
  if (jarArgument) {
    return path.resolve(jarArgument);
  }
  const jars = readdirSync(path.join(repository, 'build', 'libs')).filter((name) => /^micropolis-[\d.]+\.jar$/.test(name));
  if (jars.length === 0) {
    throw new Error('No build/libs/micropolis-<version>.jar: build the game first (./gradlew shadowJar)');
  }
  return path.join(repository, 'build', 'libs', jars.sort().at(-1));
}

/** One picture: the city to load, the steps to play on, optional commands and the screenshot. */
const PICTURES = [
  { name: 'hero', city: `${SAMPLE_CITIES}/kowloon.cty`, steps: 20, shot: { x: 10, y: 10, width: 90, height: 36, zoom: 16 } },
  { name: 'hero-mobile', city: `${SAMPLE_CITIES}/kowloon.cty`, steps: 20, shot: { x: 10, y: 10, width: 36, height: 36, zoom: 16 } },
  { name: 'og-source', city: `${SAMPLE_CITIES}/kowloon.cty`, steps: 20, shot: { x: 22, y: 12, width: 75, height: 40, zoom: 16 } },
  { name: 'card-build', city: `${SAMPLE_CITIES}/haight.cty`, steps: 20, shot: { x: 40, y: 30, width: 24, height: 24, zoom: 16 } },
  { name: 'card-disasters', city: `${SAMPLE_CITIES}/kobe.cty`, steps: 5, before: [{ command: 'disaster', disaster: 'EARTHQUAKE' }, { command: 'step', steps: 40, stops: [] }], shot: { x: 50, y: 34, width: 24, height: 24, zoom: 16 } },
  { name: 'card-scenarios', city: `${SCENARIOS}/dullsville.cty`, steps: 5, shot: { x: 30, y: 30, width: 24, height: 24, zoom: 16 } },
  { name: 'card-overlays', city: `${SAMPLE_CITIES}/yokohama.cty`, steps: 40, shot: { view: 'MINIMAP', overlay: 'POPDEN_OVERLAY' } },
  { name: 'gallery-fire', city: `${SAMPLE_CITIES}/kobe.cty`, steps: 5, before: [{ command: 'disaster', disaster: 'EARTHQUAKE' }, { command: 'step', steps: 60, stops: [] }], shot: { x: 40, y: 30, width: 28, height: 28, zoom: 16 } },
  { name: 'gallery-power', city: `${SAMPLE_CITIES}/yokohama.cty`, steps: 40, shot: { view: 'MINIMAP', overlay: 'POWER_OVERLAY' } },
  { name: 'gallery-traffic', city: `${SAMPLE_CITIES}/kowloon.cty`, steps: 40, shot: { view: 'MINIMAP', overlay: 'TRAFFIC_OVERLAY' } },
  { name: 'footer-strip', city: `${SAMPLE_CITIES}/haight.cty`, steps: 20, shot: { x: 40, y: 30, width: 60, height: 2, zoom: 16 } },
];

function commandsFor(picture) {
  return [
    { command: 'load', seed: 1, file: picture.city },
    { command: 'step', steps: picture.steps, stops: [] },
    ...(picture.before ?? []),
    { command: 'screenshot', ...picture.shot },
    { command: 'quit' },
  ];
}

function takePicture(jar, picture) {
  const reportFolder = mkdtempSync(path.join(tmpdir(), 'micropolis-site-'));
  try {
    const run = spawnSync(
      'java',
      ['-Djava.awt.headless=true', '-cp', jar, 'micropolisj.presentation.playtest.Playtest', '--report', reportFolder],
      { cwd: repository, input: commandsFor(picture).map((c) => JSON.stringify(c)).join('\n') + '\n', encoding: 'utf8' },
    );
    const answer = run.stdout
      .split('\n')
      .filter((line) => line.startsWith('{'))
      .map((line) => JSON.parse(line))
      .find((parsed) => parsed.result?.file);
    if (run.status !== 0 || !answer) {
      throw new Error(`Playtest failed for ${picture.name}:\n${run.stdout}\n${run.stderr}`);
    }
    copyFileSync(answer.result.file, path.join(outputFolder, `${picture.name}.png`));
  } finally {
    rmSync(reportFolder, { recursive: true, force: true });
  }
}

async function enlarge(picture) {
  const file = path.join(outputFolder, `${picture.name}.png`);
  const { width } = await sharp(file).metadata();
  const enlarged = await sharp(file).resize({ width: width * UPSCALE, kernel: 'nearest' }).png().toBuffer();
  await sharp(enlarged).toFile(file);
}

/** The committed screenshot of the main window with the numbered markers of src/lib/windowMarkers.mjs, shared by all languages. */
async function annotateWindow() {
  const radius = 22;
  const circles = MARKERS.map(
    ({ number, x, y }) =>
      `<circle cx="${x}" cy="${y}" r="${radius}" fill="#c0392b" stroke="#fff" stroke-width="4"/>` +
      `<text x="${x}" y="${y + 9}" font-family="DejaVu Sans, sans-serif" font-size="26" font-weight="bold" fill="#fff" text-anchor="middle">${number}</text>`,
  ).join('');
  const overlay = Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" width="2560" height="1600">${circles}</svg>`);
  await sharp(path.join(repository, 'website', 'src', 'screenshots', 'window.webp'))
    .composite([{ input: overlay }])
    .png({ compressionLevel: 9 })
    .toFile(path.join(outputFolder, 'window-annotated.png'));
}

mkdirSync(outputFolder, { recursive: true });
mkdirSync(path.join(repository, 'website', 'public'), { recursive: true }); // empty in a fresh checkout: its files are generated
// The logo is the editable master of the game; the site only shows a copy of it.
copyFileSync(path.join(repository, 'packaging', 'icons', 'micropolis.svg'), path.join(repository, 'website', 'public', 'logo.svg'));
const previewFile = path.join(repository, 'website', 'public', 'preview.png');

/** A grey picture of the size the screenshot would have: whole tiles at the zoom, or a panel-sized one. */
function writePlaceholder(picture) {
  const { width, height, zoom } = picture.shot;
  return sharp({
    create: {
      width: width && zoom ? width * zoom : 400,
      height: height && zoom ? height * zoom : 300,
      channels: 3,
      background: '#5a6470',
    },
  })
    .png()
    .toFile(path.join(outputFolder, `${picture.name}.png`));
}

if (placeholders) {
  await Promise.all(PICTURES.map(writePlaceholder));
  await sharp(path.join(outputFolder, 'og-source.png')).extract({ left: 0, top: 0, width: 1200, height: 630 }).toFile(previewFile);
} else {
  const jar = findJar();
  for (const picture of PICTURES) {
    takePicture(jar, picture);
    console.log(`picture ${picture.name}`);
  }
  // Preview picture for link cards: 1200 × 630 pixels, cut from the 1200 × 640 section of the city.
  await sharp(path.join(outputFolder, 'og-source.png')).extract({ left: 0, top: 0, width: 1200, height: 630 }).toFile(previewFile);
}
rmSync(path.join(outputFolder, 'og-source.png'));
await annotateWindow();
await Promise.all(PICTURES.filter((picture) => !UNSCALED.includes(picture.name)).map(enlarge));
console.log(`done: ${readdirSync(outputFolder).length} pictures in ${path.relative(repository, outputFolder)}`);
