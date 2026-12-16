package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class NuclearPowerPlantTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void nuclearPlantIsCounted() {
    CityParts parts = cityWith(4, NUCLEAR);

    new NuclearPowerPlant(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.NUCLEAR_PLANT)).isEqualTo(1);
  }

  @Test
  void nuclearPlantIsRegisteredAsPowerSource() {
    CityParts parts = cityWith(5, NUCLEAR);

    new NuclearPowerPlant(parts).processTile(X, Y);

    assertThat(parts.getPowerGrid().getPlants()).hasSize(1);
  }
}
