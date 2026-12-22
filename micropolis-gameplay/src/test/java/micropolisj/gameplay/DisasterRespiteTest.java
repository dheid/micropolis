package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.disaster.RandomDisasters;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule DISASTER_RESPITE: after a random disaster, chance lets the city be for two years. */
class DisasterRespiteTest {

  private static final int FIRE_OUTCOME = 0;
  private static final int EMPTY_OUTCOME = 4;
  private static final int STRUCK = 100;

  private final CountingDice dice = new CountingDice(FIRE_OUTCOME);
  private final CityParts parts = dangerousParts(dice);
  private final RandomDisasters chance = new RandomDisasters(parts);

  /** Flat parts with the random disasters switched on. */
  private static CityParts dangerousParts(CountingDice dice) {
    CityParts parts = FlatParts.drawing(dice);
    parts.getSettings().setMode(GameMode.MODERN);
    if (parts.getSettings().getOptions().noDisasters()) {
      parts.getSettings().toggleDisasters();
    }
    return parts;
  }

  /** The draws of a strike at the second time, after one at the first. */
  private static int drawsOfSecondStrike(
      CountingDice dice, CityParts parts, RandomDisasters chance, int first, int second) {
    parts.getClock().setCityTime(first);
    chance.strike();
    int before = dice.getDraws();
    parts.getClock().setCityTime(second);
    chance.strike();
    return dice.getDraws() - before;
  }

  private int drawsAfterStrike(int first, int second) {
    return drawsOfSecondStrike(dice, parts, chance, first, second);
  }

  private void rule(boolean on) {
    parts.getSettings().switchRule(CityRule.DISASTER_RESPITE, on);
  }

  @Test
  void drawsNothingInTheLastWeekOfTheRespite() {
    rule(/* on= */ true);

    assertThat(drawsAfterStrike(STRUCK, 195)).isZero();
  }

  @Test
  void drawsAgainAfterTwoYears() {
    rule(/* on= */ true);

    assertThat(drawsAfterStrike(STRUCK, 196)).isPositive();
  }

  @Test
  void drawsAsBeforeWithoutTheRule() {
    rule(/* on= */ false);

    assertThat(drawsAfterStrike(STRUCK, STRUCK + 1)).isPositive();
  }

  @Test
  void remembersAStrikeFromWhileTheRuleWasOff() {
    rule(/* on= */ false);
    parts.getClock().setCityTime(STRUCK);
    chance.strike();
    rule(/* on= */ true);
    int before = dice.getDraws();

    chance.strike();

    assertThat(dice.getDraws()).isEqualTo(before);
  }

  @Test
  void startsNoneWhenTheOutcomeIsEmpty() {
    CountingDice empty = new CountingDice(EMPTY_OUTCOME);
    CityParts calm = dangerousParts(empty);
    calm.getSettings().switchRule(CityRule.DISASTER_RESPITE, /* on= */ true);

    int draws = drawsOfSecondStrike(empty, calm, new RandomDisasters(calm), STRUCK, STRUCK + 1);

    assertThat(draws).isPositive();
  }

  @Test
  void endsWhenTheClockRunsBackwards() {
    rule(/* on= */ true);

    assertThat(drawsAfterStrike(STRUCK, STRUCK - 1)).isPositive();
  }
}
