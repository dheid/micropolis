package micropolisj.presentation.client.maplook.motion;

import lombok.AccessLevel;
import lombok.Getter;

/**
 * The living puffs of smoke: where each started in tiles of the map, how it drifts and how old it
 * is. A fixed number, so that nothing is allocated while the game runs.
 */
final class SmokePuffs {
  private final float[] startsX;
  private final float[] startsY;
  private final float[] drifts;
  private final int[] ages;

  /** The number of living puffs. */
  @Getter(AccessLevel.PACKAGE)
  private int count;

  SmokePuffs(int capacity) {
    startsX = new float[capacity];
    startsY = new float[capacity];
    drifts = new float[capacity];
    ages = new int[capacity];
  }

  /** Adds a puff that started at a point of the map, unless there is no room for it. */
  void add(float tileX, float tileY, float tilesPerSecond, int ageMillis) {
    if (count == startsX.length) {
      return;
    }
    startsX[count] = tileX;
    startsY[count] = tileY;
    drifts[count] = tilesPerSecond;
    ages[count] = ageMillis;
    count++;
  }

  /** Makes every puff older and drops those that lived for {@code lifeMillis}. */
  void advance(int millis, int lifeMillis) {
    int i = 0;
    while (i < count) {
      ages[i] += millis;
      if (ages[i] >= lifeMillis) {
        count--;
        startsX[i] = startsX[count];
        startsY[i] = startsY[count];
        drifts[i] = drifts[count];
        ages[i] = ages[count];
      } else {
        i++;
      }
    }
  }

  float startX(int index) {
    return startsX[index];
  }

  float startY(int index) {
    return startsY[index];
  }

  float drift(int index) {
    return drifts[index];
  }

  int age(int index) {
    return ages[index];
  }
}
