package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoofedCarPictureTest {
  private static final int BODY = 0xFF808080;

  private static List<String> drawn(Heading heading, boolean night) {
    List<String> rects = new ArrayList<>();
    CarPicture.drawRoofed(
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
  void castsTheShadowOfThePaintedCarsBelowACarThatDrivesSideways() {
    assertThat(drawn(Heading.EAST, /* night= */ false))
        .startsWith("29,31 8x4 " + CarPicture.SHADOW);
  }

  @Test
  void putsTheDarkRoofOfThePaintedCarsOnTheMiddle() {
    assertThat(drawn(Heading.EAST, /* night= */ false)).contains("31,31 3x2 " + CarPicture.GLASS);
  }

  @Test
  void marksTheFrontWhereTheCarHeads() {
    assertThat(drawn(Heading.WEST, /* night= */ false)).contains("29,31 1x2 " + CarPicture.FRONT);
  }

  @Test
  void turnsTheRoofTowardsTheDirectionOfAnUprightCar() {
    assertThat(drawn(Heading.NORTH, /* night= */ false)).contains("31,31 2x2 " + CarPicture.GLASS);
  }

  @Test
  void lightsTheTopEdgeLighterThanTheBody() {
    assertThat(drawn(Heading.EAST, /* night= */ false)).contains("29,30 7x1 " + 0xFFA0A0A0);
  }

  @Test
  void shadesTheBottomEdgeDarkerThanTheBody() {
    assertThat(drawn(Heading.EAST, /* night= */ false)).contains("29,34 7x1 " + 0xFF5A5A5A);
  }

  @Test
  void lightsAheadOfTheLongerCarAtNight() {
    assertThat(drawn(Heading.EAST, /* night= */ true))
        .contains("36,30 2x2 " + CarPicture.HEADLIGHT, "36,33 2x2 " + CarPicture.HEADLIGHT);
  }

  @Test
  void showsRedBehindTheUprightCarAtNight() {
    assertThat(drawn(Heading.NORTH, /* night= */ true))
        .contains("30,37 2x2 " + CarPicture.TAIL_LIGHT, "32,37 2x2 " + CarPicture.TAIL_LIGHT);
  }
}
