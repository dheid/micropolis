package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The palette offers the city hall beside the train station, with its rule (#397). */
class CityHallPaletteTest {

  @Test
  void offersTheCityHallBesideTheTrainStation() {
    ToolPaletteModel model = new ToolPaletteModel(tool -> {});
    model.offer(rule -> rule == CityRule.CITY_HALLS || rule == CityRule.TRAIN_STATIONS);

    assertThat(model.offeredRows())
        .contains(List.of(MicropolisTool.TRAIN_STATION, MicropolisTool.CITY_HALL));
  }
}
