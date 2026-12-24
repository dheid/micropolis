package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A museum survives a city file and a checkpoint (#396). */
class MuseumStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  MuseumStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.SOLAR, 10, 10);
    TownFixture.buildOk(city, MicropolisTool.WIRE, 12, 10);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 14, 10);
    TownFixture.buildOk(city, MicropolisTool.MUSEUM, 14, 13);
  }

  /** The land value beside the museum after the next land scan. */
  private int scannedValue() {
    parts.getScans().scanLand(0);
    return parts.getScans().getLandValue(14, 10);
  }

  @Test
  void keepsItsCornerInACityFile() throws IOException {
    City loaded = new City(TownFixture.flatParts(2));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));

    assertThat((int) loaded.getCityMap().getTile(13, 12)).isEqualTo(TileConstants.MUSEUM - 4);
  }

  @Test
  void isCountedAgainAfterACheckpoint() {
    parts.getCensus().count(CensusCounter.MUSEUM);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.MUSEUM)).isEqualTo(1);
  }

  @Test
  void keepsItsEffectThroughACheckpointBeforeTheLandScan() {
    TownFixture.tick(city, 64);
    parts.getScans().clearStations();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    int uninterrupted = scannedValue();
    parts.getScans().clearStations();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(scannedValue()).isEqualTo(uninterrupted);
  }
}
