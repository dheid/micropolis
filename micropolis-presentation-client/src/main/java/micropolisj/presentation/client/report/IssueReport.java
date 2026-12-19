package micropolisj.presentation.client.report;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.With;

/**
 * Everything that is sent about a problem, already without personal data.
 *
 * @param happened what the player wrote, or the error if they wrote nothing
 * @param steps what the player did last, as the game recorded it
 * @param details the state of the game and the computer
 * @param logs the stack trace of an unexpected error and the log, empty if there was nothing
 */
@With
public record IssueReport(
    String happened, String steps, ReportEnvironment environment, String details, String logs) {

  private static final int TITLE_LENGTH = 70;

  /** The first line of what happened, shortened, empty if there is none. */
  public String title() {
    String line = happened.strip().lines().findFirst().orElse("");
    int length = Math.min(TITLE_LENGTH, line.codePointCount(0, line.length()));
    return line.substring(0, line.offsetByCodePoints(0, length));
  }

  /** The fields of the bug report form that have a value, in the order of the form. */
  public List<IssueField> fields() {
    return Stream.of(
            new IssueField("what", "What happened?", happened),
            new IssueField("steps", "Last steps in the game", steps),
            new IssueField("version", "Micropolis version", environment.version()),
            new IssueField("os", "Operating system", environment.system()),
            new IssueField("language", "Game language", environment.language()),
            new IssueField("details", "Technical details", details),
            new IssueField("logs", "Error output", logs))
        .filter(field -> !field.value().isBlank())
        .toList();
  }

  /** The report as the player reads it before it is sent. */
  public String text() {
    return fields().stream()
        .map(field -> field.label() + "\n" + field.value() + "\n")
        .collect(Collectors.joining("\n"));
  }
}
