package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Long simulations that push zones through growth, decline, special buildings and disasters. */
class LongRunSimulationTest {

  private static Micropolis busyTown(long seed) {
    Micropolis city = TestTown.town(seed);
    TestTown.buildOk(city, MicropolisTool.STADIUM, 70, 27);
    TestTown.buildOk(city, MicropolisTool.AIRPORT, 80, 29);
    TestTown.buildOk(city, MicropolisTool.NUCLEAR, 90, 27);
    TestTown.buildOk(city, MicropolisTool.FIRE, 30, 28);
    TestTown.buildOk(city, MicropolisTool.POLICE, 40, 28);
    TestTown.buildOk(city, MicropolisTool.PARK, 45, 28);
    for (int x = 60; x < 95; x++) {
      TestTown.buildOk(city, MicropolisTool.WIRE, x, 25);
    }
    return city;
  }

  private static void blackOut(Micropolis city) {
    for (int x = 20; x < 24; x++) {
      for (int y = 24; y < 28; y++) {
        MicropolisTool.BULLDOZER.beginStroke(city.getToolTarget(), x, y).apply();
      }
    }
    for (int x = 23; x < 60; x++) {
      MicropolisTool.BULLDOZER.beginStroke(city.getToolTarget(), x, 25).apply();
    }
  }

  @Test
  void townGrowsWhilePowered() {
    Micropolis city = busyTown(1);

    TestTown.tick(city, 30_000);

    assertThat(city.getDemand().getTotalPopulation()).isPositive();
  }

  @Test
  void townDeclinesAfterABlackout() {
    Micropolis city = busyTown(1);
    TestTown.tick(city, 30_000);
    int grownPopulation = city.getDemand().getTotalPopulation();

    blackOut(city);
    TestTown.tick(city, 60_000);

    assertThat(city.getDemand().getTotalPopulation()).isLessThan(grownPopulation);
  }

  @Test
  void disastersDoNotBreakTheSimulation() {
    Micropolis city = busyTown(9);
    TestTown.tick(city, 5_000);

    city.getDisasters().fire();
    city.getDisasters().flood();
    city.getDisasters().tornado();
    city.getDisasters().earthquake();
    city.getDisasters().monster();
    city.getDisasters().meltdown();
    TestTown.tick(city, 5_000);

    assertThat(city.getDemand().getTotalPopulation()).isNotNegative();
  }
}
