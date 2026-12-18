package micropolisj.presentation.client.menu;

import java.util.function.BooleanSupplier;
import micropolisj.presentation.client.game.GameSimulation;

/** A simulation that is never running, so that it can be stopped and paused for nothing. */
final class IdleSimulation implements GameSimulation {

  @Override
  public void stop() {
    // nothing runs
  }

  @Override
  public void start() {
    // nothing runs
  }

  @Override
  public void whilePaused(Runnable action) {
    action.run();
  }

  @Override
  public boolean askPaused(BooleanSupplier question) {
    return question.getAsBoolean();
  }
}
