package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.RADTILE;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.Tunable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A city with other costs charges them for what the bulldozer clears, also for another tool. */
class TunedClearingCostTest {
  private final RichModernCity town = new RichModernCity();

  @ParameterizedTest(name = "{0} pays for the cleared tile")
  @CsvSource({"ROADS,10", "RESIDENTIAL,100", "PARK,10", "BULLDOZER,0"})
  void aToolThatClearsATileChargesTheBulldozerToo(MicropolisTool tool, int cost) {
    town.tune(Map.of(Tunable.BULLDOZER_COST, 7));
    town.place(0, RUBBLE);

    assertThat(town.spentOn(tool, 1)).isEqualTo(cost + 7);
  }

  @Test
  void clearingABuildingChargesTheChangedCostOnce() {
    town.tune(Map.of(Tunable.BULLDOZER_COST, 7));
    TownFixture.buildOk(
        town.getCity(), MicropolisTool.RESIDENTIAL, RichModernCity.X, RichModernCity.Y);

    assertThat(town.spentOn(MicropolisTool.BULLDOZER, 1)).isEqualTo(100 + 7);
  }

  @Test
  void clearingARadioactiveTileChargesTheChangedCost() {
    town.tune(Map.of(Tunable.DECONTAMINATION_COST, 777));
    town.place(0, RADTILE);

    assertThat(town.spentOn(MicropolisTool.BULLDOZER, 1)).isEqualTo(777);
  }
}
