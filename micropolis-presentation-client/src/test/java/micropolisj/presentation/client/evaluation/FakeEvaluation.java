package micropolisj.presentation.client.evaluation;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.evaluation.ScoreLoss;

/** An evaluation with the values a test sets. */
@Getter
@Setter
final class FakeEvaluation implements EvaluationView {
  private int cityScore;
  private int deltaCityScore;
  private int cityClass;
  private int cityYes;
  private int cityNo;
  private int cityAssValue;
  private int cityPop;
  private int deltaCityPop;
  private ScoreLoss greatestLoss = ScoreLoss.NONE;
  private final List<CityProblem> order = new ArrayList<>();
  private final Map<CityProblem, Integer> votes = new EnumMap<>(CityProblem.class);
  private final Map<CityProblem, Integer> voteChanges = new EnumMap<>(CityProblem.class);

  /** Adds a problem behind the ones named before, as the citizens rank them. */
  void rank(CityProblem problem, int share) {
    order.add(problem);
    votes.put(problem, share);
  }

  /** Lets the votes for a problem have changed since last year. */
  void changeBy(CityProblem problem, int points) {
    voteChanges.put(problem, points);
  }

  @Override
  public CityProblem[] getProblemOrder() {
    return order.toArray(CityProblem[]::new);
  }

  @Override
  public Map<CityProblem, Integer> getProblemVotes() {
    return Map.copyOf(votes);
  }

  @Override
  public Map<CityProblem, Integer> getProblemVoteChanges() {
    return Map.copyOf(voteChanges);
  }
}
