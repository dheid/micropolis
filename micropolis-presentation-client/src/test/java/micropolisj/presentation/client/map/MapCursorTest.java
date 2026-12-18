package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

class MapCursorTest {
  private static final CityLocation MIDDLE = new CityLocation(41, 38);

  @Test
  void showsTheCursorInTheMiddleOfTheViewAtFirst() {
    assertThat(CursorFixture.callsAfter(500, 500, fixture -> fixture.getCursor().move(1, 0)))
        .containsExactly("show 41,38");
  }

  @Test
  void movesByOneTileWithTheArrows() {
    assertThat(
            CursorFixture.callsAfter(
                500,
                500,
                fixture -> {
                  fixture.getCursor().placeAt(MIDDLE);
                  fixture.getCursor().move(1, -1);
                }))
        .containsExactly("show 42,37");
  }

  @Test
  void movesByAScreenfulWithShift() {
    assertThat(
            CursorFixture.callsAfter(
                500,
                500,
                fixture -> {
                  fixture.getCursor().placeAt(MIDDLE);
                  fixture.getCursor().moveByScreen(-1, 0);
                }))
        .containsExactly("show 21,38");
  }

  @Test
  void stopsAtTheBorderOfTheMap() {
    assertThat(
            CursorFixture.callsAfter(
                0,
                0,
                fixture -> {
                  fixture.getCursor().placeAt(new CityLocation(0, 0));
                  fixture.getCursor().move(-1, -1);
                }))
        .containsExactly("show 0,0");
  }

  @Test
  void theViewFollowsTheCursor() {
    CursorFixture fixture = new CursorFixture(500, 500);
    fixture.getCursor().placeAt(new CityLocation(50, 38));

    fixture.getCursor().move(1, 0);

    assertThat(fixture.getView().showsWhole(new CityLocation(51, 38))).isTrue();
  }
}
