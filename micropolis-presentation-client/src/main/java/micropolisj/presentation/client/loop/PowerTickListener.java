package micropolisj.presentation.client.loop;

import java.util.function.BooleanSupplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * Passes everything the loop reports on to another listener and looks at the power state when the
 * loop starts and on each of its ticks, so that its detection needs no timer of its own. While the
 * loop is paused or halted, or nobody watches the game, nothing is looked at.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class PowerTickListener implements SimulationListener {
  /** Asks the system if the last answer is out of date. */
  private final Runnable look;

  private final BooleanSupplier watched;
  private final SimulationListener next;

  @Override
  public void budgetDue() {
    next.budgetDue();
  }

  @Override
  public void stepped() {
    next.stepped();
  }

  @Override
  public void shake(int step) {
    next.shake(step);
  }

  @Override
  public void tickPeriod(int millis) {
    if (millis > 0) {
      lookIfWatched();
    }
    next.tickPeriod(millis);
  }

  @Override
  public void ticked() {
    lookIfWatched();
    next.ticked();
  }

  private void lookIfWatched() {
    if (watched.getAsBoolean()) {
      look.run();
    }
  }
}
