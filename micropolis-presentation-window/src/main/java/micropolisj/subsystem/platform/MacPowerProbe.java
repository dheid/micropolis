package micropolisj.subsystem.platform;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.power.PowerState;

/** Asks {@code pmset}, the power management tool of macOS. */
@RequiredArgsConstructor
final class MacPowerProbe implements Supplier<PowerState> {
  private static final String PMSET = "/usr/bin/pmset";

  // Macs that also have a high power mode report "powermode", with 1 for low power
  private static final Pattern LOW_POWER_MODE =
      Pattern.compile("^\\s*(lowpowermode|powermode)\\s+1\\b", Pattern.MULTILINE);

  private final Function<List<String>, String> commands;

  @Override
  public PowerState get() {
    return new PowerState(
        commands.apply(List.of(PMSET, "-g", "batt")).contains("'Battery Power'"),
        LOW_POWER_MODE.matcher(commands.apply(List.of(PMSET, "-g"))).find());
  }
}
