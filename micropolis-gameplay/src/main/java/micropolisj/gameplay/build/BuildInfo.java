package micropolisj.gameplay.build;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/** Which version of the game runs, so that players can name it in bug reports. */
public record BuildInfo(String version, String build) {

  public static final String UNKNOWN = "unknown";

  private static final String RESOURCE = "/build.properties";
  private static final Pattern COMMIT_HASH = Pattern.compile("[0-9a-f]{7,40}");

  /** Replaces what a build without filtering or without Git leaves behind by {@link #UNKNOWN}. */
  static BuildInfo from(@Nullable String version, @Nullable String build) {
    return new BuildInfo(
        version == null || version.isBlank() || version.startsWith("$") ? UNKNOWN : version,
        build != null && COMMIT_HASH.matcher(build).matches() ? build : UNKNOWN);
  }

  /** The values the build wrote into the game. */
  public static BuildInfo current() {
    Properties properties = new Properties();
    try (InputStream in = checkNotNull(BuildInfo.class.getResourceAsStream(RESOURCE), RESOURCE)) {
      properties.load(in);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + RESOURCE, e);
    }
    return from(properties.getProperty("version"), properties.getProperty("build"));
  }
}
