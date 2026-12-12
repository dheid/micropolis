package micropolisj.playtest;

import java.util.List;

/** What the evaluation window shows. */
record EvaluationReport(
    int score,
    int scoreChange,
    String sizeClass,
    int approvalPercent,
    int assessedValue,
    List<ProblemVotes> problems) {}
