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
 * Soft puffs of smoke that rise from the chimneys of working coal power plants and industrial zones
 * in view, drift with the wind and fade. Each chimney sends one puff every {@link #PUFF_MILLIS},
 * and no more than {@link #MAX_CHIMNEYS} chimneys do, the nearest to the middle of the view. The
 * puffs are particles of the map (in tiles), so that they stay with their chimney when the view
 * scrolls; a chimney out of view sends none. It reads the city and never changes it, so the
 * simulation is the same with or without smoke (AGENTS.md 6.1), and it allocates nothing after its
 * construction.
 */
@RequiredArgsConstructor
public final class ChimneySmoke implements ParticleSource {
  /** Time between two puffs of one chimney. */
  public static final int PUFF_MILLIS = 900;

  /** The most chimneys that send smoke at a time. */
  public static final int MAX_CHIMNEYS = 40;

  /** How far a puff rises in its life, in tiles. */
  public static final int RISE_TILES = 2;

  /** How long a puff lasts, from its start until it is gone. */
  public static final int LIFE_MILLIS = 3000;

  /** The size of a young puff in tile pixels, where 16 is one tile. */
  static final float YOUNG_SIZE = 3;

  /** The size of a puff that is about to vanish in tile pixels. */
  static final float OLD_SIZE = 10;

  /** The opacity of a young puff, 0 to 255. */
  static final int YOUNG_ALPHA = 150;

  private static final int SMOKE_RGB = 0xD2D2D2;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIXTEENTHS = 16f;
  private static final float MILLIS_PER_SECOND = 1000f;

  /** The wind that pushes the smoke to the right, in tiles a second. */
  private static final float WIND = 0.35f;

  /** How much the wind differs from puff to puff, in tiles a second. */
  private static final float GUST = 0.15f;

  /**
   * Spreads the first puffs of different chimneys over the interval, so that they do not puff
   * alike.
   */
  private static final int PHASE_PER_COLUMN = 37;

  private static final int PHASE_PER_ROW = 91;

  /** Room for the puffs of every chimney at a time, plus those of chimneys that left the view. */
  private static final int CAPACITY = MAX_CHIMNEYS * (LIFE_MILLIS / PUFF_MILLIS + 2);

  /** The tiles of the city at the time, and the part of them that the view shows. */
  private final Supplier<? extends TileView> tiles;

  private final MapView view;
  private final RandomGenerator random;
  private final NearestChimneys chimneys = new NearestChimneys(MAX_CHIMNEYS);
  private final SmokePuffs puffs = new SmokePuffs(CAPACITY);
  private long elapsed;

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    puffs.advance(millis, LIFE_MILLIS);
    findChimneys();
    sendPuffs(millis);
    elapsed += millis;
  }

  /** Gives each puff that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    for (int i = 0; i < puffs.getCount(); i++) {
      show(i, sink);
    }
  }

  private void show(int index, ParticleSink sink) {
    int ageMillis = puffs.age(index);
    float progress = ageMillis / (float) LIFE_MILLIS;
    float tileX = puffs.startX(index) + puffs.drift(index) * ageMillis / MILLIS_PER_SECOND;
    float tileY = puffs.startY(index) - RISE_TILES * progress;
    float size = YOUNG_SIZE + (OLD_SIZE - YOUNG_SIZE) * progress;
    float edge = size * view.getTileSize() / SIXTEENTHS;
    float left = tileX * view.getTileSize() - view.getOriginX() - edge / 2;
    float top = tileY * view.getTileSize() - view.getOriginY() - edge / 2;
    if (left + edge < 0 || top + edge < 0 || left > view.getWidth() || top > view.getHeight()) {
      return;
    }
    int alpha = Math.round(YOUNG_ALPHA * (1 - progress));
    sink.dot(
        left / view.getWidth(), top / view.getHeight(), size, alpha << ALPHA_SHIFT | SMOKE_RGB);
  }

  /** Looks for the chimneys that are in view, the nearest to its middle first. */
  private void findChimneys() {
    TileView map = tiles.get();
    int tileSize = view.getTileSize();
    int firstColumn = Math.max(0, Math.floorDiv(view.getOriginX(), tileSize));
    int lastColumn =
        Math.min(
            map.getWidth() - 1, Math.floorDiv(view.getOriginX() + view.getWidth() - 1, tileSize));
    int firstRow = Math.max(0, Math.floorDiv(view.getOriginY(), tileSize));
    int lastRow =
        Math.min(
            map.getHeight() - 1, Math.floorDiv(view.getOriginY() + view.getHeight() - 1, tileSize));
    chimneys.startAt(
        Math.floorDiv(view.getOriginX() + view.getWidth() / 2, tileSize),
        Math.floorDiv(view.getOriginY() + view.getHeight() / 2, tileSize));
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        if (ChimneyTiles.isChimney(map.getTile(column, row))) {
          chimneys.offer(column, row);
        }
      }
    }
  }

  /** Lets each chimney that passes a multiple of its interval in these milliseconds send a puff. */
  private void sendPuffs(int millis) {
    for (int i = 0; i < chimneys.getSize(); i++) {
      int column = chimneys.tileX(i);
      int row = chimneys.tileY(i);
      long phase = Math.floorMod(column * PHASE_PER_COLUMN + row * PHASE_PER_ROW, PUFF_MILLIS);
      long before = (elapsed + phase) / PUFF_MILLIS;
      long after = (elapsed + millis + phase) / PUFF_MILLIS;
      if (after > before) {
        float gust = (random.nextFloat() * 2 - 1) * GUST;
        puffs.add(
            column + ChimneyTiles.SOURCE_X / SIXTEENTHS,
            row + ChimneyTiles.SOURCE_Y / SIXTEENTHS,
            WIND + gust,
            (int) ((elapsed + millis + phase) % PUFF_MILLIS));
      }
    }
  }
}
