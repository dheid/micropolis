package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.Random;
import javax.swing.SwingConstants;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class MicropolisDrawingAreaGeometryTest {
  private static final Rectangle VISIBLE = new Rectangle(0, 0, 300, 200);

  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea area = CityMaps.drawingArea(city);

  @Test
  void findsTheTileUnderAPixel() {
    int tile = area.getTileWidth();

    assertThat(area.getCityLocation(tile * 5 + 1, tile * 7 + 1)).isEqualTo(new CityLocation(5, 7));
  }

  @Test
  void knowsHowManyTilesTheMapHas() {
    assertThat(area.getMapSize())
        .isEqualTo(
            new Dimension(
                city.getMapSource().tiles().getWidth(), city.getMapSource().tiles().getHeight()));
  }

  @Test
  void asksForRoomForAllTiles() {
    assertThat(area.getPreferredSize().width)
        .isEqualTo(area.getTileWidth() * city.getMapSource().tiles().getWidth());
  }

  @Test
  void scrollsByWholeViewsVertically() {
    assertThat(area.getScrollableBlockIncrement(VISIBLE, SwingConstants.VERTICAL, 1))
        .isEqualTo(200);
  }

  @Test
  void scrollsByWholeViewsHorizontally() {
    assertThat(area.getScrollableBlockIncrement(VISIBLE, SwingConstants.HORIZONTAL, 1))
        .isEqualTo(300);
  }

  @Test
  void scrollsByThreeTilesVertically() {
    assertThat(area.getScrollableUnitIncrement(VISIBLE, SwingConstants.VERTICAL, 1))
        .isEqualTo(area.getTileWidth() * 3);
  }

  @Test
  void scrollsByThreeTilesHorizontally() {
    assertThat(area.getScrollableUnitIncrement(VISIBLE, SwingConstants.HORIZONTAL, 1))
        .isEqualTo(area.getTileWidth() * 3);
  }

  @Test
  void asksForASmallViewport() {
    assertThat(area.getPreferredScrollableViewportSize().width).isPositive();
  }
}
