package micropolisj.presentation.client.loop;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.audio.BudgetSounds;

/**
 * Passes everything the loop reports on to another listener and lets a tax year that closed in a
 * tick be heard, whether the player is asked about the budget or the auto budget decides.
 */
@RequiredArgsConstructor
public final class BudgetSoundListener implements SimulationListener {
  private final BudgetSounds sounds;
  private final SimulationListener next;

  @Override
  public void budgetDue() {
    sounds.stepped();
    next.budgetDue();
  }

  @Override
  public void stepped() {
    sounds.stepped();
    next.stepped();
  }

  @Override
  public void shake(int step) {
    next.shake(step);
  }

  @Override
  public void tickPeriod(int millis) {
    next.tickPeriod(millis);
  }

  @Override
  public void ticked() {
    sounds.stepping();
    next.ticked();
  }
}
