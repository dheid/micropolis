package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.api.Test;

/** The answers of {@code pmset}, shortened. */
class MacPowerProbeTest {
  private static final String ON_MAINS = "Now drawing from 'AC Power'\n";
  private static final String SETTINGS = "System-wide power settings:\n powernap             0\n";

  private static PowerState probe(String battery, String settings) {
    return new MacPowerProbe(
            command -> command.equals(List.of("/usr/bin/pmset", "-g", "batt")) ? battery : settings)
        .get();
  }

  @Test
  void seesTheBattery() {
    assertThat(probe("Now drawing from 'Battery Power'\n", SETTINGS).onBattery()).isTrue();
  }

  @Test
  void seesMainsPower() {
    assertThat(probe(ON_MAINS, SETTINGS).onBattery()).isFalse();
  }

  @Test
  void seesLowPowerMode() {
    assertThat(probe(ON_MAINS, SETTINGS + " lowpowermode         1\n").powerSaver()).isTrue();
  }

  @Test
  void seesLowPowerModeOfAMacWithAHighPowerMode() {
    assertThat(probe(ON_MAINS, SETTINGS + " powermode            1\n").powerSaver()).isTrue();
  }

  @Test
  void takesHighPowerModeForNoSaving() {
    assertThat(probe(ON_MAINS, SETTINGS + " powermode            2\n").powerSaver()).isFalse();
  }

  @Test
  void assumesMainsPowerWhenTheSystemSaysNothing() {
    assertThat(probe("", "")).isEqualTo(PowerState.MAINS);
  }
}
