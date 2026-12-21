package micropolisj.presentation.client.maplook;

import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.OverlayView;

/**
 * The flow lines of a city as a picture for the shader, of ARGB pixels, two for each tile in row
 * order: the first holds what the dashes look like (red the spacing, green the cycles in a period
 * ({@link FlowLines#PERIOD_SECONDS}) and blue the opacity, red and blue as a share of the largest
 * value), the second the axes they run along (red along east and west, green along north and
 * south). A tile without dashes is a transparent pixel pair.
 */
public final class FlowMap {
  /** The pixels of the picture for one tile: its look, then its axes. */
  public static final int PIXELS_PER_TILE = 2;

  private static final int OPAQUE = 0xff000000;
  private static final int CHANNEL_MAX = 255;
  private static final int RED_SHIFT = 16;
  private static final int GREEN_SHIFT = 8;
  private static final int HORIZONTAL = 0xff0000;
  private static final int VERTICAL = 0x00ff00;

  private FlowMap() {}

  /** The pixels of the picture of {@code tiles} with the traffic {@code density}. */
  public static int[] pixels(TileView tiles, OverlayView density) {
    int width = tiles.getWidth();
    int[] pixels = new int[width * tiles.getHeight() * PIXELS_PER_TILE];
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < width; x++) {
        int level = density.valueAt(x, y);
        int axes = level < FlowLines.MIN_DENSITY ? 0 : axesAt(tiles, x, y);
        if (axes != 0) {
          int at = (y * width + x) * PIXELS_PER_TILE;
          pixels[at] = lookOf(level);
          pixels[at + 1] = OPAQUE | axes;
        }
      }
    }
    return pixels;
  }

  private static int lookOf(int density) {
    return OPAQUE
        | channel(FlowLines.spacing(density) / FlowLines.MAX_SPACING) << RED_SHIFT
        | FlowLines.cyclesPerPeriod(density) << GREEN_SHIFT
        | channel(FlowLines.opacity(density));
  }

  private static int channel(float share) {
    return Math.round(share * CHANNEL_MAX);
  }

  private static int axesAt(TileView tiles, int x, int y) {
    int axes = 0;
    for (Heading heading : RoadLanes.ways(tiles, x, y)) {
      axes |= heading.getDx() == 0 ? VERTICAL : HORIZONTAL;
    }
    return axes;
  }
}
