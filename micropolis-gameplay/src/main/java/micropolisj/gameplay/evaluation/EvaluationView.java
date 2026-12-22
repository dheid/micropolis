package micropolisj.gameplay.evaluation;

import java.util.Map;

/** Read access to the result of the latest evaluation of a city. */
public interface EvaluationView {

  /** 0-1000. */
  int getCityScore();

  int getDeltaCityScore();

  /** 0==village, 1==town, etc. */
  int getCityClass();

  /** Percentage of the population approving the mayor. */
  int getCityYes();

  /** Percentage of the population disapproving the mayor. */
  int getCityNo();

  int getCityAssValue();

  int getCityPop();

  int getDeltaCityPop();

  /** The top 4 (or fewer) problems as reported by citizens. */
  CityProblem[] getProblemOrder();

  /** The votes for each of these problems. */
  Map<CityProblem, Integer> getProblemVotes();

  /**
   * The votes of the latest evaluation less those of the one before, for every problem; empty while
   * there was no earlier evaluation of this city.
   */
  Map<CityProblem, Integer> getProblemVoteChanges();

  /**
   * What besides the problems cost the score of the latest evaluation the most points; {@link
   * ScoreLoss#NONE} before the first one.
   */
  ScoreLoss getGreatestLoss();
}
