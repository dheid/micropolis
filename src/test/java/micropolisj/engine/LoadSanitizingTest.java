package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Out-of-range header values in untrusted city files must be replaced by safe defaults. */
class LoadSanitizingTest {

  /** Start of the miscellaneous values, see docs/SAVE_FORMAT.md. */
  private static final int MISC_OFFSET = 0x0B40;

  private static final int CITY_TIME_OFFSET = MISC_OFFSET + 16;
  private static final int GAME_LEVEL_OFFSET = MISC_OFFSET + 30;
  private static final int CITY_CLASS_OFFSET = MISC_OFFSET + 32;
  private static final int CITY_SCORE_OFFSET = MISC_OFFSET + 34;
  private static final int CITY_TAX_OFFSET = MISC_OFFSET + 112;

  @TempDir Path dir;

  private Micropolis loadWithPatchedShort(int offset, short value) throws IOException {
    return loadPatched(offset, ByteBuffer.allocate(2).putShort(value).array());
  }

  private Micropolis loadPatched(int offset, byte[] bytes) throws IOException {
    File file = dir.resolve("patched.cty").toFile();
    TestTown.town(1).save(file);
    byte[] data = Files.readAllBytes(file.toPath());
    System.arraycopy(bytes, 0, data, offset, bytes.length);
    Files.write(file.toPath(), data);
    Micropolis loaded = new Micropolis();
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

    assertThat(loaded.getCityTax()).isEqualTo(7);
  }

  @Test
  void outOfRangeGameLevelBecomesEasy() throws IOException {
    Micropolis loaded = loadWithPatchedShort(GAME_LEVEL_OFFSET, (short) 9);

    assertThat(loaded.getGameLevel()).isZero();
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
}
