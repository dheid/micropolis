package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SuspendableSchedulerTest {

  private final FakeScheduler timers = new FakeScheduler();
  private final SuspendableScheduler scheduler = new SuspendableScheduler(timers);

  private static void nothing() {
    // only the timer is observed
  }

  @Test
  void runsItsTasks() {
    scheduler.repeat(1, SuspendableSchedulerTest::nothing);

    assertThat(timers.activeTasks()).isOne();
  }

  @Test
  void haltsRunningTasks() {
    scheduler.repeat(1, SuspendableSchedulerTest::nothing);
    scheduler.suspend();

    assertThat(timers.activeTasks()).isZero();
  }

  @Test
  void holdsBackTasksScheduledWhileSuspended() {
    scheduler.suspend();
    scheduler.repeat(1, SuspendableSchedulerTest::nothing);

    assertThat(timers.activeTasks()).isZero();
  }

  @Test
  void continuesAfterResuming() {
    scheduler.repeat(1, SuspendableSchedulerTest::nothing);
    scheduler.suspend();
    scheduler.resume();

    assertThat(timers.activeTasks()).isOne();
  }

  @Test
  void startsEachTaskOnlyOnce() {
    scheduler.repeat(1, SuspendableSchedulerTest::nothing);
    scheduler.resume();

    assertThat(timers.activeTasks()).isOne();
  }

  @Test
  void forgetsCancelledTasks() {
    ScheduledTask task = scheduler.repeat(1, SuspendableSchedulerTest::nothing);
    scheduler.suspend();
    task.cancel();
    scheduler.resume();

    assertThat(timers.activeTasks()).isZero();
  }
}
