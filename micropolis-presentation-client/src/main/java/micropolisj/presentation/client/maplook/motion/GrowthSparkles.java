package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * The answer of the map to a zone that grew: a few small sparkles that rise over it and fade, and
 * one soft gray puff that sinks over a zone that declined. It is told which tile changed ({@link
 * #tileChanged}) and compares it with the tile it remembers, so that it never asks the engine and
 * changes nothing in the city. At most {@link #MAX_PER_SECOND} zones in view get an effect each
 * second, so that a loaded city or a fast game does not flood the screen. Loading or switching the
 * city is no growth: {@link #restart} remembers the new tiles. The particles are those of the map
 * (in tiles), so that they stay over their zone when the view scrolls; nothing is allocated after
 * the construction except when the size of the city changes.
 */
public final class GrowthSparkles implements ParticleSource {
  /** How many sparkles rise over a zone that grew. */
  public static final int SPARKLES = 5;

  /** How far the sparkles rise, in tiles. */
  public static final float RISE_TILES = 1.5f;

  /** How long a sparkle or a puff lasts, from its start until it is gone. */
  public static final int LIFE_MILLIS = 900;

  /** The most zones that get an effect each second. */
  public static final int MAX_PER_SECOND = 8;

  /** How far a puff of a declined zone sinks, in tiles. */
  static final float SINK_TILES = 0.8f;

  private static final float SPARKLE_SIZE = 3;
  private static final float PUFF_SIZE = 7;
  private static final int SPARKLE_ALPHA = 230;
  private static final int PUFF_ALPHA = 150;
  private static final int SPARKLE_RGB = 0xFFE680;
  private static final int PUFF_RGB = 0x9A9A9A;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIXTEENTHS = 16f;
  private static final float MILLIS_PER_SECOND = 1000f;
  private static final float HALF = 0.5f;

  /** How far sparkles start from the middle of a zone, in tiles, to either side. */
  private static final float SPREAD = 1.2f;

  /** How fast the sparkles drift sideways at most, in tiles a second. */
  private static final float DRIFT = 0.3f;

  /** The tiles around a zone that are still counted as in view, because the zone is 3 wide. */
  private static final int MARGIN_TILES = 2;

  private static final int CAPACITY = 3 * MAX_PER_SECOND;

  private final Supplier<? extends TileView> tiles;
  private final MapView view;
  private final RandomGenerator random;
  private final SmokePuffs sparkles = new SmokePuffs(CAPACITY * SPARKLES);
  private final SmokePuffs puffs = new SmokePuffs(CAPACITY);
  private char[] remembered = new char[0];
  private int columns;
  private float allowance = MAX_PER_SECOND;

  public GrowthSparkles(Supplier<? extends TileView> tiles, MapView view, RandomGenerator random) {
    this.tiles = checkNotNull(tiles);
    this.view = checkNotNull(view);
    this.random = checkNotNull(random);
    restart();
  }

  /** Remembers the tiles of the city as they are now and drops all sparkles. */
  public void restart() {
    TileView map = tiles.get();
    columns = map.getWidth();
    if (remembered.length != columns * map.getHeight()) {
      remembered = new char[columns * map.getHeight()];
    }
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < columns; x++) {
        remembered[y * columns + x] = map.getTile(x, y);
      }
    }
    advance(LIFE_MILLIS);
  }

  /**
   * Tells that the tile at {@code x} and {@code y} changed. A zone in view whose center now shows a
   * denser or sparser building than the remembered tile gets its effect, if one is left.
   */
  public void tileChanged(int x, int y) {
    TileView map = tiles.get();
    if (!map.testBounds(x, y) || map.getWidth() != columns) {
      return;
    }
    char before = remembered[y * columns + x];
    char after = map.getTile(x, y);
    if (before == after) {
      return;
    }
    remembered[y * columns + x] = after;
    ZoneChange change = ZoneLevels.changeBetween(before, after);
    if (change != ZoneChange.SAME && allowance >= 1 && isInView(x, y)) {
      allowance--;
      float middleX = x + HALF;
      float middleY = y + HALF;
      if (change == ZoneChange.GREW) {
        for (int i = 0; i < SPARKLES; i++) {
          sparkles.add(
              middleX + (random.nextFloat() * 2 - 1) * SPREAD,
              middleY - HALF + (random.nextFloat() - HALF) * HALF,
              (random.nextFloat() * 2 - 1) * DRIFT,
              0);
        }
      } else {
        puffs.add(middleX, middleY, 0, 0);
      }
    }
  }

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    allowance = Math.min(MAX_PER_SECOND, allowance + millis * MAX_PER_SECOND / MILLIS_PER_SECOND);
    sparkles.advance(millis, LIFE_MILLIS);
    puffs.advance(millis, LIFE_MILLIS);
  }

  @Override
  public boolean isSettled() {
    return sparkles.getCount() == 0 && puffs.getCount() == 0;
  }

  @Override
  public void forEach(ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    for (int i = 0; i < sparkles.getCount(); i++) {
      float progress = sparkles.age(i) / (float) LIFE_MILLIS;
      show(
          sink,
          sparkles.startX(i) + sparkles.drift(i) * sparkles.age(i) / MILLIS_PER_SECOND,
          sparkles.startY(i) - RISE_TILES * progress,
          SPARKLE_SIZE * (1 - HALF * progress),
          Math.round(SPARKLE_ALPHA * (1 - progress)) << ALPHA_SHIFT | SPARKLE_RGB);
    }
    for (int i = 0; i < puffs.getCount(); i++) {
      float progress = puffs.age(i) / (float) LIFE_MILLIS;
      show(
          sink,
          puffs.startX(i),
          puffs.startY(i) + SINK_TILES * progress,
          PUFF_SIZE * (1 + progress),
          Math.round(PUFF_ALPHA * (1 - progress)) << ALPHA_SHIFT | PUFF_RGB);
    }
  }

  private boolean isInView(int x, int y) {
    float size = view.getTileSize();
    float left = x * size - view.getOriginX();
    float top = y * size - view.getOriginY();
    float margin = MARGIN_TILES * size;
    return left >= -margin
        && top >= -margin
        && left <= view.getWidth() + margin
        && top <= view.getHeight() + margin;
  }

  /** Gives a particle at a place in tiles to the sink, if it is in view. */
  private void show(ParticleSink sink, float tileX, float tileY, float size, int argb) {
    float edge = size * view.getTileSize() / SIXTEENTHS;
    float left = tileX * view.getTileSize() - view.getOriginX() - edge / 2;
    float top = tileY * view.getTileSize() - view.getOriginY() - edge / 2;
    if (left + edge >= 0 && top + edge >= 0 && left <= view.getWidth() && top <= view.getHeight()) {
      sink.dot(left / view.getWidth(), top / view.getHeight(), size, argb);
    }
  }
}
