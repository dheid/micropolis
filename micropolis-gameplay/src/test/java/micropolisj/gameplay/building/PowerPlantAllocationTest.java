package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class PowerPlantAllocationTest {

  private static final int RUNS = 2000;
  private static final int X = 32;
  private static final int Y = 32;

  @Test
  void meetingTheSamePlantAgainAllocatesNothing() {
    CityParts parts = TownFixture.flatParts(2);
    parts.getMap().setTile(X, Y, POWERPLANT);
    PowerPlant plant = new PowerPlant(parts);
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      plant.processTile(X, Y);
    }

    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      plant.processTile(X, Y);
    }

    assertThat((threads.getCurrentThreadAllocatedBytes() - before) / RUNS).isLessThan(1);
  }
}
