package micropolisj.presentation.window;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.Getter;
import micropolisj.presentation.client.persistence.SimulationPause;
import org.jspecify.annotations.NullMarked;

/** Asks at once, and counts the questions that halted the game. */
@NullMarked
final class ImmediateQuestions implements SimulationPause {
  @Getter private int questions;

  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    questions++;
    return question.get();
  }
}
