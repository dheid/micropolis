package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A solar plant survives a city file and a checkpoint (#1143). */
class SolarPlantStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final CityParts loadedParts = TownFixture.flatParts(2);

  SolarPlantStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.SOLAR, 10, 10);
  }

  private City loaded() throws IOException {
    City loaded = new City(loadedParts);
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    return loaded;
  }

  @Test
  void keepsItsCornerInACityFile() throws IOException {
    assertThat((int) loaded().getCityMap().getTile(9, 9)).isEqualTo(TileConstants.SOLAR_PLANT - 4);
  }

  @Test
  void isCountedByThePowerGridOfALoadedCity() throws IOException {
    loaded();

    assertThat(loadedParts.getPowerGrid().getPowerCapacity()).isEqualTo(325);
  }

  @Test
  void isCountedAgainAfterACheckpoint() {
    parts.getCensus().count(CensusCounter.SOLAR_PLANT);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.SOLAR_PLANT)).isEqualTo(1);
  }
}
