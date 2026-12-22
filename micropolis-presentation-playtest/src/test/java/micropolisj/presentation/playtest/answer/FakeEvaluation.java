package micropolisj.presentation.playtest.answer;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.evaluation.ScoreLoss;

/** An evaluation whose citizens name crime, with the given change of its share. */
@RequiredArgsConstructor
final class FakeEvaluation implements EvaluationView {
  private final Map<CityProblem, Integer> changes;

  @Override
  public Map<CityProblem, Integer> getProblemVoteChanges() {
    return changes;
  }

  @Override
  public int getCityScore() {
    return 500;
  }

  @Override
  public int getDeltaCityScore() {
    return 0;
  }

  @Override
  public int getCityClass() {
    return 0;
  }

  @Override
  public int getCityYes() {
    return 50;
  }

  @Override
  public int getCityNo() {
    return 50;
  }

  @Override
  public int getCityAssValue() {
    return 0;
  }

  @Override
  public int getCityPop() {
    return 100;
  }

  @Override
  public int getDeltaCityPop() {
    return 0;
  }

  @Override
  public ScoreLoss getGreatestLoss() {
    return ScoreLoss.NONE;
  }

  @Override
  public CityProblem[] getProblemOrder() {
    return new CityProblem[] {CityProblem.CRIME};
  }

  @Override
  public Map<CityProblem, Integer> getProblemVotes() {
    return Map.of(CityProblem.CRIME, 12);
  }
}
