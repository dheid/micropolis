package micropolisj.presentation.client.query;

import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * One of the levels a query finds at a place, such as its crime.
 *
 * @param label what the level is about, for example "Crime"
 * @param value the level in words, for example "Dangerous"
 * @param step the level from 1 to {@link #STEPS}, for a meter beside the words
 * @param worseWhenHigher whether a higher level is bad news, as crime and pollution are
 */
public record ZoneLevel(String label, String value, int step, boolean worseWhenHigher) {
  /** The number of levels each measure has. */
  public static final int STEPS = 4;

  private static final ResourceBundle STATUS_STRINGS =
      new LocalizedBundle("strings.StatusMessages");

  /** A measure whose higher levels are welcome, as density and growth are. */
  static ZoneLevel good(String labelKey, int status) {
    return rated(labelKey, status, /* worseWhenHigher= */ false);
  }

  /** A measure whose higher levels are bad news, as crime and pollution are. */
  static ZoneLevel bad(String labelKey, int status) {
    return rated(labelKey, status, /* worseWhenHigher= */ true);
  }

  /** The levels as one text for a screen reader. */
  static String spoken(List<ZoneLevel> levels) {
    return levels.stream()
        .map(level -> level.label() + ": " + level.value())
        .collect(Collectors.joining(", "));
  }

  // the levels of all measures are numbered on, four for each: 1-4 density, 5-8 value and so on
  private static ZoneLevel rated(String labelKey, int status, boolean worseWhenHigher) {
    return new ZoneLevel(
        GuiStrings.STRINGS.getString(labelKey),
        STATUS_STRINGS.getString("status." + status),
        (status - 1) % STEPS + 1,
        worseWhenHigher);
  }
}
