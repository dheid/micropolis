package micropolisj.presentation.client.report;

import java.util.Locale;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.client.text.RuntimeInfo;

/**
 * Where a problem happened, in English, because the maintainers read it.
 *
 * @param version the version of the game
 * @param system the operating system and the Java version
 * @param language the language the game is shown in
 */
public record ReportEnvironment(String version, String system, String language) {

  public static ReportEnvironment describe(BuildInfo build, RuntimeInfo runtime, Locale locale) {
    return new ReportEnvironment(
        build.version() + " (build " + build.build() + ")",
        runtime.operatingSystem()
            + ", Java "
            + runtime.javaVersion()
            + " ("
            + runtime.javaVendor()
            + ")",
        locale.getDisplayName(Locale.ENGLISH));
  }
}
