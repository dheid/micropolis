package micropolisj.presentation.client.audio;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import org.jspecify.annotations.Nullable;

/**
 * A silence between two pieces: one wake-up at its end, and none while it is held because nobody
 * listens. Its time runs on meanwhile.
 */
@RequiredArgsConstructor
final class MusicSilence {
  private final Clock clock;
  private final Scheduler scheduler;
  private Instant start = Instant.EPOCH;
  private Instant end = Instant.EPOCH;
  private @Nullable Runnable over;
  private @Nullable ScheduledTask wakeUp;
  private boolean held;

  void begin(Duration length, Runnable whenOver) {
    cancel();
    start = clock.instant();
    end = start.plus(length);
    over = whenOver;
    schedule();
  }

  /** Makes the silence that just ended last {@code length} in all. */
  void lengthen(Duration length, Runnable whenOver) {
    end = start.plus(length);
    over = whenOver;
    schedule();
  }

  Duration elapsed() {
    return Duration.between(start, clock.instant());
  }

  void hold(boolean hold) {
    held = hold;
    schedule();
  }

  void cancel() {
    over = null;
    schedule();
  }

  private void schedule() {
    if (wakeUp != null) {
      wakeUp.cancel();
      wakeUp = null;
    }
    Runnable waiting = over;
    if (waiting == null || held) {
      return;
    }
    Duration remaining = Duration.between(clock.instant(), end);
    if (remaining.isPositive()) {
      // a wake-up that comes a hair early asks for the rest
      wakeUp = scheduler.repeat((int) Math.max(1, remaining.toMillis()), this::schedule);
    } else {
      over = null;
      waiting.run();
    }
  }
}
