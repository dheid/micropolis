package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.map.CityLocation;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PowerGridTest {
  private final CityParts parts = TestTown.flatParts(1);
  private final Micropolis city = new Micropolis(parts);
  private final PowerGrid grid =
      new PowerGrid(parts.getMap(), parts.getCensus(), parts.getCityEvents());

  private void line() {
    for (int x = 10; x < 15; x++) {
      TestTown.buildOk(city, MicropolisTool.WIRE, x, 10);
    }
    grid.getPlants().add(new CityLocation(10, 10));
  }

  @Test
  void powersTheEndOfALine() {
    line();
    grid.distribute(100);

    assertThat(grid.isPowered(14, 10)).isTrue();
  }

  @Test
  void reportsABrownoutWhenCapacityRunsOut() {
    line();

    assertThat(grid.distribute(2)).isFalse();
  }

  @Test
  void powersNothingWithoutPlants() {
    grid.distribute(100);

    assertThat(grid.isPowered(14, 10)).isFalse();
  }
}
