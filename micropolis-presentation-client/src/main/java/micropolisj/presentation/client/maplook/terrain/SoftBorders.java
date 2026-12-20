package micropolisj.presentation.client.maplook.terrain;

/**
 * How the modern mode bends the borders between land, woods and water: where the tile shader moves
 * the place it looks up. Only natural ground bends (the tiles of {@link GroundVariation}), so a
 * road, a rail, a wire or a building keeps its straight edge. The shader computes the shift from
 * the map position; this class holds the decisions and numbers, all in tiles.
 */
public final class SoftBorders {
  /** The largest shift of a border, in tiles. */
  public static final float MAX_SHIFT = 0.18f;

  /** The length of the waves of the shift, in tiles. */
  public static final float WAVE_TILES = 1.7f;

  /** The width over which the two sides of a bent border blend, in tiles. */
  public static final float BLEND = 0.08f;

  /** Ground farther from a border than this stays exactly as it is, in tiles. */
  public static final float REACH = MAX_SHIFT + BLEND;

  private SoftBorders() {}

  /** Whether the tile {@code cell} (flags are ignored) may take part in a bent border. */
  public static boolean bends(int cell) {
    return GroundVariation.isNaturalGround(cell);
  }
}
