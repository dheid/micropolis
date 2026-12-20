package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.map.MapMotion;
import org.junit.jupiter.api.Test;

/**
 * The game wakes the CPU only through the injected scheduler (AGENTS.md 6.8), so a game that idles
 * holds no repeating task of the simulation loop and of the blinking bolt, the two that a running
 * game keeps.
 */
class IdleHoldsNoTimerTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SuspendableScheduler simulation = new SuspendableScheduler(scheduler);
  private final SimulationLoop loop =
      new SimulationLoop(
          simulation, city::getSimulation, city::getSettings, new RecordingSimulationListener());
  private final MapMotion motion = new MapMotion(scheduler, location -> {});
  private boolean pauseInBackground = true;
  private final IdlePause idle =
      new IdlePause(
          simulation,
          motion::setBlinking,
          () -> pauseInBackground,
          () -> city.getSettings().getOptions().simSpeed(),
          (speed, waiting) -> {},
          (running, visible) -> {});

  private void startGame() {
    loop.start();
    motion.start();
    idle.update();
  }

  @Test
  void aWatchedGameHoldsTheTasksOfTheLoopAndOfTheBolt() {
    startGame();

    assertThat(scheduler.activeTasks()).isEqualTo(2);
  }

  @Test
  void aPausedGameHoldsNoTask() {
    city.getSettings().setSpeed(Speed.PAUSED);
    startGame();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void aMinimizedGameHoldsNoTask() {
    startGame();
    idle.setMinimized(true);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void aGameInTheBackgroundHoldsNoTask() {
    startGame();
    idle.setInForeground(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void aGameInTheBackgroundKeepsRunningIfThePlayerWantsTo() {
    pauseInBackground = false;
    startGame();
    idle.setInForeground(false);

    assertThat(scheduler.activeTasks()).isEqualTo(2);
  }

  @Test
  void aGameThatComesBackHoldsItsTasksAgain() {
    startGame();
    idle.setMinimized(true);
    idle.setMinimized(false);

    assertThat(scheduler.activeTasks()).isEqualTo(2);
  }
}
