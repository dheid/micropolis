package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * The colored beams that sweep over the open-air stage of the modern mode at night, while it has
 * power. Each of the three swings slowly between two angles with a period of its own; none blinks.
 * Angles are in radians from straight up, positive to the right.
 */
public final class StageLights {
  /** How many beams a stage has at night. */
  public static final int BEAM_COUNT = 3;

  /** How many tiles a beam reaches. */
  public static final int BEAM_TILES = 3;

  /** How many frames a second the sweep needs. */
  public static final int STAGE_FRAMES_PER_SECOND = 12;

  /** The largest share of its color a beam, or all beams together, add to the map. */
  public static final float MAX_BEAM = 0.3f;

  /** How many tiles above the middle of the stage the beams start, at the stage building. */
  public static final double ORIGIN_RISE_TILES = 0.3;

  private static final int[] PERIOD_MILLIS = {5000, 7000, 9000};

  /** After this time every beam is where it started. */
  public static final int CYCLE_MILLIS = 315_000;

  private static final double[] CENTER_DEGREES = {-35, 0, 35};
  private static final double SWING_DEGREES = 20;
  private static final int[] COLORS = {0xff4fa0, 0x40c8ff, 0xffd040};

  private StageLights() {}

  /** How many beams a powered stage shows: none by day. */
  public static int beams(boolean isNight) {
    return isNight ? BEAM_COUNT : 0;
  }

  /** The angle of {@code beam} after {@code millis}. */
  public static double angle(int beam, int millis) {
    double turns = (double) (millis % PERIOD_MILLIS[beam]) / PERIOD_MILLIS[beam];
    return Math.toRadians(
        CENTER_DEGREES[beam] + SWING_DEGREES * StrictMath.sin(2 * Math.PI * turns));
  }

  /** The angle {@code beam} never goes below. */
  public static double minAngle(int beam) {
    return Math.toRadians(CENTER_DEGREES[beam] - SWING_DEGREES);
  }

  /** The angle {@code beam} never goes above. */
  public static double maxAngle(int beam) {
    return Math.toRadians(CENTER_DEGREES[beam] + SWING_DEGREES);
  }

  /** The color of {@code beam} as 0xRRGGBB. */
  public static int color(int beam) {
    return COLORS[beam];
  }

  /** The middles of the stages with power whose beams {@code view} may show. */
  public static List<CityLocation> litStagesInView(TileView map, MapView view) {
    int tileSize = view.getTileSize();
    int firstColumn = Math.max(0, Math.floorDiv(view.getOriginX(), tileSize) - BEAM_TILES);
    int lastColumn =
        Math.min(
            map.getWidth() - 1,
            Math.floorDiv(view.getOriginX() + view.getWidth() - 1, tileSize) + BEAM_TILES);
    int firstRow = Math.max(0, Math.floorDiv(view.getOriginY(), tileSize) - BEAM_TILES);
    int lastRow =
        Math.min(
            map.getHeight() - 1,
            Math.floorDiv(view.getOriginY() + view.getHeight() - 1, tileSize) + BEAM_TILES);
    List<CityLocation> stages = new ArrayList<>();
    for (int row = firstRow; row <= lastRow; row++) {
      for (int column = firstColumn; column <= lastColumn; column++) {
        if (map.getTile(column, row) == OPEN_AIR_STAGE && map.isTilePowered(column, row)) {
          stages.add(new CityLocation(column, row));
        }
      }
    }
    return stages;
  }
}
