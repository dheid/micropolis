package micropolisj.presentation.client.report;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Everything that is sent about a problem, already without personal data.
 *
 * @param logs the stack trace of an unexpected error, empty if there was none
 */
public record IssueReport(ProblemDraft draft, ReportEnvironment environment, String logs) {

  private static final int TITLE_LENGTH = 70;

  /** The first line of what happened, shortened, empty if the player wrote nothing. */
  public String title() {
    String line = draft.happened().strip().lines().findFirst().orElse("");
    int length = Math.min(TITLE_LENGTH, line.codePointCount(0, line.length()));
    return line.substring(0, line.offsetByCodePoints(0, length));
  }

  /** The fields of the bug report form that have a value, in the order of the form. */
  public List<IssueField> fields() {
    return Stream.of(
            new IssueField("what", "What happened?", draft.happened()),
            new IssueField("expected", "What did you expect instead?", draft.expected()),
            new IssueField("steps", "Steps to reproduce", draft.steps()),
            new IssueField("version", "Micropolis version", environment.version()),
            new IssueField("os", "Operating system", environment.system()),
            new IssueField("language", "Game language", environment.language()),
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
