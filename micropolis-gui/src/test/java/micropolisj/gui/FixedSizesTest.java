package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class FixedSizesTest {

  @Test
  void demandIndicatorSizeCannotBeChangedByCallers() {
    DemandIndicator indicator = new DemandIndicator();
    Dimension original = new Dimension(indicator.getPreferredSize());

    indicator.getPreferredSize().width++;

    assertThat(indicator.getPreferredSize()).isEqualTo(original);
  }

  @Test
  void mapViewportSizeCannotBeChangedByCallers() {
    MicropolisDrawingArea area = CityPanels.drawingArea(new Micropolis(new Random(1)));
    Dimension original = new Dimension(area.getPreferredScrollableViewportSize());

    area.getPreferredScrollableViewportSize().width++;

    assertThat(area.getPreferredScrollableViewportSize()).isEqualTo(original);
  }
}
