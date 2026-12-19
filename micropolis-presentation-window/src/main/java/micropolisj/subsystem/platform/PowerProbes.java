package micropolisj.subsystem.platform;

import java.nio.file.FileSystems;
import java.util.Locale;
import java.util.function.Supplier;
import micropolisj.foundation.power.PowerState;

/** The probe of the power state for the system the game runs on. */
public final class PowerProbes {

  private PowerProbes() {}

  /**
   * Gets a probe for the system of the given {@code os.name}. A probe may run a program, so ask it
   * in the background; it answers {@link PowerState#MAINS} if the system says nothing.
   */
  public static Supplier<PowerState> forSystem(String osName) {
    String system = osName.toLowerCase(Locale.ROOT);
    if (system.startsWith("linux")) {
      return new LinuxPowerProbe(
          FileSystems.getDefault().getPath("/sys", "class", "power_supply"), new SystemCommand());
    }
    if (system.startsWith("mac")) {
      return new MacPowerProbe(new SystemCommand());
    }
    if (system.startsWith("windows")) {
      return new WindowsPowerProbe(new WindowsSystemPower());
    }
    return () -> PowerState.MAINS;
  }
}
