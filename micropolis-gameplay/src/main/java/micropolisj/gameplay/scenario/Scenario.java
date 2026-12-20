package micropolisj.gameplay.scenario;

import java.util.Locale;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The scenarios: a city in trouble, often a disaster on its way, and a deadline by which the player
 * has to have solved the problem. All but Berlin are those of the original game, with the values of
 * {@code LoadScenario} in {@code s_fileio.c} and of the tables in {@code SimLoadInit} ({@code
 * s_sim.c}) of the GPL release; Berlin is described in {@code docs/BERLIN.md}.
 *
 * <p>The Hamburg scenario of 1944, number 3 of the original, is left out (maintainer decision), so
 * the identifiers of the city files are not consecutive.
 *
 * <p>The names are proper names and stay untranslated; only the descriptions are localized.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum Scenario {
  DULLSVILLE(
      1, "Dullsville", 1900, 5000, ScenarioEvent.NONE, 2, 30, ScenarioGoal.GROWN_TO_METROPOLIS),
  SAN_FRANCISCO(
      2,
      "San Francisco",
      1906,
      20_000,
      ScenarioEvent.EARTHQUAKE,
      10,
      5,
      ScenarioGoal.GROWN_TO_METROPOLIS),
  BERN(4, "Bern", 1965, 20_000, ScenarioEvent.NONE, 20, 10, ScenarioGoal.TRAFFIC_UNDER_CONTROL),
  TOKYO(5, "Tokyo", 1957, 20_000, ScenarioEvent.MONSTER, 3, 5, ScenarioGoal.GOOD_CITY_RATING),
  DETROIT(6, "Detroit", 1972, 20_000, ScenarioEvent.NONE, 5, 10, ScenarioGoal.CRIME_UNDER_CONTROL),
  BOSTON(7, "Boston", 2010, 20_000, ScenarioEvent.MELTDOWN, 5, 5, ScenarioGoal.GOOD_CITY_RATING),
  RIO_DE_JANEIRO(
      8,
      "Rio de Janeiro",
      2047,
      20_000,
      ScenarioEvent.FLOODS,
      96,
      10,
      ScenarioGoal.GOOD_CITY_RATING),
  BERLIN(9, "Berlin", 1990, 20_000, ScenarioEvent.NONE, 2, 10, ScenarioGoal.GOOD_CITY_RATING);

  /** The year the simulation counts the weeks from. */
  private static final int EPOCH_YEAR = 1900;

  /** Weeks of a simulated year, as the city time counts them. */
  private static final int WEEKS_PER_YEAR = 48;

  /** A scenario starts two weeks into its year, as the original does. */
  private static final int WEEKS_INTO_THE_YEAR = 2;

  /**
   * The number kept in save files. Up to 8 it is the number of the city file of the original,
   * {@code snro.111} being 1; 9 is Berlin.
   */
  private final int classicId;

  /** The name of the city, a proper name that is not translated. */
  private final String title;

  /** The year the city starts in. */
  private final int startYear;

  /** The funds the mayor starts with. */
  private final int startFunds;

  /** The disaster that strikes during the scenario. */
  private final ScenarioEvent event;

  /** How many weeks the event counts down before it is over. */
  private final int eventWeeks;

  /** How many years the player has until the city is judged. */
  private final int deadlineYears;

  /** What the city must have achieved by then. */
  private final ScenarioGoal goal;

  /** The name of the city file and of the localized texts of this scenario. */
  private final String key = name().toLowerCase(Locale.ROOT);

  /** The scenario with the given number of a city file, empty if no scenario has it. */
  public static Optional<Scenario> ofClassicId(int classicId) {
    for (Scenario scenario : values()) {
      if (scenario.classicId == classicId) {
        return Optional.of(scenario);
      }
    }
    return Optional.empty();
  }

  /** The city time the scenario starts at, in weeks since {@value #EPOCH_YEAR}. */
  public int startCityTime() {
    return (startYear - EPOCH_YEAR) * WEEKS_PER_YEAR + WEEKS_INTO_THE_YEAR;
  }

  /** How many weeks the player has until the city is judged. */
  public int deadlineWeeks() {
    return deadlineYears * WEEKS_PER_YEAR;
  }

  /** The progress of a scenario that has just been started. */
  public ScenarioProgress start() {
    return new ScenarioProgress(this, /* eventRunning= */ true, eventWeeks, deadlineWeeks());
  }
}
