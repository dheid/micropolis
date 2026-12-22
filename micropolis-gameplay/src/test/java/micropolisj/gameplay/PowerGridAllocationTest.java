package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PowerGridAllocationTest {

  private static final int RUNS = 2000;
  private static final int PLANT_X = 10;
  private static final int PLANT_Y = 10;
  private static final int LENGTH = 40;

  /** The bytes the distribution of the power allocates on average after a warm-up. */
  private static long allocatedPerDistribution(boolean nearestFirst, boolean separateGrids) {
    CityParts parts = TownFixture.flatParts(3);
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, nearestFirst);
    // without the rule the plant need not be on the map and the capacity is the given one
    parts.getSettings().switchRule(CityRule.SEPARATE_POWER_GRIDS, separateGrids);
    if (separateGrids) {
      parts.getMap().setTile(PLANT_X, PLANT_Y, TileConstants.POWERPLANT);
    }
    for (int i = 1; i <= LENGTH; i++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X + i, PLANT_Y);
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X, PLANT_Y + i);
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X + i, PLANT_Y + LENGTH);
    }
    PowerGrid grid = parts.getPowerGrid();
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      grid.addPlant(PLANT_X, PLANT_Y);
      // another capacity each time, so that the grid is walked and not remembered
      grid.distribute(60 + i % 2);
    }
    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      grid.addPlant(PLANT_X, PLANT_Y);
      // another capacity each time, so that the grid is walked and not remembered
      grid.distribute(60 + i % 2);
    }
    return (threads.getCurrentThreadAllocatedBytes() - before) / RUNS;
  }

  @Test
  void walkingTheNearestTilesFirstAllocatesNoMoreThanItsPlant() {
    assertThat(allocatedPerDistribution(/* nearestFirst= */ true, /* separateGrids= */ false))
        .isLessThan(100);
  }

  @Test
  void walkingEachGridAllocatesNoMoreThanItsPlant() {
    assertThat(allocatedPerDistribution(/* nearestFirst= */ true, /* separateGrids= */ true))
        .isLessThan(100);
  }

  @Test
  void followingTheLinesOneByOneAllocatesNoMoreThanItsPlant() {
    assertThat(allocatedPerDistribution(/* nearestFirst= */ false, /* separateGrids= */ false))
        .isLessThan(100);
  }
}
