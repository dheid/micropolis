package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Image;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AppIconTest {

  /** Contrast WCAG asks of meaningful graphics. */
  private static final double GRAPHIC_CONTRAST = 3.0;

  private static final int OPAQUE = 0xff;

  @Test
  void offersEveryWindowSizeItsOwnImage() {
    assertThat(AppIcon.windowImages())
        .extracting(image -> image.getWidth(null))
        .containsExactly(16, 24, 32, 48, 64, 128, 256);
  }

  @Test
  void usesTheLargestImageForTheDock() {
    assertThat(AppIcon.taskbarImage().getWidth(null)).isEqualTo(256);
  }

  @Test
  void ignoresSystemsWithoutATaskbar() {
    assertThatCode(AppIcon::installTaskbarIcon).doesNotThrowAnyException();
  }

  @Test
  void showsDialogsA64PixelIcon() {
    assertThat(AppIcon.dialogIcon().getIconWidth()).isEqualTo(64);
  }

  @Test
  @DisplayName("dialogs have sharper variants for HiDPI screens")
  void offersDialogsHiDpiVariants() {
    ImageIcon icon = AppIcon.dialogIcon();

    assertThat(((BaseMultiResolutionImage) icon.getImage()).getResolutionVariants())
        .extracting(image -> image.getWidth(null))
        .containsExactly(64, 128, 256);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6})
  void leavesCornersTransparent(int index) {
    BufferedImage image = render(AppIcon.windowImages().get(index));

    assertThat(image.getRGB(0, 0) >>> 24).isZero();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6})
  @DisplayName("the motif stands out from the background, in grayscale too")
  void contrastsMotifWithBackground(int index) {
    BufferedImage image = render(AppIcon.windowImages().get(index));
    int size = image.getWidth();
    double background = luminance(image.getRGB(size / 2, 0));

    double darkest = 1;
    for (int y = 0; y < size; y++) {
      for (int x = 0; x < size; x++) {
        if (image.getRGB(x, y) >>> 24 == OPAQUE) {
          darkest = Math.min(darkest, luminance(image.getRGB(x, y)));
        }
      }
    }

    assertThat((background + 0.05) / (darkest + 0.05)).isGreaterThanOrEqualTo(GRAPHIC_CONTRAST);
  }

  private static BufferedImage render(Image source) {
    BufferedImage image =
        new BufferedImage(
            source.getWidth(null), source.getHeight(null), BufferedImage.TYPE_INT_ARGB);
    image.createGraphics().drawImage(source, 0, 0, null);
    return image;
  }

  private static double luminance(int rgb) {
    return 0.2126 * linear(rgb >> 16) + 0.7152 * linear(rgb >> 8) + 0.0722 * linear(rgb);
  }

  private static double linear(int channel) {
    double value = (channel & 0xff) / 255.0;
    return value <= 0.040_45 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
  }
}
