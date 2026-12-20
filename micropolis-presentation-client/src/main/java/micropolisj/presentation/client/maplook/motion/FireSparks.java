package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * Sparks that rise from the fires in view, drift sideways and fade. Each fire throws one spark
 * every {@link #SPARK_MILLIS}, and no more than {@link #MAX_FIRES} fires do, the nearest to the
 * middle of the view. The sparks are particles of the map (in tiles), so that they stay with their
 * fire when the view scrolls; a fire out of view throws none. It reads the city and never changes
 * it, so the simulation is the same with or without sparks (AGENTS.md 6.1), and it allocates
 * nothing after its construction.
 */
@RequiredArgsConstructor
public final class FireSparks implements ParticleSource {
  /** Time between two sparks of one fire. */
  public static final int SPARK_MILLIS = 350;

  /** The most fires that throw sparks at a time. */
  public static final int MAX_FIRES = 60;

  /** How far a spark rises in its life, in tiles. */
  public static final int RISE_TILES = 2;

  /** How long a spark lasts, from its start until it is gone. */
  public static final int LIFE_MILLIS = 1200;

  /** The size of a young spark in tile pixels, where 16 is one tile. */
  static final float YOUNG_SIZE = 2;

  /** The size of a spark that is about to die out in tile pixels. */
  static final float OLD_SIZE = 1;

  private static final int SPARK_RGB = 0xFFA030;
  private static final int OPAQUE = 255;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIXTEENTHS = 16f;
  private static final float MILLIS_PER_SECOND = 1000f;

  /** How far from the middle of its tile a spark starts, in tiles. */
  private static final float SCATTER = 0.35f;

  /** The sideways speed of a spark is up to this much either way, in tiles a second. */
  private static final float DRIFT = 0.4f;

  /** Where in its tile a spark starts, in tiles from the top edge of the tile. */
  private static final float START_ROW = 0.3f;

  /** Spreads the first sparks of different fires over the interval, so that they do not match. */
  private static final int PHASE_PER_COLUMN = 53;

  private static final int PHASE_PER_ROW = 17;

  /** Room for the sparks of every fire at a time, plus those of fires that left the view. */
  private static final int CAPACITY = MAX_FIRES * (LIFE_MILLIS / SPARK_MILLIS + 2);

  /** The tiles of the city at the time, and the part of them that the view shows. */
  private final Supplier<? extends TileView> tiles;

  private final MapView view;
  private final RandomGenerator random;
  private final TilesInView inView = new TilesInView();
  private final NearestChimneys fires = new NearestChimneys(MAX_FIRES);
  private final SmokePuffs sparks = new SmokePuffs(CAPACITY);
  private long elapsed;

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    sparks.advance(millis, LIFE_MILLIS);
    findFires();
    throwSparks(millis);
    elapsed += millis;
  }

  @Override
  public boolean isSettled() {
    if (sparks.getCount() > 0) {
      return false;
    }
    TileView map = tiles.get();
    inView.measure(map, view, 0);
    return !inView.anyTile(map, FireLight::isFire);
  }

  /** Gives each spark that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    for (int i = 0; i < sparks.getCount(); i++) {
      show(i, sink);
    }
  }

  private void show(int index, ParticleSink sink) {
    int ageMillis = sparks.age(index);
    float progress = ageMillis / (float) LIFE_MILLIS;
    float tileX = sparks.startX(index) + sparks.drift(index) * ageMillis / MILLIS_PER_SECOND;
    float tileY = sparks.startY(index) - RISE_TILES * progress;
    float size = YOUNG_SIZE + (OLD_SIZE - YOUNG_SIZE) * progress;
    float edge = size * view.getTileSize() / SIXTEENTHS;
    float left = tileX * view.getTileSize() - view.getOriginX() - edge / 2;
    float top = tileY * view.getTileSize() - view.getOriginY() - edge / 2;
    if (left + edge < 0 || top + edge < 0 || left > view.getWidth() || top > view.getHeight()) {
      return;
    }
    int alpha = Math.round(OPAQUE * (1 - progress));
    sink.dot(
        left / view.getWidth(), top / view.getHeight(), size, alpha << ALPHA_SHIFT | SPARK_RGB);
  }

  /** Looks for the fires that are in view, the nearest to its middle first. */
  private void findFires() {
    TileView map = tiles.get();
    inView.measure(map, view, 0);
    fires.startAt(inView.getCenterColumn(), inView.getCenterRow());
    for (int row = inView.getFirstRow(); row <= inView.getLastRow(); row++) {
      for (int column = inView.getFirstColumn(); column <= inView.getLastColumn(); column++) {
        if (FireLight.isFire(map.getTile(column, row))) {
          fires.offer(column, row);
        }
      }
    }
  }

  /** Lets each fire that passes a multiple of its interval in these milliseconds throw a spark. */
  private void throwSparks(int millis) {
    for (int i = 0; i < fires.getSize(); i++) {
      int column = fires.tileX(i);
      int row = fires.tileY(i);
      long phase = Math.floorMod(column * PHASE_PER_COLUMN + row * PHASE_PER_ROW, SPARK_MILLIS);
      long before = (elapsed + phase) / SPARK_MILLIS;
      long after = (elapsed + millis + phase) / SPARK_MILLIS;
      if (after > before) {
        sparks.add(
            column + 0.5f + (random.nextFloat() * 2 - 1) * SCATTER,
            row + START_ROW,
            (random.nextFloat() * 2 - 1) * DRIFT,
            (int) ((elapsed + millis + phase) % SPARK_MILLIS));
      }
    }
  }
}
