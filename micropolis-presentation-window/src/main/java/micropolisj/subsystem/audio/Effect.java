package micropolisj.subsystem.audio;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;

/** A sound effect that is being mixed: its samples, how far it has got and whether it fades out. */
@RequiredArgsConstructor
final class Effect {
  // short enough to make room at once, long enough that no click is heard
  private static final int FADE_FRAMES = StereoAudio.frames(Duration.ofMillis(20));

  private final float[] samples;
  @Getter private final SoundFamily family;
  private final float level;
  private int position;
  private int fadeLeft = FADE_FRAMES;
  @Getter private boolean fading;

  void fadeOut() {
    fading = true;
  }

  boolean isOver() {
    return position >= samples.length || fadeLeft == 0;
  }

  /** Adds the next samples, the left and the right one of each frame, to the block. */
  void addTo(float... block) {
    for (int i = 0; i < block.length && !isOver(); i += StereoAudio.CHANNELS) {
      float gain = level * fadeLeft / FADE_FRAMES;
      for (int channel = 0; channel < StereoAudio.CHANNELS; channel++) {
        block[i + channel] += gain * samples[position];
        position++;
      }
      if (fading) {
        fadeLeft--;
      }
    }
  }
}
