package micropolisj.gameplay.evaluation;

import java.util.function.Predicate;
import java.util.random.RandomGenerator;
import micropolisj.gameplay.setting.CityRule;

/** How many of a hundred citizens approve of the mayor. */
final class Approval {
  /** The number of citizens asked. */
  static final int VOTERS = 100;

  private static final int APPROVAL_RANGE = 1001;

  private Approval() {}

  /** The expected share of the score, without a vote. */
  static int expectedYes(int cityScore) {
    return Math.min(VOTERS, cityScore * VOTERS / APPROVAL_RANGE);
  }

  /**
   * The votes for the mayor: the expected share with {@link CityRule#EXACT_SURVEYS}, else rolled.
   */
  static int yesVotes(int cityScore, Predicate<CityRule> rules, RandomGenerator random) {
    if (rules.test(CityRule.EXACT_SURVEYS)) {
      return expectedYes(cityScore);
    }
    int yes = 0;
    for (int i = 0; i < VOTERS; i++) {
      if (random.nextInt(APPROVAL_RANGE) < cityScore) {
        yes++;
      }
    }
    return yes;
  }
}
