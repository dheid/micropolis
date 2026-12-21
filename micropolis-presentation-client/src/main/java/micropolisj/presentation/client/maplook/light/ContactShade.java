package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the contact shadows of the modern mode: a narrow, soft darkening at the foot of
 * everything that stands up and a faint one along the edge of the water. The shader compares the
 * height of a tile with the eight around it ({@link TileHeights}), so the shade needs no sun and
 * shows by night too; the decisions live here and the compose module only draws.
 *
 * <p>Only the lower side is shaded: a tile gets darker for each higher neighbor, never for a lower
 * one. The edge of the water darkens the land at its foot, as a bank does, by {@link #SHORE_DROP}
 * steps of height.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ContactShade {
  /** How far the shade reaches into the lower tile, in tiles. */
  public static final float REACH = 0.35f;

  /** The darkest shade, as the alpha of black. */
  public static final float MAX_SHADE = 0.22f;

  /** The difference in height (of the {@link TileHeights#MAX_HEIGHT} steps) that gives it. */
  public static final int FULL_AT = 64;

  /** How far a bank down to the water counts as high, in the steps of {@link TileHeights}. */
  public static final int SHORE_DROP = 24;

  /**
   * How dark the shade is, as the alpha of black, where a neighbor is higher by {@code difference}.
   */
  public static float shadeOf(int difference) {
    return MAX_SHADE * Math.clamp((float) difference / FULL_AT, 0f, 1f);
  }

  /** How dark the land is right at the edge of the water. */
  public static float shoreShade() {
    return shadeOf(SHORE_DROP);
  }
}
