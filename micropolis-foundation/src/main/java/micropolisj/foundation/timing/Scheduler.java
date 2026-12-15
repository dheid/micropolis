package micropolisj.foundation.timing;

/** Repeats work on the user interface thread, so that logic can be driven without real time. */
@FunctionalInterface
public interface Scheduler {

  /** Runs {@code action} every {@code delayMillis} until the returned task is cancelled. */
  ScheduledTask repeat(int delayMillis, Runnable action);
}
