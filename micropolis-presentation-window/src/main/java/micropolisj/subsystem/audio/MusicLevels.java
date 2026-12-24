package micropolisj.subsystem.audio;

import static com.google.common.base.Preconditions.checkArgument;

import java.time.Duration;
import micropolisj.subsystem.audio.sample.Ramp;
import micropolisj.subsystem.audio.sample.StereoAudio;

/** The levels that the whole music is played at: the volume, the softening and the dip. */
final class MusicLevels {

  /** A new volume is reached so soon that a slider seems to act at once, without a click. */
  private static final Duration VOLUME_STEP = Duration.ofMillis(30);

  private final Ramp volume = new Ramp(1);
  private final Ramp softening = new Ramp(1);
  private final Ramp dipping = new Ramp(1);
  private int holdFrames;
  private int returnFrames;

  /** Fails on the thread of the caller if a level is out of range. */
  static void checkLevel(double level) {
    checkArgument(level >= 0 && level <= 1, "level %s is not between 0 and 1", level);
  }

  void setVolume(double level) {
    volume.moveTo(level, StereoAudio.frames(VOLUME_STEP));
  }

  void soften(double level, Duration fade) {
    softening.moveTo(level, fadeFrames(fade));
  }

  void dip(double level, Duration fade, Duration hold) {
    returnFrames = fadeFrames(fade);
    holdFrames = StereoAudio.frames(hold);
    dipping.moveTo(level, returnFrames);
  }

  private static int fadeFrames(Duration fade) {
    return Math.max(StereoAudio.frames(fade), StereoAudio.frames(VOLUME_STEP));
  }

  /** The level of the next frame, which also lets the time of a dip pass. */
  double next() {
    double dipped = dipping.next();
    if (dipping.getFramesLeft() == 0 && dipping.getTarget() < 1) {
      if (holdFrames > 0) {
        holdFrames--;
      } else {
        dipping.moveTo(1, returnFrames);
      }
    }
    return volume.next() * softening.next() * dipped;
  }

  /** Takes every level over at once, while nothing plays that could click; a dip is over. */
  void settle() {
    volume.settle();
    softening.settle();
    holdFrames = 0;
    dipping.moveTo(1, 0);
  }
}
