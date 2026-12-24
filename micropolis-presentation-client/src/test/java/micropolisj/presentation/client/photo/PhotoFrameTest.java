package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PhotoFrameTest {
  private static final PhotoArea WHOLE_MAP = new PhotoArea(0, 0, 120, 100);

  @Test
  void drawsTheWholeMapAtTheClassicTileSizeIn1920PixelsWidth() {
    PhotoFrame frame = new PhotoFrame(WHOLE_MAP, PhotoScale.ONE, /* withChalk= */ false);

    assertThat(frame.pixelWidth()).isEqualTo(1920);
  }

  @Test
  void drawsTheWholeMapAtTheClassicTileSizeIn1600PixelsHeight() {
    PhotoFrame frame = new PhotoFrame(WHOLE_MAP, PhotoScale.ONE, /* withChalk= */ false);

    assertThat(frame.pixelHeight()).isEqualTo(1600);
  }

  @Test
  void multipliesTheSizeByTheScale() {
    PhotoFrame frame = new PhotoFrame(WHOLE_MAP, PhotoScale.TWO, /* withChalk= */ false);

    assertThat(frame.pixelWidth()).isEqualTo(3840);
  }

  @Test
  void refusesAFrameAboveTheLimitOfPixels() {
    PhotoFrame frame =
        new PhotoFrame(new PhotoArea(0, 0, 501, 500), PhotoScale.ONE, /* withChalk= */ false);

    assertThatThrownBy(frame::requireAllowed)
        .isInstanceOfSatisfying(
            PhotoTooLargeException.class,
            refused -> assertThat(refused.getPixels()).isEqualTo(64_128_000L));
  }

  @Test
  void allowsAFrameOfExactlyTheLimitOfPixels() {
    PhotoFrame frame =
        new PhotoFrame(new PhotoArea(0, 0, 500, 500), PhotoScale.ONE, /* withChalk= */ false);

    assertThatCode(frame::requireAllowed).doesNotThrowAnyException();
  }

  @Test
  void allowsTheWholeMapAtTheLargestScale() {
    PhotoFrame frame = new PhotoFrame(WHOLE_MAP, PhotoScale.FOUR, /* withChalk= */ true);

    assertThatCode(frame::requireAllowed).doesNotThrowAnyException();
  }

  @Test
  void addsTheBandBelowTheMap() {
    PhotoFrame frame = new PhotoFrame(WHOLE_MAP, PhotoScale.ONE, /* withChalk= */ false);

    assertThat(frame.with(new PhotoBand("Town", 40)).pixelHeight()).isEqualTo(1640);
  }

  @Test
  void countsTheBandInTheLimitOfPixels() {
    PhotoFrame frame =
        new PhotoFrame(new PhotoArea(0, 0, 500, 500), PhotoScale.ONE, /* withChalk= */ false);

    assertThatThrownBy(frame.with(new PhotoBand("Town", 1))::requireAllowed)
        .isInstanceOf(PhotoTooLargeException.class);
  }
}
