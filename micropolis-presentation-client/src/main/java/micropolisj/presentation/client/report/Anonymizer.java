package micropolisj.presentation.client.report;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;

/**
 * Removes what would tell who the player is from a text that becomes public: file paths, e-mail
 * addresses and the name of the user account. When in doubt it removes more, not less.
 *
 * <p>The name of the account and its home folder are empty if unknown.
 */
@RequiredArgsConstructor
public final class Anonymizer {

  private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+");

  // the start of a path: a file address, the home folder, a drive, a network share or a root with
  // at least two names below it; then every name that a separator follows, spaces included, and the
  // last name up to the next space
  private static final Pattern PATH =
      Pattern.compile(
          "(?:file:/*|~[/\\\\]|(?<!\\w)[A-Za-z]:[/\\\\]|\\\\\\\\(?=[^\\\\\\s]+\\\\)"
              + "|(?<![\\w/\\\\.<-])/(?=[^/\\s]+/))"
              + "(?:[^/\\\\\\n:\"<>|]*+[/\\\\])*"
              + "[^\\s/\\\\:\"'()<>|,;]*");

  private final String userName;
  private final String homeDirectory;

  public String clean(String text) {
    String cleaned = EMAIL.matcher(text).replaceAll("<email>");
    // first, because the path pattern cannot tell where a last name with a space ends
    if (!homeDirectory.isBlank() && !"/".equals(homeDirectory)) {
      cleaned = cleaned.replace(homeDirectory, "~");
    }
    cleaned = PATH.matcher(cleaned).replaceAll("<path>");
    if (userName.isBlank()) {
      return cleaned;
    }
    return Pattern.compile(
            "(?<![\\p{L}\\p{N}_])" + Pattern.quote(userName) + "(?![\\p{L}\\p{N}_])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
        .matcher(cleaned)
        .replaceAll(Matcher.quoteReplacement("<user>"));
  }
}
