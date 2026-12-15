package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class GhostImageTest {
  private static final int OPAQUE_ORANGE = 0xFFFF8000;

  @Test
  void takesTheColorAway() {
    BufferedImage ghost = GhostImage.from(pixel(OPAQUE_ORANGE));

    assertThat(ghost.getRGB(0, 0) & 0xFFFFFF).isEqualTo(0x979797);
  }

  @Test
  void letsWhatLiesBelowShowThrough() {
    BufferedImage ghost = GhostImage.from(pixel(OPAQUE_ORANGE));

    assertThat(ghost.getRGB(0, 0) >>> 24).isEqualTo(0xA0);
  }

  @Test
  void leavesTheImageItWasMadeFromUnchanged() {
    BufferedImage image = pixel(OPAQUE_ORANGE);

    GhostImage.from(image);

    assertThat(image.getRGB(0, 0)).isEqualTo(OPAQUE_ORANGE);
  }

  private static BufferedImage pixel(int argb) {
    BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, argb);
    return image;
  }
}
