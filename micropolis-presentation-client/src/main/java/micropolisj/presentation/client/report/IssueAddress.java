package micropolisj.presentation.client.report;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URI;
import java.net.URLEncoder;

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
  private static final int TITLE_LENGTH = 70;
  // what stays of a stack trace before the text of the player is shortened
  private static final int LOGS_KEPT = 600;
  private static final String OMITTED = "\n[…]\n";

  private IssueAddress() {}

  /** The report as it is sent: long texts lose their middle until the address is short enough. */
  public static IssueReport fitting(IssueReport report) {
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
    String title = titleOf(report.draft().happened());
    if (!title.isEmpty()) {
      append(address, "title", title);
    }
    report.fields().forEach(field -> append(address, field.id(), field.value()));
    return address.toString();
  }

  private static void append(StringBuilder address, String name, String value) {
    address.append('&').append(name).append('=').append(URLEncoder.encode(value, UTF_8));
  }

  private static String titleOf(String happened) {
    String line = happened.strip().lines().findFirst().orElse("");
    int length = Math.min(TITLE_LENGTH, line.codePointCount(0, line.length()));
    return line.substring(0, line.offsetByCodePoints(0, length));
  }

  /** The stack trace first, then whichever text is the longest. */
  private static IssueReport shortened(IssueReport report) {
    ProblemDraft draft = report.draft();
    String happened = draft.happened();
    String expected = draft.expected();
    String steps = draft.steps();
    String logs = report.logs();
    int longest = Math.max(happened.length(), Math.max(expected.length(), steps.length()));
    if (logs.length() > LOGS_KEPT || logs.length() >= longest) {
      logs = cut(logs);
    } else if (happened.length() == longest) {
      happened = cut(happened);
    } else if (expected.length() == longest) {
      expected = cut(expected);
    } else {
      steps = cut(steps);
    }
    return new IssueReport(new ProblemDraft(happened, expected, steps), report.environment(), logs);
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
