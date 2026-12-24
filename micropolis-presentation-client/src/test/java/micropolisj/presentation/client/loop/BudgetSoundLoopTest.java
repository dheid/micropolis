package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

/** The first tax year of a running city is heard, with the auto budget on or off. */
class BudgetSoundLoopTest {
  private static final int TICKS = 2000;
  private final PlayedBudget played = new PlayedBudget();
  private final RecordingSimulationListener next = new RecordingSimulationListener();
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SimulationLoop loop =
      new SimulationLoop(
          scheduler,
          played.getCity()::getSimulation,
          played.getCity()::getSettings,
          new BudgetSoundListener(played.getSounds(), next));

  /** Runs the loop until the first tax year is closed, and a few ticks more. */
  private void playAYear() {
    played.getCity().getSettings().setSpeed(Speed.SUPER_FAST);
    loop.start();
    for (int i = 0; i < TICKS && played.getCity().getBudget().getHistory().isEmpty(); i++) {
      scheduler.elapse();
    }
    scheduler.elapse();
    scheduler.elapse();
  }

  @Test
  void aYearThatThePlayerDecidesAboutIsHeardOnce() {
    playAYear();

    assertThat(played.getCues()).hasSize(1);
  }

  @Test
  void aYearOfTheAutoBudgetIsHeardOnce() {
    played.getCity().getSettings().toggleAutoBudget();

    playAYear();

    assertThat(played.getCues()).hasSize(1);
  }
}
