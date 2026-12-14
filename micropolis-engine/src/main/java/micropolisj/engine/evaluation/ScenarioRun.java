package micropolisj.engine.evaluation;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.engine.Disasters;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.scenario.CityStanding;
import micropolisj.engine.scenario.Scenario;
import micropolisj.engine.scenario.ScenarioEvent;
import micropolisj.engine.scenario.ScenarioProgress;
import org.jspecify.annotations.Nullable;

/**
 * The scenario a city is playing, if any: it lets the disaster of the scenario strike, counts the
 * weeks down to the deadline and judges the city when it is reached. A city without a scenario is
 * simulated as before, so nothing of this runs for it.
 *
 * <p>It follows {@code ScenarioDisaster} ({@code s_disast.c}) and {@code DoScenarioScore} ({@code
 * s_msg.c}) of the original: the disaster strikes even when the player has switched disasters off,
 * and the verdict comes exactly once.
 */
@RequiredArgsConstructor
public final class ScenarioRun {

  private final Micropolis city;

  /** How far the scenario has come; {@code null} means the city plays none. */
  @Setter private @Nullable ScenarioProgress progress;

  /** How far the scenario has come, empty for a city that plays none. */
  public Optional<ScenarioProgress> getProgress() {
    return Optional.ofNullable(progress);
  }

  /** The scenario being played, empty for an ordinary city. */
  public Optional<Scenario> getScenario() {
    return getProgress().map(ScenarioProgress::scenario);
  }

  /**
   * Lets the disaster of the scenario strike if this is its week, and counts its countdown down.
   * Called once a week, with the other disasters.
   */
  public void strike() {
    ScenarioProgress running = progress;
    if (running == null || !running.eventRunning()) {
      return;
    }
    if (running.strikesNow()) {
      letStrike(running.scenario().getEvent());
    }
    progress = running.afterEventWeek();
  }

  /**
   * Counts one week down towards the deadline and judges the city once it is reached. Called once a
   * week, after the yearly evaluation of the same week.
   */
  public void countDownToJudgement() {
    ScenarioProgress awaiting = progress;
    if (awaiting == null || !awaiting.isAwaitingJudgement()) {
      return;
    }
    ScenarioProgress counted = awaiting.afterDeadlineWeek();
    progress = counted;
    if (!counted.isAwaitingJudgement()) {
      judge(counted.scenario());
    }
  }

  private void judge(Scenario scenario) {
    boolean won = scenario.getGoal().isMetBy(standing());
    city.getCityEvents()
        .cityMessage(
            won ? MicropolisMessage.SCENARIO_WON : MicropolisMessage.SCENARIO_LOST,
            /* loc= */ null);
  }

  /** The numbers the goal of the scenario is judged by. */
  private CityStanding standing() {
    CityEval evaluation = city.getEvaluation();
    return new CityStanding(
        evaluation.getCityClass(),
        evaluation.getCityScore(),
        city.getTrafficAverage(),
        city.getCrimeAverage());
  }

  private void letStrike(ScenarioEvent event) {
    Disasters disasters = city.getDisasters();
    switch (event) {
      case EARTHQUAKE -> disasters.earthquake();
      case MONSTER -> disasters.monster();
      case MELTDOWN -> disasters.meltdown();
      case FLOODS -> disasters.flood();
      case NONE -> {
        // the scenario brings no disaster of its own
      }
    }
  }
}
