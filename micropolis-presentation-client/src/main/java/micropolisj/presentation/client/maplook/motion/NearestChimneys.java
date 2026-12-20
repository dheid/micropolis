package micropolisj.presentation.client.maplook.motion;

import lombok.AccessLevel;
import lombok.Getter;

/**
 * The chimneys nearest to a point, at most a fixed number, kept in order while the tiles of a view
 * are offered one after the other. It allocates nothing after its construction.
 */
final class NearestChimneys {
  private final int[] x;
  private final int[] y;
  private final long[] distance;

  @Getter(AccessLevel.PACKAGE)
  private int size;

  private int centerX;
  private int centerY;

  NearestChimneys(int capacity) {
    x = new int[capacity];
    y = new int[capacity];
    distance = new long[capacity];
  }

  /** Forgets all chimneys and measures the next ones from this tile. */
  void startAt(int newCenterX, int newCenterY) {
    size = 0;
    centerX = newCenterX;
    centerY = newCenterY;
  }

  /** Keeps the chimney if it is among the nearest ones seen since {@link #startAt}. */
  void offer(int tileX, int tileY) {
    long dx = (long) tileX - centerX;
    long dy = (long) tileY - centerY;
    long squared = dx * dx + dy * dy;
    if (size == x.length && squared >= distance[size - 1]) {
      return;
    }
    int at = Math.min(size, x.length - 1);
    while (at > 0 && distance[at - 1] > squared) {
      x[at] = x[at - 1];
      y[at] = y[at - 1];
      distance[at] = distance[at - 1];
      at--;
    }
    x[at] = tileX;
    y[at] = tileY;
    distance[at] = squared;
    size = Math.min(size + 1, x.length);
  }

  int tileX(int index) {
    return x[index];
  }

  int tileY(int index) {
    return y[index];
  }
}
