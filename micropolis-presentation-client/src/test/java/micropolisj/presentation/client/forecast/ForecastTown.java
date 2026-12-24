package micropolisj.presentation.client.forecast;

import java.util.Random;
import java.util.concurrent.Executor;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;

/** A flat modern city without disasters: a plant, a gap and four zones that wait for power. */
@Getter
class ForecastTown {
  static final CityLocation GAP = new CityLocation(13, 10);
  static final CityLocation BESIDE_THE_ZONES = new CityLocation(19, 14);
  private static final int FUNDS = 100_000;

  private final City city = new City(new Random(1));

  ForecastTown() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().toggleDisasters();
    city.getBudget().setTotalFunds(FUNDS);
    build(MicropolisTool.POWERPLANT, 10, GAP.getY());
    for (int zone = 0; zone < 4; zone++) {
      build(MicropolisTool.RESIDENTIAL, 15 + 3 * zone, GAP.getY());
    }
  }

  private void build(MicropolisTool tool, int x, int y) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    stroke.apply();
  }

  /** Powers the zones and lays a road below them, for a police station to reach. */
  ForecastTown connected() {
    build(MicropolisTool.WIRE, GAP.getX(), GAP.getY());
    ToolStroke road = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), 14, 12);
    road.dragTo(25, 12);
    road.apply();
    return this;
  }

  CityCheckpoint moment() {
    return city.getStorage().getCheckpoints().capture();
  }

  static Placement click(MicropolisTool tool, CityLocation location) {
    return new Placement(
        tool,
        location.getX(),
        location.getY(),
        location.getX(),
        location.getY(),
        /* straight= */ false);
  }

  static ForecastOutcome forecast(
      Executor executor,
      CityCheckpoint checkpoint,
      MicropolisTool tool,
      CityLocation location,
      int weeks) {
    return new ToolForecast(executor).forecast(checkpoint, click(tool, location), weeks).join();
  }
}
