package micropolisj.presentation.playtest.answer;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What the evaluation window shows.
 *
 * @param tripsArrivedPercent the share of the trips of the last year that arrived; left out while
 *     that year had no trip
 */
public record EvaluationReport(
    int score,
    int scoreChange,
    String sizeClass,
    int approvalPercent,
    int assessedValue,
    List<ProblemVotes> problems,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer tripsArrivedPercent,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable RunReport run) {
  // Copies the collections, so that an answer does not change after it was made.
  public EvaluationReport {
    problems = List.copyOf(problems);
  }
}
