package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** What the walk from the nearest tiles leaves in the list of plants for the next scan. */
class NearestPowerFirstPlantsTest {
  private static final int PLANT = 30;
  private static final int FAR_PLANT = 50;

  private final CityParts parts = TownFixture.flatParts(1);
  private final PowerGrid grid =
      new PowerGrid(parts.getMap(), parts.getCensus(), parts.getCityEvents(), parts.getSettings());

  NearestPowerFirstPlantsTest() {
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, /* on= */ true);
    // the tests give the capacity and list plants that are not on the map
    parts.getSettings().switchRule(CityRule.SEPARATE_POWER_GRIDS, /* on= */ false);
    TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT + 1, PLANT);
    grid.addPlant(PLANT, PLANT);
  }

  @Test
  void leavesNoPlantListedAfterTheWalk() {
    grid.distribute(100);

    assertThat(grid.getPlants()).isEmpty();
  }

  @Test
  void listsAPlantAgainAfterTheWalk() {
    grid.distribute(100);
    grid.addPlant(PLANT, PLANT);

    assertThat(grid.getPlants()).containsExactly(new CityLocation(PLANT, PLANT));
  }

  @Test
  void keepsAPlantTheWalkCouldNotAffordListed() {
    grid.addPlant(FAR_PLANT, PLANT);
    grid.distribute(1);

    assertThat(grid.getPlants()).containsExactly(new CityLocation(FAR_PLANT, PLANT));
  }
}
