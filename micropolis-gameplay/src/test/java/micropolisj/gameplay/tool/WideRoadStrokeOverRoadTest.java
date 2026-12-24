package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** A stroke of the wide road tool along normal roads. */
class WideRoadStrokeOverRoadTest {
  private static final int X = 10;
  private static final int Y = 10;

  private final City city = TownFixture.flatCity(1);

  WideRoadStrokeOverRoadTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private int tileAt(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  private void draw(MicropolisTool tool, int fromX, int fromY, int toX, int toY) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), fromX, fromY);
    stroke.dragTo(toX, toY);
    stroke.apply();
  }

  @Test
  void widensAWholeRoadInOneStroke() {
    draw(MicropolisTool.ROADS, 8, Y, 14, Y);
    draw(MicropolisTool.WIDE_ROADS, 8, Y, 14, Y);

    assertThat(IntStream.rangeClosed(8, 14).map(x -> tileAt(x, Y)))
        .allMatch(TileConstants::isWideRoad);
  }

  @Test
  void keepsTheShapeOfAJunction() {
    draw(MicropolisTool.ROADS, 8, Y, 12, Y);
    draw(MicropolisTool.ROADS, X, 8, X, 12);
    TownFixture.build(city, MicropolisTool.WIDE_ROADS, X, Y);

    assertThat(tileAt(X, Y)).isEqualTo((int) TileConstants.wideRoadOf(TileConstants.INTERSECTION));
  }
}
