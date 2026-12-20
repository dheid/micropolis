package micropolisj.subsystem.platform;

import java.nio.file.FileSystems;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import micropolisj.foundation.power.PowerState;
import org.jspecify.annotations.Nullable;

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
          FileSystems.getDefault().getPath("/sys", "class", "power_supply"),
          busCommands(System::getenv, new SystemCommand()));
    }
    if (system.startsWith("mac")) {
      return new MacPowerProbe(new SystemCommand());
    }
    if (system.startsWith("windows")) {
      return new WindowsPowerProbe(new WindowsSystemPower());
    }
    return () -> PowerState.MAINS;
  }

  /**
   * Gets how to run the programs that ask over D-Bus. The confinement of our snap allows none of
   * those questions and denies {@code busctl} already the socket name it binds, so there they are
   * not run and answer nothing (docs/SUSTAINABILITY.md).
   */
  static Function<List<String>, String> busCommands(
      UnaryOperator<@Nullable String> environment, Function<List<String>, String> commands) {
    // snap/snapcraft.yaml; the variable of another snap is inherited by what it starts
    return "micropolis-java".equals(environment.apply("SNAP_NAME")) ? command -> "" : commands;
  }
}
