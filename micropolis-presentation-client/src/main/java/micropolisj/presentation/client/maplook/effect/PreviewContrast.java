package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The contrast of the glowing tool preview against the ground, measured as WCAG defines it
 * (docs/UI_GUIDELINES.md asks for at least 3 : 1 for shapes).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PreviewContrast {
  private static final float LINEAR_LIMIT = 0.039_28f;
  private static final float LINEAR_DIVISOR = 12.92f;
  private static final float GAMMA_OFFSET = 0.055f;
  private static final float GAMMA_DIVISOR = 1.055f;
  private static final float GAMMA = 2.4f;
  private static final float RED_WEIGHT = 0.2126f;
  private static final float GREEN_WEIGHT = 0.7152f;
  private static final float BLUE_WEIGHT = 0.0722f;
  private static final float CONTRAST_OFFSET = 0.05f;
  private static final int BYTE = 0xFF;
  private static final float BYTE_MAX = 255f;
  private static final int RED_SHIFT = 16;
  private static final int GREEN_SHIFT = 8;

  /**
   * The contrast of the outline against a tile of color {@code rgb}: the better of its bright core
   * and its dark rim, which are always side by side, so one of them stands out on any ground.
   */
  public static float ofOutlineOn(int rgb) {
    return Math.max(ratio(PreviewGlow.CORE_RGB, rgb), ratio(PreviewGlow.RIM_RGB, rgb));
  }

  /** The contrast ratio of two colors as WCAG defines it, from 1 (equal) to 21. */
  public static float ratio(int first, int second) {
    float lighter = Math.max(luminance(first), luminance(second));
    float darker = Math.min(luminance(first), luminance(second));
    return (lighter + CONTRAST_OFFSET) / (darker + CONTRAST_OFFSET);
  }

  private static float luminance(int rgb) {
    return RED_WEIGHT * linear((rgb >> RED_SHIFT) & BYTE)
        + GREEN_WEIGHT * linear((rgb >> GREEN_SHIFT) & BYTE)
        + BLUE_WEIGHT * linear(rgb & BYTE);
  }

  private static float linear(int channel) {
    float value = channel / BYTE_MAX;
    return value <= LINEAR_LIMIT
        ? value / LINEAR_DIVISOR
        : (float) Math.pow((value + GAMMA_OFFSET) / GAMMA_DIVISOR, GAMMA);
  }
}
