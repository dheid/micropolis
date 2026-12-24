package micropolisj.presentation.client.ambience;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;

/** Collects what the sources let be heard at one moment. */
@RequiredArgsConstructor
final class AmbienceMix {
  private final SingleSounds singles;
  private final CarPasses cars;
  private final Map<String, Float> loops = new LinkedHashMap<>();

  /**
   * Lets a loop be heard at a level from 0 to 1. The power of several sources of the same loop adds
   * up.
   */
  void loop(String name, double level) {
    if (level > 0) {
      loops.merge(
          name,
          (float) Math.min(1, level),
          (one, other) -> Math.min(1, (float) Math.hypot(one, other)));
    }
  }

  /**
   * Lets a single sound be heard if its gap is over.
   *
   * @param place where it is heard from; asked only when the sound is due
   */
  void single(SingleSound sound, Supplier<Optional<CityLocation>> place) {
    singles.offer(sound, place);
  }

  /**
   * Lets a car pass if it is due.
   *
   * @param perMinute how many pass in a minute
   * @param road where it passes; asked only when one is due
   */
  void pass(double perMinute, Supplier<Optional<PassingRoad>> road) {
    cars.offer(perMinute, road);
  }

  /** The levels that the loops were given, by their names. */
  Map<String, Float> getLoops() {
    return Map.copyOf(loops);
  }
}
