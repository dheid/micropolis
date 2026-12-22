package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The palette offers the train station below roads and rails, with its rule (#1145). */
class TrainStationPaletteTest {

  @Test
  void offersTheTrainStationBelowRoadsAndRailsWithItsRule() {
    ToolPaletteModel model = new ToolPaletteModel(tool -> {});
    model.offer(rule -> rule == CityRule.TRAIN_STATIONS);

    assertThat(model.offeredRows())
        .containsSubsequence(
            List.of(MicropolisTool.ROADS, MicropolisTool.RAIL),
            List.of(MicropolisTool.TRAIN_STATION));
  }
}
