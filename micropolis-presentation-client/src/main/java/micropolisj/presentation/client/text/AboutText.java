package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import lombok.Getter;
import micropolisj.gameplay.build.BuildInfo;

/**
 * What the About dialog says about the running game: the version lines, the system information that
 * players copy into bug reports, and the links, whatever draws them.
 */
public final class AboutText {
  private static final String WEBSITE = "https://micropolis.daniel-heid.de";
  private static final String REPOSITORY = "https://github.com/dheid/micropolis";

  private final BuildInfo build;
  private final RuntimeInfo runtime;
  @Getter private final List<AboutLink> links;

  public AboutText(BuildInfo build, RuntimeInfo runtime, Locale manualLocale) {
    this.build = checkNotNull(build);
    this.runtime = checkNotNull(runtime);
    links =
        List.of(
            new AboutLink("about.link.website", WEBSITE),
            new AboutLink("about.link.manual", ManualAddress.forLocale(manualLocale)),
            new AboutLink("about.link.source", REPOSITORY),
            new AboutLink("about.link.issues", REPOSITORY + "/issues/new/choose"),
            new AboutLink("about.link.releases", REPOSITORY + "/releases"));
  }

  /** The running game on this system, with the manual in the language of the player. */
  public static AboutText current() {
    return new AboutText(BuildInfo.current(), RuntimeInfo.current(), Locale.getDefault());
  }

  /** The version and build, then Java and the operating system, in two lines. */
  public String versionLine() {
    return format("about.version", shown(build.version()), shown(build.build()))
        + "\n"
        + format("about.java", runtime.javaVersion(), runtime.javaVendor())
        + " · "
        + runtime.operatingSystem();
  }

  /** English on purpose: it is pasted into issues of the project. */
  public String report() {
    return STRINGS.getString("PRODUCT")
        + " "
        + build.version()
        + " (build "
        + build.build()
        + ")\nJava "
        + runtime.javaVersion()
        + ", "
        + runtime.javaVendor()
        + "\n"
        + runtime.operatingSystem();
  }

  private static String shown(String value) {
    return BuildInfo.UNKNOWN.equals(value) ? STRINGS.getString("about.unknown") : value;
  }

  private static String format(String key, Object... arguments) {
    return MessageFormat.format(STRINGS.getString(key), arguments);
  }
}
