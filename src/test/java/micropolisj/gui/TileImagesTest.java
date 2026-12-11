package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class TileImagesTest {

  @Test
  void tileImagesKeepAlphaChannel() {
    TileImages tileImages = TileImages.getInstance(16);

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
}
