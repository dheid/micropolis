package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CarPictureTest {
  private static final int BODY = 0xFF123456;

  private static List<String> drawn(Heading heading, boolean night) {
    List<String> rects = new ArrayList<>();
    CarPicture.draw(
        1,
        1,
        heading,
        BODY,
        night,
        (left, top, width, height, argb) ->
            rects.add(left + "," + top + " " + width + "x" + height + " " + argb));
    return rects;
  }

  @Test
  void drawsACarThreePixelsLongByDay() {
    assertThat(drawn(Heading.EAST, /* night= */ false)).containsExactly("15,15 3x2 " + BODY);
  }

  @Test
  void turnsTheCarToItsDirection() {
    assertThat(drawn(Heading.NORTH, /* night= */ false)).containsExactly("15,15 2x3 " + BODY);
  }

  @Test
  void lightsTwoPixelsAheadAtNight() {
    assertThat(drawn(Heading.EAST, /* night= */ true))
        .contains("18,15 1x1 " + CarPicture.HEADLIGHT, "18,16 1x1 " + CarPicture.HEADLIGHT);
  }

  @Test
  void showsTwoRedPixelsBehindAtNight() {
    assertThat(drawn(Heading.EAST, /* night= */ true))
        .contains("14,15 1x1 " + CarPicture.TAIL_LIGHT, "14,16 1x1 " + CarPicture.TAIL_LIGHT);
  }
}
