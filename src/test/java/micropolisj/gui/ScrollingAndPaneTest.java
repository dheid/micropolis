package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.Random;
import javax.swing.AbstractButton;
import javax.swing.SwingConstants;
import micropolisj.engine.CityRect;
import micropolisj.engine.Micropolis;
import micropolisj.engine.MicropolisTool;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ScrollingAndPaneTest {

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
  }

  private static void clickButtons(Component c) {
    if (c instanceof AbstractButton button) {
      button.doClick();
    }
    if (c instanceof Container container) {
      for (Component child : container.getComponents()) {
        clickButtons(child);
      }
    }
  }

  @ParameterizedTest
  @CsvSource({"true, 40", "false, 30"})
  void theOverviewMapScrollsByWholeViews(boolean vertical, int expected) {
    OverlayMapView view = new OverlayMapView(new Micropolis(new Random(1)));
    int orientation = vertical ? SwingConstants.VERTICAL : SwingConstants.HORIZONTAL;

    assertThat(view.getScrollableBlockIncrement(new Rectangle(0, 0, 30, 40), orientation, 1))
        .isEqualTo(expected);
  }

  @Test
  void theOverviewMapAsksForASmallViewport() {
    assertThat(
            new OverlayMapView(new Micropolis(new Random(1))).getPreferredScrollableViewportSize())
        .isEqualTo(new Dimension(120, 120));
  }

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void everyToolHasCursorColors(MicropolisTool tool) {
    MicropolisDrawingArea area = new MicropolisDrawingArea(new Micropolis(new Random(1)));

    assertThatNoException().isThrownBy(() -> area.setToolCursor(new CityRect(1, 1, 1, 1), tool));
  }

  @Test
  void dismissingTheEvaluationHidesIt() {
    EvaluationPane pane = new EvaluationPane(new Micropolis(new Random(1)));

    clickButtons(pane);

    assertThat(pane.isVisible()).isFalse();
  }
}
