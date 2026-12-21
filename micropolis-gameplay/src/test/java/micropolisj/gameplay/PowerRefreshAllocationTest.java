package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import micropolisj.gameplay.power.PowerRefresh;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The scan after an action of the player allocates no more than its plants and its count. */
class PowerRefreshAllocationTest {
  private static final int RUNS = 2000;
  private static final int LIMIT_BYTES = 100;

  @Test
  void allocatesNoMoreThanItsPlantAndItsCount() {
    CityParts parts = TownFixture.townParts(3);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, /* on= */ true);
    City city = new City(parts);
    TownFixture.buildOk(city, MicropolisTool.WIRE, 24, 27);
    PowerRefresh refresh = new PowerRefresh(parts);
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      refresh.refresh();
    }
    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      refresh.refresh();
    }

    assertThat((threads.getCurrentThreadAllocatedBytes() - before) / RUNS).isLessThan(LIMIT_BYTES);
  }
}
