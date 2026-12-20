package micropolisj.presentation.client.history;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import micropolisj.presentation.client.persistence.SimulationPause;

/** A simulation that needs no pausing, because no test runs it on its own. */
final class ImmediatePause implements SimulationPause {

  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    return question.get().toCompletableFuture();
  }
}
