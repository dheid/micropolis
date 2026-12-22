package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PieKeysTest {
  private final PieMenuFixture fixture = new PieMenuFixture();
  private final PieKeys keys = new PieKeys(fixture.menu());

  @Test
  void postsTheMenuShownAtOnce() {
    keys.open(400, 300);

    assertThat(fixture.menu().view()).get().extracting(PieView::visible).isEqualTo(true);
  }

  @Test
  void walksPastTheFirstEntryToTheLast() {
    keys.open(400, 300);
    keys.turn(1);
    keys.turn(-1);
    keys.turn(-1);
    keys.turn(-1);
    keys.take();

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.ERASER);
  }

  @Test
  void reachesTheWindPlantOfTheBuildMenu() {
    keys.open(400, 300);
    // from the upper entry counterclockwise to the way into the build menu
    for (int i = 0; i < 5; i++) {
      keys.turn(1);
    }
    keys.take();
    // the upper entry is the eighth one, the wind plant the one before it
    keys.turn(1);
    keys.turn(-1);
    keys.take();

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.WIND);
  }

  @Test
  void reachesTheCityHallAtTheEndOfTheBuildMenu() {
    keys.open(400, 300);
    for (int i = 0; i < 5; i++) {
      keys.turn(1);
    }
    keys.take();
    // the upper entry, then five further to the last one
    keys.turn(1);
    keys.turn(5);
    keys.take();

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.CITY_HALL);
  }

  @Test
  void takesNothingWithoutAHighlight() {
    keys.open(400, 300);
    keys.take();

    assertThat(fixture.chosen()).isEmpty();
  }
}
