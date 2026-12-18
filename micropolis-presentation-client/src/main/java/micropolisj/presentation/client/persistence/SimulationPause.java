package micropolisj.presentation.client.persistence;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;

/** Halts the simulation while the player is asked something, for example in a file dialog. */
public interface SimulationPause {

  /** Runs {@code action} with the simulation halted. */
  void whilePaused(Runnable action);

  /**
   * Puts a question to the player with the simulation halted until the answer arrives, or the
   * question fails.
   *
   * @return the answer of the question, completed after the simulation was resumed
   */
  <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question);
}
