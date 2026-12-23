package micropolisj.subsystem.audio;

import lombok.Getter;

/**
 * A level that moves to its target by equal steps, one a frame, so that no change of it clicks. A
 * new target starts from the level reached.
 */
final class Ramp {

  @Getter private double target;
  @Getter private int framesLeft;
  private double value;
  private double step;

  Ramp(double value) {
    this.value = value;
    this.target = value;
  }

  void moveTo(double level, int frames) {
    target = level;
    framesLeft = frames;
    step = frames > 0 ? (level - value) / frames : 0;
    if (frames == 0) {
      value = level;
    }
  }

  /** The level of the next frame. */
  double next() {
    if (framesLeft > 0) {
      framesLeft--;
      value = framesLeft == 0 ? target : value + step;
    }
    return value;
  }

  void settle() {
    moveTo(target, 0);
  }
}
