package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.Random;
import java.util.Set;
import javax.swing.SwingConstants;
import micropolisj.engine.City;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ScrollingAndCursorTest {

  @ParameterizedTest
  @CsvSource({"true, 40", "false, 30"})
  void theOverviewMapScrollsByWholeViews(boolean vertical, int expected) {
    OverlayMapView view = CityMaps.overlayMapView(new City(new Random(1)));
    int orientation = vertical ? SwingConstants.VERTICAL : SwingConstants.HORIZONTAL;

    assertThat(view.getScrollableBlockIncrement(new Rectangle(0, 0, 30, 40), orientation, 1))
        .isEqualTo(expected);
  }

  @Test
  void theOverviewMapAsksForASmallViewport() {
    assertThat(
            CityMaps.overlayMapView(new City(new Random(1))).getPreferredScrollableViewportSize())
        .isEqualTo(new Dimension(120, 120));
  }

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void everyToolHasCursorColors(MicropolisTool tool) {
    MicropolisDrawingArea area = CityMaps.drawingArea(new City(new Random(1)));

    assertThatNoException()
        .isThrownBy(() -> area.setToolCursor(new CityRect(1, 1, 1, 1), tool, Set.of()));
  }
}
