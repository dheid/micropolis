package micropolisj.presentation.client.tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;

/** A tool outcome on a flat city with enough funds to build roads. */
@Getter
class ToolOutcomeFixture {
  static final int FUNDS = 1_000_000;
  static final CityLocation TILE = new CityLocation(10, 10);

  private final City city = new City(new Random(1));
  private final RecordingToolFeedback feedback = new RecordingToolFeedback();
  private final List<String> journal = new ArrayList<>();
  private final ToolOutcome outcome =
      new ToolOutcome(
          city::getToolTarget,
          city::getCityMap,
          feedback,
          journal::add,
          stroke -> new DemolitionWarning(18, /* undoable= */ false),
          move -> {});

  ToolOutcomeFixture() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getBudget().setTotalFunds(FUNDS);
  }

  void putOnTarget(char tile) {
    city.getCityMap().setTile(TILE.getX(), TILE.getY(), tile);
  }

  ToolStroke roadStroke() {
    return MicropolisTool.ROADS.beginStroke(city.getToolTarget(), TILE.getX(), TILE.getY());
  }
}
