package micropolisj.subsystem.audio;

import lombok.RequiredArgsConstructor;
import micropolisj.subsystem.audio.sample.Ramp;
import micropolisj.subsystem.audio.sample.StereoAudio;

/** A loop of the ambience that plays: its samples, how far it has got and its level. */
@RequiredArgsConstructor
final class Loop {
  private static final float FULL_SCALE = Short.MAX_VALUE;

  private final short[] samples;
  private final Ramp level = new Ramp(0);
  private int position;

  /** Fades to the level over so many frames; a fade that already leads there goes on. */
  void fadeTo(double target, int frames) {
    if (Double.compare(target, level.getTarget()) != 0) {
      level.moveTo(target, frames);
    }
  }

  /** Whether the loop is faded out, so that it can be discarded. */
  boolean isOver() {
    return level.getTarget() == 0 && level.getFramesLeft() == 0;
  }

  /** Adds the next samples, the left and the right one of each frame, to the block. */
  void addTo(float... block) {
    for (int i = 0; i < block.length; i += StereoAudio.CHANNELS) {
      float gain = (float) level.next() / FULL_SCALE;
      block[i] += gain * samples[position];
      block[i + 1] += gain * samples[position + 1];
      position += StereoAudio.CHANNELS;
      if (position == samples.length) {
        position = 0;
      }
    }
  }
}
