package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The palette offers the stage and the large park beside the museum (#1141). */
class CultureBuildingPaletteTest {

  @Test
  void offersTheCultureBuildingsInOneRow() {
    ToolPaletteModel model = new ToolPaletteModel(tool -> {});
    model.offer(rule -> rule == CityRule.CULTURE);

    assertThat(model.offeredRows())
        .contains(List.of(MicropolisTool.MUSEUM, MicropolisTool.STAGE, MicropolisTool.LARGE_PARK));
  }
}
