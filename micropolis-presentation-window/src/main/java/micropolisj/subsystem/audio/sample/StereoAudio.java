package micropolisj.subsystem.audio.sample;

import java.time.Duration;

/** The sound that the player mixes: 48 kHz stereo, as the pieces are made. */
public final class StereoAudio {

  public static final int SAMPLE_RATE = 48_000;
  public static final int CHANNELS = 2;

  /** The shortest fade: long enough that no change of the sound clicks. */
  private static final Duration DECLICK = Duration.ofMillis(10);

  private StereoAudio() {}

  /** How many frames, one sample for each channel, the time lasts. */
  public static int frames(Duration time) {
    return Math.toIntExact(time.toNanos() * SAMPLE_RATE / 1_000_000_000L);
  }

  /** How many frames a fade of the asked length takes, never so few that it clicks. */
  public static int fadeFrames(Duration fade) {
    return Math.max(frames(fade), frames(DECLICK));
  }
}
