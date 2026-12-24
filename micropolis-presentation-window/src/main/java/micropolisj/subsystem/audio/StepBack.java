package micropolisj.subsystem.audio;

import java.time.Duration;
import micropolisj.subsystem.audio.sample.Ramp;
import micropolisj.subsystem.audio.sample.StereoAudio;

/** A level that goes down quickly to make room and comes back slowly, so that nothing pumps. */
final class StepBack {
  private static final int DOWN_FRAMES = StereoAudio.frames(Duration.ofMillis(200));
  private static final int BACK_FRAMES = StereoAudio.frames(Duration.ofMillis(1500));

  private final Ramp level = new Ramp(1);

  void aimAt(double target) {
    if (Double.compare(target, level.getTarget()) != 0) {
      level.moveTo(target, target < level.getTarget() ? DOWN_FRAMES : BACK_FRAMES);
    }
  }

  /** The level of the next frame. */
  double next() {
    return level.next();
  }
}
