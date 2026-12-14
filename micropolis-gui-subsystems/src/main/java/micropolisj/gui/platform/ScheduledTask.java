package micropolisj.gui.platform;

/** A repeating piece of work. */
@FunctionalInterface
public interface ScheduledTask {
  void cancel();
}
