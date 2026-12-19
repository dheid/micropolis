package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

/** Runs on macOS only, to check that {@code pmset} still answers as expected. */
class MacPowerCommandTest {

  @Test
  @EnabledOnOs(OS.MAC)
  void getsThePowerSourceFromPmset() {
    assertThat(new SystemCommand().apply(List.of("/usr/bin/pmset", "-g", "batt")))
        .startsWith("Now drawing from '");
  }
}
