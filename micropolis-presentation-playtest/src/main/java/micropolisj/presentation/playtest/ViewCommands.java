package micropolisj.presentation.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.answer.CityReport;
import micropolisj.presentation.playtest.answer.EvaluationReport;
import micropolisj.presentation.playtest.answer.MapSection;
import micropolisj.presentation.playtest.answer.TileReport;
import micropolisj.presentation.playtest.answer.Words;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.command.CityQuestions;
import micropolisj.presentation.playtest.command.ForecastCommand;
import micropolisj.presentation.playtest.command.MapCommand;
import micropolisj.presentation.playtest.forecast.Forecast;
import micropolisj.presentation.playtest.protocol.CommandException;

/** What the player only looks at. */
@RequiredArgsConstructor
final class ViewCommands implements CityQuestions {

  private static final int MAX_TILES = 1600;

  private final PlayedCity played;
  private final Forecasts forecasts;

  @Override
  public Record status(boolean full) throws CommandException {
    PlayedParts city = played.current();
    ActionOutcome changes =
        new ActionOutcome(null, played.getShortStatus().changes(city.reported()), null, null);
    return full ? CityReport.status(city.reported()) : changes;
  }

  @Override
  public BudgetReport budget() throws CommandException {
    return CityReport.budget(played.current().reported());
  }

  @Override
  public EvaluationReport eval() throws CommandException {
    return CityReport.evaluation(played.current().reported());
  }

  @Override
  public Forecast forecast(ForecastCommand command) throws CommandException {
    return forecasts.forecast(command);
  }

  @Override
  public TileReport query(int x, int y) throws CommandException {
    PlayedParts city = played.current();
    Range.require(x, 0, city.map().getWidth() - 1);
    Range.require(y, 0, city.map().getHeight() - 1);
    ZoneStatus zone = city.zones().statusAt(x, y);
    return new TileReport(
        x,
        y,
        Words.building(zone.getBuilding()),
        Words.density(zone.getPopDensity()),
        Words.landValue(zone.getLandValue()),
        Words.crime(zone.getCrimeLevel()),
        Words.pollution(zone.getPollution()),
        Words.growth(zone.getGrowthRate()),
        city.map().isTilePowered(x, y),
        zone.getCauses(),
        zone.getStrengths(),
        Words.traffic(zone.getTraffic()),
        zone.getTraffic() == 0 ? null : zone.getTrafficCourse(),
        zone.getRoute().isEmpty() ? null : zone.getRoute().size());
  }

  @Override
  public MapSection map(MapCommand section) throws CommandException {
    PlayedParts city = played.current();
    Integer x = section.x();
    Integer y = section.y();
    Integer width = section.width();
    Integer height = section.height();
    if (section.isWholeMap()) {
      return MapView.overview(city.map());
    }
    if (x == null || y == null || width == null || height == null) {
      throw new CommandException("x, y, width and height go together");
    }
    return section(city, x, y, width, height);
  }

  private static MapSection section(PlayedParts city, int x, int y, int width, int height)
      throws CommandException {
    int left = Range.require(x, 0, city.map().getWidth() - 1);
    int top = Range.require(y, 0, city.map().getHeight() - 1);
    int columns = Range.require(width, 1, city.map().getWidth() - left);
    int rows = Range.require(height, 1, city.map().getHeight() - top);
    if (columns * rows > MAX_TILES) {
      throw new CommandException("map section larger than " + MAX_TILES + " tiles");
    }
    return MapView.render(city.map(), left, top, columns, rows);
  }
}
