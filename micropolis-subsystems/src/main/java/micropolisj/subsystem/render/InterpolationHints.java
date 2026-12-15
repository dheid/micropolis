package micropolisj.subsystem.render;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import micropolisj.foundation.setting.InterpolationMode;

/** Applies an {@link InterpolationMode} to Java2D graphics. */
final class InterpolationHints {
  private InterpolationHints() {}

  /**
   * Returns the value for {@link RenderingHints#KEY_INTERPOLATION} for scaling an image of {@code
   * sourceSize} pixels to {@code destSize} pixels.
   *
   * <p>Bilinear interpolation is only used when the size changes; at the native size nearest
   * neighbour is a no-op and avoids needless blurring and filtering cost.
   */
  static Object renderingHintValue(InterpolationMode mode, int sourceSize, int destSize) {
    checkArgument(sourceSize > 0, "sourceSize must be positive: %s", sourceSize);
    checkArgument(destSize > 0, "destSize must be positive: %s", destSize);
    if (mode == InterpolationMode.BILINEAR && sourceSize != destSize) {
      return RenderingHints.VALUE_INTERPOLATION_BILINEAR;
    }
    return RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
  }

  /** Sets {@link RenderingHints#KEY_INTERPOLATION} on {@code graphics} for the given scaling. */
  static void apply(InterpolationMode mode, Graphics2D graphics, int sourceSize, int destSize) {
    checkNotNull(graphics, "graphics");
    graphics.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, renderingHintValue(mode, sourceSize, destSize));
  }
}
