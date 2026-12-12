package micropolisj.playtest;

import micropolisj.engine.Micropolis;
import micropolisj.engine.ZoneStatus;

/** What the player only looks at. */
final class CityViewer {
  /** Words of a map command that shows a region: left, top, width and height. */
  private static final int REGION = 4;

  private CityViewer() {}

  static String query(Micropolis city, Arguments arguments) throws CommandException {
    int x = Coordinates.column(city, arguments, 1);
    int y = Coordinates.row(city, arguments, 2);
    ZoneStatus zone = city.queryZoneStatus(x, y);
    return "ok building="
        + zone.getBuilding()
        + " popDensity="
        + zone.getPopDensity()
        + " landValue="
        + zone.getLandValue()
        + " crime="
        + zone.getCrimeLevel()
        + " pollution="
        + zone.getPollution()
        + " growth="
        + zone.getGrowthRate()
        + " powered="
        + city.isTilePowered(x, y);
  }

  static String map(Micropolis city, Arguments arguments) throws CommandException {
    if (!arguments.has(1)) {
      return MapView.render(city, 0, 0, city.getWidth(), city.getHeight());
    }
    int left = Coordinates.column(city, arguments, 1);
    int top = Coordinates.row(city, arguments, 2);
    int width = arguments.number(3, 1, city.getWidth() - left);
    int height = arguments.number(REGION, 1, city.getHeight() - top);
    return MapView.render(city, left, top, width, height);
  }
}
