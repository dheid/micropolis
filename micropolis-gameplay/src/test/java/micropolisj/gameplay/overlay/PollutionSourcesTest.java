package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.Factories;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

class PollutionSourcesTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final City city = TownFixture.flatCity(1);

  private PollutionSources sources() {
    return new PollutionSources(
        city.getCityMap(),
        new RailNoise(city.getMapSource().overlays().trafficDensity(), city.getSettings()),
        new WideRoadFumes(city.getMapSource().overlays().trafficDensity()));
  }

  @Test
  void findsNoSourceOnCleanGround() {
    assertThat(sources().mainSourceNear(X, Y)).isEmpty();
  }

  @Test
  void blamesAnIndustrialZoneNearby() {
    Factories.place(city, X + 3, Y);

    assertThat(sources().mainSourceNear(X, Y)).contains(ZoneCause.INDUSTRY_NEARBY);
  }

  @Test
  void blamesACoalPlantNearby() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, X + 3, Y);

    assertThat(sources().mainSourceNear(X, Y)).contains(ZoneCause.COAL_PLANT_NEARBY);
  }

  @Test
  void blamesRoadsNearby() {
    for (int x = X - 3; x <= X + 3; x++) {
      city.getCityMap().setTile(x, Y + 2, TileConstants.LTRFBASE);
    }

    assertThat(sources().mainSourceNear(X, Y)).contains(ZoneCause.BUSY_ROADS_NEARBY);
  }

  @Test
  void ignoresASourceBeyondTheRadius() {
    Factories.place(city, X + 20, Y);

    assertThat(sources().mainSourceNear(X, Y)).isEmpty();
  }

  @Test
  void picksTheStrongerOfTwoSources() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, X + 3, Y);
    Factories.place(city, X - 3, Y);

    assertThat(sources().mainSourceNear(X, Y)).contains(ZoneCause.COAL_PLANT_NEARBY);
  }
}
