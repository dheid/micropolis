package micropolisj.presentation.client.tool;

import java.util.Random;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;

/**
 * A flat modern city, built with the tools, whose power does not flow at once, so that the check
 * has to switch that on in its copy.
 */
@Getter
class DemolitionTown {
  private static final int FUNDS = 1_000_000;
  private static final int ROW = 10;
  private static final int PLANT_X = 10;

  private final City city = new City(new Random(1));
  private final DemolitionCheck check = new DemolitionCheck(this::getCity);

  DemolitionTown() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, /* on= */ false);
    city.getBudget().setTotalFunds(FUNDS);
  }

  void build(MicropolisTool tool, int x, int y) {
    tool.beginStroke(city.getToolTarget(), x, y).apply();
  }

  /** A coal plant that feeds four zones through a line. */
  void buildPlantWithFourZones() {
    build(MicropolisTool.POWERPLANT, PLANT_X, ROW);
    ToolStroke line = MicropolisTool.WIRE.beginStroke(city.getToolTarget(), PLANT_X + 3, ROW);
    line.dragTo(PLANT_X + 18, ROW);
    line.apply();
    for (int zone = 0; zone < 4; zone++) {
      build(MicropolisTool.RESIDENTIAL, PLANT_X + 5 + 4 * zone, ROW - 2);
    }
  }

  /** Two plants side by side and a block of zones that both together can supply, one cannot. */
  void buildTwoPlantsWithManyZones() {
    build(MicropolisTool.POWERPLANT, PLANT_X, ROW);
    build(MicropolisTool.POWERPLANT, PLANT_X, ROW + 4);
    for (int column = 0; column < 30; column++) {
      for (int row = 0; row < 3; row++) {
        build(MicropolisTool.RESIDENTIAL, PLANT_X + 4 + 3 * column, ROW + 3 * row);
      }
    }
  }

  ToolStroke bulldozer(int x, int y) {
    return MicropolisTool.BULLDOZER.beginStroke(city.getToolTarget(), x, y);
  }

  ToolStroke bulldozePlant() {
    return bulldozer(PLANT_X, ROW);
  }

  int zonesLosingPowerWithThePlant() {
    return check.zonesLosingPower(bulldozePlant());
  }
}
