package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.api.Test;

class PowerProbesTest {

  @Test
  void asksLinuxThroughSysfs() {
    assertThat(PowerProbes.forSystem("Linux")).isInstanceOf(LinuxPowerProbe.class);
  }

  @Test
  void asksMacOsThroughPmset() {
    assertThat(PowerProbes.forSystem("Mac OS X")).isInstanceOf(MacPowerProbe.class);
  }

  @Test
  void asksWindowsThroughItsKernel() {
    assertThat(PowerProbes.forSystem("Windows 11")).isInstanceOf(WindowsPowerProbe.class);
  }

  @Test
  void assumesMainsPowerOnAnyOtherSystem() {
    assertThat(PowerProbes.forSystem("Plan 9").get()).isEqualTo(PowerState.MAINS);
  }
}
