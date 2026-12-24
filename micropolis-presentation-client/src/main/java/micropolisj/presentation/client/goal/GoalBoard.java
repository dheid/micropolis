package micropolisj.presentation.client.goal;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.gameplay.scenario.ScenarioProgress;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.CityEventSource;

/**
 * The goals of a city as texts: those its player chose, for the side panel, and all there are, for
 * the dialog. A front end only draws them.
 */
@RequiredArgsConstructor
public final class GoalBoard {
  private final CitySettings settings;
  private final Supplier<Optional<ScenarioProgress>> scenario;
  private final CityEventSource events;

  /**
   * The chosen goals with the progress towards each; none in the classic mode and none while a
   * scenario runs, which has a goal of its own until its city is judged.
   */
  public List<GoalRow> rows() {
    if (settings.getOptions().mode() != GameMode.MODERN || isScenarioRunning()) {
      return List.of();
    }
    return settings.getGoals().progress().stream()
        .map(
            progress -> new GoalRow(GoalTexts.nameOf(progress.goal()), GoalTexts.stateOf(progress)))
        .toList();
  }

  /** Every goal there is, with what it takes and whether the city has it. */
  public List<GoalChoice> choices() {
    List<CityGoal> chosen =
        settings.getGoals().progress().stream().map(GoalProgress::goal).toList();
    return Arrays.stream(CityGoal.values())
        .map(goal ->
            new GoalChoice(
                goal, GoalTexts.nameOf(goal), GoalTexts.conditionOf(goal), chosen.contains(goal)))
        .toList();
  }

  /** Has {@code listener} called whenever the texts may have changed; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    GoalListener city = new GoalListener(listener);
    events.subscribe(city);
    Runnable forgetChoices = settings.getGoals().subscribe(listener);
    return () -> {
      events.unsubscribe(city);
      forgetChoices.run();
    };
  }

  private boolean isScenarioRunning() {
    return scenario.get().filter(ScenarioProgress::isAwaitingJudgement).isPresent();
  }
}
