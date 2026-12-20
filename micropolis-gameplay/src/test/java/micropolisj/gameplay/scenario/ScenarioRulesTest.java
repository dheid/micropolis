package micropolisj.gameplay.scenario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import org.junit.jupiter.api.Test;

/**
 * Pins Berlin (docs/BERLIN.md), the last row of every table, and the scenario table of the original
 * game: {@code LoadScenario} in {@code s_fileio.c} for the city, year and funds, and {@code DisTab}
 * and {@code ScoreWaitTab} in {@code s_sim.c} for the event and the deadline. The Hamburg scenario
 * of 1944 is left out on purpose.
 */
class ScenarioRulesTest {

  @Test
  void startsEveryScenarioWithTheCityYearAndFundsOfTheOriginal() {
    assertThat(Scenario.values())
        .extracting(Scenario::getTitle, Scenario::getStartYear, Scenario::getStartFunds)
        .containsExactly(
            tuple("Dullsville", 1900, 5000),
            tuple("San Francisco", 1906, 20_000),
            tuple("Bern", 1965, 20_000),
            tuple("Tokyo", 1957, 20_000),
            tuple("Detroit", 1972, 20_000),
            tuple("Boston", 2010, 20_000),
            tuple("Rio de Janeiro", 2047, 20_000),
            tuple("Berlin", 1990, 20_000));
  }

  @Test
  void bringsTheEventsOfTheOriginalAfterTheWeeksOfItsTable() {
    assertThat(Scenario.values())
        .extracting(Scenario::getEvent, Scenario::getEventWeeks)
        .containsExactly(
            tuple(ScenarioEvent.NONE, 2),
            tuple(ScenarioEvent.EARTHQUAKE, 10),
            tuple(ScenarioEvent.NONE, 20),
            tuple(ScenarioEvent.MONSTER, 3),
            tuple(ScenarioEvent.NONE, 5),
            tuple(ScenarioEvent.MELTDOWN, 5),
            tuple(ScenarioEvent.FLOODS, 96),
            tuple(ScenarioEvent.NONE, 2));
  }

  @Test
  void judgesEveryCityByTheGoalAndDeadlineOfTheOriginal() {
    assertThat(Scenario.values())
        .extracting(Scenario::getGoal, Scenario::deadlineWeeks)
        .containsExactly(
            tuple(ScenarioGoal.GROWN_TO_METROPOLIS, 30 * 48),
            tuple(ScenarioGoal.GROWN_TO_METROPOLIS, 5 * 48),
            tuple(ScenarioGoal.TRAFFIC_UNDER_CONTROL, 10 * 48),
            tuple(ScenarioGoal.GOOD_CITY_RATING, 5 * 48),
            tuple(ScenarioGoal.CRIME_UNDER_CONTROL, 10 * 48),
            tuple(ScenarioGoal.GOOD_CITY_RATING, 5 * 48),
            tuple(ScenarioGoal.GOOD_CITY_RATING, 10 * 48),
            tuple(ScenarioGoal.GOOD_CITY_RATING, 10 * 48));
  }

  @Test
  void startsEveryScenarioTwoWeeksIntoItsYear() {
    assertThat(Scenario.values())
        .extracting(Scenario::startCityTime)
        .containsExactly(
            2,
            (1906 - 1900) * 48 + 2,
            (1965 - 1900) * 48 + 2,
            (1957 - 1900) * 48 + 2,
            (1972 - 1900) * 48 + 2,
            (2010 - 1900) * 48 + 2,
            (2047 - 1900) * 48 + 2,
            (1990 - 1900) * 48 + 2);
  }

  @Test
  void keepsTheCityFileNumbersOfTheOriginalWithoutTheHamburgScenario() {
    assertThat(Scenario.values())
        .extracting(Scenario::getClassicId)
        .containsExactly(1, 2, 4, 5, 6, 7, 8, 9);
  }

  @Test
  void knowsNoScenarioForTheNumberOfTheHamburgScenario() {
    assertThat(Scenario.ofClassicId(3)).isEmpty();
  }

  @Test
  void findsEveryScenarioByTheNumberOfItsCityFile() {
    assertThat(Scenario.ofClassicId(8)).contains(Scenario.RIO_DE_JANEIRO);
  }

  @Test
  void namesTheCityFileAndTextsOfAScenarioAfterIt() {
    assertThat(Scenario.RIO_DE_JANEIRO.getKey()).isEqualTo("rio_de_janeiro");
  }
}
