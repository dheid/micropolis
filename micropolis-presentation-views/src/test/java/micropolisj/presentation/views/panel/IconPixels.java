package micropolisj.presentation.views.panel;

import java.awt.image.BufferedImage;

/**
 * Counts of pixels in tool icons: alternatingSquares, replaced pixels and the contrast of outlines.
 */
final class IconPixels {

  static final int BLACK = 0xFF000000;
  static final int WHITE = 0xFFFFFFFF;
  static final int FLAT_BACKGROUND = 0xFFDCDCDC;
  private static final double MINIMUM_CONTRAST = 3.0;
  private static final int[][] NEIGHBORS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

  private IconPixels() {}

  /** The number of 2 × 2 squares that alternate between black and white. */
  static int alternatingSquares(BufferedImage image) {
    int count = 0;
    for (int y = 0; y < image.getHeight() - 1; y++) {
      for (int x = 0; x < image.getWidth() - 1; x++) {
        int topLeft = image.getRGB(x, y);
        if (isBlackOrWhite(topLeft)
            && image.getRGB(x + 1, y) == opposite(topLeft)
            && image.getRGB(x, y + 1) == opposite(topLeft)
            && image.getRGB(x + 1, y + 1) == topLeft) {
          count++;
        }
      }
    }
    return count;
  }

  /**
   * The number of pixels that differ and are not a black or white one turned into the flat color.
   */
  static int wronglyChanged(ToolIconPair pair) {
    int count = 0;
    for (int y = 0; y < pair.original().getHeight(); y++) {
      for (int x = 0; x < pair.original().getWidth(); x++) {
        int before = pair.original().getRGB(x, y);
        int after = pair.flat().getRGB(x, y);
        if (before != after && !(isBlackOrWhite(before) && after == FLAT_BACKGROUND)) {
          count++;
        }
      }
    }
    return count;
  }

  /** The share of unchanged pixels next to the replaced ones that contrast with the flat color. */
  static double outlineContrastOnFlat(ToolIconPair pair) {
    return outlineContrast(pair, pair.flat(), FLAT_BACKGROUND);
  }

  /** The same share on the original, where a pixel must contrast with black and white. */
  static double outlineContrastOnCheckerboard(ToolIconPair pair) {
    return outlineContrast(pair, pair.original(), BLACK, WHITE);
  }

  private static double outlineContrast(
      ToolIconPair pair, BufferedImage shown, int... backgrounds) {
    int outline = 0;
    int contrasting = 0;
    for (int y = 0; y < shown.getHeight(); y++) {
      for (int x = 0; x < shown.getWidth(); x++) {
        if (isOutline(pair, x, y)) {
          outline++;
          if (contrastsWithAll(shown.getRGB(x, y), backgrounds)) {
            contrasting++;
          }
        }
      }
    }
    return (double) contrasting / outline;
  }

  private static boolean isOutline(ToolIconPair pair, int x, int y) {
    if (isReplaced(pair, x, y)) {
      return false;
    }
    for (int[] step : NEIGHBORS) {
      if (isReplaced(pair, x + step[0], y + step[1])) {
        return true;
      }
    }
    return false;
  }

  private static boolean isReplaced(ToolIconPair pair, int x, int y) {
    return x >= 0
        && y >= 0
        && x < pair.original().getWidth()
        && y < pair.original().getHeight()
        && pair.original().getRGB(x, y) != pair.flat().getRGB(x, y);
  }

  private static boolean contrastsWithAll(int rgb, int... backgrounds) {
    for (int background : backgrounds) {
      if (Contrast.ratio(rgb, background) < MINIMUM_CONTRAST) {
        return false;
      }
    }
    return true;
  }

  private static boolean isBlackOrWhite(int rgb) {
    return rgb == BLACK || rgb == WHITE;
  }

  private static int opposite(int blackOrWhite) {
    return blackOrWhite == BLACK ? WHITE : BLACK;
  }
}
