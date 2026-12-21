package micropolisj.gameplay.evaluation;

import java.util.EnumMap;
import java.util.Map;

/** The votes on the problems of the city as the share of each severity, without a draw. */
final class ExactVotes {
  private static final int VOTES = 100;

  private ExactVotes() {}

  /** Each problem gets {@code severity * 100 / total} votes; negative severities count as 0. */
  static Map<CityProblem, Integer> shares(Map<CityProblem, Integer> severities) {
    int total = 0;
    for (int severity : severities.values()) {
      total += Math.max(0, severity);
    }
    Map<CityProblem, Integer> votes = new EnumMap<>(CityProblem.class);
    for (CityProblem problem : CityProblem.values()) {
      int severity = Math.max(0, severities.getOrDefault(problem, 0));
      votes.put(problem, total == 0 ? 0 : severity * VOTES / total);
    }
    return votes;
  }
}
