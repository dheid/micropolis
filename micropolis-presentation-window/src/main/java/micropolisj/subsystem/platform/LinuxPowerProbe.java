package micropolisj.subsystem.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.power.PowerState;

/**
 * Reads the batteries from sysfs and the power saver from the power profiles daemon (or tuned,
 * which answers under the same name), as GNOME and KDE set it.
 */
@RequiredArgsConstructor
final class LinuxPowerProbe implements Supplier<PowerState> {
  private static final List<String> ACTIVE_PROFILE =
      List.of(
          "busctl",
          "--auto-start=no",
          "get-property",
          "net.hadess.PowerProfiles",
          "/net/hadess/PowerProfiles",
          "net.hadess.PowerProfiles",
          "ActiveProfile");

  /** {@code /sys/class/power_supply} */
  private final Path supplies;

  private final Function<List<String>, String> commands;

  @Override
  public PowerState get() {
    return new PowerState(
        drainsABattery(), commands.apply(ACTIVE_PROFILE).contains("\"power-saver\""));
  }

  private boolean drainsABattery() {
    try (Stream<Path> found = Files.list(supplies)) {
      return found.anyMatch(LinuxPowerProbe::isDrainingSystemBattery);
    } catch (IOException e) {
      return false;
    }
  }

  private static boolean isDrainingSystemBattery(Path supply) {
    // the one file of a supply that a confined snap may read too
    List<String> properties = properties(supply.resolve("uevent"));
    // the scope "Device" marks the battery of a mouse or keyboard
    return properties.contains("POWER_SUPPLY_TYPE=Battery")
        && !properties.contains("POWER_SUPPLY_SCOPE=Device")
        && properties.contains("POWER_SUPPLY_STATUS=Discharging");
  }

  private static List<String> properties(Path file) {
    try {
      return Files.readAllLines(file);
    } catch (IOException e) {
      // a supply that was just removed, or a driver that cannot answer
      return List.of();
    }
  }
}
