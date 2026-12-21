package micropolisj.presentation.client.photo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.Getter;
import micropolisj.presentation.client.persistence.SimulationPause;

/** Records when the game would be paused and resumed. */
final class RecordingPause implements SimulationPause {
  static final String PAUSED = "paused";
  static final String RESUMED = "resumed";

  @Getter private final List<String> events = new ArrayList<>();

  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    events.add(PAUSED);
    return question.get().whenComplete((answer, failure) -> events.add(RESUMED));
  }
}
