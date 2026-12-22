package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The smooth upscaling starts where a tile is larger on the screen than in its picture. */
class UpscaleChoiceOfFinePicturesTest {
  @ParameterizedTest
  @CsvSource({"24,16", "32,16", "33,32", "48,32"})
  void upscalesATileLargerThanItsPicture(double onScreen, int pictureTile) {
    assertThat(UpscaleChoice.isUpscaledAt(onScreen, pictureTile)).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"16,16", "23.9,16", "24,32", "32,32"})
  void keepsATileItsPictureHasThePixelsFor(double onScreen, int pictureTile) {
    assertThat(UpscaleChoice.isUpscaledAt(onScreen, pictureTile)).isFalse();
  }
}
