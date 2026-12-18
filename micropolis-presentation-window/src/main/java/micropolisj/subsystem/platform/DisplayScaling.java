package micropolisj.subsystem.platform;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.UiScale;
import org.jspecify.annotations.Nullable;

/**
 * Tells Java how much to scale the user interface. It has to happen before the first use of AWT,
 * which is why the screen is asked through the X11 tools instead. Windows and macOS scale Java
 * programs themselves; on Linux Java only does so if {@code GDK_SCALE} is set. A chosen size is
 * split into a whole factor for Java2D and the rest for the look and feel.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class DisplayScaling {
  private static final String SCALE_PROPERTY = "sun.java2d.uiScale";
  private static final Pattern DPI = Pattern.compile("(?m)^Xft\\.dpi:\\s*(\\d{2,4})\\b");
  private static final Pattern SCREEN =
      Pattern.compile("(?m)^\\S+ connected (primary )?(\\d{3,5})x(\\d{3,5})\\+");
  private static final int UNSCALED = 100;
  private static final int COMMAND_TIMEOUT_SECONDS = 2;

  private final Function<String, @Nullable String> property;
  private final UnaryOperator<@Nullable String> environment;
  private final Function<List<String>, Optional<String>> command;
  private final BiConsumer<String, String> setProperty;

  /** The scaling of the running Java program. */
  public static DisplayScaling system() {
    return new DisplayScaling(
        System::getProperty, System::getenv, DisplayScaling::run, System::setProperty);
  }

  /**
   * Applies the chosen scale; a scale given on the command line wins.
   *
   * @return the factor the look and feel still has to enlarge text and controls by, see {@link
   *     InterfaceLook#zoom}
   */
  public float apply(int percent) {
    if (property.apply(SCALE_PROPERTY) != null) {
      return 1;
    }
    String os = property.apply("os.name");
    if (percent == UiScale.AUTOMATIC) {
      applyAutomatic(os);
      return 1;
    }
    // Java on macOS ignores the property and follows the screen
    if (os != null && os.startsWith("Mac")) {
      return (float) percent / UNSCALED;
    }
    set(ScreenScale.wholeFactor(percent) * UNSCALED);
    return ScreenScale.zoomOnTopOfWholeFactor(percent);
  }

  private void applyAutomatic(@Nullable String os) {
    if (os == null || !os.startsWith("Linux") || environment.apply("GDK_SCALE") != null) {
      return;
    }
    OptionalInt desktop = desktopScale();
    int automatic = desktop.isPresent() ? desktop.getAsInt() : screenScale();
    if (automatic > UNSCALED) {
      set(automatic);
    }
  }

  private void set(int percent) {
    setProperty.accept(SCALE_PROPERTY, Double.toString(percent / 100.0));
  }

  private OptionalInt desktopScale() {
    Matcher dpi = DPI.matcher(command.apply(List.of("xrdb", "-query")).orElse(""));
    if (dpi.find()) {
      int scale = ScreenScale.forDpi(Integer.parseInt(dpi.group(1)));
      if (scale > UNSCALED) {
        return OptionalInt.of(scale);
      }
    }
    return OptionalInt.empty();
  }

  private int screenScale() {
    String screens = command.apply(List.of("xrandr", "--current")).orElse("");
    Matcher screen = SCREEN.matcher(screens);
    int scale = UNSCALED;
    boolean first = true;
    while (screen.find()) {
      boolean primary = screen.group(1) != null;
      if (first || primary) {
        scale =
            ScreenScale.forScreen(
                Integer.parseInt(screen.group(2)), Integer.parseInt(screen.group(3)));
        first = false;
      }
    }
    return scale;
  }

  private static Optional<String> run(List<String> commandLine) {
    try {
      Process process =
          new ProcessBuilder(commandLine).redirectError(ProcessBuilder.Redirect.DISCARD).start();
      process.onExit().orTimeout(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS).join();
      try (InputStream output = process.getInputStream()) {
        return Optional.of(new String(output.readAllBytes(), StandardCharsets.UTF_8));
      }
    } catch (IOException | CompletionException e) {
      // the tool is missing or hangs, so the screen stays unknown
      return Optional.empty();
    }
  }
}
