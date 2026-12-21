package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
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
  private static long allocatedPerDistribution(boolean nearestFirst) {
    CityParts parts = TownFixture.flatParts(3);
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, nearestFirst);
    for (int i = 1; i <= LENGTH; i++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X + i, PLANT_Y);
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X, PLANT_Y + i);
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X + i, PLANT_Y + LENGTH);
    }
    PowerGrid grid = parts.getPowerGrid();
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      grid.addPlant(PLANT_X, PLANT_Y);
      grid.distribute(60);
    }
    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      grid.addPlant(PLANT_X, PLANT_Y);
      grid.distribute(60);
    }
    return (threads.getCurrentThreadAllocatedBytes() - before) / RUNS;
  }

  @Test
  void walkingTheNearestTilesFirstAllocatesNoMoreThanItsPlant() {
    assertThat(allocatedPerDistribution(true)).isLessThan(100);
  }

  @Test
  void followingTheLinesOneByOneAllocatesNoMoreThanItsPlant() {
    assertThat(allocatedPerDistribution(false)).isLessThan(100);
  }
}
