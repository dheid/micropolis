package micropolisj.presentation.client.game;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import micropolisj.presentation.client.persistence.SimulationPause;

/** Runs the questions at once, as a simulation without a loop would. */
final class RunningPause implements SimulationPause {
  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    return question.get();
  }
}
