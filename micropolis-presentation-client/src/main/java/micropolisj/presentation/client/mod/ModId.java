package micropolisj.presentation.client.mod;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Optional;
import java.util.regex.Pattern;

/** The name that tells one mod from all others; it is also the name of its folder. */
public record ModId(String value) {

  private static final Pattern FORMAT = Pattern.compile("[a-z0-9][a-z0-9-]{1,39}");

  public ModId {
    checkArgument(FORMAT.matcher(value).matches(), "Not the id of a mod: %s", value);
  }

  /** The id the text spells, or nothing if it is none. */
  public static Optional<ModId> parse(String text) {
    return FORMAT.matcher(text).matches() ? Optional.of(new ModId(text)) : Optional.empty();
  }

  @Override
  public String toString() {
    return value;
  }
}
