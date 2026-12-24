package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Characterization tests: what each tool charges for one use in a city without changed values. */
class ToolCostTest {
  private final RichModernCity town = new RichModernCity();

  @ParameterizedTest(name = "{0} on dirt costs {1}")
  @CsvSource({
    "BULLDOZER,0",
    "WIRE,5",
    "ROADS,10",
    "WIDE_ROADS,30",
    "RAIL,20",
    "RESIDENTIAL,100",
    "COMMERCIAL,100",
    "INDUSTRIAL,100",
    "FIRE,500",
    "POLICE,500",
    "STADIUM,5000",
    "PARK,10",
    "SEAPORT,3000",
    "POWERPLANT,3000",
    "NUCLEAR,5000",
    "WIND,500",
    "SOLAR,4000",
    "MUSEUM,2000",
    "STAGE,1500",
    "LARGE_PARK,800",
    "TRAIN_STATION,1500",
    "CITY_HALL,5000",
    "AIRPORT,10000",
  })
  void chargesTheToolOnDirt(MicropolisTool tool, int cost) {
    assertThat(town.spentOn(tool, 1)).isEqualTo(cost);
  }

  @ParameterizedTest(name = "{0} on one tile of rubble costs {1}")
  @CsvSource({
    "BULLDOZER,1",
    "WIRE,6",
    "ROADS,11",
    "WIDE_ROADS,31",
    "RAIL,21",
    "RESIDENTIAL,101",
    "PARK,11",
    "POWERPLANT,3001",
  })
  void chargesTheClearedTileToo(MicropolisTool tool, int cost) {
    town.place(0, RUBBLE);

    assertThat(town.spentOn(tool, 1)).isEqualTo(cost);
  }

  @ParameterizedTest(name = "{0} over one tile of water costs {1}")
  @CsvSource({"ROADS,60", "WIRE,30", "RAIL,120"})
  void chargesTheTileOnTheShoreAndTheOneOverWater(MicropolisTool tool, int cost) {
    town.place(1, RIVER);

    assertThat(town.spentOn(tool, 2)).isEqualTo(cost);
  }
}
