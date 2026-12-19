package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import micropolisj.foundation.power.PowerState;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.power.PolledPowerSource;
import org.junit.jupiter.api.Test;

/** The detection of the power state, driven by the loop as in the game. */
class PowerPollingTest {
  private final City city = new City(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SuspendableScheduler timers = new SuspendableScheduler(scheduler);
  private Instant now = Instant.EPOCH;
  private int questions;
  private final PolledPowerSource power =
      new PolledPowerSource(this::ask, () -> now, Runnable::run, Runnable::run);
  private final SimulationLoop loop =
      new SimulationLoop(
          timers,
          city::getSimulation,
          city::getSettings,
          new PowerTickListener(power::askIfDue, () -> true, new RecordingSimulationListener()));

  private PowerState ask() {
    questions++;
    return PowerState.MAINS;
  }

  private void haltFor(Duration time) {
    loop.start();
    timers.suspend();
    now = now.plus(time);
    timers.resume();
    scheduler.elapse();
    scheduler.elapse();
  }

  @Test
  void asksNothingInAPausedGame() {
    city.getSettings().setSpeed(Speed.PAUSED);
    loop.start();

    assertThat(questions).isZero();
  }

  @Test
  void holdsNoTaskBesideTheOneOfTheLoop() {
    loop.start();

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void holdsNoTaskWhileTheGameIsHalted() {
    loop.start();
    timers.suspend();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void asksOnceWhenTheGameGoesOnAfterAMinute() {
    haltFor(Duration.ofMinutes(5));

    assertThat(questions).isEqualTo(2);
  }

  @Test
  void asksNothingWhenTheGameGoesOnWithinAMinute() {
    haltFor(Duration.ofSeconds(30));

    assertThat(questions).isOne();
  }
}
