package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.zip.CRC32;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.NewCities;
import org.junit.jupiter.api.Test;

/** The city that is founded for the first lesson. */
class GettingStartedCityTest {
  // the map of the seed; another value means that the generator changed and the lesson map with it
  private static final long MAP_FINGERPRINT = 723_342_489L;
  private static final int FLAT_HALF_WIDTH = 13;
  private static final int FLAT_HALF_HEIGHT = 8;

  private static City found(GameMode modeOfNewCities) {
    City city = new NewCities(() -> new City(new Random(7)), () -> modeOfNewCities).get();
    GettingStartedCity.found(city);
    return city;
  }

  private static long fingerprint(TileView tiles) {
    CRC32 sum = new CRC32();
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        sum.update(tiles.getTile(x, y) >> Byte.SIZE);
        sum.update(tiles.getTile(x, y));
      }
    }
    return sum.getValue();
  }

  @Test
  void hasTheSameMapEveryTime() {
    assertThat(fingerprint(found(GameMode.MODERN).getCityMap())).isEqualTo(MAP_FINGERPRINT);
  }

  @Test
  void hasFlatLandAroundTheStartPlaceInTheMiddleOfTheMap() {
    TileView tiles = found(GameMode.MODERN).getCityMap();
    CityLocation start = GettingStartedCity.startPlace();

    int flat = 0;
    for (int y = start.getY() - FLAT_HALF_HEIGHT; y < start.getY() + FLAT_HALF_HEIGHT; y++) {
      for (int x = start.getX() - FLAT_HALF_WIDTH; x < start.getX() + FLAT_HALF_WIDTH; x++) {
        if (x >= 0 && y >= 0 && tiles.getTile(x, y) == 0) {
          flat++;
        }
      }
    }

    assertThat(flat).isEqualTo(4 * FLAT_HALF_WIDTH * FLAT_HALF_HEIGHT);
  }

  @Test
  void startsInTheMiddleOfTheMap() {
    assertThat(GettingStartedCity.startPlace()).isEqualTo(new CityLocation(60, 50));
  }

  @Test
  void hasEveryRuleOfTheModernModeAlsoWithClassicNewCities() {
    City city = found(GameMode.CLASSIC);

    assertThat(city.getSettings().getOptions().rules())
        .containsExactlyInAnyOrderElementsOf(GameMode.MODERN.startingRules());
  }

  @Test
  void playsOnTheEasyLevel() {
    City city = new City(new Random(7));
    city.getSettings().setGameLevel(2);

    GettingStartedCity.found(city);

    assertThat(city.getSettings().getOptions().gameLevel()).isZero();
  }

  @Test
  void hasTheStartingFundsOfTheEasyLevel() {
    assertThat(found(GameMode.MODERN).getBudget().getTotalFunds()).isEqualTo(20_000);
  }

  @Test
  void hasNoDisasters() {
    City city = new City(new Random(7));
    city.getSettings().toggleDisasters();

    GettingStartedCity.found(city);

    assertThat(city.getSettings().getOptions().noDisasters()).isTrue();
  }
}
