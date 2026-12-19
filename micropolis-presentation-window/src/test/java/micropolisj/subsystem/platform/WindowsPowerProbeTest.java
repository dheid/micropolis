package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.api.Test;

/** The bytes are those of the structure {@code SYSTEM_POWER_STATUS}. */
class WindowsPowerProbeTest {

  private static PowerState probe(int lineStatus, int saver) {
    byte[] status = new byte[12];
    status[0] = (byte) lineStatus;
    status[3] = (byte) saver;
    return new WindowsPowerProbe(() -> status).get();
  }

  @Test
  void seesTheBattery() {
    assertThat(probe(0, 0).onBattery()).isTrue();
  }

  @Test
  void seesMainsPower() {
    assertThat(probe(1, 0).onBattery()).isFalse();
  }

  @Test
  void assumesMainsPowerWhenTheLineStatusIsUnknown() {
    assertThat(probe(255, 0).onBattery()).isFalse();
  }

  @Test
  void seesTheBatterySaver() {
    assertThat(probe(1, 1).powerSaver()).isTrue();
  }

  @Test
  void takesAnUnknownSaverStatusForNoSaving() {
    assertThat(probe(1, 255).powerSaver()).isFalse();
  }
}
