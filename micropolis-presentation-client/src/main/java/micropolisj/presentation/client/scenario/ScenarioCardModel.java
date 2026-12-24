package micropolisj.presentation.client.scenario;

import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.evaluation.SizeClass;
import micropolisj.gameplay.scenario.CityStanding;
import micropolisj.gameplay.scenario.ScenarioGoal;
import micropolisj.gameplay.scenario.ScenarioProgress;
import micropolisj.gameplay.view.CityEventSource;

/** The content of the card of the running scenario. A front end only words and draws it. */
@RequiredArgsConstructor
public final class ScenarioCardModel {
  private static final int WEEKS_PER_MONTH = 4;

  private final Supplier<Optional<ScenarioProgress>> scenario;
  private final Supplier<CityStanding> standing;
  private final IntSupplier population;
  private final CityEventSource events;

  /** The card as of today; empty in free play and once the scenario has been judged. */
  public Optional<ScenarioCard> card() {
    return scenario.get().filter(ScenarioProgress::isAwaitingJudgement).map(this::cardOf);
  }

  /** Has {@code listener} called whenever the card may have changed; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    ScenarioCardListener city = new ScenarioCardListener(listener);
    events.subscribe(city);
    return () -> events.unsubscribe(city);
  }

  private ScenarioCard cardOf(ScenarioProgress running) {
    ScenarioGoal goal = running.scenario().getGoal();
    CityStanding today = standing.get();
    return new ScenarioCard(
        goal,
        currentOf(goal, today),
        targetOf(goal),
        goal.isMetBy(today),
        Math.ceilDiv(running.deadlineWeeks(), WEEKS_PER_MONTH));
  }

  private int currentOf(ScenarioGoal goal, CityStanding today) {
    return switch (goal) {
      case GROWN_TO_METROPOLIS -> population.getAsInt();
      case TRAFFIC_UNDER_CONTROL -> today.trafficAverage();
      case CRIME_UNDER_CONTROL -> today.crimeAverage();
      case GOOD_CITY_RATING -> today.cityScore();
    };
  }

  /** The goal of a metropolis is a size class, which the card shows as its population. */
  private static int targetOf(ScenarioGoal goal) {
    return goal == ScenarioGoal.GROWN_TO_METROPOLIS
        ? SizeClass.smallestPopulationOf(goal.threshold()) - 1
        : goal.threshold();
  }
}
