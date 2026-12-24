package micropolisj.subsystem.audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import micropolisj.foundation.audio.SoundFamily;

/** Adds up the sound effects that play at once. Not safe for use by several threads at once. */
final class EffectMixer {
  /** How many sounds play at once, those that fade out not counted. */
  static final int LIMIT = 12;

  private final List<Effect> playing = new ArrayList<>();

  /**
   * Starts the sound. If as many play as may, a sound that is never dropped takes the place of the
   * least important one, the oldest of them, and any other sound is dropped.
   */
  void add(float[] samples, SoundFamily family, float level, float pan) {
    List<Effect> counted = playing.stream().filter(effect -> !effect.isFading()).toList();
    if (counted.size() >= LIMIT) {
      if (!family.neverDropped()) {
        return;
      }
      counted.stream().max(Comparator.comparing(Effect::getFamily)).ifPresent(Effect::fadeOut);
    }
    playing.add(new Effect(samples, family, StereoGain.panned(level, pan)));
  }

  void fadeOutAll() {
    playing.forEach(Effect::fadeOut);
  }

  void clear() {
    playing.clear();
  }

  boolean isEmpty() {
    return playing.isEmpty();
  }

  /** Fills the block with the next samples of all sounds. */
  void mix(float... block) {
    Arrays.fill(block, 0);
    playing.forEach(effect -> effect.addTo(block));
    playing.removeIf(Effect::isOver);
    for (int i = 0; i < block.length; i++) {
      block[i] = SoftKnee.limit(block[i]);
    }
  }
}
