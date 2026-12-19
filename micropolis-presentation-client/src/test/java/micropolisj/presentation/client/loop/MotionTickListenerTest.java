package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.presentation.client.map.MapMotion;
import org.junit.jupiter.api.Test;

class MotionTickListenerTest {
  private final RecordingSimulationListener next = new RecordingSimulationListener();
  private final MotionTickListener listener =
      new MotionTickListener(new MapMotion(new FakeScheduler(), zone -> {}), next);

  @Test
  void passesTheBudgetOn() {
    listener.budgetDue();

    assertThat(next.getEvents()).containsExactly("budget");
  }

  @Test
  void passesTheStepOn() {
    listener.stepped();

    assertThat(next.getEvents()).containsExactly(RecordingSimulationListener.STEP);
  }

  @Test
  void passesTheShakeOn() {
    listener.shake(3);

    assertThat(next.getEvents()).containsExactly("shake 3");
  }

  @Test
  void passesTicksOnToListenersWithoutInterest() {
    listener.tickPeriod(125);
    listener.ticked();

    assertThat(next.getEvents()).isEmpty();
  }
}
