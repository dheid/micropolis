package micropolisj.presentation.client.loop;

import lombok.RequiredArgsConstructor;

/**
 * Lets the simulation loop tick, and so draw, less often while the game saves battery. The city
 * advances as fast as before, because each tick then runs more steps ({@link LoopTick}).
 */
@RequiredArgsConstructor
public final class FrameLimit {
  /** 20 frames a second instead of the 40 of the fastest speeds. */
  static final int SAVING_TICK_MILLIS = 50;

  private final SimulationLoop loop;
  private boolean limited;

  /**
   * Saves battery by drawing fewer frames, or stops doing so. A running loop is started again,
   * because a new period takes effect only then; a loop that does not run stays as it is.
   */
  public void limit(boolean saving) {
    if (saving == limited) {
      return;
    }
    limited = saving;
    boolean wasRunning = loop.isRunning();
    loop.stop();
    loop.minimumTickMillis(saving ? SAVING_TICK_MILLIS : 0);
    if (wasRunning) {
      loop.start();
    }
  }
}
