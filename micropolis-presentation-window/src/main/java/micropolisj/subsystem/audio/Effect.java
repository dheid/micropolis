package micropolisj.subsystem.audio;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.subsystem.audio.sample.StereoAudio;
import micropolisj.subsystem.audio.sample.StereoGain;

/** A sound effect that is being mixed: its samples, how far it has got and whether it fades out. */
@RequiredArgsConstructor
final class Effect {
  // short enough to make room at once, long enough that no click is heard
  private static final int FADE_FRAMES = StereoAudio.frames(Duration.ofMillis(20));

  private final float[] samples;
  @Getter private final SoundFamily family;
  private final StereoGain gain;
  private int position;
  private int fadeFrames = FADE_FRAMES;
  private int fadeLeft = FADE_FRAMES;
  @Getter private boolean fading;

  void fadeOut() {
    fadeOut(FADE_FRAMES);
  }

  /** Fades out over so many frames, unless the sound already fades. */
  void fadeOut(int frames) {
    if (!fading) {
      fading = true;
      fadeFrames = frames;
      fadeLeft = frames;
    }
  }

  /** The power it is played with, 1 being that of the file; a sound that fades out has none. */
  double power() {
    return fading ? 0 : gain.power();
  }

  boolean isOver() {
    return position >= samples.length || fadeLeft == 0;
  }

  /** Adds the next samples, the left and the right one of each frame, to the block. */
  void addTo(float... block) {
    for (int i = 0; i < block.length && !isOver(); i += StereoAudio.CHANNELS) {
      float fade = (float) fadeLeft / fadeFrames;
      block[i] += fade * gain.left() * samples[position];
      block[i + 1] += fade * gain.right() * samples[position + 1];
      position += StereoAudio.CHANNELS;
      if (fading) {
        fadeLeft--;
      }
    }
  }
}
