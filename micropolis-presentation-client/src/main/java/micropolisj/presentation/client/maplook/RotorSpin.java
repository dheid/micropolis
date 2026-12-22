package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static micropolisj.foundation.map.TileConstants.WIND_TOWER;

import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * How the rotor of the wind power plant turns in the modern mode. A plant turns while it has power;
 * the plant supplies itself, so only one the power scan has not reached yet stands still, with its
 * painted picture or the bolt. While it turns, the map shows the tower without blades ({@code
 * WIND_TOWER}) and draws the blades over it, turned around the hub.
 */
public final class RotorSpin {
  /** How often a rotor turns in a minute. */
  public static final int TURNS_PER_MINUTE = 14;

  /** How many frames a second the turning rotors need. */
  public static final int FRAMES_PER_SECOND = 15;

  /** After this time every rotor is back where it started, after whole turns. */
  public static final int PERIOD_MILLIS = 60_000;

  /** The edge of the picture of the blades, in pixels. */
  public static final int PICTURE_PIXELS = 16;

  /** The column of the hub in the picture, the edge between the two black pixels of each row. */
  public static final int HUB_X = 8;

  /** The row of the hub in the picture, the middle of the black square of the hub. */
  public static final int HUB_Y = 7;

  private static final int DEGREES_PER_TURN = 360;

  // three blades look the same again after a third of a turn
  private static final int BLADE_DEGREES = DEGREES_PER_TURN / 3;

  // primes apart from the blade angle, so that neighbors along a row and a column differ
  private static final int COLUMN_PHASE = 47;
  private static final int ROW_PHASE = 71;

  private RotorSpin() {}

  /**
   * How far, in degrees clockwise, the rotor of the plant at {@code x} and {@code y} has turned
   * after {@code millis}, from the painted picture, with a phase of its place.
   */
  public static double degrees(int x, int y, int millis) {
    int phase = (x * COLUMN_PHASE + y * ROW_PHASE) % BLADE_DEGREES;
    return (double) millis * TURNS_PER_MINUTE * DEGREES_PER_TURN / PERIOD_MILLIS + phase;
  }

  /** Whether the rotor of the tile turns: that of a wind power plant with power. */
  public static boolean turns(int cell, boolean isPowered) {
    return cell == WIND_PLANT && isPowered;
  }

  /** The tile to show in place of {@code cell} while the rotors turn. */
  public static int shownTile(int cell, boolean isPowered) {
    return turns(cell, isPowered) ? WIND_TOWER : cell;
  }

  /** Whether a rotor turns on a tile that {@code view} shows or on one beside it. */
  public static boolean isTurningInView(TileView map, MapView view) {
    int tileSize = view.getTileSize();
    int firstColumn = Math.max(0, Math.floorDiv(view.getOriginX(), tileSize) - 1);
    int lastColumn =
        Math.min(
            map.getWidth() - 1,
            Math.floorDiv(view.getOriginX() + view.getWidth() - 1, tileSize) + 1);
    int firstRow = Math.max(0, Math.floorDiv(view.getOriginY(), tileSize) - 1);
    int lastRow =
        Math.min(
            map.getHeight() - 1,
            Math.floorDiv(view.getOriginY() + view.getHeight() - 1, tileSize) + 1);
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        if (turns(map.getTile(column, row), map.isTilePowered(column, row))) {
          return true;
        }
      }
    }
    return false;
  }
}
