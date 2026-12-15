package micropolisj.presentation.client.persistence;

import java.util.function.BooleanSupplier;

/** Halts the simulation while the player is asked something, for example in a file dialog. */
public interface SimulationPause {

  /** Runs {@code action} with the simulation halted. */
  void whilePaused(Runnable action);

  /**
   * Puts a question to the player with the simulation halted.
   *
   * @return the answer of the question
   */
  boolean askPaused(BooleanSupplier question);
}
