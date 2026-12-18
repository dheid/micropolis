package micropolisj.presentation.client.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.Getter;

/**
 * Runs the questions at once, as a simulation without a loop would, and records when the game would
 * be paused and resumed.
 */
final class RunningPause implements SimulationPause {
  static final String PAUSED = "paused";
  static final String RESUMED = "resumed";

  @Getter private final List<String> events = new ArrayList<>();

  @Override
  public void whilePaused(Runnable action) {
    events.add(PAUSED);
    action.run();
    events.add(RESUMED);
  }

  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    events.add(PAUSED);
    return question.get().whenComplete((answer, failure) -> events.add(RESUMED));
  }
}
