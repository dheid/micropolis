package micropolisj.presentation.client.maplook;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The few pixels of a car, turned to its direction, with its lights at night. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CarPicture {
  static final int HEADLIGHT = 0xFFFFF4B0;
  static final int TAIL_LIGHT = 0xFFFF2020;
  static final int SHADOW = 0x40000000;
  static final int GLASS = 0xFF1D5560;
  static final int FRONT = 0xFFFFFAF0;

  private static final int TILE_PIXELS = 16;
  private static final int FINE_TILE_PIXELS = 32;
  private static final int WHEEL = 0xFF22223A;
  private static final int CHANNEL = 0xFF;
  private static final int OPAQUE = 0xFF000000;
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

  /**
   * Draws a car at x and y in tiles of the map into {@code sink}, shaped as the painted ones of the
   * modern traffic with their roof, windows and front, in the pixels of tiles of 32.
   */
  public static void drawRoofed(
      float x, float y, Heading heading, int argb, boolean night, PixelSink sink) {
    int middleX = Math.round(x * FINE_TILE_PIXELS);
    int middleY = Math.round(y * FINE_TILE_PIXELS);
    if (heading.getDx() == 0) {
      upright(middleX, middleY, heading.getDy(), argb, sink);
    } else {
      sideways(middleX, middleY, heading.getDx(), argb, sink);
    }
    if (night) {
      beams(middleX, middleY, heading, HEADLIGHT, sink);
      beams(middleX, middleY, heading.opposite(), TAIL_LIGHT, sink);
    }
  }

  // the light edge is above and the dark one below, as the sun stands at the upper left
  private static void sideways(int x, int y, int dx, int argb, PixelSink sink) {
    sink.rect(x - 3, y - 1, 8, 4, SHADOW);
    sink.rect(x - 3, y - 2, 7, 4, argb);
    sink.rect(x - 3, y - 2, 7, 1, lighter(argb));
    sink.rect(x - 3, y + 2, 7, 1, darker(argb));
    sink.rect(x - 2, y + 2, 1, 1, WHEEL);
    sink.rect(x + 2, y + 2, 1, 1, WHEEL);
    sink.rect(x - 1, y - 1, 3, 2, GLASS);
    sink.rect(x + 3 * dx, y - 1, 1, 2, FRONT);
  }

  private static void upright(int x, int y, int dy, int argb, PixelSink sink) {
    sink.rect(x - 2, y - 3, 4, 7, argb);
    sink.rect(x - 2, y - 3, 1, 7, lighter(argb));
    sink.rect(x - 2, y + 4, 4, 1, darker(argb));
    sink.rect(x - 2, y + 4, 1, 1, WHEEL);
    sink.rect(x + 1, y + 4, 1, 1, WHEEL);
    sink.rect(x - 1, dy > 0 ? y : y - 1, 2, 2, GLASS);
    sink.rect(x - 1, y + 3 * dy, 2, 1, FRONT);
  }

  private static void beams(int x, int y, Heading towards, int argb, PixelSink sink) {
    if (towards.getDx() == 0) {
      sink.rect(x - 2, y + 5 * towards.getDy(), 2, 2, argb);
      sink.rect(x, y + 5 * towards.getDy(), 2, 2, argb);
    } else {
      int column = towards.getDx() > 0 ? x + 4 : x - 5;
      sink.rect(column, y - 2, 2, 2, argb);
      sink.rect(column, y + 1, 2, 2, argb);
    }
  }

  // a quarter of the way to white in each channel
  private static int lighter(int argb) {
    int red = (3 * (argb >> 16 & CHANNEL) + CHANNEL + 2) / 4;
    int green = (3 * (argb >> 8 & CHANNEL) + CHANNEL + 2) / 4;
    int blue = (3 * (argb & CHANNEL) + CHANNEL + 2) / 4;
    return OPAQUE | red << 16 | green << 8 | blue;
  }

  // seven tenths of each channel
  private static int darker(int argb) {
    int red = (7 * (argb >> 16 & CHANNEL) + 5) / 10;
    int green = (7 * (argb >> 8 & CHANNEL) + 5) / 10;
    int blue = (7 * (argb & CHANNEL) + 5) / 10;
    return OPAQUE | red << 16 | green << 8 | blue;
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
