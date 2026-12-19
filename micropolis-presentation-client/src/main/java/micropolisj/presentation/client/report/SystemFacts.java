package micropolisj.presentation.client.report;

import java.util.Properties;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * What a problem may depend on beside the versions: how the game was installed, the desktop and the
 * memory. Only whether a variable with a path is set counts, never its value.
 *
 * @param installation the kind of package the game runs from
 * @param desktop the kind of session, the desktop and the chosen renderer, empty if unknown
 * @param memory the used and the largest memory of the game and the number of processors
 */
record SystemFacts(String installation, String desktop, String memory) {

  private static final long MEGABYTE = 1024L * 1024;

  static SystemFacts read(
      Properties system, UnaryOperator<@Nullable String> environment, Runtime runtime) {
    return new SystemFacts(
        installation(system, environment),
        Stream.of("XDG_SESSION_TYPE", "XDG_CURRENT_DESKTOP", "SKIKO_RENDER_API")
            .map(environment)
            .filter(value -> value != null && !value.isBlank())
            .collect(Collectors.joining(", ")),
        (runtime.totalMemory() - runtime.freeMemory()) / MEGABYTE
            + " of "
            + runtime.maxMemory() / MEGABYTE
            + " MB, "
            + runtime.availableProcessors()
            + " processors");
  }

  private static String installation(
      Properties system, UnaryOperator<@Nullable String> environment) {
    if (environment.apply("SNAP") != null) {
      return "snap";
    }
    if (environment.apply("APPIMAGE") != null) {
      return "AppImage";
    }
    return system.containsKey("jpackage.app-path") ? "installer or archive" : "JAR";
  }
}
