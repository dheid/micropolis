package micropolisj.subsystem.audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.subsystem.audio.sample.SoftKnee;
import micropolisj.subsystem.audio.sample.StereoGain;

/** Adds up the sound effects that play at once. Not safe for use by several threads at once. */
final class EffectMixer {
  /** How many sounds play at once, those that fade out not counted. */
  static final int LIMIT = 12;

  /**
   * Leaves the music its room, which plays on a line of its own, so that nothing limits the two
   * together: a piece at full level is heard at up to a third of full scale at the volume the game
   * starts with. A single building sound stays below the knee.
   */
  private static final SoftKnee KNEE = new SoftKnee(0.5f, 0.66f);

  private final List<Effect> playing = new ArrayList<>();

  /** The ambience below the effects, which shares their room. */
  @Getter private final AmbienceMixer ambience = new AmbienceMixer();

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
    ambience.clear();
  }

  boolean isEmpty() {
    return playing.isEmpty() && ambience.isEmpty();
  }

  /** Fills the block with the next samples of all sounds and of the ambience. */
  void mix(float... block) {
    Arrays.fill(block, 0);
    boolean warningHeard = playing.stream().anyMatch(effect -> effect.getFamily().neverDropped());
    playing.forEach(effect -> effect.addTo(block));
    ambience.addTo(warningHeard, block);
    playing.removeIf(Effect::isOver);
    for (int i = 0; i < block.length; i++) {
      block[i] = KNEE.limit(block[i]);
    }
  }
}
