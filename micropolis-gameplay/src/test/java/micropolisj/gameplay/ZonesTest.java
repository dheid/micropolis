package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityDimension;
import org.junit.jupiter.api.Test;

class ZonesTest {

  private static final CityDimension SIZE = new CityDimension(3, 3);
  private static final char COAL_SMOKESTACK = 747;
  private static final char COAL_SMOKESTACK_POWERED = 916;
  private static final char STADIUM_GAME = 832;
  private static final char STADIUM_GAME_SHUT_DOWN = 711;
  private static final char COAL_PLANT_CENTER = 750;
  private static final char HOUSE = 249;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final Zones zones = parts.getZones();

  @Test
  void showsThePoweredImageOfAPoweredZone() {
    city.getCityMap().setTile(10, 10, COAL_SMOKESTACK);

    zones.power(10, 10, SIZE);

    assertThat(city.getCityMap().getTile(10, 10)).isEqualTo(COAL_SMOKESTACK_POWERED);
  }

  @Test
  void restoresTheOriginalImageOfAZoneThatShutsDown() {
    city.getCityMap().setTile(10, 10, STADIUM_GAME);

    zones.shutdown(10, 10, SIZE);

    assertThat(city.getCityMap().getTile(10, 10)).isEqualTo(STADIUM_GAME_SHUT_DOWN);
  }

  @Test
  void keepsThePowerOfATileWhoseImageChanges() {
    city.getCityMap().setTile(10, 10, COAL_SMOKESTACK);
    city.getCityMap().setTilePower(10, 10, /* power= */ true);

    zones.power(10, 10, SIZE);

    assertThat(city.getCityMap().isTilePowered(10, 10)).isTrue();
  }

  @Test
  void lowersTheGrowthRateWhereAZoneIsDestroyed() {
    zones.kill(17, 25, COAL_PLANT_CENTER);

    assertThat(city.getMapSource().overlays().growthRate().cellAt(2, 3)).isEqualTo(-20);
  }

  @Test
  void shutsDownADestroyedZone() {
    city.getCityMap().setTile(10, 10, STADIUM_GAME);

    zones.kill(10, 10, COAL_PLANT_CENTER);

    assertThat(city.getCityMap().getTile(10, 10)).isEqualTo(STADIUM_GAME_SHUT_DOWN);
  }

  @Test
  void countsTheHousesAroundAnEmptyResidentialZone() {
    city.getCityMap().setTile(9, 9, HOUSE);
    city.getCityMap().setTile(11, 11, HOUSE);
    city.getCityMap().setTile(12, 10, HOUSE);
    city.getCityMap().setTile(10, 10, RESCLR);

    assertThat(zones.countHouses(10, 10)).isEqualTo(2);
  }

  @Test
  void ignoresCellsOutsideTheMapWhenCountingHouses() {
    city.getCityMap().setTile(0, 0, HOUSE);

    assertThat(zones.countHouses(0, 0)).isEqualTo(1);
  }
}
