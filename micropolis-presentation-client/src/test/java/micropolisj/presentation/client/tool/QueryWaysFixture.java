package micropolisj.presentation.client.tool;

import java.util.List;
import java.util.Random;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.query.QueryTarget;
import micropolisj.presentation.client.query.ZoneAnswer;
import micropolisj.presentation.client.query.ZoneDistrict;
import micropolisj.presentation.client.query.ZoneQueryBoard;

/** The tools on a city with a city hall tile at {@link #HALL}, wired to show its query cards. */
@Getter
class QueryWaysFixture {
  static final CityLocation HALL = new CityLocation(10, 12);
  static final CityLocation LAND = new CityLocation(20, 12);

  private final City city = new City(new Random(1));
  private final ZoneQueryBoard board = new ZoneQueryBoard();
  private int shown;
  private boolean ruleOn = true;

  private final QueryTarget target =
      new QueryTarget(
          city::getCityMap,
          () -> ruleOn,
          (x, y) ->
              new ZoneAnswer(
                  x, y, "Hall", List.of(), List.of(), List.of(), List.of(), "", ZoneDistrict.NONE),
          board,
          () -> shown++);

  private final ToolFeedback feedback =
      new RecordingToolFeedback() {
        @Override
        public void queried(int x, int y) {
          target.queried(x, y);
        }
      };

  private final ToolController tools =
      new ToolController(
          new RecordingToolMapView(),
          city::getToolTarget,
          new ToolOutcome(
              city::getToolTarget,
              city::getCityMap,
              feedback,
              line -> {},
              stroke -> new DemolitionWarning(0, /* undoable= */ false),
              move -> {}),
          new ChalkPen(new ChalkBoard()));

  QueryWaysFixture() {
    city.getCityMap().setTile(HALL.getX(), HALL.getY(), TileConstants.CITY_HALL);
    city.getCityMap().setTile(LAND.getX(), LAND.getY(), TileConstants.DIRT);
  }

  void switchRuleOff() {
    ruleOn = false;
  }
}
