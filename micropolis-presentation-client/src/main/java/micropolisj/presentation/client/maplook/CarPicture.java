package micropolisj.presentation.client.maplook;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The few pixels of a car, turned to its direction, with its lights at night. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CarPicture {
  static final int HEADLIGHT = 0xFFFFF4B0;
  static final int TAIL_LIGHT = 0xFFFF2020;

  private static final int TILE_PIXELS = 16;
  private static final int LENGTH = 3;
  private static final int WIDTH = 2;

  /** Draws a car at x and y in tiles of the map into {@code sink}. */
  public static void draw(
      float x, float y, Heading heading, int argb, boolean night, PixelSink sink) {
    boolean upright = heading.getDx() == 0;
    int width = upright ? WIDTH : LENGTH;
    int height = upright ? LENGTH : WIDTH;
    int left = Math.round(x * TILE_PIXELS - width / 2f);
    int top = Math.round(y * TILE_PIXELS - height / 2f);
    sink.rect(left, top, width, height, argb);
    if (night) {
      lights(left, top, width, height, heading, HEADLIGHT, sink);
      lights(left, top, width, height, heading.opposite(), TAIL_LIGHT, sink);
    }
  }

  // one pixel at each corner, just beyond the side of the car that faces towards
  private static void lights(
      int left, int top, int width, int height, Heading towards, int argb, PixelSink sink) {
    if (towards.getDx() == 0) {
      int row = towards.getDy() < 0 ? top - 1 : top + height;
      sink.rect(left, row, 1, 1, argb);
      sink.rect(left + width - 1, row, 1, 1, argb);
    } else {
      int column = towards.getDx() < 0 ? left - 1 : left + width;
      sink.rect(column, top, 1, 1, argb);
      sink.rect(column, top + height - 1, 1, 1, argb);
    }
  }
}
