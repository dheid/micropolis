package micropolisj.presentation.client.maplook.effect;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.presentation.client.maplook.motion.FireLight;
import org.jspecify.annotations.Nullable;

/**
 * The hot air of the modern mode: which tiles heat the air above them, and how the picture behind
 * that air wobbles. The shader of the map bends the picture from these numbers, so the decisions
 * live here and the compose module only draws. It is pure and allocates nothing.
 *
 * <p>Heat is a number from 0 to {@link #MAX_HEAT}: a fire has the most, the top row of the coal and
 * of the nuclear power plant {@link #PLANT_HEAT}, all else none. The haze stands above its source,
 * {@link #RISE_TILES} tiles high, and weakens with the height. A fire bends its own tile too, a
 * power plant only the air above it, because its bent walls look like a drawing error. It moves
 * pixels sideways by at most {@link #MAX_SHIFT} of a tile and never changes a color, so it stays
 * subtle and keeps every text and every symbol readable. The ripples are slow ({@link
 * #RIPPLE_MILLIS} for one), far from the three flashes a second of WCAG 2.3.1.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HeatHaze {
  /** The heat of a fire, the most there is. */
  public static final int MAX_HEAT = 255;

  /** The heat of the top row of a coal or a nuclear power plant. */
  public static final int PLANT_HEAT = 120;

  /** The largest shift of a pixel, as a share of a tile. */
  public static final float MAX_SHIFT = 0.12f;

  /** How high the haze stands above its source, in tiles. */
  public static final int RISE_TILES = 2;

  /** The height of one wave of a ripple, in tiles. */
  public static final float WAVE_TILES = 1f;

  /** The time of one ripple, from a shift to the right through one to the left to the right. */
  public static final int RIPPLE_MILLIS = 1800;

  /** How often the haze is drawn anew while a hot tile is in view. */
  public static final int HAZE_FRAMES_PER_SECOND = 20;

  /** The top row of a power plant, relative to its center. */
  private static final int TOP_ROW = -1;

  /** For each tile number its heat, a table because a map is scanned tile by tile. */
  private static final byte[] HEAT = buildTable();

  /** The heat of the tile with the number {@code tile}, 0 for a tile that is not hot. */
  public static int heatOf(int tile) {
    if (tile < 0) {
      return 0;
    }
    int number = tile & NUMBER_MASK;
    if (FireLight.isFire(number)) {
      return MAX_HEAT;
    }
    return number < HEAT.length ? HEAT[number] & 0xff : 0;
  }

  private static byte[] buildTable() {
    byte[] table = new byte[Tiles.count()];
    for (int tile = 0; tile < table.length; tile++) {
      table[tile] = (byte) (isTopOfPowerPlant(tile) ? PLANT_HEAT : 0);
    }
    return table;
  }

  private static boolean isTopOfPowerPlant(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    if (spec == null || spec.getOwnerOffsetY() != TOP_ROW) {
      return false;
    }
    @Nullable TileSpec plant = spec.getOwner();
    return plant != null
        && (plant.getTileNumber() == POWERPLANT || plant.getTileNumber() == NUCLEAR);
  }
}
