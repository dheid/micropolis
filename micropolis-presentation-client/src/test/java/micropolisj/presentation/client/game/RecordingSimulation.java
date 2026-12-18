package micropolisj.presentation.client.game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.Getter;

/** Records the calls to the simulation, and asks the questions at once. */
final class RecordingSimulation implements GameSimulation {
  @Getter private final List<String> events = new ArrayList<>();

  @Override
  public void stop() {
    events.add("stop");
  }

  @Override
  public void start() {
    events.add("start");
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
