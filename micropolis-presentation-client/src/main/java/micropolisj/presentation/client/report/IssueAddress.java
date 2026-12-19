package micropolisj.presentation.client.report;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URI;
import java.net.URLEncoder;
import java.util.stream.Stream;

/**
 * The address that opens the bug report form of the repository with a report filled in. A file
 * cannot be attached by an address, so the player pastes the picture into the form.
 */
public final class IssueAddress {

  // GitHub refuses addresses of about 8,000 characters, and asking to sign in first makes them
  // longer still
  static final int MAX_LENGTH = 6000;

  private static final String FORM =
      "https://github.com/dheid/micropolis/issues/new?template=bug_report.yml";
  // what stays of each text the game recorded before the text of the player is shortened
  private static final int RECORD_KEPT = 600;
  private static final String OMITTED = "\n[…]\n";

  private IssueAddress() {}

  /** The report as it is sent: long texts lose their middle until the address is short enough. */
  private static IssueReport fitting(IssueReport report) {
    IssueReport fitted = report;
    while (address(fitted).length() > MAX_LENGTH) {
      fitted = shortened(fitted);
    }
    return fitted;
  }

  public static URI uriFor(IssueReport report) {
    return URI.create(address(fitting(report)));
  }

  private static String address(IssueReport report) {
    StringBuilder address = new StringBuilder(FORM);
    String title = report.title();
    if (!title.isEmpty()) {
      append(address, "title", title);
    }
    report.fields().forEach(field -> append(address, field.id(), field.value()));
    return address.toString();
  }

  private static void append(StringBuilder address, String name, String value) {
    address.append('&').append(name).append('=').append(URLEncoder.encode(value, UTF_8));
  }

  /** The log first, then what the game recorded, then whichever text is the longest. */
  private static IssueReport shortened(IssueReport report) {
    int longest =
        Stream.of(report.happened(), report.steps(), report.details(), report.logs())
            .mapToInt(String::length)
            .max()
            .orElse(0);
    if (givesWay(report.logs(), longest)) {
      return report.withLogs(cut(report.logs()));
    }
    if (givesWay(report.details(), longest)) {
      return report.withDetails(cut(report.details()));
    }
    if (givesWay(report.steps(), longest)) {
      return report.withSteps(cut(report.steps()));
    }
    return report.withHappened(cut(report.happened()));
  }

  private static boolean givesWay(String text, int longest) {
    return text.length() > RECORD_KEPT || text.length() == longest;
  }

  /** Four fifths of the text: its start and its end, which names the cause of a stack trace. */
  private static String cut(String text) {
    int length = text.codePointCount(0, text.length());
    int kept = length * 4 / 5 - OMITTED.length();
    if (kept <= 0) {
      return "";
    }
    int head = text.offsetByCodePoints(0, kept * 2 / 3);
    int tail = text.offsetByCodePoints(text.length(), -(kept - kept * 2 / 3));
    return text.substring(0, head) + OMITTED + text.substring(tail);
  }
}
