package micropolisj.presentation.client.maplook.motion;

/**
 * The bounces that are running: the tiles of each area and its age. A fixed number, so that nothing
 * is allocated while the game runs; a new bounce replaces the oldest when there is no room.
 */
final class BuildBounces {
  private final int[] xs;
  private final int[] ys;
  private final int[] widths;
  private final int[] heights;
  private final int[] ages;
  private int count;

  BuildBounces(int capacity) {
    xs = new int[capacity];
    ys = new int[capacity];
    widths = new int[capacity];
    heights = new int[capacity];
    ages = new int[capacity];
  }

  boolean isEmpty() {
    return count == 0;
  }

  void start(int x, int y, int width, int height) {
    if (count == xs.length) {
      remove(0);
    }
    xs[count] = x;
    ys[count] = y;
    widths[count] = width;
    heights[count] = height;
    ages[count] = 0;
    count++;
  }

  /** Makes every bounce older and drops those that are over. */
  void advance(int millis) {
    int i = 0;
    while (i < count) {
      ages[i] += millis;
      if (ages[i] >= BuildBounce.BOUNCE_MILLIS) {
        remove(i);
      } else {
        i++;
      }
    }
  }

  void forEach(BounceSink sink) {
    for (int i = 0; i < count; i++) {
      sink.bounce(xs[i], ys[i], widths[i], heights[i], BuildBounce.scaleAt(ages[i]));
    }
  }

  // keeps the order, so that the oldest stays first
  private void remove(int index) {
    int behind = count - index - 1;
    System.arraycopy(xs, index + 1, xs, index, behind);
    System.arraycopy(ys, index + 1, ys, index, behind);
    System.arraycopy(widths, index + 1, widths, index, behind);
    System.arraycopy(heights, index + 1, heights, index, behind);
    System.arraycopy(ages, index + 1, ages, index, behind);
    count--;
  }
}
