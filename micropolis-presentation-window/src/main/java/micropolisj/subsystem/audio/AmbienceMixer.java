package micropolisj.subsystem.audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Setter;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.subsystem.audio.sample.Ramp;
import micropolisj.subsystem.audio.sample.StereoAudio;
import micropolisj.subsystem.audio.sample.StereoGain;

/**
 * Adds up the ambience: loops at levels that change softly, and single sounds among them. The loops
 * step back while a single sound plays, so that the power of all of them together stays that of one
 * loop at level 1. Not safe for use by several threads at once.
 */
final class AmbienceMixer {
  /**
   * The level under a sound that is never dropped, 8 dB down (sound direction, "Priority and
   * room").
   */
  static final double UNDER_A_WARNING = 0.398;

  /** The power that single sounds take at most, so that the loops step back by at most 6 dB. */
  private static final double SINGLE_SOUNDS_SHARE = 0.75;

  /** A single sound that finds less power than this left, 20 dB down, would not be heard. */
  private static final double LEAST_POWER = 0.01;

  private static final int VOLUME_FRAMES = StereoAudio.SAMPLE_RATE * 30 / 1000;

  private final Map<String, Loop> loops = new LinkedHashMap<>();
  private final List<Effect> singles = new ArrayList<>();
  private final Ramp volume = new Ramp(1);
  private final StepBack yielding = new StepBack();
  private final StepBack room = new StepBack();
  private float[] sum = new float[0];

  /** The level that the front end asks for, for example while a dialog is open. */
  @Setter private double softened = 1;

  void setVolume(double level) {
    volume.moveTo(level, VOLUME_FRAMES);
  }

  boolean isPlaying(String loop) {
    return loops.containsKey(loop);
  }

  /** Starts a loop silently; {@link #fadeLoops} makes it heard. */
  void start(String loop, short... samples) {
    loops.put(loop, new Loop(samples));
  }

  /** Fades every loop that plays to its level; one without a level fades out. */
  void fadeLoops(Map<String, Float> levels, int frames) {
    loops.forEach((name, loop) -> loop.fadeTo(levels.getOrDefault(name, 0f), frames));
  }

  /** Starts a single sound, as loud as asked for as far as the others leave it power. */
  void playOnce(float[] samples, double level, float pan) {
    playPassing(samples, level, pan, pan);
  }

  /** Starts a single sound that moves from one pan to the other while it is heard. */
  void playPassing(float[] samples, double level, float pan, float endPan) {
    double power = Math.min(level * level, SINGLE_SOUNDS_SHARE - powerOfSingles());
    if (power >= LEAST_POWER) {
      float amplitude = (float) Math.sqrt(power);
      singles.add(
          new Effect(
              samples,
              SoundFamily.AMBIENCE,
              StereoGain.panned(amplitude, pan),
              StereoGain.panned(amplitude, endPan)));
    }
  }

  void fadeOut(int frames) {
    fadeLoops(Map.of(), frames);
    singles.forEach(single -> single.fadeOut(frames));
  }

  void clear() {
    loops.clear();
    singles.clear();
  }

  boolean isEmpty() {
    return loops.isEmpty() && singles.isEmpty();
  }

  /**
   * Adds the next samples to the block, stepping back if a warning, a disaster or a musical signal
   * is heard.
   */
  void addTo(boolean warningHeard, float... block) {
    if (isEmpty()) {
      return;
    }
    yielding.aimAt(warningHeard ? Math.min(softened, UNDER_A_WARNING) : softened);
    room.aimAt(Math.sqrt(1 - powerOfSingles()));
    if (sum.length != block.length) {
      sum = new float[block.length];
    }
    Arrays.fill(sum, 0);
    loops.values().forEach(loop -> loop.addTo(sum));
    scale(room);
    singles.forEach(single -> single.addTo(sum));
    for (int i = 0; i < block.length; i += StereoAudio.CHANNELS) {
      float gain = (float) (volume.next() * yielding.next());
      block[i] += gain * sum[i];
      block[i + 1] += gain * sum[i + 1];
    }
    loops.values().removeIf(Loop::isOver);
    singles.removeIf(Effect::isOver);
  }

  private void scale(StepBack level) {
    for (int i = 0; i < sum.length; i += StereoAudio.CHANNELS) {
      float gain = (float) level.next();
      sum[i] *= gain;
      sum[i + 1] *= gain;
    }
  }

  private double powerOfSingles() {
    double power = 0;
    for (Effect single : singles) {
      power += single.power();
    }
    return power;
  }
}
