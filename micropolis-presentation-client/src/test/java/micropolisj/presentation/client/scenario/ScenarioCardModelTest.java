package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import micropolisj.gameplay.scenario.CityStanding;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.scenario.ScenarioGoal;
import micropolisj.gameplay.scenario.ScenarioProgress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScenarioCardModelTest {
  private static final int THREE_YEARS = 144;

  private static Optional<ScenarioCard> card(
      Optional<ScenarioProgress> progress, CityStanding standing, int population) {
    return new ScenarioCardModel(
            () -> progress, () -> standing, () -> population, new HeldListeners())
        .card();
  }

  private static Optional<ScenarioProgress> weeksLeft(Scenario scenario, int weeks) {
    return Optional.of(scenario.start().withDeadlineWeeks(weeks));
  }

  @Test
  void showsHowFarTheCrimeIsFromItsThreshold() {
    assertThat(
            card(
                weeksLeft(Scenario.DETROIT, THREE_YEARS),
                new CityStanding(2, 400, 10, 120),
                30_000))
        .contains(
            new ScenarioCard(ScenarioGoal.CRIME_UNDER_CONTROL, 120, 60, /* met= */ false, 36));
  }

  @Test
  void showsTheAverageTraffic() {
    assertThat(card(weeksLeft(Scenario.BERN, 4), new CityStanding(2, 400, 79, 120), 30_000))
        .contains(new ScenarioCard(ScenarioGoal.TRAFFIC_UNDER_CONTROL, 79, 80, /* met= */ true, 1));
  }

  @Test
  void showsThePopulationOfAFutureMetropolis() {
    assertThat(card(weeksLeft(Scenario.DULLSVILLE, 5), new CityStanding(3, 400, 0, 0), 100_000))
        .contains(
            new ScenarioCard(
                ScenarioGoal.GROWN_TO_METROPOLIS, 100_000, 100_000, /* met= */ false, 2));
  }

  @Test
  void showsTheScoreOfTheCity() {
    assertThat(card(weeksLeft(Scenario.TOKYO, 1), new CityStanding(2, 501, 0, 0), 30_000))
        .contains(new ScenarioCard(ScenarioGoal.GOOD_CITY_RATING, 501, 500, /* met= */ true, 1));
  }

  @Test
  void isEmptyInFreePlay() {
    assertThat(card(Optional.empty(), new CityStanding(0, 500, 0, 0), 0)).isEmpty();
  }

  @Test
  void isEmptyOnceTheScenarioHasBeenJudged() {
    assertThat(card(weeksLeft(Scenario.DETROIT, 0), new CityStanding(0, 500, 0, 0), 0)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    "CRIME_UNDER_CONTROL, FEWER_THAN",
    "TRAFFIC_UNDER_CONTROL, FEWER_THAN",
    "GROWN_TO_METROPOLIS, MORE_THAN",
    "GOOD_CITY_RATING, MORE_THAN"
  })
  void namesTheSideOfTheTargetThatWins(ScenarioGoal goal, GoalDirection expected) {
    assertThat(new ScenarioCard(goal, 0, 0, /* met= */ false, 1).direction()).isEqualTo(expected);
  }
}
