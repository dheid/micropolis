package micropolisj.presentation.client.ambience;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundStage;

/**
 * Plays the single sounds of the ambience from their places, each with random gaps, and never two
 * of them close together, because silence is a part of the mix.
 */
@RequiredArgsConstructor
final class SingleSounds {
  /** How long after a single sound no other one starts. */
  static final int REST_MILLIS = 2500;

  /** After so long a sound without a place looks for one again, as the search reads the view. */
  private static final long SEARCH_AGAIN_MILLIS = 5000;

  private final AmbienceOutput output;
  private final AmbienceFiles files;
  private final SoundStage stage;

  /** Of the view, never the one of the simulation. */
  private final RandomGenerator random;

  /** How long each sound still waits, by its name; one that was never offered is missing. */
  private final Map<String, Long> waits = new HashMap<>();

  private long rest;
  private double level;
  private ZoomRange zoom = ZoomRange.FAR;

  /** Lets the time pass and takes over how loud and how rare the sounds are now. */
  void advance(int millis, double newLevel, ZoomRange newZoom) {
    waits.replaceAll((name, wait) -> wait - millis);
    rest -= millis;
    level = newLevel;
    zoom = newZoom;
  }

  /** Plays the sound if it is due and has a place. */
  void offer(SingleSound sound, Supplier<Optional<CityLocation>> place) {
    if (!sound.reach().includes(zoom) || isWaiting(sound) || rest > 0 || level <= 0) {
      return;
    }
    List<URL> variants = files.variants(sound.name());
    if (!variants.isEmpty()) {
      place
          .get()
          .ifPresentOrElse(
              location -> play(sound, variants, location),
              () -> waits.put(sound.name(), SEARCH_AGAIN_MILLIS));
    }
  }

  /** A sound that was out of view for long does not start at once when it comes back. */
  private boolean isWaiting(SingleSound sound) {
    long wait = waits.getOrDefault(sound.name(), Long.MIN_VALUE);
    if (wait < -sound.gap().toMillis()) {
      wait = firstWait(sound);
      waits.put(sound.name(), wait);
    }
    return wait > 0;
  }

  private void play(SingleSound sound, List<URL> variants, CityLocation place) {
    waits.put(sound.name(), nextWait(sound));
    rest = REST_MILLIS;
    output.playOnce(
        files.choose(sound.name(), variants),
        (float) level,
        stage.placementOf(place, SoundFamily.AMBIENCE, SoundSet.modern()));
  }

  /** So that what comes into view is heard soon, but not everything at once. */
  private long firstWait(SingleSound sound) {
    return (long) (random.nextDouble() * sound.gap().toMillis() / 2);
  }

  /** From half to one and a half times the gap. */
  private long nextWait(SingleSound sound) {
    return (long) ((random.nextDouble() + 0.5) * sound.gap().toMillis() * zoom.getGapFactor());
  }
}
