package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.POWERBASE;
import static micropolisj.engine.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

class MicropolisPowerTest {

  private final CityParts parts = new CityParts(new Random(1));

  private final Micropolis micropolis = new Micropolis(parts);

  /** A power plant with one wire next to it, after the power scan. */
  private void scanPlantWithWire() {
    micropolis.getCityMap().setTile(10, 10, POWERPLANT);
    micropolis.getCityMap().setTile(11, 10, POWERBASE);
    // 22 animate() calls trigger 11 simulation steps, enough for one
    // mapScan pass (registers the plant) followed by one powerScan pass
    for (int i = 0; i < 22; i++) {
      micropolis.getSimulation().step().animate();
    }
  }

  @Test
  void tileCanBePowered() {
    micropolis.getCityMap().setTile(5, 5, POWERPLANT);

    micropolis.getCityMap().setTilePower(5, 5, /* power= */ true);

    assertThat(micropolis.getCityMap().isTilePowered(5, 5)).isTrue();
  }

  @Test
  void powerCanBeSwitchedOffAgain() {
    micropolis.getCityMap().setTile(5, 5, POWERPLANT);
    micropolis.getCityMap().setTilePower(5, 5, /* power= */ true);

    micropolis.getCityMap().setTilePower(5, 5, /* power= */ false);

    assertThat(micropolis.getCityMap().isTilePowered(5, 5)).isFalse();
  }

  @Test
  void powerScanRegistersThePlant() {
    scanPlantWithWire();

    assertThat(micropolis.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void powerScanPowersThePlant() {
    scanPlantWithWire();

    assertThat(micropolis.getCityMap().isTilePowered(10, 10)).isTrue();
  }

  @Test
  void powerScanConnectsTheAdjacentWire() {
    scanPlantWithWire();

    assertThat(parts.getPowerGrid().isPowered(11, 10)).isTrue();
  }

  @Test
  void powerScanLeavesFarAwayTilesUnpowered() {
    scanPlantWithWire();

    assertThat(parts.getPowerGrid().isPowered(50, 50)).isFalse();
  }
}
