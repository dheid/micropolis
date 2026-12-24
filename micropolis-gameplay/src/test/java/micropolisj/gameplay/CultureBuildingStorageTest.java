package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A stage and a large park survive a city file and a checkpoint (#1141). */
class CultureBuildingStorageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  CultureBuildingStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.SOLAR, 10, 10);
    TownFixture.buildOk(city, MicropolisTool.WIRE, 12, 10);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 14, 10);
    TownFixture.buildOk(city, MicropolisTool.STAGE, 14, 13);
    TownFixture.buildOk(city, MicropolisTool.LARGE_PARK, 17, 10);
  }

  /** The land value between the buildings after the next land scan. */
  private int scannedValue() {
    parts.getScans().scanLand(0);
    return parts.getScans().getLandValue(14, 10);
  }

  private int restored(CensusCounter counter) {
    parts.getCensus().count(counter);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();
    city.getStorage().getCheckpoints().restore(checkpoint);
    return parts.getCensus().get(counter);
  }

  @Test
  void keepsTheirCornersInACityFile() throws IOException {
    City loaded = new City(TownFixture.flatParts(2));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));

    assertThat(new int[] {loaded.getCityMap().getTile(13, 12), loaded.getCityMap().getTile(16, 9)})
        .containsExactly(1080, 1090);
  }

  @Test
  void countsTheStageAgainAfterACheckpoint() {
    assertThat(restored(CensusCounter.OPEN_AIR_STAGE)).isEqualTo(1);
  }

  @Test
  void countsTheLargeParkAgainAfterACheckpoint() {
    assertThat(restored(CensusCounter.LARGE_PARK)).isEqualTo(1);
  }

  @Test
  void keepsTheirEffectThroughACheckpointBeforeTheLandScan() {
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
