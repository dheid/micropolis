package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A wind plant survives a city file and a checkpoint (#398). */
class WindPlantStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final CityParts loadedParts = TownFixture.flatParts(2);

  WindPlantStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.WIND, 10, 10);
  }

  private City loaded() throws IOException {
    City loaded = new City(loadedParts);
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    return loaded;
  }

  @Test
  void keepsItsTileInACityFile() throws IOException {
    assertThat(loaded().getCityMap().getTile(10, 10)).isEqualTo(TileConstants.WIND_PLANT);
  }

  @Test
  void isCountedByThePowerGridOfALoadedCity() throws IOException {
    loaded();

    assertThat(loadedParts.getPowerGrid().getPowerCapacity()).isEqualTo(30);
  }

  @Test
  void isCountedAgainAfterACheckpoint() {
    parts.getCensus().count(CensusCounter.WIND_PLANT);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.WIND_PLANT)).isEqualTo(1);
  }
}
