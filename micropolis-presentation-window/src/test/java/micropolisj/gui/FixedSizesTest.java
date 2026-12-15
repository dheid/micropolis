package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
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
    MicropolisDrawingArea area = CityMaps.drawingArea(new City(new Random(1)));
    Dimension original = new Dimension(area.getPreferredScrollableViewportSize());

    area.getPreferredScrollableViewportSize().width++;

    assertThat(area.getPreferredScrollableViewportSize()).isEqualTo(original);
  }
}
