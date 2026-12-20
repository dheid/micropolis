package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.api.Test;

class PowerProbesTest {

  private static final List<String> BUSCTL = List.of("busctl");
  private static final String ANSWER = "answer";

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

  // the confinement of the snap answers busctl with a denial, which the smoke test reports
  @Test
  void leavesTheBusAloneInTheSnap() {
    assertThat(PowerProbes.busCommands(name -> "micropolis-java", command -> ANSWER).apply(BUSCTL))
        .isEmpty();
  }

  @Test
  void asksTheBusOutsideASnap() {
    assertThat(PowerProbes.busCommands(name -> null, command -> ANSWER).apply(BUSCTL))
        .isEqualTo(ANSWER);
  }

  @Test
  void asksTheBusInAShellOfAnotherSnap() {
    assertThat(PowerProbes.busCommands(name -> "code", command -> ANSWER).apply(BUSCTL))
        .isEqualTo(ANSWER);
  }
}
