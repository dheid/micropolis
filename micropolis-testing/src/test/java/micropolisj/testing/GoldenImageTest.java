package micropolisj.testing;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class GoldenImageTest {
  private static final String SELF_TEST = "golden-image-self-test";

  private static BufferedImage blackSquare(int size) {
    return new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
  }

  @Test
  void acceptsTheExpectedImage() {
    BufferedImage image = blackSquare(2);
    image.setRGB(0, 0, 0xffff0000);

    assertThat(new GoldenImage(SELF_TEST).mismatch(image)).isEmpty();
  }

  @Test
  void acceptsTheRoundingOfABlendedPicture() {
    BufferedImage image = blackSquare(2);
    image.setRGB(0, 0, 0xfffd0000);

    assertThat(GoldenImage.blended(SELF_TEST).mismatch(image)).isEmpty();
  }

  @Test
  void reportsMoreThanRoundingInABlendedPicture() {
    BufferedImage image = blackSquare(2);
    image.setRGB(0, 0, 0xfffc0000);

    assertThat(GoldenImage.blended(SELF_TEST).mismatch(image)).isPresent();
  }

  @Test
  void reportsChangedPixels() {
    BufferedImage image = blackSquare(2);
    image.setRGB(1, 0, 0xffff0000);

    assertThat(new GoldenImage(SELF_TEST).mismatch(image))
        .hasValueSatisfying(
            text -> assertThat(text).startsWith("2 pixels differ, the first at 0,0"));
  }

  @Test
  void namesTheLargestDifferenceOfAChannel() {
    BufferedImage image = blackSquare(2);
    image.setRGB(0, 0, 0xfffc0000);

    assertThat(new GoldenImage(SELF_TEST).mismatch(image))
        .hasValueSatisfying(text -> assertThat(text).contains("by up to 3"));
  }

  @Test
  void savesADifferingRenderingInTheBuildDirectory() {
    Path saved = Path.of("build", "rendering", SELF_TEST + ".png");

    assertThat(new GoldenImage(SELF_TEST).mismatch(blackSquare(3)))
        .hasValueSatisfying(text -> assertThat(text).endsWith("see " + saved));
  }

  @Test
  void reportsAChangedSize() {
    assertThat(new GoldenImage(SELF_TEST).mismatch(blackSquare(3)))
        .hasValueSatisfying(text -> assertThat(text).startsWith("Size is 3x3 instead of 2x2"));
  }
}
