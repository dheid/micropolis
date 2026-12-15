package micropolisj.subsystem.platform;

/** A repeating piece of work. */
@FunctionalInterface
public interface ScheduledTask {
  void cancel();
}
