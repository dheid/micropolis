package micropolisj.subsystem.platform;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The directory stands for {@code /sys/class/power_supply}. */
class LinuxPowerProbeTest {
  @TempDir private Path supplies;
  private String profile = "s \"balanced\"\n";

  private PowerState probe() {
    return new LinuxPowerProbe(supplies, command -> profile).get();
  }

  private void supply(String name, String... properties) throws IOException {
    Path directory = Files.createDirectory(supplies.resolve(name));
    String lines =
        Stream.of(properties).map(property -> "POWER_SUPPLY_" + property + "\n").collect(joining());
    Files.writeString(directory.resolve("uevent"), "DEVTYPE=power_supply\n" + lines);
  }

  @Test
  void seesADischargingBattery() throws IOException {
    supply("AC", "TYPE=Mains", "ONLINE=0");
    supply("BAT0", "TYPE=Battery", "STATUS=Discharging");

    assertThat(probe().onBattery()).isTrue();
  }

  @Test
  void seesMainsPowerWhileTheBatteryCharges() throws IOException {
    supply("BAT0", "TYPE=Battery", "STATUS=Charging");

    assertThat(probe().onBattery()).isFalse();
  }

  @Test
  void leavesOutTheBatteryOfAMouse() throws IOException {
    supply("hidpp_battery_0", "TYPE=Battery", "SCOPE=Device", "STATUS=Discharging");

    assertThat(probe().onBattery()).isFalse();
  }

  @Test
  void seesThePowerSaverProfile() {
    profile = "s \"power-saver\"\n";

    assertThat(probe().powerSaver()).isTrue();
  }

  @Test
  void assumesMainsPowerWhenTheSystemSaysNothing() {
    profile = "";
    Path missing = supplies.resolve("missing");

    assertThat(new LinuxPowerProbe(missing, command -> "").get()).isEqualTo(PowerState.MAINS);
  }

  @Test
  void asksThePowerProfilesDaemon() {
    List<String> asked = new ArrayList<>();

    new LinuxPowerProbe(
            supplies,
            command -> {
              asked.addAll(command);
              return "";
            })
        .get();

    assertThat(asked)
        .containsExactly(
            "busctl",
            "--auto-start=no",
            "get-property",
            "net.hadess.PowerProfiles",
            "/net/hadess/PowerProfiles",
            "net.hadess.PowerProfiles",
            "ActiveProfile");
  }
}
