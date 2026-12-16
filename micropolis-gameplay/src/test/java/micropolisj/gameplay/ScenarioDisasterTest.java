package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.Test;

/**
 * A city playing a scenario gets its disaster in the week the original brings it, even when the
 * player has switched disasters off. {@code ScenarioEventTimingTest} pins the weeks themselves.
 */
class ScenarioDisasterTest {

  /** Animation frames of one simulated week: sixteen steps of two frames each. */
  private static final int FRAMES_PER_WEEK = 32;

  private static final Scenario SHAKEN = Scenario.SAN_FRANCISCO;

  private final MessageRecorder messages = new MessageRecorder();

  private City shakenCity() {
    City city = TownFixture.flatCity(7);
    city.getCityEvents().subscribe(messages);
    city.getEvaluation().getScenario().setProgress(SHAKEN.start());
    return city;
  }

  private static void simulateWeeks(City city, int weeks) {
    TownFixture.tick(city, weeks * FRAMES_PER_WEEK);
  }

  @Test
  void leavesSanFranciscoAloneUntilTheWeekOfItsEarthquake() {
    City city = shakenCity();

    simulateWeeks(city, SHAKEN.getEventWeeks() - 1);

    assertThat(messages.getMessages()).doesNotContain(MicropolisMessage.EARTHQUAKE_REPORT);
  }

  @Test
  void shakesSanFranciscoInTheWeekOfItsEarthquake() {
    City city = shakenCity();

    simulateWeeks(city, SHAKEN.getEventWeeks());

    assertThat(messages.getMessages()).contains(MicropolisMessage.EARTHQUAKE_REPORT);
  }

  @Test
  void letsTheDisasterOfAScenarioStrikeEvenWithDisastersSwitchedOff() {
    City city = shakenCity();
    city.getSettings().toggleDisasters();

    simulateWeeks(city, SHAKEN.getEventWeeks());

    assertThat(messages.getMessages()).contains(MicropolisMessage.EARTHQUAKE_REPORT);
  }

  @Test
  void endsTheEventAfterItsCountdown() {
    City city = shakenCity();

    simulateWeeks(city, SHAKEN.getEventWeeks() + 1);

    assertThat(city.getEvaluation().getScenario().getProgress().orElseThrow().eventRunning())
        .isFalse();
  }
}
