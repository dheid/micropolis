package micropolisj.subsystem.platform;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;

/** A Linux desktop whose screen tools answer what the test says. */
@Getter(AccessLevel.PACKAGE)
final class FakeDisplay {
  static final String SCALE_PROPERTY = "sun.java2d.uiScale";
  static final String FOUR_K = "DP-1 connected 3840x2160+0+0 (normal) 600mm x 330mm";

  private final Map<String, String> properties = new HashMap<>(Map.of("os.name", "Linux"));
  private final Map<String, String> environment = new HashMap<>();
  private final Map<String, String> commands = new HashMap<>();

  void screens(String... lines) {
    commands.put("xrandr", String.join("\n", lines));
  }

  void fontDpi(int dpi) {
    commands.put("xrdb", "Xft.dpi:\t" + dpi + "\n");
  }

  /** The scale Java is told after applying the chosen percentage. */
  Optional<String> applied(int percent) {
    scaling().apply(percent);
    return Optional.ofNullable(properties.get(SCALE_PROPERTY));
  }

  /** The factor left to the look and feel after applying the chosen percentage. */
  float zoom(int percent) {
    return scaling().apply(percent);
  }

  private DisplayScaling scaling() {
    return new DisplayScaling(
        properties::get,
        environment::get,
        command -> Optional.ofNullable(commands.get(command.get(0))),
        properties::put);
  }
}
