package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class ShockWaveTest {
  private static final long START = Duration.ofSeconds(5).toNanos();

  private final ShockWave wave = new ShockWave(600, 96f);

  private static long after(int millis) {
    return START + Duration.ofMillis(millis).toNanos();
  }

  @Test
  void isAtThreeQuartersOfItsRadiusAfterHalfTheTime() {
    wave.start(START);

    assertThat(wave.radiusAt(after(300))).isEqualTo(72f);
  }

  @Test
  void hasHalfItsStrengthAfterHalfTheTime() {
    wave.start(START);

    assertThat(wave.strengthAt(after(300))).isEqualTo(0.5f);
  }

  @Test
  void stopsRunningAfterItsDuration() {
    wave.start(START);

    assertThat(wave.isRunning(after(600))).isFalse();
  }

  @Test
  void hasNoStrengthAfterItsDuration() {
    wave.start(START);

    assertThat(wave.strengthAt(after(600))).isZero();
  }

  @Test
  void doesNotRunBeforeItIsStarted() {
    assertThat(wave.isRunning(START)).isFalse();
  }

  @Test
  void startsAnewWhileItRuns() {
    wave.start(START);

    wave.start(after(300));

    assertThat(wave.strengthAt(after(600))).isEqualTo(0.5f);
  }
}
