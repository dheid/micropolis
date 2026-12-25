package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.sector.TargetTexts.worded;

import micropolisj.presentation.client.bestcity.RowText;
import micropolisj.presentation.client.score.standing.StandingTexts;

/**
 * The row of a challenge for points.
 *
 * @param missing the points that the newest year lacks, not positive if it has them
 */
record TargetPoints(int missing) implements RowText {

  @Override
  public String label() {
    return worded("highscore.challenge.row.label");
  }

  @Override
  public String text() {
    return missing > 0
        ? worded("highscore.challenge.row.points", StandingTexts.value(missing, AFTER_10_YEARS))
        : worded("highscore.challenge.row.enough");
  }
}
