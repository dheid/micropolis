package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PowerPlantTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  @Test
  void coalPlantIsCounted() {
    Micropolis city = cityWith(1, POWERPLANT);

    new PowerPlant(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void coalPlantIsRegisteredAsPowerSource() {
    Micropolis city = cityWith(2, POWERPLANT);

    new PowerPlant(city).processTile(X, Y);

    assertThat(city.getPowerPlants()).hasSize(1);
  }

  @Test
  void coalPlantPowersItsOwnZone() {
    Micropolis city = cityWith(3, POWERPLANT);

    new PowerPlant(city).processTile(X, Y);

    assertThat(city.isTilePowered(X, Y)).isTrue();
  }
}
