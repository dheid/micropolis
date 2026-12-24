package micropolisj.presentation.client.forecast;

import static com.google.common.base.Preconditions.checkState;

import com.google.common.collect.Sets;
import java.util.Set;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * Which tools the preview forecasts instead of building: all buildings (maintainer decision,
 * #1343). A new tool goes into one of the two sets; {@code PreviewedToolsTest} fails until it does.
 */
final class PreviewedTools {
  private static final Set<MicropolisTool> FORECAST =
      Sets.immutableEnumSet(
          MicropolisTool.POLICE,
          MicropolisTool.FIRE,
          MicropolisTool.PARK,
          MicropolisTool.STADIUM,
          MicropolisTool.POWERPLANT,
          MicropolisTool.NUCLEAR,
          MicropolisTool.WIND,
          MicropolisTool.SOLAR,
          MicropolisTool.SEAPORT,
          MicropolisTool.AIRPORT,
          MicropolisTool.MUSEUM,
          MicropolisTool.STAGE,
          MicropolisTool.LARGE_PARK,
          MicropolisTool.TRAIN_STATION,
          MicropolisTool.CITY_HALL);

  private static final Set<MicropolisTool> USED_AT_ONCE =
      Sets.immutableEnumSet(
          MicropolisTool.BULLDOZER,
          MicropolisTool.WIRE,
          MicropolisTool.ROADS,
          MicropolisTool.WIDE_ROADS,
          MicropolisTool.RAIL,
          MicropolisTool.RESIDENTIAL,
          MicropolisTool.COMMERCIAL,
          MicropolisTool.INDUSTRIAL,
          MicropolisTool.LANDMARK,
          MicropolisTool.QUERY,
          MicropolisTool.CHALK,
          MicropolisTool.ERASER);

  private PreviewedTools() {}

  static boolean covers(MicropolisTool tool) {
    boolean forecast = FORECAST.contains(tool);
    checkState(forecast || USED_AT_ONCE.contains(tool), "is %s forecast or used at once?", tool);
    return forecast;
  }
}
