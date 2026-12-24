package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Which tone each message has. */
class MessageSoundsTest {
  /**
   * The refused tool actions and disaster orders, which the mayor just asked for, and the reports
   * of disasters, which have sounds of their own.
   */
  private static final String SILENT =
      "INSUFFICIENT_FUNDS|BULLDOZE_FIRST|.*_IN_THE_WAY|CANNOT_BUILD_ON_WATER|BEYOND_CITY_EDGE"
          + "|TOOL_NOT_OFFERED|NO_.*|(?!HEAVY|OUT|BROWN).*_REPORT";

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  private void receive(MicropolisMessage message) {
    fixture.receive(message, 100);
  }

  @ParameterizedTest
  @EnumSource(
      mode = EnumSource.Mode.MATCH_ANY,
      names = {".*_SOLVED.*", "SCENARIO_WON"})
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
        "HEAVY_TRAFFIC_REPORT",
        "SCENARIO_LOST"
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
  void celebratesAPopulationMilestone(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).containsExactly("modern/news-milestone");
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
  void leavesAnswersToTheMayorAndDisastersToOthers(MicropolisMessage message) {
    receive(message);

    assertThat(fixture.played()).isEmpty();
  }
}
