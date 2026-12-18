package micropolisj.presentation.client.notification;

import java.util.List;
import java.util.ResourceBundle;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;

/** What a query tells about a place of the city, as the lines of a table. */
public final class ZoneStatusRows {
  private static final ResourceBundle STATUS_STRINGS =
      new LocalizedBundle("strings.StatusMessages");

  /** The building number of a place without a building. */
  private static final int NO_BUILDING = -1;

  private ZoneStatusRows() {}

  /** The lines of the table for {@code zone}: the building, then the five levels. */
  public static List<ZoneRow> forZone(ZoneStatus zone) {
    String building =
        zone.getBuilding() == NO_BUILDING
            ? ""
            : STATUS_STRINGS.getString("zone." + zone.getBuilding());
    return List.of(
        row("notification.zone_lbl", building),
        row("notification.density_lbl", level(zone.getPopDensity())),
        row("notification.value_lbl", level(zone.getLandValue())),
        row("notification.crime_lbl", level(zone.getCrimeLevel())),
        row("notification.pollution_lbl", level(zone.getPollution())),
        row("notification.growth_lbl", level(zone.getGrowthRate())));
  }

  private static String level(int level) {
    return STATUS_STRINGS.getString("status." + level);
  }

  private static ZoneRow row(String labelKey, String value) {
    return new ZoneRow(GuiStrings.STRINGS.getString(labelKey), value);
  }
}
