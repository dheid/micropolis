package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.Random;
import javax.swing.SwingConstants;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
}
