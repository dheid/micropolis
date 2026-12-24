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

/** A city hall survives a city file and a checkpoint (#397). */
class CityHallStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  CityHallStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.SOLAR, 100, 70);
    TownFixture.buildOk(city, MicropolisTool.CITY_HALL, 103, 70);
    TownFixture.buildOk(city, MicropolisTool.ROADS, 103, 68);
  }

  /** The land value beside the hall, far from the center, after the next land scan. */
  private int scannedValue() {
    parts.getScans().scanLand(0);
    return parts.getScans().getLandValue(103, 68);
  }

  @Test
  void keepsItsCornerInACityFile() throws IOException {
    City loaded = new City(TownFixture.flatParts(2));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));

    assertThat((int) loaded.getCityMap().getTile(102, 69)).isEqualTo(TileConstants.CITY_HALL - 4);
  }

  @Test
  void isCountedAgainAfterACheckpoint() {
    parts.getCensus().count(CensusCounter.CITY_HALL);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.CITY_HALL)).isEqualTo(1);
  }

  @Test
  void staysACenterThroughACheckpointBeforeTheLandScan() {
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
