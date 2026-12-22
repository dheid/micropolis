package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The wide road in the pie menu, with the other tools of the modern mode (#1144). */
class WideRoadPieTest {

  private final PieMenuFixture fixture = new PieMenuFixture();
  private final PieKeys keys = new PieKeys(fixture.menu());

  /** Opens the build menu by the arrow keys, walks {@code steps} past the upper entry. */
  private void takeFromBuildMenu(int steps) {
    keys.open(400, 300);
    for (int i = 0; i < 5; i++) {
      keys.turn(1);
    }
    keys.take();
    for (int i = 0; i <= steps; i++) {
      keys.turn(1);
    }
    keys.take();
  }

  @Test
  void addsItToTheBuildMenuWithItsRule() {
    assertThat(PieKind.BUILD.slots(tool -> true))
        .extracting(PieSlot::tool)
        .contains(MicropolisTool.WIDE_ROADS);
  }

  @Test
  void isReachedByTheArrowKeys() {
    int entries = PieKind.BUILD.slots(any -> true).size();
    for (int steps = 0;
        steps < entries && !fixture.chosen().contains(MicropolisTool.WIDE_ROADS);
        steps++) {
      takeFromBuildMenu(steps);
    }

    assertThat(fixture.chosen()).contains(MicropolisTool.WIDE_ROADS);
  }
}
