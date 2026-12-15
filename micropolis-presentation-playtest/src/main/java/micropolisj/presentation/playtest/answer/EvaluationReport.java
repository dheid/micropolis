package micropolisj.presentation.playtest.answer;

import java.util.List;

/** What the evaluation window shows. */
public record EvaluationReport(
    int score,
    int scoreChange,
    String sizeClass,
    int approvalPercent,
    int assessedValue,
    List<ProblemVotes> problems) {
  // Copies the collections, so that an answer does not change after it was made.
  public EvaluationReport {
    problems = List.copyOf(problems);
  }
}
