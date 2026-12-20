package micropolisj.presentation.playtest.gamescenario;

import java.util.Optional;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.scenario.ScenarioProgress;
import org.jspecify.annotations.Nullable;

/** The running scenario; the verdict is absent until the city is judged. */
public record ScenarioStatus(Scenario name, int weeksLeft, @Nullable Judgement verdict) {

  /** The status of a city with this progress and verdict, empty for a city without scenario. */
  public static Optional<ScenarioStatus> describe(
      Optional<ScenarioProgress> progress, @Nullable Judgement verdict) {
    return progress.map(
        running -> new ScenarioStatus(running.scenario(), running.deadlineWeeks(), verdict));
  }
}
