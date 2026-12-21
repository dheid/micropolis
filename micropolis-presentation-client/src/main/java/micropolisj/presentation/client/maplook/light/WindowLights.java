package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.LASTZONE;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.Tiles;
import micropolisj.presentation.client.maplook.NightTint;
import org.jspecify.annotations.Nullable;

/**
 * Whether the windows of a building are lit at night: only while the building has power. The engine
 * keeps the power bit on the center tile of a zone (on a lone house on the house itself), so every
 * tile of a zone reads the bit of its center.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WindowLights {
  /** The power source of a tile without windows. */
  public static final int NO_SOURCE = -1;

  /**
   * The brightness, from 0 to 1, from which a pixel of a building at night is a lit window: the one
   * the night tint leaves lit.
   */
  public static final float WINDOW_LUMA = NightTint.LIGHT_LUMINANCE / 255f;

  /** The share of the red channel that a window without power keeps: that of the walls at night. */
  public static final float UNLIT_RED = NightTint.RED_PERMILLE / 1000f;

  /** The share of the green channel that a window without power keeps. */
  public static final float UNLIT_GREEN = NightTint.GREEN_PERMILLE / 1000f;

  /** The share of the blue channel that a window without power keeps. */
  public static final float UNLIT_BLUE = NightTint.BLUE_PERMILLE / 1000f;

  /** Whether the tile with the number {@code tile} has windows that a tint may leave lit. */
  public static boolean hasWindows(int tile) {
    return tile >= HOUSE && tile <= LASTZONE;
  }

  /**
   * The place whose power bit decides whether the windows of the tile at {@code x} and {@code y}
   * are lit, counted as {@code y * width + x}; {@link #NO_SOURCE} for a tile without windows.
   */
  public static int powerSourceOf(TileView tiles, int x, int y) {
    int tile = tiles.getTile(x, y);
    if (!hasWindows(tile)) {
      return NO_SOURCE;
    }
    @Nullable TileSpec part = Tiles.get(tile);
    if (part == null || part.getOwner() == null) {
      return y * tiles.getWidth() + x;
    }
    int centerX = x - part.getOwnerOffsetX();
    int centerY = y - part.getOwnerOffsetY();
    if (!tiles.testBounds(centerX, centerY)) {
      return y * tiles.getWidth() + x;
    }
    return centerY * tiles.getWidth() + centerX;
  }

  /** Whether the tile has windows and its building has no power, so that they are dark. */
  public static boolean areDark(TileView tiles, int x, int y) {
    int source = powerSourceOf(tiles, x, y);
    if (source == NO_SOURCE) {
      return false;
    }
    int width = tiles.getWidth();
    return !tiles.isTilePowered(source % width, source / width);
  }
}
