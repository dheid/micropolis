package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.platform.FakeScheduler;
import micropolisj.gui.render.MicropolisDrawingArea;
import org.junit.jupiter.api.Test;

// one method per behavior, and the fake records what it is told
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidFieldNameMatchingMethodName"})
class SimulationLoopTest implements SimulationListener {
  private static final String STEPPED = "stepped";
  private static final String FIRST_FRAME = "shake 1";

  private final Micropolis city = new Micropolis(new Random(1));
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<String> events = new ArrayList<>();
  private final SimulationLoop loop = new SimulationLoop(scheduler, () -> city, this);

  @Override
  public void budgetDue() {
    events.add("budget");
  }

  @Override
  public void stepped() {
    events.add(STEPPED);
  }

  @Override
  public void shake(int step) {
    events.add("shake " + step);
  }

  @Test
  void ticksAtTheDelayOfTheSpeed() {
    loop.start();

    assertThat(scheduler.getRequestedDelay())
        .isEqualTo(city.getOptions().simSpeed().getAnimationDelay());
  }

  @Test
  void reportsEveryTick() {
    loop.start();
    scheduler.elapse();

    assertThat(events).containsExactly(STEPPED);
  }

  @Test
  void doesNotRunWhilePausedSpeedIsChosen() {
    city.getSettings().setSpeed(Speed.PAUSED);
    loop.start();

    assertThat(loop.isRunning()).isFalse();
  }

  @Test
  void startingTwiceSchedulesOnce() {
    loop.start();
    loop.start();

    assertThat(scheduler.activeTasks()).isEqualTo(1);
  }

  @Test
  void stoppingCancelsTheTask() {
    loop.start();
    loop.stop();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void isHaltedDuringAPausedAction() {
    loop.start();
    List<Boolean> running = new ArrayList<>();
    loop.whilePaused(() -> running.add(loop.isRunning()));

    assertThat(running).containsExactly(false);
  }

  @Test
  void resumesAfterAPausedAction() {
    loop.start();
    loop.whilePaused(() -> {});

    assertThat(loop.isRunning()).isTrue();
  }

  @Test
  void staysStoppedAfterAPausedActionIfItWasStopped() {
    loop.whilePaused(() -> {});

    assertThat(loop.isRunning()).isFalse();
  }

  @Test
  void asksForTheBudgetAtBudgetTimeWithoutAutoBudget() {
    loop.start();
    for (int i = 0; i < 200_000 && !events.contains("budget"); i++) {
      scheduler.elapse();
    }

    assertThat(events).contains("budget");
  }

  @Test
  void shakesAtOnceWhenTheEarthquakeStarts() {
    loop.startEarthquake();

    assertThat(events).containsExactly(FIRST_FRAME);
  }

  @Test
  void resumesTheSimulationAfterTheEarthquake() {
    loop.startEarthquake();
    for (int i = 0; i < MicropolisDrawingArea.SHAKE_STEPS; i++) {
      scheduler.elapse();
    }

    assertThat(events).endsWith("shake 0", STEPPED);
  }

  @Test
  void cancellingAnEarthquakeShowsTheStillPicture() {
    loop.startEarthquake();
    loop.cancelEarthquake();
    scheduler.elapse();

    assertThat(events).containsExactly(FIRST_FRAME, "shake 0", STEPPED);
  }
}
