package micropolisj.presentation.playtest.answer;

import java.util.List;
import micropolisj.presentation.playtest.check.Finding;
import org.jspecify.annotations.Nullable;

/** The last line of a session, for programs such as a CI job. */
public record FinalAnswer<S extends Record>(
    int protocol,
    String end,
    int commands,
    int rejected,
    int steps,
    List<Finding> findings,
    @Nullable String report,
    @Nullable S status) {
  // Copies the collections, so that an answer does not change after it was made.
  public FinalAnswer {
    findings = List.copyOf(findings);
  }
}
