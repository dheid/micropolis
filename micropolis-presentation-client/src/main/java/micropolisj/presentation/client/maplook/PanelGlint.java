package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * The glint of the sun on the panels of the solar power plant in the modern mode. After a pause a
 * diagonal band of light crosses a plant that has power, from its top left to its bottom right
 * corner; each plant has a phase of its place. At night there is none.
 */
public final class PanelGlint {
  /** How long a plant shows no glint. */
  public static final int PAUSE_MILLIS = 7000;

  /** How long the band takes to cross a plant. */
  public static final int GLINT_MILLIS = 900;

  /** One pause and one glint; each cycle starts with the pause. */
  public static final int CYCLE_MILLIS = PAUSE_MILLIS + GLINT_MILLIS;

  /** How many frames a second a running glint needs. */
  public static final int FRAMES_PER_SECOND = 20;

  /** The share of white the band adds in its middle. */
  public static final float MAX_GLINT = 0.35f;

  /** How far, in pixels of the pictures, the band fades out to each side of its middle. */
  public static final int BAND_PIXELS = 10;

  /** How many tiles wide and high the plant is. */
  public static final int PLANT_TILES = 3;

  /** The edge of the picture of the plant, in pixels. */
  public static final int PLANT_PIXELS = 48;

  // primes apart from the cycle, so that neighbors do not glint together
  private static final int COLUMN_PHASE = 2311;
  private static final int ROW_PHASE = 3571;

  private PanelGlint() {}

  /**
   * How far the band of the plant with its center at {@code x} and {@code y} has crossed it after
   * {@code millis}, from 0 to 1, or -1 while it shows no glint.
   */
  public static double progress(int x, int y, int millis, boolean isNight) {
    int local = inCycle(x, y, millis);
    if (isNight || local < PAUSE_MILLIS) {
      return -1;
    }
    return (double) (local - PAUSE_MILLIS) / GLINT_MILLIS;
  }

  /** How long until that plant glints, 0 while it does. */
  public static int millisUntilGlint(int x, int y, int millis) {
    return Math.max(0, PAUSE_MILLIS - inCycle(x, y, millis));
  }

  /**
   * Where the middle of the band lies at {@code progress}: the sum of the column and the row of its
   * pixels in the picture of the plant. It starts and ends outside of the plant.
   */
  public static double bandCenter(double progress) {
    return progress * 2 * (PLANT_PIXELS + BAND_PIXELS) - BAND_PIXELS;
  }

  /** The centers of the plants with power of which {@code view} may show a part. */
  public static List<CityLocation> litPlantsInView(TileView map, MapView view) {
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
    List<CityLocation> plants = new ArrayList<>();
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        if (map.getTile(column, row) == SOLAR_PLANT && map.isTilePowered(column, row)) {
          plants.add(new CityLocation(column, row));
        }
      }
    }
    return plants;
  }

  /**
   * Whether the tile is the one that the plant has in this column and row of its square, from 0 to
   * 2; a tile that burns or is rubble is not.
   */
  public static boolean isPlantTile(int cell, int column, int row) {
    // the center tile is the fifth of the nine, row by row
    return cell == SOLAR_PLANT + (row - 1) * PLANT_TILES + column - 1;
  }

  private static int inCycle(int x, int y, int millis) {
    return (millis + x * COLUMN_PHASE + y * ROW_PHASE) % CYCLE_MILLIS;
  }
}
