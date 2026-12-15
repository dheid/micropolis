package micropolisj.presentation.client.persistence;

import java.util.function.BooleanSupplier;

/** Runs the questions at once, as a simulation without a loop would. */
final class RunningPause implements SimulationPause {
  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public boolean askPaused(BooleanSupplier question) {
    return question.getAsBoolean();
  }
}
