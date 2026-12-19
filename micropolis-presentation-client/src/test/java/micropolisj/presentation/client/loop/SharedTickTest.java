package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.map.MapMotion;
import org.junit.jupiter.api.Test;

/** The running game wakes the processor once per tick: the blinking shares the loop's task. */
class SharedTickTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final MapMotion motion = new MapMotion(scheduler, zone -> {});
  private final SimulationLoop loop =
      new SimulationLoop(scheduler, city::getSimulation, city::getSettings, forwardingToMotion());

  private SimulationListener forwardingToMotion() {
    return new MotionTickListener(motion, new IgnoredSimulation());
  }

  private void run(Speed speed) {
    city.getSettings().setSpeed(speed);
    motion.start();
    loop.start();
  }

  @Test
  void normalSpeedRunsOneTask() {
    run(Speed.NORMAL);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void fastSpeedRunsOneTask() {
    run(Speed.FAST);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void slowSpeedKeepsTheBlinkersTask() {
    run(Speed.SLOW);

    assertThat(scheduler.activeTasks()).isEqualTo(2);
  }

  @Test
  void stoppingTheLoopGivesTheBlinkerItsTaskBack() {
    run(Speed.NORMAL);
    loop.stop();

    assertThat(scheduler.activeTasks()).isOne();
  }
}
