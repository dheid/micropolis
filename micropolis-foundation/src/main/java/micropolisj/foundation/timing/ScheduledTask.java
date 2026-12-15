package micropolisj.foundation.timing;

/** A repeating piece of work. */
@FunctionalInterface
public interface ScheduledTask {
  void cancel();
}
