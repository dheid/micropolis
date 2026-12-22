package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * What the scan after an action of the player leaves alone: the census and the list of plants the
 * map scan fills, the result of the weekly scan and the random numbers.
 */
class PowerFlowsAtOnceScansTest {
  private static final int PLANT_X = 20;
  private static final int PLANT_Y = 24;
  private static final int WIRE_Y = 25;
  private static final int WIRE_END_X = 40;
  private static final int TWO_WEEKS = 80;
  private static final int PARTWAY = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  private void switchRules(boolean nearestFirst) {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, /* on= */ true);
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, nearestFirst);
  }

  private void layOutPlantAndWire() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    for (int x = PLANT_X + 3; x <= WIRE_END_X; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
  }

  private List<Boolean> poweredTiles() {
    List<Boolean> powered = new ArrayList<>();
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        powered.add(parts.getPowerGrid().isPowered(x, y));
      }
    }
    return powered;
  }

  @ParameterizedTest(name = "nearest power first: {0}")
  @ValueSource(booleans = {false, true})
  void powersTheTilesTheNextWeeklyScanPowers(boolean nearestFirst) {
    switchRules(nearestFirst);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    for (int x = PLANT_X + 3; x < WIRE_END_X; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
    TownFixture.tick(city, TWO_WEEKS);
    TownFixture.buildOk(city, MicropolisTool.WIRE, WIRE_END_X, WIRE_Y);
    List<Boolean> atOnce = poweredTiles();

    TownFixture.tick(city, TWO_WEEKS);

    assertThat(poweredTiles()).isEqualTo(atOnce);
  }

  @Test
  void leavesTheCountOfThePlantsToTheMapScan() {
    switchRules(/* nearestFirst= */ false);
    layOutPlantAndWire();
    TownFixture.tick(city, PARTWAY);
    int counted = parts.getCensus().get(CensusCounter.COAL_PLANT);

    TownFixture.buildOk(city, MicropolisTool.WIRE, WIRE_END_X + 1, WIRE_Y);

    assertThat(parts.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(counted);
  }

  @ParameterizedTest(name = "nearest power first: {0}")
  @ValueSource(booleans = {false, true})
  void leavesThePlantsTheMapScanListedForTheWeeklyScan(boolean nearestFirst) {
    switchRules(nearestFirst);
    layOutPlantAndWire();
    parts.getPowerGrid().addPlant(PLANT_X, PLANT_Y);

    TownFixture.buildOk(city, MicropolisTool.WIRE, WIRE_END_X + 1, WIRE_Y);

    assertThat(parts.getPowerGrid().getPlants())
        .containsExactly(new CityLocation(PLANT_X, PLANT_Y));
  }
}
