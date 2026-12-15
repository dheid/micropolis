package micropolisj.presentation.playtest.answer;

import java.util.List;

/** The whole state of the city. */
public record StatusReport(
    String date,
    int week,
    Difficulty difficulty,
    int funds,
    int population,
    ByZone demand,
    int taxPercent,
    int score,
    List<String> problems,
    int unpowered,
    boolean autoBudget,
    boolean autoBulldoze,
    boolean disasters,
    String mapDigest) {
  // Copies the collections, so that an answer does not change after it was made.
  public StatusReport {
    problems = List.copyOf(problems);
  }
}
