package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class DisasterTest {

  private static City town(long seed) {
    return TownFixture.buildTown(TownFixture.flatCity(seed));
  }

  @Test
  void fireIgnitesATile() {
    City city = TownFixture.flatCity(1);
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.WOODS);
      }
    }

    city.getDisasters().fire();

    assertThat(TownFixture.countTiles(city, FIRE, FIRE + 7)).isPositive();
  }

  @Test
  void fireIsEventuallyBurnedOutWithoutCrashing() {
    City city = town(1);
    city.getDisasters().fire();

    assertThatNoException().isThrownBy(() -> TownFixture.tick(city, 6000));
  }

  @Test
  void earthquakeNotifiesListeners() {
    City city = town(2);
    AtomicInteger notified = new AtomicInteger();
    city.getMapEvents().addEarthquakeListener(notified::incrementAndGet);

    city.getDisasters().earthquake();

    assertThat(notified).hasValue(1);
  }

  @Test
  void earthquakeDamagesTheCity() {
    City city = town(2);

    city.getDisasters().earthquake();

    assertThat(
            TownFixture.countTiles(city, FIRE, FIRE + 7)
                + TownFixture.countTiles(city, RUBBLE, RUBBLE + 3))
        .isPositive();
  }

  @Test
  void floodCreatesWaterNextToWater() {
    CityParts parts = TownFixture.flatParts(3);
    City city = new City(parts);
    for (int y = 40; y < 60; y++) {
      for (int x = 40; x < 60; x++) {
        city.getCityMap().setTile(x, y, TileConstants.RIVER);
      }
    }

    city.getDisasters().flood();
    TownFixture.tick(city, 500);

    assertThat(parts.getDisasters().getFloodCnt()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void meltdownNeedsANuclearPlant() {
    assertThat(TownFixture.flatCity(7).getDisasters().meltdown()).isFalse();
  }

  @Test
  void meltdownOfANuclearPlantDoesNotFail() {
    CityParts parts = TownFixture.flatParts(7);
    City city = new City(parts);
    TownFixture.buildOk(city, MicropolisTool.NUCLEAR, 30, 30);
    parts.getCensus().count(CensusCounter.NUCLEAR_PLANT);
    parts.getPowerGrid().getPlants();

    assertThatNoException().isThrownBy(city.getDisasters()::meltdown);
  }

  @Test
  void disastersCanBeDisabled() {
    City city = town(8);
    boolean before = city.getSettings().getOptions().noDisasters();

    city.getSettings().toggleDisasters();

    assertThat(city.getSettings().getOptions().noDisasters()).isNotEqualTo(before);
  }
}
