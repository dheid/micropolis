package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Which tone each message has. */
class MessageSoundsTest {
  /**
   * The refused tool actions and disaster orders, which the mayor just asked for, and what is heard
   * anyway: the monster roars, an explosion bangs and the helicopter that reports heavy traffic
   * speaks. The engine never reports a firebombing.
   */
  private static final String SILENT =
      "INSUFFICIENT_FUNDS|BULLDOZE_FIRST|.*_IN_THE_WAY|CANNOT_BUILD_ON_WATER|BEYOND_CITY_EDGE"
          + "|TOOL_NOT_OFFERED|NO_.*"
          + "|(MONSTER|EXPLOSION|FIREBOMBING|HEAVY_TRAFFIC)_REPORT";

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  private void receive(MicropolisMessage message) {
    fixture.receive(message, 100);
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = ".*_SOLVED.*")
  void soundsFriendlyAtGoodNews(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/news-good");
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = "NEED_(?!.*FUNDING).*")
  void hintsAtAWishOfTheCitizens(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/news-wish");
  }

  @ParameterizedTest
  @EnumSource(
      mode = EnumSource.Mode.MATCH_ANY,
      names = {
        "HIGH_.*",
        ".*_RISING",
        ".*_NEED_FUNDING",
        "POPULATION_DROP.*",
        "BROWNOUTS_REPORT",
        "POWER_RESERVE_LOW",
        "FUNDS_RUNNING_LOW",
        "LAND_VALUE_DECLINING"
      })
  void warnsThatSomethingGetsWorse(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/news-warning");
  }

  @ParameterizedTest
  @EnumSource(names = {"BLACKOUTS", "ZONES_LOST_POWER", "OUT_OF_FUNDS_REPORT"})
  void urgesToActNow(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/news-urgent");
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = "POP_.*_REACHED")
  void celebratesAMilestoneOfTheCity(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/milestone");
  }

  @ParameterizedTest
  @CsvSource({
    "GOAL_REACHED, news-milestone",
    "SCENARIO_WON, scenario-won",
    "SCENARIO_LOST, scenario-lost"
  })
  void marksTheEndOfWhatTheMayorWorkedFor(MicropolisMessage message, String file) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/" + file);
  }

  @ParameterizedTest
  @CsvSource({
    "FIRE_REPORT, fire",
    "FLOOD_REPORT, flood",
    "TORNADO_REPORT, tornado",
    "EARTHQUAKE_REPORT, earthquake",
    "MELTDOWN_REPORT, meltdown",
    "PLANECRASH_REPORT, crash",
    "SHIPWRECK_REPORT, crash",
    "TRAIN_CRASH_REPORT, crash",
    "COPTER_CRASH_REPORT, crash",
    "RIOTING_REPORT, riot"
  })
  void letsADisasterBeHeardAsWhatItIs(MicropolisMessage message, String file) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/disaster-" + file);
  }

  /**
   * A new message does not match, so that it fails here until it has a tone or is added to the
   * silent ones.
   */
  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_NONE, names = SILENT)
  void noMessageIsForgotten(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).hasSize(1);
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = SILENT)
  void leavesAnswersToTheMayorAndWhatIsHeardAnyway(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).isEmpty();
  }
}
