package micropolisj.subsystem.audio;

/** The threads that write to the audio device. */
final class DaemonThread {

  private DaemonThread() {}

  // writing to an audio line blocks; a daemon, so that it never keeps the game running
  @SuppressWarnings("PMD.DoNotUseThreads") // a rule for web servers; sound must stay off the UI
  static void start(String name, Runnable task) {
    Thread.ofPlatform().name(name).daemon().start(task);
  }
}
