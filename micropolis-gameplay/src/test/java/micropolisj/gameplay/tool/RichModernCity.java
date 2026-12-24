package micropolisj.gameplay.tool;

import java.util.EnumSet;
import java.util.Map;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;

/** A flat city that offers every tool and can pay for it, with strokes that start at one place. */
@Getter
final class RichModernCity {
  static final int X = 30;
  static final int Y = 30;
  private static final int FUNDS = 1_000_000;

  private final City city;

  RichModernCity() {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().setMode(GameMode.MODERN);
    EnumSet.allOf(CityRule.class)
        .forEach(rule -> parts.getSettings().switchRule(rule, /* on= */ true));
    city = new City(parts);
    city.getBudget().setTotalFunds(FUNDS);
  }

  void tune(Map<Tunable, Integer> changed) {
    city.getSettings().setTuning(new Tuning(changed));
  }

  /** Puts a tile {@code column} tiles to the right of the start of the strokes. */
  void place(int column, char tile) {
    city.getCityMap().setTile(X + column, Y, tile);
  }

  /** A stroke to the right over so many tiles. */
  ToolStroke stroke(MicropolisTool tool, int tiles) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), X, Y);
    stroke.dragTo(X + tiles - 1, Y);
    return stroke;
  }

  /** What the city has spent once the tool was used on so many tiles. */
  int spentOn(MicropolisTool tool, int tiles) {
    stroke(tool, tiles).apply();
    return FUNDS - city.getBudget().getTotalFunds();
  }
}
