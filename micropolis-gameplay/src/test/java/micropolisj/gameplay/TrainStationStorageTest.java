package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A train station survives a city file and a checkpoint (#1145). */
class TrainStationStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  TrainStationStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.TRAIN_STATION, 10, 10);
  }

  @Test
  void keepsItsCornerInACityFile() throws IOException {
    City loaded = new City(TownFixture.flatParts(2));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));

    assertThat((int) loaded.getCityMap().getTile(9, 9)).isEqualTo(TileConstants.TRAIN_STATION - 4);
  }

  @Test
  void isCountedAgainAfterACheckpoint() {
    parts.getCensus().count(CensusCounter.TRAIN_STATION);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.TRAIN_STATION)).isEqualTo(1);
  }
}
