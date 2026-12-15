package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class InterpolationModeTest {

  @Test
  void bilinearModeUsesBilinearForNonIntegerUpscale() {
    assertThat(InterpolationMode.BILINEAR.renderingHintValue(16, 24))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  @Test
  void bilinearModeUsesBilinearForDownscale() {
    assertThat(InterpolationMode.BILINEAR.renderingHintValue(16, 8))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  @Test
  void bilinearModeUsesBilinearForIntegerUpscale() {
    assertThat(InterpolationMode.BILINEAR.renderingHintValue(16, 32))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  @Test
  void bilinearModeUsesNearestAtNativeSize() {
    assertThat(InterpolationMode.BILINEAR.renderingHintValue(16, 16))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  }

  @Test
  void nearestNeighbourModeAlwaysUsesNearest() {
    assertThat(InterpolationMode.NEAREST_NEIGHBOR.renderingHintValue(16, 24))
        .isEqualTo(RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  }

  @Test
  void applyToSetsBilinearHintOnGraphics() {
    BufferedImage image = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    try {
      InterpolationMode.BILINEAR.applyTo(graphics, 16, 24);

      assertThat(graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION))
          .isEqualTo(RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    } finally {
      graphics.dispose();
    }
  }

  @Test
  void rejectsNonPositiveSourceSize() {
    assertThatThrownBy(() -> InterpolationMode.BILINEAR.renderingHintValue(0, 24))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsNonPositiveDestinationSize() {
    assertThatThrownBy(() -> InterpolationMode.BILINEAR.renderingHintValue(16, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
