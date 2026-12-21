package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.sprite.ShipSprite;
import org.junit.jupiter.api.Test;

class DrawbridgeAllocationTest {

  private static final int RUNS = 2000;

  private static final int CLOSED_BRIDGE_TILE = 66;

  @Test
  void lookingForAShipNearAClosedBridgeAllocatesNothing() {
    CityParts parts = TownFixture.flatParts(7);
    parts.getSprites().add(new ShipSprite(parts, 100, 90, 1));
    Drawbridge bridge = new Drawbridge(parts);
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      bridge.operate(2, 2, CLOSED_BRIDGE_TILE);
    }

    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      bridge.operate(2, 2, CLOSED_BRIDGE_TILE);
    }

    assertThat((threads.getCurrentThreadAllocatedBytes() - before) / RUNS).isLessThan(1);
  }
}
