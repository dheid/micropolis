package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Out-of-range header values in untrusted city files must be replaced by safe defaults. */
class LoadSanitizingTest {

  /** Start of the miscellaneous values, see docs/SAVE_FORMAT.md. */
  private static final int MISC_OFFSET = 0x0B40;

  private static final int RES_POP_OFFSET = MISC_OFFSET + 4;
  private static final int RES_VALVE_OFFSET = MISC_OFFSET + 10;
  private static final int LAND_VALUE_OFFSET = MISC_OFFSET + 24;
  private static final int FUNDS_OFFSET = MISC_OFFSET + 100;
  private static final int ROAD_PERCENT_OFFSET = MISC_OFFSET + 124;
  private static final int MAP_OFFSET = 0x0C30;
  private static final int CITY_TIME_OFFSET = MISC_OFFSET + 16;
  private static final int GAME_LEVEL_OFFSET = MISC_OFFSET + 30;
  private static final int CITY_CLASS_OFFSET = MISC_OFFSET + 32;
  private static final int CITY_SCORE_OFFSET = MISC_OFFSET + 34;
  private static final int CITY_TAX_OFFSET = MISC_OFFSET + 112;

  @TempDir private Path dir;

  private Micropolis loadWithPatchedShort(int offset, short value) throws IOException {
    return loadPatched(offset, ByteBuffer.allocate(2).putShort(value).array());
  }

  private Micropolis loadPatched(int offset, byte[] bytes) throws IOException {
    File file = dir.resolve("patched.cty").toFile();
    TestTown.town(1).save(file);
    byte[] data = Files.readAllBytes(file.toPath());
    System.arraycopy(bytes, 0, data, offset, bytes.length);
    Files.write(file.toPath(), data);
    Micropolis loaded = new Micropolis(new Random(1));
    loaded.load(file);
    return loaded;
  }

  @Test
  void negativeCityTimeBecomesZero() throws IOException {
    Micropolis loaded = loadPatched(CITY_TIME_OFFSET, ByteBuffer.allocate(4).putInt(-5).array());

    assertThat(loaded.getCityTime()).isZero();
  }

  @Test
  void outOfRangeTaxRateBecomesTheDefault() throws IOException {
    Micropolis loaded = loadWithPatchedShort(CITY_TAX_OFFSET, (short) 99);

    assertThat(loaded.getBudget().getCityTax()).isEqualTo(7);
  }

  @Test
  void outOfRangeGameLevelBecomesEasy() throws IOException {
    Micropolis loaded = loadWithPatchedShort(GAME_LEVEL_OFFSET, (short) 9);

    assertThat(loaded.getOptions().gameLevel()).isZero();
  }

  @Test
  void outOfRangeCityClassBecomesZero() throws IOException {
    Micropolis loaded = loadWithPatchedShort(CITY_CLASS_OFFSET, (short) 77);

    assertThat(loaded.getEvaluation().getCityClass()).isZero();
  }

  @Test
  void outOfRangeCityScoreBecomesFiveHundred() throws IOException {
    Micropolis loaded = loadWithPatchedShort(CITY_SCORE_OFFSET, (short) 5000);

    assertThat(loaded.getEvaluation().getCityScore()).isEqualTo(500);
  }

  @Test
  void negativeFundsBecomeZero() throws IOException {
    Micropolis loaded = loadPatched(FUNDS_OFFSET, ByteBuffer.allocate(4).putInt(-1).array());

    assertThat(loaded.getBudget().getTotalFunds()).isZero();
  }

  @Test
  void hugeFundsAreCappedSoThatIncomeCannotOverflow() throws IOException {
    Micropolis loaded =
        loadPatched(FUNDS_OFFSET, ByteBuffer.allocate(4).putInt(Integer.MAX_VALUE).array());

    assertThat(loaded.getBudget().getTotalFunds()).isEqualTo(1_000_000_000);
  }

  @Test
  void negativePopulationBecomesZero() throws IOException {
    Micropolis loaded = loadWithPatchedShort(RES_POP_OFFSET, (short) -8);

    assertThat(loaded.getCensus().get(CensusCounter.RESIDENTIAL_POPULATION)).isZero();
  }

  @Test
  void outOfRangeDemandIsClampedToItsLimit() throws IOException {
    Micropolis loaded = loadWithPatchedShort(RES_VALVE_OFFSET, (short) 30_000);

    assertThat(loaded.getDemand().getResValve()).isEqualTo(2000);
  }

  @Test
  void negativeLandValueBecomesZero() throws IOException {
    Micropolis loaded = loadWithPatchedShort(LAND_VALUE_OFFSET, (short) -1);
    File file = dir.resolve("resaved.cty").toFile();

    loaded.save(file);

    assertThat(ByteBuffer.wrap(Files.readAllBytes(file.toPath())).getShort(LAND_VALUE_OFFSET))
        .isZero();
  }

  @Test
  void fundingAboveOneHundredPercentIsCapped() throws IOException {
    Micropolis loaded =
        loadPatched(ROAD_PERCENT_OFFSET, ByteBuffer.allocate(4).putInt(10 * 65_536).array());

    assertThat(loaded.generateBudget().getRoadPercent()).isEqualTo(1.0);
  }

  @Test
  void unknownTileBecomesDirt() throws IOException {
    Micropolis loaded = loadWithPatchedShort(MAP_OFFSET, (short) 1023);

    assertThat(loaded.getTile(0, 0)).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void zoneThatSticksOutOfTheMapBecomesDirt() throws IOException {
    Micropolis loaded = loadWithPatchedShort(MAP_OFFSET, (short) TileConstants.NUCLEAR);

    assertThat(loaded.getTile(0, 0)).isEqualTo(TileConstants.DIRT);
  }
}
