package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static micropolisj.presentation.client.score.sector.TargetTexts.worded;

import micropolisj.presentation.client.bestcity.RowText;
import micropolisj.presentation.client.score.standing.StandingTexts;

/**
 * The row of a challenge for a race.
 *
 * @param weeks the weeks that are left until the target week
 */
record TargetWeeks(int weeks) implements RowText {

  @Override
  public String label() {
    return worded("highscore.challenge.row.label");
  }

  @Override
  public String text() {
    return worded("highscore.challenge.row.weeks", StandingTexts.value(weeks, RACE_TO_10_000));
  }
}
