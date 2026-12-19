package micropolisj.presentation.client.query;

import java.util.List;
import java.util.ResourceBundle;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * What the query tool found at a place: the building as the title and its five levels.
 *
 * @param x the column of the place that was queried
 * @param y its row
 * @param title the building at the place, or a general title where there is none
 * @param levels density, land value, crime, pollution and growth, in this order
 */
public record ZoneAnswer(int x, int y, String title, List<ZoneLevel> levels) {
  private static final ResourceBundle STATUS_STRINGS =
      new LocalizedBundle("strings.StatusMessages");

  /** The building number of a place without a building. */
  private static final int NO_BUILDING = -1;

  public ZoneAnswer {
    levels = List.copyOf(levels);
  }

  /** The answer for {@code zone} at {@code x}, {@code y}. */
  public static ZoneAnswer forZone(int x, int y, ZoneStatus zone) {
    String title =
        zone.getBuilding() == NO_BUILDING
            ? GuiStrings.STRINGS.getString("notification.query_hdr")
            : STATUS_STRINGS.getString("zone." + zone.getBuilding());
    return new ZoneAnswer(
        x,
        y,
        title,
        List.of(
            good("query.density", zone.getPopDensity()),
            good("query.value", zone.getLandValue()),
            bad("query.crime", zone.getCrimeLevel()),
            bad("query.pollution", zone.getPollution()),
            good("query.growth", zone.getGrowthRate())));
  }

  /** A measure whose higher levels are welcome, as density and growth are. */
  private static ZoneLevel good(String labelKey, int status) {
    return new ZoneLevel(
        label(labelKey), words(status), step(status), /* worseWhenHigher= */ false);
  }

  /** A measure whose higher levels are bad news, as crime and pollution are. */
  private static ZoneLevel bad(String labelKey, int status) {
    return new ZoneLevel(label(labelKey), words(status), step(status), /* worseWhenHigher= */ true);
  }

  private static String label(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  private static String words(int status) {
    return STATUS_STRINGS.getString("status." + status);
  }

  // the levels of all measures are numbered on, four for each: 1-4 density, 5-8 value and so on
  private static int step(int status) {
    return (status - 1) % ZoneLevel.STEPS + 1;
  }
}
