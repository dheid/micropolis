// Films the map effects with the headless playtest of the game (docs/PLAYTESTING.md, section Films), so that new videos
// are one command away whenever the effects change. Needs a built game and ffmpeg.
//
// Usage: node scripts/generate-clips.mjs [path/to/micropolis.jar] [--only name,name] [--publish]
// Without a JAR it takes the newest build/libs/micropolis-*.jar of the repository. The videos go to build/clips.
// With --publish the clips that the website and the README show are written to website/src/clips too, and the banner of
// the README with the social preview of the repository to docs/images.
// Films are drawn without a graphics card and take minutes; the clips are filmed side by side.
import { execFileSync, spawn } from 'node:child_process';
import { copyFileSync, mkdirSync, mkdtempSync, readdirSync, rmSync } from 'node:fs';
import { availableParallelism, tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { drawSocialPreview } from './social-preview.mjs';

const repository = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const outputFolder = path.join(repository, 'build', 'clips');
const SAMPLE_CITIES = 'micropolis-presentation-client/src/main/resources/cities';
const publishFolder = path.join(repository, 'website', 'src', 'clips');
/** The clips of the start page and the README. */
const PUBLISHED = ['water', 'fire', 'nature', 'industry'];
/** The clip at the top of the README, which is also the background of the social preview. */
const BANNER = 'downtown';
const bannerFolder = path.join(repository, 'docs', 'images');

/** 24 simulation steps are 6 seconds of film at normal speed. */
const STEPS = 24;

const args = process.argv.slice(2);
const publishAt = args.indexOf('--publish');
const publish = publishAt >= 0 && args.splice(publishAt, 1).length > 0;
const onlyAt = args.indexOf('--only');
const only = onlyAt < 0 ? null : args.splice(onlyAt, 2)[1].split(',');
const jarArgument = args[0];

/**
 * One clip: the city, the effects to show, the section of the map in tiles and the pixels per tile. `before` runs
 * ahead of the film, `tool` while it runs, `time` sets the light of the day and `seed` the random numbers of the city.
 */
const CLIPS = [
  { name: 'water', city: 'yokohama', x: 30, y: 30, width: 30, height: 20, zoom: 24, effects: ['WATER_SHIMMER', 'WATER_MIRROR', 'WATER_DEPTH', 'SURF', 'SOFT_BORDERS'] },
  { name: 'traffic', city: 'kowloon', x: 34, y: 58, width: 30, height: 20, zoom: 24, effects: ['DRIVING_CARS', 'SMOOTH_SPRITES'], before: [{ command: 'step', steps: 200, stops: [] }] },
  { name: 'nature', city: 'kowloon', x: 34, y: 22, width: 30, height: 20, zoom: 24, effects: ['SWAYING_TREES', 'WILDLIFE', 'CLOUD_SHADOWS', 'GROUND_VARIATION'] },
  { name: 'industry', city: 'kobe', x: 4, y: 70, width: 30, height: 20, zoom: 24, effects: ['CHIMNEY_SMOKE', 'SMOG', 'HEAT_HAZE'] },
  { name: 'night', city: 'kowloon', x: 34, y: 40, width: 30, height: 20, zoom: 24, effects: ['NIGHT_LOOK', 'NIGHT_LIGHTS', 'GLOW', 'DARK_WITHOUT_POWER'] },
  { name: BANNER, city: 'kobe', x: 40, y: 48, width: 40, height: 20, zoom: 32, effects: ['NIGHT_LOOK', 'NIGHT_LIGHTS', 'GLOW', 'DRIVING_CARS', 'SMOOTH_SPRITES', 'SOFT_BORDERS'], before: [{ command: 'step', steps: 200, stops: [] }] },
  { name: 'fire', city: 'kobe', x: 40, y: 30, width: 30, height: 20, zoom: 24, effects: ['FIRE_LIGHT', 'DISASTER_EFFECTS', 'NIGHT_LOOK', 'SMOG'], before: [{ command: 'disaster', disaster: 'EARTHQUAKE' }, { command: 'step', steps: 60, stops: [] }] },
  { name: 'flood', city: 'kobe', seed: 3, x: 14, y: 86, width: 22, height: 14, zoom: 32, effects: ['FLOOD_ANIMATION', 'WATER_SHIMMER', 'DISASTER_EFFECTS'], before: [{ command: 'disaster', disaster: 'FLOOD' }, { command: 'step', steps: 30, stops: [] }] },
  { name: 'building', city: 'kobe', x: 52, y: 17, width: 30, height: 20, zoom: 24, effects: ['BUILD_FEEDBACK', 'GROWTH_SPARKLES'], tool: { command: 'tool', tool: 'RESIDENTIAL', x: 66, y: 27 } },
];

function findJar() {
  if (jarArgument) {
    return path.resolve(jarArgument);
  }
  const libs = path.join(repository, 'build', 'libs');
  const jars = readdirSync(libs).filter((name) => /^micropolis-[\d.]+\.jar$/.test(name));
  if (jars.length === 0) {
    throw new Error('No build/libs/micropolis-<version>.jar: build the game first (./gradlew shadowJar)');
  }
  return path.join(libs, jars.sort().at(-1));
}

function commandsFor(clip) {
  const { name, city, seed = 1, before = [], ...film } = clip;
  return [
    { command: 'load', seed, file: path.join(SAMPLE_CITIES, `${city}.cty`) },
    ...before,
    { command: 'film', steps: STEPS, name, ...film },
  ];
}

/**
 * Writes what the pages show of a video: the video itself, a still picture that stands for it until it is played, and
 * an animation for the README, which cannot play a video of the repository.
 */
function publishClip(name, video) {
  const still = ['-frames:v', '1', '-c:v', 'libwebp', '-lossless', '1'];
  const animation = ['-vf', 'fps=12,crop=480:320', '-c:v', 'libwebp_anim', '-quality', '60', '-compression_level', '6', '-loop', '0'];
  const ffmpeg = (options, file) =>
    execFileSync('ffmpeg', ['-v', 'error', '-y', '-i', video, ...options, path.join(publishFolder, file)]);
  copyFileSync(video, path.join(publishFolder, `${name}.mp4`));
  ffmpeg(still, `${name}-still.webp`);
  ffmpeg(animation, `${name}.webp`);
}

/** Writes the banner of the README, a still of it for readers who want less motion, and the social preview. */
async function publishBanner(video) {
  const scale = 'scale=960:-1:flags=lanczos';
  const still = path.join(bannerFolder, 'banner-still.webp');
  const ffmpeg = (options, file) => execFileSync('ffmpeg', ['-v', 'error', '-y', ...options, file]);
  ffmpeg(['-i', video, '-vf', `fps=12,${scale}`, '-c:v', 'libwebp_anim', '-quality', '60', '-compression_level', '6', '-loop', '0'], path.join(bannerFolder, 'banner.webp'));
  ffmpeg(['-ss', '3', '-i', video, '-vf', scale, '-frames:v', '1', '-c:v', 'libwebp', '-quality', '90'], still);
  const scene = path.join(outputFolder, `${BANNER}-scene.png`);
  ffmpeg(['-ss', '3', '-i', video, '-frames:v', '1'], scene);
  await drawSocialPreview(scene, path.join(bannerFolder, 'social-preview.png'));
}

/** Films one clip in a report folder of its own and keeps the video. */
function filmClip(jar, clip) {
  const folder = mkdtempSync(path.join(tmpdir(), 'micropolis-clip-'));
  const playtest = spawn(
    'java',
    ['--enable-native-access=ALL-UNNAMED', '-cp', jar, 'micropolisj.presentation.playtest.Playtest', '--report', folder],
    { cwd: repository, stdio: ['pipe', 'pipe', 'inherit'] },
  );
  let answers = '';
  playtest.stdout.on('data', (data) => (answers += data));
  playtest.stdin.end(commandsFor(clip).map((command) => JSON.stringify(command)).join('\n') + '\n');
  return new Promise((resolve, reject) => {
    playtest.on('error', reject);
    playtest.on('close', async () => {
      const error = answers.split('\n').find((line) => line.includes('"title"'));
      try {
        if (error) {
          throw new Error(`${clip.name}: ${error}`);
        }
        const video = path.join(outputFolder, `${clip.name}.mp4`);
        copyFileSync(path.join(folder, `${clip.name}.mp4`), video);
        console.log(video);
        if (publish && PUBLISHED.includes(clip.name)) {
          publishClip(clip.name, video);
        }
        if (publish && clip.name === BANNER) {
          await publishBanner(video);
        }
        resolve();
      } catch (failure) {
        reject(failure);
      } finally {
        rmSync(folder, { recursive: true, force: true });
      }
    });
  });
}

const jar = findJar();
const wanted = CLIPS.filter((clip) => !only || only.includes(clip.name));
mkdirSync(outputFolder, { recursive: true });
if (publish) {
  mkdirSync(publishFolder, { recursive: true });
}

const queue = [...wanted];
const workers = Math.max(1, Math.floor(availableParallelism() / 2));
await Promise.all(
  Array.from({ length: Math.min(workers, queue.length) }, async () => {
    for (let clip = queue.shift(); clip; clip = queue.shift()) {
      await filmClip(jar, clip);
    }
  }),
);
