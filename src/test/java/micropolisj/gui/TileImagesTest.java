package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class TileImagesTest {

  @Test
  void tileImagesKeepAlphaChannel() {
    TileImages tileImages = TileImages.getInstance(16, InterpolationMode.BILINEAR);

    boolean foundTransparentPixel = false;
    for (int tile = 0; tile < 1024; tile++) {
      BufferedImage image = tileImages.getTileImage(tile);
      if (image == null) {
        continue;
      }
      assertThat(image.getColorModel().hasAlpha()).isTrue();
      for (int y = 0; y < image.getHeight() && !foundTransparentPixel; y++) {
        for (int x = 0; x < image.getWidth(); x++) {
          if ((image.getRGB(x, y) >>> 24) == 0) {
            foundTransparentPixel = true;
            break;
          }
        }
      }
    }

    assertThat(foundTransparentPixel).as("some tile has transparent pixels").isTrue();
  }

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
      if (smooth == null || blocky == null) {
        continue;
      }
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
}
