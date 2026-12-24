package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A city with other costs charges them, and nothing else, for every tool. */
class TunedToolCostTest {
  private final RichModernCity town = new RichModernCity();

  @ParameterizedTest(name = "{0} charges {1}")
  @CsvSource({
    "WIRE,WIRE_COST",
    "ROADS,ROAD_COST",
    "WIDE_ROADS,WIDE_ROAD_COST",
    "RAIL,RAIL_COST",
    "RESIDENTIAL,RESIDENTIAL_COST",
    "COMMERCIAL,COMMERCIAL_COST",
    "INDUSTRIAL,INDUSTRIAL_COST",
    "FIRE,FIRE_STATION_COST",
    "POLICE,POLICE_STATION_COST",
    "STADIUM,STADIUM_COST",
    "PARK,PARK_COST",
    "SEAPORT,SEAPORT_COST",
    "POWERPLANT,COAL_POWER_COST",
    "NUCLEAR,NUCLEAR_POWER_COST",
    "WIND,WIND_POWER_COST",
    "SOLAR,SOLAR_POWER_COST",
    "MUSEUM,MUSEUM_COST",
    "STAGE,STAGE_COST",
    "LARGE_PARK,LARGE_PARK_COST",
    "TRAIN_STATION,TRAIN_STATION_COST",
    "CITY_HALL,CITY_HALL_COST",
    "AIRPORT,AIRPORT_COST",
  })
  void chargesTheChangedCost(MicropolisTool tool, Tunable cost) {
    town.tune(Map.of(cost, 777));

    assertThat(town.spentOn(tool, 1)).isEqualTo(777);
  }

  @ParameterizedTest(name = "{0} over water charges {1}")
  @CsvSource({"ROADS,10,BRIDGE_COST", "WIRE,5,UNDERWATER_WIRE_COST", "RAIL,20,RAIL_TUNNEL_COST"})
  void aDragOverWaterChargesTheChangedCost(MicropolisTool tool, int landCost, Tunable waterCost) {
    town.tune(Map.of(waterCost, 777));
    town.place(1, RIVER);
    town.place(2, RIVER);

    assertThat(town.spentOn(tool, 3)).isEqualTo(landCost + 2 * 777);
  }

  @Test
  void thePreviewShowsTheChangedCost() {
    town.tune(Map.of(Tunable.ROAD_COST, 777));

    assertThat(town.stroke(MicropolisTool.ROADS, 3).getPreview().getCost()).isEqualTo(3 * 777);
  }

  @Test
  void aStrokeTheChangedCostMakesTooDearIsRefused() {
    town.tune(Map.of(Tunable.ROAD_COST, 777));
    town.getCity().getBudget().setTotalFunds(776);

    assertThat(town.stroke(MicropolisTool.ROADS, 1).apply())
        .isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void aFreeToolSucceeds() {
    town.tune(Map.of(Tunable.ROAD_COST, 0));

    assertThat(town.stroke(MicropolisTool.ROADS, 1).apply()).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void theClassicModeChargesTheOriginalCost() {
    town.tune(Map.of(Tunable.ROAD_COST, 777));
    town.getCity().getSettings().setMode(GameMode.CLASSIC);

    assertThat(town.spentOn(MicropolisTool.ROADS, 1)).isEqualTo(10);
  }
}
