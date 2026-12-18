package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import micropolisj.foundation.timing.ScheduledTask;
import org.junit.jupiter.api.Test;

class SwingSchedulerTest {
  private static final Duration PATIENCE = Duration.ofSeconds(10);

  @Test
  void runsTheActionThroughTheGuard() throws InterruptedException {
    CountDownLatch guarded = new CountDownLatch(1);
    SwingScheduler scheduler =
        new SwingScheduler(action -> {
          action.run();
          guarded.countDown();
        });

    ScheduledTask task = scheduler.repeat(1, () -> {});
    boolean ran = guarded.await(PATIENCE.toMillis(), TimeUnit.MILLISECONDS);
    task.cancel();

    assertThat(ran).isTrue();
  }
}
