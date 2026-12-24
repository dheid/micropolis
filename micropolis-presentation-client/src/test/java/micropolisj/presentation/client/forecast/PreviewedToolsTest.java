package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PreviewedToolsTest {

  @Test
  void areAllBuildingsButNoZonesLinesAndLandmarks() {
    assertThat(Arrays.stream(MicropolisTool.values()).filter(PreviewedTools::covers))
        .containsExactlyInAnyOrder(
            MicropolisTool.POLICE,
            MicropolisTool.FIRE,
            MicropolisTool.PARK,
            MicropolisTool.STADIUM,
            MicropolisTool.POWERPLANT,
            MicropolisTool.NUCLEAR,
            MicropolisTool.WIND,
            MicropolisTool.SOLAR,
            MicropolisTool.SEAPORT,
            MicropolisTool.AIRPORT,
            MicropolisTool.MUSEUM,
            MicropolisTool.STAGE,
            MicropolisTool.LARGE_PARK,
            MicropolisTool.TRAIN_STATION,
            MicropolisTool.CITY_HALL);
  }
}
