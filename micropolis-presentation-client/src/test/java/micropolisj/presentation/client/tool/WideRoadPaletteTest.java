package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The wide road in the tool palette (#1144). */
class WideRoadPaletteTest {

  @Test
  void offersTheWideRoadBelowRoadsAndRailsWithItsRule() {
    ToolPaletteModel model = new ToolPaletteModel(tool -> {});
    model.offer(rule -> rule == CityRule.WIDE_ROADS);

    assertThat(model.offeredRows())
        .containsSubsequence(
            List.of(MicropolisTool.ROADS, MicropolisTool.RAIL), List.of(MicropolisTool.WIDE_ROADS));
  }
}
