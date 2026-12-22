package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Long simulations that push zones through growth, decline, special buildings and disasters. */
class LongRunSimulationTest {

  /** The town stops growing after about five years, 8,000 steps; more steps show nothing new. */
  private static final int GROWN = 10_000;

  /** Without power everybody has left by then, while the powered town keeps its size. */
  private static final int DECLINED = 10_000;

  private static City busyTown(long seed) {
    City city = TownFixture.town(seed);
    TownFixture.buildOk(city, MicropolisTool.STADIUM, 70, 27);
    TownFixture.buildOk(city, MicropolisTool.AIRPORT, 80, 29);
    TownFixture.buildOk(city, MicropolisTool.NUCLEAR, 90, 27);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 30, 28);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 40, 28);
    TownFixture.buildOk(city, MicropolisTool.PARK, 45, 28);
    for (int x = 60; x < 95; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, 25);
    }
    return city;
  }

  private static void blackOut(City city) {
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
    City city = busyTown(1);

    TownFixture.tick(city, GROWN);

    assertThat(city.getDemand().getTotalPopulation()).isPositive();
  }

  @Test
  void townDeclinesAfterABlackout() {
    City city = busyTown(1);
    TownFixture.tick(city, GROWN);
    int grownPopulation = city.getDemand().getTotalPopulation();

    blackOut(city);
    TownFixture.tick(city, DECLINED);

    assertThat(city.getDemand().getTotalPopulation()).isLessThan(grownPopulation);
  }

  @Test
  void disastersDoNotBreakTheSimulation() {
    City city = busyTown(9);
    TownFixture.tick(city, 5_000);

    city.getDisasters().fire();
    city.getDisasters().flood();
    city.getDisasters().tornado();
    city.getDisasters().earthquake();
    city.getDisasters().monster();
    city.getDisasters().meltdown();
    TownFixture.tick(city, 5_000);

    assertThat(city.getDemand().getTotalPopulation()).isNotNegative();
  }
}
