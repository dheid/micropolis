package micropolisj.presentation.client.query;

import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * One of the levels a query finds at a place, such as its crime.
 *
 * @param measure what the level is about, for example the crime
 * @param label its name for the player, for example "Crime"
 * @param value the level in words, for example "Dangerous"
 * @param step the level from 1 to {@link #STEPS}, for a meter beside the words
 */
public record ZoneLevel(ZoneMeasure measure, String label, String value, int step) {
  /** The number of levels each measure has. */
  public static final int STEPS = 4;

  private static final ResourceBundle STATUS_STRINGS =
      new LocalizedBundle("strings.StatusMessages");

  /** The levels as one text for a screen reader. */
  static String spoken(List<ZoneLevel> levels) {
    return levels.stream()
        .map(level -> level.label() + ": " + level.value())
        .collect(Collectors.joining(", "));
  }

  /**
   * The level a query found as the number {@code status}. The levels of all measures are numbered
   * on, four for each: 1-4 density, 5-8 value and so on.
   */
  static ZoneLevel rated(ZoneMeasure measure, int status) {
    return new ZoneLevel(
        measure,
        measure.label(),
        STATUS_STRINGS.getString("status." + status),
        (status - 1) % STEPS + 1);
  }
}
