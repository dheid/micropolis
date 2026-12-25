package micropolisj.presentation.client.score.recording;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import micropolisj.presentation.client.game.GameSimulation;

/** A simulation that the test steps itself; questions are asked at once. */
final class ImmediateSimulation implements GameSimulation {
  @Override
  public void stop() {
    // nothing runs by itself
  }

  @Override
  public void start() {
    // nothing runs by itself
  }

  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    return question.get();
  }
}
