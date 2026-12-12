package micropolisj.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;
import micropolisj.engine.ZoneStatus;

/** What the player only looks at. */
@RequiredArgsConstructor
final class ViewCommands {

  private static final int MAX_TILES = 1600;

  private final PlayedCity played;

  Record status(boolean full) throws CommandException {
    Micropolis city = played.current();
    ActionOutcome changes =
        new ActionOutcome(null, played.getShortStatus().changes(city), null, null);
    return full ? CityReport.status(city) : changes;
  }

  BudgetReport budget() throws CommandException {
    return CityReport.budget(played.current());
  }

  EvaluationReport eval() throws CommandException {
    return CityReport.evaluation(played.current());
  }

  TileReport query(int x, int y) throws CommandException {
    Micropolis city = played.current();
    Range.require(x, 0, city.getWidth() - 1);
    Range.require(y, 0, city.getHeight() - 1);
    ZoneStatus zone = city.queryZoneStatus(x, y);
    return new TileReport(
        x,
        y,
        Words.building(zone.getBuilding()),
        Words.density(zone.getPopDensity()),
        Words.landValue(zone.getLandValue()),
        Words.crime(zone.getCrimeLevel()),
        Words.pollution(zone.getPollution()),
        Words.growth(zone.getGrowthRate()),
        city.isTilePowered(x, y));
  }

  MapSection map(MapCommand section) throws CommandException {
    Micropolis city = played.current();
    Integer x = section.x();
    Integer y = section.y();
    Integer width = section.width();
    Integer height = section.height();
    if (section.isWholeMap()) {
      return MapView.overview(city);
    }
    if (x == null || y == null || width == null || height == null) {
      throw new CommandException("x, y, width and height go together");
    }
    return section(city, x, y, width, height);
  }

  private static MapSection section(Micropolis city, int x, int y, int width, int height)
      throws CommandException {
    int left = Range.require(x, 0, city.getWidth() - 1);
    int top = Range.require(y, 0, city.getHeight() - 1);
    int columns = Range.require(width, 1, city.getWidth() - left);
    int rows = Range.require(height, 1, city.getHeight() - top);
    if (columns * rows > MAX_TILES) {
      throw new CommandException("map section larger than " + MAX_TILES + " tiles");
    }
    return MapView.render(city, left, top, columns, rows);
  }
}
