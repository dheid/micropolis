package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.Consumer;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

class MapCursorStrokeTest {
  private static final CityLocation MIDDLE = new CityLocation(41, 38);

  private static List<String> callsAfter(Consumer<CursorFixture> keys) {
    return CursorFixture.callsAfter(500, 500, keys);
  }

  @Test
  void beginsTheStrokeAtTheCursor() {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getCursor().apply();
            }))
        .containsExactly("begin 41,38");
  }

  @Test
  void appliesTheStrokeWithTheSecondPress() {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getTools().setDrawing(true);
              fixture.getCursor().apply();
            }))
        .containsExactly("finish");
  }

  @Test
  void drawsTheStrokeOnWithTheArrows() {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getTools().setDrawing(true);
              fixture.getCursor().move(0, 1);
            }))
        .containsExactly("draw 41,39");
  }

  @Test
  void theFirstPressOnlyShowsTheCursor() {
    assertThat(callsAfter(fixture -> fixture.getCursor().apply())).containsExactly("show 41,38");
  }

  @Test
  void showsTheCursorWhereItStandsWhenTheToolChanges() {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(new CityLocation(45, 40));
              fixture.getCursor().show();
            }))
        .containsExactly("show 45,40");
  }
}
