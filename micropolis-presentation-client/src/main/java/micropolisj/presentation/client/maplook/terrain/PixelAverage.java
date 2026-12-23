package micropolisj.presentation.client.maplook.terrain;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * Makes a picture smaller so that no pixel of it gets lost: each new pixel is the mean of the area
 * it covers. The mean is that of the light (power 2.2) as in the tile shader, so that thin dark
 * lines on light ground do not turn too dark.
 */
public final class PixelAverage {
  private static final double GAMMA = 2.2;
  private static final int BYTE = 0xFF;
  private static final int ALPHA = 24;
  private static final int RED = 16;
  private static final int GREEN = 8;
  private static final double[] LIGHT = lightOfBytes();

  private PixelAverage() {}

  /**
   * The picture {@code argb} (not premultiplied, row by row) of {@code width} by {@code height}
   * pixels in {@code newWidth} by {@code newHeight} pixels, neither larger than before.
   */
  public static int[] scaledDown(int[] argb, int width, int height, int newWidth, int newHeight) {
    checkArgument(argb.length == width * height, "%s pixels", argb.length);
    checkArgument(newWidth > 0 && newWidth <= width, "A width of %s from %s", newWidth, width);
    checkArgument(newHeight > 0 && newHeight <= height, "A height of %s", newHeight);
    int[] small = new int[newWidth * newHeight];
    for (int row = 0; row < newHeight; row++) {
      for (int column = 0; column < newWidth; column++) {
        small[row * newWidth + column] =
            meanOf(argb, width, height, column, row, newWidth, newHeight);
      }
    }
    return small;
  }

  private static int meanOf(
      int[] argb, int width, int height, int column, int row, int newWidth, int newHeight) {
    int first = argb[row * height / newHeight * width + column * width / newWidth];
    boolean isEven = true;
    double opacity = 0;
    double red = 0;
    double green = 0;
    double blue = 0;
    for (int y = row * height / newHeight; y * newHeight < (row + 1) * height; y++) {
      int rowShare = share(y, row, height, newHeight);
      for (int x = column * width / newWidth; x * newWidth < (column + 1) * width; x++) {
        int color = argb[y * width + x];
        isEven &= color == first;
        double part = (double) rowShare * share(x, column, width, newWidth) * (color >>> ALPHA);
        opacity += part;
        red += part * LIGHT[color >> RED & BYTE];
        green += part * LIGHT[color >> GREEN & BYTE];
        blue += part * LIGHT[color & BYTE];
      }
    }
    if (isEven || opacity == 0) {
      return first;
    }
    return (int) Math.round(opacity / ((double) width * height)) << ALPHA
        | byteOf(red / opacity) << RED
        | byteOf(green / opacity) << GREEN
        | byteOf(blue / opacity);
  }

  // how much of the pixel source of a side of old pixels lies in the pixel index of the same side
  // in fresh pixels, in units of 1 / fresh of a source pixel, so that whole numbers suffice
  private static int share(int source, int index, int old, int fresh) {
    return Math.min((source + 1) * fresh, (index + 1) * old)
        - Math.max(source * fresh, index * old);
  }

  private static int byteOf(double light) {
    return (int) Math.round(BYTE * Math.pow(light, 1 / GAMMA));
  }

  private static double[] lightOfBytes() {
    double[] light = new double[BYTE + 1];
    for (int value = 0; value <= BYTE; value++) {
      light[value] = Math.pow((double) value / BYTE, GAMMA);
    }
    return light;
  }
}
