package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

/** Runs on Windows only, which is where the CI checks the native call. */
class WindowsSystemPowerTest {

  @Test
  @EnabledOnOs(OS.WINDOWS)
  void getsTheStatusFromWindows() {
    // the saver status of an answer is 0 or 1; a failed call fills the structure with -1
    assertThat(new WindowsSystemPower().get()[3]).isIn((byte) 0, (byte) 1);
  }
}
