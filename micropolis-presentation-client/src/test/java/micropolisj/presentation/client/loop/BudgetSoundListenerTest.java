package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BudgetSoundListenerTest {
  private final RecordingSimulationListener next = new RecordingSimulationListener();
  private final PlayedBudget played = new PlayedBudget();
  private final BudgetSoundListener listener = new BudgetSoundListener(played.getSounds(), next);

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
  void passesTicksOn() {
    TickRecordingListener ticks = new TickRecordingListener();

    BudgetSoundListener ticking = new BudgetSoundListener(played.getSounds(), ticks);
    ticking.tickPeriod(125);
    ticking.ticked();

    assertThat(ticks.getEvents()).hasSize(2);
  }
}
