package micropolisj.presentation.client.maplook.motion;

import lombok.AccessLevel;
import lombok.Getter;

/**
 * The living dots of the traces: where each started in tiles of the map, how it drifts, how old it
 * is and how long it lasts; its color fades to nothing by the end of its life. A fixed number, so
 * that nothing is allocated while the game runs.
 */
final class TrailDots {
  private static final float MILLIS_PER_SECOND = 1000f;
  private static final int ALPHA_SHIFT = 24;
  private static final int COLOR_MASK = 0xFFFFFF;

  private final float[] startsX;
  private final float[] startsY;
  private final float[] speedsX;
  private final float[] speedsY;
  private final float[] sizes;
  private final int[] colors;
  private final int[] ages;
  private final int[] lives;

  /** The number of living dots. */
  @Getter(AccessLevel.PACKAGE)
  private int count;

  TrailDots(int capacity) {
    startsX = new float[capacity];
    startsY = new float[capacity];
    speedsX = new float[capacity];
    speedsY = new float[capacity];
    sizes = new float[capacity];
    colors = new int[capacity];
    ages = new int[capacity];
    lives = new int[capacity];
  }

  /**
   * Adds a new dot at a point of the map in tiles, drifting in tiles a second, of an edge in tile
   * pixels and a color with the opacity of its start; it is not added when there is no room.
   */
  void add(
      float tileX,
      float tileY,
      float tilesPerSecondX,
      float tilesPerSecondY,
      int lifeMillis,
      float size,
      int argb) {
    if (count == startsX.length) {
      return;
    }
    startsX[count] = tileX;
    startsY[count] = tileY;
    speedsX[count] = tilesPerSecondX;
    speedsY[count] = tilesPerSecondY;
    lives[count] = lifeMillis;
    sizes[count] = size;
    colors[count] = argb;
    ages[count] = 0;
    count++;
  }

  /** Makes every dot older and drops those that reached the end of their life. */
  void advance(int millis) {
    int i = 0;
    while (i < count) {
      ages[i] += millis;
      if (ages[i] >= lives[i]) {
        count--;
        moveLastTo(i);
      } else {
        i++;
      }
    }
  }

  private void moveLastTo(int index) {
    startsX[index] = startsX[count];
    startsY[index] = startsY[count];
    speedsX[index] = speedsX[count];
    speedsY[index] = speedsY[count];
    lives[index] = lives[count];
    sizes[index] = sizes[count];
    colors[index] = colors[count];
    ages[index] = ages[count];
  }

  /** Where the dot is now, in tiles from the left edge of the map. */
  float tileX(int index) {
    return startsX[index] + speedsX[index] * ages[index] / MILLIS_PER_SECOND;
  }

  /** Where the dot is now, in tiles from the top edge of the map. */
  float tileY(int index) {
    return startsY[index] + speedsY[index] * ages[index] / MILLIS_PER_SECOND;
  }

  /** The edge of the dot in tile pixels. */
  float size(int index) {
    return sizes[index];
  }

  /** The color of the dot, less opaque the older it is. */
  int fadedColor(int index) {
    int opacity = colors[index] >>> ALPHA_SHIFT;
    int left = lives[index] - ages[index];
    int alpha = Math.round(opacity * (left / (float) lives[index]));
    return (alpha << ALPHA_SHIFT) | (colors[index] & COLOR_MASK);
  }
}
