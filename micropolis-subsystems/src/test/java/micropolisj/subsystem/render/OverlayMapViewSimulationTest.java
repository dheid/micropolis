package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.testing.CityMaps;
import micropolisj.testing.MapReplacement;
import org.junit.jupiter.api.Test;

/** Rendering reads the city; the same city must develop the same with and without the window. */
class OverlayMapViewSimulationTest {

  private static final int FRAMES = 2_000;

  @Test
  void attachingTheMapDoesNotChangeTheSimulation() {
    City watched = town();
    MapReplacement.show(CityMaps.overlayMapView(new City(new Random(2))), watched);
    City unwatched = town();

    run(watched);
    run(unwatched);

    assertThat(watched.getStorage().toBytes()).isEqualTo(unwatched.getStorage().toBytes());
  }

  private static City town() {
    City city = new City(new Random(7));
    city.getBudget().setTotalFunds(1_000_000);
    MicropolisTool.POWERPLANT.beginStroke(city.getToolTarget(), 20, 24).apply();
    for (int x = 23; x < 60; x++) {
      MicropolisTool.WIRE.beginStroke(city.getToolTarget(), x, 25).apply();
    }
    for (int i = 0; i < 9; i++) {
      MicropolisTool tool =
          i % 3 == 0
              ? MicropolisTool.RESIDENTIAL
              : i % 3 == 1 ? MicropolisTool.COMMERCIAL : MicropolisTool.INDUSTRIAL;
      tool.beginStroke(city.getToolTarget(), 25 + i * 4, 23).apply();
    }
    return city;
  }

  private static void run(City city) {
    for (int i = 0; i < FRAMES; i++) {
      city.getSimulation().step().animate();
    }
  }
}
