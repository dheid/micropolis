package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Out-of-range header values in untrusted city files must be replaced by safe defaults. */
class LoadSanitizingTest {

  private static final int FUNDS_OFFSET = PatchedCity.MISC_OFFSET + 100;
  private static final int CITY_TIME_OFFSET = PatchedCity.MISC_OFFSET + 16;
  private static final int GAME_LEVEL_OFFSET = PatchedCity.MISC_OFFSET + 30;
  private static final int CITY_CLASS_OFFSET = PatchedCity.MISC_OFFSET + 32;
  private static final int CITY_SCORE_OFFSET = PatchedCity.MISC_OFFSET + 34;
  private static final int CITY_TAX_OFFSET = PatchedCity.MISC_OFFSET + 112;

  @TempDir private Path dir;

  @Test
  void negativeCityTimeBecomesZero() throws IOException {
    Micropolis loaded =
        PatchedCity.with(dir, CITY_TIME_OFFSET, ByteBuffer.allocate(4).putInt(-5).array());

    assertThat(loaded.getSimulation().time().getCityTime()).isZero();
  }

  @Test
  void outOfRangeTaxRateBecomesTheDefault() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, CITY_TAX_OFFSET, (short) 99);

    assertThat(loaded.getBudget().getCityTax()).isEqualTo(7);
  }

  @Test
  void outOfRangeGameLevelBecomesEasy() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, GAME_LEVEL_OFFSET, (short) 9);

    assertThat(loaded.getSettings().getOptions().gameLevel()).isZero();
  }

  @Test
  void outOfRangeCityClassBecomesZero() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, CITY_CLASS_OFFSET, (short) 77);

    assertThat(loaded.getEvaluation().getCityClass()).isZero();
  }

  @Test
  void outOfRangeCityScoreBecomesFiveHundred() throws IOException {
    Micropolis loaded = PatchedCity.withShort(dir, CITY_SCORE_OFFSET, (short) 5000);

    assertThat(loaded.getEvaluation().getCityScore()).isEqualTo(500);
  }

  @Test
  void negativeFundsBecomeZero() throws IOException {
    Micropolis loaded =
        PatchedCity.with(dir, FUNDS_OFFSET, ByteBuffer.allocate(4).putInt(-1).array());

    assertThat(loaded.getBudget().getTotalFunds()).isZero();
  }

  @Test
  void hugeFundsAreCappedSoThatIncomeCannotOverflow() throws IOException {
    Micropolis loaded =
        PatchedCity.with(
            dir, FUNDS_OFFSET, ByteBuffer.allocate(4).putInt(Integer.MAX_VALUE).array());

    assertThat(loaded.getBudget().getTotalFunds()).isEqualTo(1_000_000_000);
  }
}
