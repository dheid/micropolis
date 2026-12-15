package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import micropolisj.foundation.setting.InterpolationMode;
import org.junit.jupiter.api.Test;

class InterpolationHintsTest {

  @Test
  void bilinearModeUsesBilinearForNonIntegerUpscale() {
    assertThat(InterpolationHints.renderingHintValue(InterpolationMode.BILINEAR, 16, 24))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  @Test
  void bilinearModeUsesBilinearForDownscale() {
    assertThat(InterpolationHints.renderingHintValue(InterpolationMode.BILINEAR, 16, 8))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  @Test
  void bilinearModeUsesBilinearForIntegerUpscale() {
    assertThat(InterpolationHints.renderingHintValue(InterpolationMode.BILINEAR, 16, 32))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  @Test
  void bilinearModeUsesNearestAtNativeSize() {
    assertThat(InterpolationHints.renderingHintValue(InterpolationMode.BILINEAR, 16, 16))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  }

  @Test
  void nearestNeighbourModeAlwaysUsesNearest() {
    assertThat(InterpolationHints.renderingHintValue(InterpolationMode.NEAREST_NEIGHBOR, 16, 24))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  }

  @Test
  void applyToSetsBilinearHintOnGraphics() {
    BufferedImage image = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    try {
      InterpolationHints.apply(InterpolationMode.BILINEAR, graphics, 16, 24);

      assertThat(graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION))
          .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    } finally {
      graphics.dispose();
    }
  }

  @Test
  void rejectsNonPositiveSourceSize() {
    assertThatThrownBy(
            () -> InterpolationHints.renderingHintValue(InterpolationMode.BILINEAR, 0, 24))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsNonPositiveDestinationSize() {
    assertThatThrownBy(
            () -> InterpolationHints.renderingHintValue(InterpolationMode.BILINEAR, 16, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
