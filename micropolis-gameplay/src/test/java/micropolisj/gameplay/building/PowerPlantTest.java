package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class PowerPlantTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void coalPlantIsCounted() {
    CityParts parts = cityWith(1, POWERPLANT);

    new PowerPlant(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void coalPlantIsRegisteredAsPowerSource() {
    CityParts parts = cityWith(2, POWERPLANT);

    new PowerPlant(parts).processTile(X, Y);

    assertThat(parts.getPowerGrid().getPlants()).hasSize(1);
  }

  @Test
  void coalPlantPowersItsOwnZone() {
    CityParts parts = cityWith(3, POWERPLANT);

    new PowerPlant(parts).processTile(X, Y);

    assertThat(parts.getMap().isTilePowered(X, Y)).isTrue();
  }
}
