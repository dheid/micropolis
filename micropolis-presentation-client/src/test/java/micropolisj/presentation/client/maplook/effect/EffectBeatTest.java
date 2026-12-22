package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EffectBeatTest {
  private static final long MILLI = 1_000_000L;

  @ParameterizedTest
  @CsvSource({"20,true", "10,true", "5,true", "4,true", "30,false", "15,false", "8,false"})
  void fitsOnlyARateThatDividesTheBeats(int framesPerSecond, boolean fits) {
    assertThat(EffectBeat.fits(framesPerSecond)).isEqualTo(fits);
  }

  @ParameterizedTest
  @CsvSource({"0,20,50", "1,20,49", "50,20,50", "66,20,34", "116,10,84", "16,4,234"})
  void waitsUntilTheNextPointOfTheGrid(long frameMillis, int framesPerSecond, long wait) {
    assertThat(EffectBeat.delayMillis(frameMillis * MILLI, framesPerSecond)).isEqualTo(wait);
  }

  @Test
  void roundsTheWaitUpSoThatItNeverWakesBeforeTheGridPoint() {
    assertThat(EffectBeat.delayMillis(50 * MILLI - 1, 20)).isEqualTo(1);
  }

  @Test
  void countsTheBeatsOfTheFrameClock() {
    assertThat(EffectBeat.beatOf(149 * MILLI)).isEqualTo(2);
  }
}
