package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.scenario.Scenario;
import micropolisj.engine.scenario.ScenarioProgress;
import org.junit.jupiter.api.Test;

/**
 * At the deadline of a scenario the city is judged once, and the verdict says whether its goal was
 * met. The real deadlines are years long, so these tests shorten them; {@code ScenarioRulesTest}
 * pins the real ones.
 */
class ScenarioJudgementTest {

  /** Animation frames of one simulated week: sixteen steps of two frames each. */
  private static final int FRAMES_PER_WEEK = 32;

  /** Few enough weeks to simulate quickly, more than one to show that the countdown runs. */
  private static final int SHORT_DEADLINE = 3;

  private final MessageRecorder messages = new MessageRecorder();

  private Micropolis watched() {
    Micropolis city = TestTown.flatCity(7);
    city.getCityEvents().addListener(messages);
    return city;
  }

  /** A city that is judged by the given scenario after {@link #SHORT_DEADLINE} weeks. */
  private Micropolis awaitingJudgement(Scenario scenario) {
    Micropolis city = watched();
    city.getEvaluation()
        .getScenario()
        .setProgress(new ScenarioProgress(scenario, /* eventRunning= */ false, 0, SHORT_DEADLINE));
    return city;
  }

  private static void simulateWeeks(Micropolis city, int weeks) {
    TestTown.tick(city, weeks * FRAMES_PER_WEEK);
  }

  @Test
  void saysNothingBeforeTheDeadlineIsReached() {
    Micropolis city = awaitingJudgement(Scenario.BERN);

    simulateWeeks(city, SHORT_DEADLINE - 1);

    assertThat(messages.getMessages())
        .doesNotContain(MicropolisMessage.SCENARIO_WON, MicropolisMessage.SCENARIO_LOST);
  }

  @Test
  void reportsAWinWhenTheGoalIsMetAtTheDeadline() {
    // an empty city has no traffic at all, so the goal of Bern is met
    Micropolis city = awaitingJudgement(Scenario.BERN);

    simulateWeeks(city, SHORT_DEADLINE);

    assertThat(messages.getMessages()).contains(MicropolisMessage.SCENARIO_WON);
  }

  @Test
  void reportsALossWhenTheGoalIsMissedAtTheDeadline() {
    // an empty city is rated like a newly founded one, which is not good enough for Tokyo
    Micropolis city = awaitingJudgement(Scenario.TOKYO);

    simulateWeeks(city, SHORT_DEADLINE);

    assertThat(messages.getMessages()).contains(MicropolisMessage.SCENARIO_LOST);
  }

  @Test
  void judgesTheCityOnlyOnce() {
    Micropolis city = awaitingJudgement(Scenario.BERN);

    simulateWeeks(city, 2 * SHORT_DEADLINE);

    assertThat(messages.getMessages())
        .filteredOn(MicropolisMessage.SCENARIO_WON::equals)
        .hasSize(1);
  }

  @Test
  void neverJudgesACityThatPlaysNoScenario() {
    Micropolis city = watched();

    simulateWeeks(city, SHORT_DEADLINE);

    assertThat(messages.getMessages())
        .doesNotContain(MicropolisMessage.SCENARIO_WON, MicropolisMessage.SCENARIO_LOST);
  }
}
