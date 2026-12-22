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

  /** The bytes a refresh allocates on average after a warm-up. */
  private static long allocatedPerRefresh(boolean walkAnew) {
    CityParts parts = TownFixture.townParts(3);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, /* on= */ true);
    City city = new City(parts);
    TownFixture.buildOk(city, MicropolisTool.WIRE, 24, 27);
    PowerRefresh refresh = new PowerRefresh(parts);
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      refresh(parts, refresh, walkAnew);
    }
    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      refresh(parts, refresh, walkAnew);
    }
    return (threads.getCurrentThreadAllocatedBytes() - before) / RUNS;
  }

  private static void refresh(CityParts parts, PowerRefresh refresh, boolean walkAnew) {
    if (walkAnew) {
      parts.getPowerGrid().getWalkMemory().forget();
    }
    refresh.refresh();
  }

  @Test
  void allocatesNoMoreThanItsPlantAndItsCount() {
    assertThat(allocatedPerRefresh(/* walkAnew= */ true)).isLessThan(LIMIT_BYTES);
  }

  @Test
  void allocatesNoMoreThanThatWithoutWalking() {
    assertThat(allocatedPerRefresh(/* walkAnew= */ false)).isLessThan(LIMIT_BYTES);
  }
}
