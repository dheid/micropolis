package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.LASTZONE;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The city at night, as a tint of the tile atlas, so that it costs nothing per frame. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NightTint {
  /** Brightness from which a pixel of a building is a light, like a lit window. */
  private static final int LIGHT_LUMINANCE = 200;

  private static final int RED_PERMILLE = 350;
  private static final int GREEN_PERMILLE = 400;
  private static final int BLUE_PERMILLE = 620;
  private static final int WHOLE = 1000;

  private static final TileTint NIGHT_TINT =
      (cell, argb) -> isLight(cell, argb) ? argb : darkened(argb);

  /** Darkens and blues everything but the lights of buildings. */
  public static TileTint night() {
    return NIGHT_TINT;
  }

  private static boolean isLight(int cell, int argb) {
    return cell >= HOUSE && cell <= LASTZONE && luminance(argb) >= LIGHT_LUMINANCE;
  }

  private static int luminance(int argb) {
    return (red(argb) * 299 + green(argb) * 587 + blue(argb) * 114) / WHOLE;
  }

  private static int darkened(int argb) {
    return (argb & 0xFF000000)
        | ((red(argb) * RED_PERMILLE / WHOLE) << 16)
        | ((green(argb) * GREEN_PERMILLE / WHOLE) << 8)
        | (blue(argb) * BLUE_PERMILLE / WHOLE);
  }

  private static int red(int argb) {
    return argb >> 16 & 0xFF;
  }

  private static int green(int argb) {
    return argb >> 8 & 0xFF;
  }

  private static int blue(int argb) {
    return argb & 0xFF;
  }
}
