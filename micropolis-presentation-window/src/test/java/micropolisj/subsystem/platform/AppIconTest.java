package micropolisj.subsystem.platform;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AppIconTest {

  /** Contrast WCAG asks of meaningful graphics. */
  private static final double GRAPHIC_CONTRAST = 3.0;

  private static final int OPAQUE = 0xff;

  /** The sizes of the icon that the packages and the window take. */
  private static final List<String> ICONS = List.of("-16", "-24", "-32", "-48", "", "-128", "-256");

  @Test
  void shipsTheIconInEverySize() {
    assertThat(ICONS.stream().map(AppIconTest::icon).toList())
        .extracting(BufferedImage::getWidth)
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

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6})
  void leavesCornersTransparent(int index) {
    BufferedImage image = icon(ICONS.get(index));

    assertThat(image.getRGB(0, 0) >>> 24).isZero();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6})
  @DisplayName("the motif stands out from the background, in grayscale too")
  void contrastsMotifWithBackground(int index) {
    BufferedImage image = icon(ICONS.get(index));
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

  private static BufferedImage icon(String suffix) {
    String name = "/micropolism" + suffix + ".png";
    try (InputStream in = AppIconTest.class.getResourceAsStream(name)) {
      BufferedImage source = ImageIO.read(checkNotNull(in, name));
      BufferedImage image =
          new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
      image.createGraphics().drawImage(source, 0, 0, null);
      return image;
    } catch (IOException e) {
      throw new UncheckedIOException(name, e);
    }
  }

  private static double luminance(int rgb) {
    return 0.2126 * linear(rgb >> 16) + 0.7152 * linear(rgb >> 8) + 0.0722 * linear(rgb);
  }

  private static double linear(int channel) {
    double value = (channel & 0xff) / 255.0;
    return value <= 0.040_45 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
  }
}
