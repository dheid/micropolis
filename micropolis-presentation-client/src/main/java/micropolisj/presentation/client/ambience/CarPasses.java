package micropolisj.presentation.client.ambience;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundStage;

/**
 * Lets single cars and buses pass, at most three at once. They take no turns with the other single
 * sounds, so that neither keeps the other waiting.
 */
@RequiredArgsConstructor
final class CarPasses {
  private static final int AT_ONCE = 3;

  // as long as the files are
  private static final int CAR_MILLIS = 3600;
  private static final int BUS_MILLIS = 4600;

  /** So that three of them leave some of the loudness to the other single sounds. */
  private static final float LEVEL = 0.45f;

  /** One in so many vehicles is a bus. */
  private static final int BUS_EVERY = 6;

  /** After so long without traffic in view the next car does not come at once. */
  private static final int IDLE_MILLIS = 15_000;

  /** How far to each side of its place a car is heard to go. */
  private static final float SWEEP = 0.5f;

  private static final float WIDEST_PAN = 0.7f;
  private static final String CAR = "car-pass";
  private static final String BUS = "bus-pass";

  private final AmbienceOutput output;
  private final AmbienceFiles files;
  private final SoundStage stage;

  /** Of the view, never the one of the simulation. */
  private final RandomGenerator random;

  /** How long each of the cars that pass is still heard. */
  private final long[] passing = new long[AT_ONCE];

  private long wait = -IDLE_MILLIS - 1;
  private float light;

  /** Lets the time pass and takes over how loud the cars are now, 1 by day. */
  void advance(int millis, float newLight) {
    for (int i = 0; i < passing.length; i++) {
      passing[i] -= millis;
    }
    wait -= millis;
    light = newLight;
  }

  /** Lets the next car pass if it is due and fewer than three are heard. */
  void offer(double perMinute, Supplier<Optional<PassingRoad>> road) {
    double gap = 60_000 / perMinute;
    if (wait < -IDLE_MILLIS) {
      wait = (long) (random.nextDouble() * gap / 2);
    }
    int slot = freeSlot();
    if (wait > 0 || slot < 0) {
      return;
    }
    road.get().ifPresent(found -> pass(slot, gap, found));
  }

  private int freeSlot() {
    for (int i = 0; i < passing.length; i++) {
      if (passing[i] <= 0) {
        return i;
      }
    }
    return -1;
  }

  private void pass(int slot, double gap, PassingRoad road) {
    boolean bus = random.nextInt(BUS_EVERY) == 0 && !files.variants(BUS).isEmpty();
    String name = bus ? BUS : CAR;
    List<URL> variants = files.variants(name);
    if (variants.isEmpty()) {
      return;
    }
    passing[slot] = bus ? BUS_MILLIS : CAR_MILLIS;
    wait = (long) ((random.nextDouble() + 0.5) * gap);
    play(files.choose(name, variants), road);
  }

  private void play(URL file, PassingRoad road) {
    SoundPlacement at = stage.placementOf(road.place(), SoundFamily.AMBIENCE, SoundSet.modern());
    float way = road.across() ? random.nextBoolean() ? SWEEP : -SWEEP : 0;
    SoundPlacement start = new SoundPlacement(pan(at.pan() - way), at.level(), at.highs());
    output.playPassing(file, LEVEL * light, start, pan(at.pan() + way));
  }

  private static float pan(float pan) {
    return Math.clamp(pan, -WIDEST_PAN, WIDEST_PAN);
  }
}
