package micropolisj.gameplay.setting;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.Maps;
import java.util.Map;

/**
 * The balancing values of a city: the changed ones, all others are the defaults. Every value lies
 * in its range, so nothing that reads one checks it again.
 *
 * @param changed the values that differ from their default
 */
public record Tuning(Map<Tunable, Integer> changed) {

  /** Every value as the game ships it. */
  public static final Tuning DEFAULT = new Tuning(Map.of());

  /** Refuses a value outside of its range; a value that is the default counts as not changed. */
  public Tuning {
    changed.forEach(Tuning::checkRange);
    changed =
        Maps.immutableEnumMap(
            Maps.filterEntries(
                changed, entry -> entry.getValue() != entry.getKey().getDefaultValue()));
  }

  /** The value of the city. An array lookup, but a loop still reads it once before it starts. */
  public int get(Tunable tunable) {
    Integer value = changed.get(tunable);
    return value == null ? tunable.getDefaultValue() : value;
  }

  private static void checkRange(Tunable tunable, int value) {
    checkArgument(
        value >= tunable.getMinimum() && value <= tunable.getMaximum(),
        "%s must be from %s to %s: %s",
        tunable.getKey(),
        tunable.getMinimum(),
        tunable.getMaximum(),
        value);
  }
}
