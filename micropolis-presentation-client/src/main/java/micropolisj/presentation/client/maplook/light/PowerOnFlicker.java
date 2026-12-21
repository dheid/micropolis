package micropolisj.presentation.client.maplook.light;

import java.util.Arrays;
import lombok.Getter;

/**
 * The windows of a building that gets power at night blink before they stay lit: lit, dark, lit
 * within {@link #FLICKER_MILLIS}, one dark pulse, far below three flashes a second (WCAG 2.3.1).
 * The flicker follows the places (counted as {@code y * width + x} of the power source of a
 * building) it is told about, and keeps a list of those that blink, so that a frame is only needed
 * while it is not empty.
 */
public final class PowerOnFlicker {
  /** How long the windows blink after the power came, in milliseconds. */
  public static final int FLICKER_MILLIS = 400;

  /** How many frames a second the blink draws, enough to show each of its three steps. */
  public static final int FRAMES_PER_SECOND = 30;

  /** How long the windows stay lit first, in milliseconds. */
  static final int FIRST_LIT_MILLIS = 100;

  /** How long the windows are dark in the middle, in milliseconds. */
  static final int DARK_MILLIS = 150;

  private static final byte UNKNOWN = 0;
  private static final byte WITHOUT_POWER = 1;
  private static final byte WITH_POWER = 2;
  private static final long NOT_RUNNING = Long.MIN_VALUE;

  private final byte[] known;
  private final long[] startedAt;
  private final int[] running;

  /** How many buildings blink. */
  @Getter private int runningCount;

  /** A flicker for {@code places} places that has seen none of them yet. */
  public PowerOnFlicker(int places) {
    known = new byte[places];
    startedAt = new long[places];
    running = new int[places];
    Arrays.fill(startedAt, NOT_RUNNING);
  }

  /**
   * Notes whether the building at {@code place} has power at {@code nowMillis}; a building that had
   * none when last seen starts to blink, one seen for the first time does not.
   */
  public void observe(int place, boolean powered, long nowMillis) {
    boolean arrived = known[place] == WITHOUT_POWER && powered;
    record(place, powered);
    if (arrived) {
      start(place, nowMillis);
    }
  }

  /** Notes the power of {@code place} without a flicker, as with reduced motion. */
  public void record(int place, boolean powered) {
    known[place] = powered ? WITH_POWER : WITHOUT_POWER;
    if (!powered) {
      stop(place);
    }
  }

  /** Whether the windows of the building at {@code place} are lit at {@code nowMillis}. */
  public boolean areLit(int place, boolean powered, long nowMillis) {
    if (!powered) {
      return false;
    }
    long started = startedAt[place];
    if (started == NOT_RUNNING) {
      return true;
    }
    long passed = nowMillis - started;
    if (passed < 0 || passed >= FLICKER_MILLIS) {
      return true;
    }
    return passed < FIRST_LIT_MILLIS || passed >= FIRST_LIT_MILLIS + DARK_MILLIS;
  }

  /** Drops the flickers that are over at {@code nowMillis}. */
  public void advance(long nowMillis) {
    for (int index = runningCount - 1; index >= 0; index--) {
      int place = running[index];
      if (nowMillis - startedAt[place] >= FLICKER_MILLIS) {
        stop(place);
      }
    }
  }

  /** The place of the {@code index}-th building that blinks, from 0 to {@code runningCount - 1}. */
  public int runningPlace(int index) {
    return running[index];
  }

  /** Ends every flicker, so that the windows are lit at once. */
  public void settle() {
    for (int index = runningCount - 1; index >= 0; index--) {
      stop(running[index]);
    }
  }

  /** Forgets which places had power, as for a new city, so that no power seen next blinks. */
  public void forget() {
    settle();
    Arrays.fill(known, UNKNOWN);
  }

  private void start(int place, long nowMillis) {
    if (startedAt[place] == NOT_RUNNING) {
      running[runningCount] = place;
      runningCount++;
    }
    startedAt[place] = nowMillis;
  }

  private void stop(int place) {
    if (startedAt[place] == NOT_RUNNING) {
      return;
    }
    startedAt[place] = NOT_RUNNING;
    for (int index = 0; index < runningCount; index++) {
      if (running[index] == place) {
        runningCount--;
        running[index] = running[runningCount];
        return;
      }
    }
  }
}
