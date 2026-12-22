package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The stage and the large park in the pie menu (#1141). */
class CultureBuildingPieTest {

  private final PieMenuFixture fixture = new PieMenuFixture();
  private final PieKeys keys = new PieKeys(fixture.menu());

  @Test
  void addsBothToTheBuildMenu() {
    List<MicropolisTool> tools =
        PieKind.BUILD.slots(tool -> true).stream().map(PieSlot::tool).toList();

    assertThat(tools).contains(MicropolisTool.STAGE, MicropolisTool.LARGE_PARK);
  }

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

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {"STAGE", "LARGE_PARK"})
  void isReachedByTheArrowKeys(MicropolisTool tool) {
    int entries = PieKind.BUILD.slots(any -> true).size();
    for (int steps = 0; steps < entries && !fixture.chosen().contains(tool); steps++) {
      takeFromBuildMenu(steps);
    }

    assertThat(fixture.chosen()).contains(tool);
  }
}
