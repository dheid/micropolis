package micropolisj.presentation.client.ambience;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chooses which loops are heard and shares one loudness among them: together they never have more
 * power than a single loop at level 1, so a busy district is fuller than a quiet one, not louder.
 */
final class LoudnessBudget {
  /** The loudest level over empty land or water, where only one loop is heard. */
  static final float QUIET_LEVEL = 0.35f;

  /** A softer loop is not heard and takes the place of another. */
  private static final float SOFTEST_LEVEL = 0.05f;

  /** By how much a loop that is not heard yet has to be louder to replace one that is. */
  private static final float REPLACING = 1.25f;

  private Set<String> heard = Set.of();

  /**
   * The levels for a view with something in it.
   *
   * @param maxLoops how many are heard, as too many are no longer told apart and tire the ear
   */
  Map<String, Float> share(Map<String, Float> levels, int maxLoops) {
    Map<String, Float> chosen = loudest(levels, maxLoops);
    double power = 0;
    for (float level : chosen.values()) {
      power += level * level;
    }
    float factor = power > 1 ? (float) (1 / Math.sqrt(power)) : 1;
    chosen.replaceAll((name, level) -> level * factor);
    return chosen;
  }

  /** The levels for a view of empty land or water. */
  Map<String, Float> shareQuietly(Map<String, Float> levels) {
    Map<String, Float> chosen = loudest(levels, 1);
    chosen.replaceAll((name, level) -> Math.min(level, QUIET_LEVEL));
    return chosen;
  }

  private Map<String, Float> loudest(Map<String, Float> levels, int count) {
    List<String> names =
        levels.keySet().stream()
            .filter(name -> levels.getOrDefault(name, 0f) >= SOFTEST_LEVEL)
            .sorted(
                Comparator.comparingDouble((String name) -> -priority(name, levels))
                    .thenComparing(Comparator.naturalOrder()))
            .limit(count)
            .toList();
    heard = Set.copyOf(names);
    Map<String, Float> chosen = new LinkedHashMap<>();
    names.forEach(name -> chosen.put(name, levels.getOrDefault(name, 0f)));
    return chosen;
  }

  private double priority(String name, Map<String, Float> levels) {
    return levels.getOrDefault(name, 0f) * (heard.contains(name) ? REPLACING : 1);
  }
}
