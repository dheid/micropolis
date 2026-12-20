package micropolisj.presentation.client.maplook.motion;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.maplook.WaterShimmer;

/**
 * The dust under a helicopter: a ring of dots on the ground every {@link #INTERVAL_MILLIS} that
 * widens and fades, over land only. It allocates nothing after its construction.
 */
@RequiredArgsConstructor
final class RotorWash {
  /** The time between two rings. */
  static final int INTERVAL_MILLIS = 300;

  /** How long a ring lasts. */
  static final int LIFE_MILLIS = 900;

  private static final int DOTS = 8;
  private static final int RGB = 0xC9B48A;
  private static final int OPACITY = 150;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIZE = 2;

  /** How fast a ring widens, in tiles a second. */
  private static final float SPEED = 1.6f;

  private static final int SPRITE_UNITS_PER_TILE = 16;

  private final TrailDots dots;
  private final Supplier<? extends TileView> tiles;
  private int millis;

  /**
   * Lets {@code elapsed} milliseconds pass for a helicopter at a point in sprite units, and makes a
   * ring for each interval that ends, unless the helicopter is over water.
   */
  void stir(float x, float y, int elapsed) {
    millis += elapsed;
    while (millis >= INTERVAL_MILLIS) {
      millis -= INTERVAL_MILLIS;
      if (isOverLand(x, y)) {
        ring(x / SPRITE_UNITS_PER_TILE, y / SPRITE_UNITS_PER_TILE);
      }
    }
  }

  /** The helicopter is gone, so that the next one starts a new interval. */
  void stop() {
    millis = 0;
  }

  private boolean isOverLand(float x, float y) {
    TileView map = tiles.get();
    int column = Math.floorDiv((int) x, SPRITE_UNITS_PER_TILE);
    int row = Math.floorDiv((int) y, SPRITE_UNITS_PER_TILE);
    return map.testBounds(column, row)
        && WaterShimmer.surfaceOf(map.getTile(column, row)) == WaterShimmer.NONE;
  }

  private void ring(float tileX, float tileY) {
    int argb = (OPACITY << ALPHA_SHIFT) | RGB;
    for (int i = 0; i < DOTS; i++) {
      double angle = 2 * Math.PI * i / DOTS;
      float speedX = (float) Math.cos(angle) * SPEED;
      float speedY = (float) Math.sin(angle) * SPEED;
      dots.add(tileX, tileY, speedX, speedY, LIFE_MILLIS, SIZE, argb);
    }
  }
}
