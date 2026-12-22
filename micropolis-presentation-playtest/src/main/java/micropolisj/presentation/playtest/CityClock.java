package micropolisj.presentation.playtest;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.simulation.Simulation;
import micropolisj.presentation.playtest.answer.Advance;
import micropolisj.presentation.playtest.answer.StopReason;
import micropolisj.presentation.playtest.check.InspectedCity;
import micropolisj.presentation.playtest.check.Inspector;
import org.jspecify.annotations.Nullable;

/** Advances a city the way the game loop does, but without waiting. */
@RequiredArgsConstructor
final class CityClock {
  /** The city simulates on every second animation frame. */
  private static final int FRAMES_PER_STEP = 2;

  /** The outcome of a command whose steps were all taken. */
  static final String DONE = "DONE";

  private final Simulation simulation;
  private final BudgetView budget;
  private final CitySettings settings;
  private final InspectedCity city;
  private final EventLog events;
  private final Inspector inspector;

  /** Takes up to the given number of simulation steps, fewer if a wanted event happens. */
  Advance advance(int steps, Set<StopReason> stops, Runnable animated) {
    int taken = 0;
    long duration = 0;
    inspector.startSteps(city);
    while (taken < steps) {
      int funds = budget.getTotalFunds();
      long start = inspector.nanoTime();
      simulation.step().animate();
      duration += inspector.nanoTime() - start;
      animated.run();
      if (simulation.time().getAcycle() % FRAMES_PER_STEP == 0) {
        taken++;
        inspector.stepped(city, duration);
        duration = 0;
      }
      StopReason reason = reason(funds, stops);
      if (reason != null) {
        return new Advance(taken, reason.name());
      }
    }
    return new Advance(taken, DONE);
  }

  private @Nullable StopReason reason(int fundsBefore, Set<StopReason> stops) {
    if (stops.contains(StopReason.FUNDS) && fundsBefore > 0 && budget.getTotalFunds() <= 0) {
      return StopReason.FUNDS;
    }
    if (stops.contains(StopReason.BUDGET)
        && !settings.getOptions().autoBudget()
        && simulation.time().isBudgetTime()) {
      return StopReason.BUDGET;
    }
    return events.firstOf(stops);
  }
}
