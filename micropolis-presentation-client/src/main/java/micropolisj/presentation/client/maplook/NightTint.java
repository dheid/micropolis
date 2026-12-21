package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.LASTZONE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.TINYEXP;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The city at night, as a tint of the tile atlas, so that it costs nothing per frame. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NightTint {
  /** Brightness from which a pixel of a building is a light, like a lit window. */
  public static final int LIGHT_LUMINANCE = 200;

  /** The frames of a small explosion, {@code TINYEXP} to {@code TINYEXP + 7}. */
  private static final int EXPLOSION_FRAMES = 8;

  /** Flames are drawn in pure red, orange and yellow: full red, hardly any blue. */
  private static final int FLAME_MIN_RED = 240;

  private static final int FLAME_MAX_BLUE = 32;

  /** The share of each channel that a darkened pixel keeps, in thousandths. */
  public static final int RED_PERMILLE = 350;

  public static final int GREEN_PERMILLE = 400;
  public static final int BLUE_PERMILLE = 620;
  private static final int WHOLE = 1000;

  private static final TileTint NIGHT_TINT =
      (cell, argb) -> isWindow(cell, argb) || isFlame(cell, argb) ? argb : darkened(argb);

  /** Darkens and blues everything but the lights of buildings and the flames. */
  public static TileTint night() {
    return NIGHT_TINT;
  }

  private static boolean isWindow(int cell, int argb) {
    return cell >= HOUSE && cell <= LASTZONE && luminance(argb) >= LIGHT_LUMINANCE;
  }

  // only the flame pixels, so that the ground around a fire is as dark as elsewhere
  private static boolean isFlame(int cell, int argb) {
    return isBurning(cell) && red(argb) >= FLAME_MIN_RED && blue(argb) <= FLAME_MAX_BLUE;
  }

  private static boolean isBurning(int cell) {
    return (cell >= FIRE && cell < ROADBASE)
        || (cell >= TINYEXP && cell < TINYEXP + EXPLOSION_FRAMES);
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
