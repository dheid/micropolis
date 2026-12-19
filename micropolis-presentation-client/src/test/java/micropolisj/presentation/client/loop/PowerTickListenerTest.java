package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PowerTickListenerTest {
  private final RecordingSimulationListener next = new RecordingSimulationListener();
  private boolean watched = true;
  private int looks;
  private final PowerTickListener listener =
      new PowerTickListener(() -> looks++, () -> watched, next);

  @Test
  void looksAtThePowerOnEveryTick() {
    listener.ticked();

    assertThat(looks).isOne();
  }

  @Test
  void looksAsSoonAsTheLoopStarts() {
    listener.tickPeriod(125);

    assertThat(looks).isOne();
  }

  @Test
  void looksAtNothingWhenTheLoopStops() {
    listener.tickPeriod(0);

    assertThat(looks).isZero();
  }

  @Test
  void looksAtNothingWhileNobodyWatches() {
    watched = false;
    listener.tickPeriod(125);
    listener.ticked();

    assertThat(looks).isZero();
  }

  @Test
  void passesOnWhatTheLoopTells() {
    listener.budgetDue();
    listener.stepped();
    listener.shake(1);

    assertThat(next.getEvents()).containsExactly("budget", "stepped", "shake 1");
  }
}
