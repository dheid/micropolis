package micropolisj.presentation.client.loop;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.map.MapMotion;

/**
 * Passes everything the loop reports on to another listener and lets the motion of the map follow
 * the loop's ticks, so that the blinking bolt needs no timer of its own.
 */
@RequiredArgsConstructor
public final class MotionTickListener implements SimulationListener {
  private final MapMotion motion;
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
    motion.tickPeriod(millis);
    next.tickPeriod(millis);
  }

  @Override
  public void ticked() {
    motion.ticked();
    next.ticked();
  }
}
