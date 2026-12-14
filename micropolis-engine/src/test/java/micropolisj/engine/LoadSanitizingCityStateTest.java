package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Impossible city state in untrusted city files must be replaced by safe values. */
class LoadSanitizingCityStateTest {

  private static final int RES_POP_OFFSET = PatchedCity.MISC_OFFSET + 4;
  private static final int RES_VALVE_OFFSET = PatchedCity.MISC_OFFSET + 10;
  private static final int LAND_VALUE_OFFSET = PatchedCity.MISC_OFFSET + 24;
  private static final int ROAD_PERCENT_OFFSET = PatchedCity.MISC_OFFSET + 124;
  private static final int MAP_OFFSET = 0x0C30;

  @TempDir private Path dir;

  @Test
  void negativePopulationBecomesZero() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, RES_POP_OFFSET, (short) -8);

    assertThat(loaded.getCensus().get(CensusCounter.RESIDENTIAL_POPULATION)).isZero();
  }

  @Test
  void outOfRangeDemandIsClampedToItsLimit() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, RES_VALVE_OFFSET, (short) 30_000);

    assertThat(loaded.getDemand().getResValve()).isEqualTo(2000);
  }

  @Test
  void negativeLandValueBecomesZero() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, LAND_VALUE_OFFSET, (short) -1);
    File file = dir.resolve("resaved.cty").toFile();

    loaded.save(file);

    assertThat(ByteBuffer.wrap(Files.readAllBytes(file.toPath())).getShort(LAND_VALUE_OFFSET))
        .isZero();
  }

  @Test
  void fundingAboveOneHundredPercentIsCapped() throws IOException {
    Micropolis loaded =
        PatchedCity.with(
            dir, ROAD_PERCENT_OFFSET, ByteBuffer.allocate(4).putInt(10 * 65_536).array());

    assertThat(loaded.generateBudget().getRoadPercent()).isEqualTo(1.0);
  }

  @Test
  void unknownTileBecomesDirt() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, MAP_OFFSET, (short) 1023);

    assertThat(loaded.getCityMap().getTile(0, 0)).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void zoneThatSticksOutOfTheMapBecomesDirt() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, MAP_OFFSET, (short) TileConstants.NUCLEAR);

    assertThat(loaded.getCityMap().getTile(0, 0)).isEqualTo(TileConstants.DIRT);
  }
}
