package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import micropolisj.foundation.setting.InterpolationMode;
import org.junit.jupiter.api.Test;

/** Tiles in other sizes than the native one. */
class TileScalingTest {
  @Test
  void bilinearAndNearestNeighbourYieldDifferentInstancesAtSameSize() {
    assertThat(TileImages.getInstance(24, InterpolationMode.BILINEAR))
        .isNotSameAs(TileImages.getInstance(24, InterpolationMode.NEAREST_NEIGHBOR));
  }

  @Test
  void bilinearTileAtNonIntegerSizeHasExactSize() {
    assertThat(TileImages.getInstance(24, InterpolationMode.BILINEAR).getTileImage(0).getWidth())
        .isEqualTo(24);
  }

  @Test
  void bilinearScalingDiffersFromNearestNeighbourAtNonIntegerSize() {
    TileImages bilinear = TileImages.getInstance(24, InterpolationMode.BILINEAR);
    TileImages nearest = TileImages.getInstance(24, InterpolationMode.NEAREST_NEIGHBOR);

    boolean foundDifferentPixel = false;
    for (int tile = 0; tile < 1024 && !foundDifferentPixel; tile++) {
      BufferedImage smooth = bilinear.getTileImage(tile);
      BufferedImage blocky = nearest.getTileImage(tile);
      for (int y = 0; y < smooth.getHeight() && !foundDifferentPixel; y++) {
        for (int x = 0; x < smooth.getWidth(); x++) {
          if (smooth.getRGB(x, y) != blocky.getRGB(x, y)) {
            foundDifferentPixel = true;
            break;
          }
        }
      }
    }

    assertThat(foundDifferentPixel)
        .as("bilinear scaling produces intermediate pixels at 1.5x size")
        .isTrue();
  }

  @Test
  void reusesTheImagesOfTheSameSizeAndInterpolation() {
    assertThat(TileImages.getInstance(24, InterpolationMode.BILINEAR))
        .isSameAs(TileImages.getInstance(24, InterpolationMode.BILINEAR));
  }
}
