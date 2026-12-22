package micropolisj.gameplay.evaluation;

import lombok.Getter;
import lombok.Setter;

/** Follows the score through the steps that lower it and notes which one cost the most. */
final class ScoreSteps {
  /** Below this a loss is not worth telling, so that a normal tax rate is no shortcoming. */
  private static final double NAMEABLE_LOSS = 20;

  /** The score after the latest step; set to the score the first step starts from. */
  @Getter @Setter private double score;

  private double greatestLost;
  private ScoreLoss greatest = ScoreLoss.NONE;

  /** Takes the score a step leads to. On a tie the earlier step stays the greatest. */
  void take(ScoreLoss loss, double after) {
    double lost = score - after;
    if (lost > greatestLost) {
      greatestLost = lost;
      greatest = loss;
    }
    score = after;
  }

  ScoreLoss greatestLoss() {
    return greatestLost < NAMEABLE_LOSS ? ScoreLoss.NONE : greatest;
  }
}
