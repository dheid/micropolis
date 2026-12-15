package micropolisj.presentation.playtest.answer;

import java.util.List;
import micropolisj.presentation.playtest.check.Finding;
import org.jspecify.annotations.Nullable;

/**
 * One line of the output: the result of a command or, as RFC 9457 names it, the problem that kept
 * it from being carried out, with the findings that are new since the last answer. Absent members
 * are left out.
 */
public record Response(
    @Nullable Integer protocol,
    @Nullable Record result,
    @Nullable Problem error,
    @Nullable Integer skipped,
    @Nullable List<Finding> findings,
    @Nullable Integer moreFindings) {
  // Copies the collections, so that an answer does not change after it was made.
  public Response {
    findings = findings == null ? null : List.copyOf(findings);
  }
}
