package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.util.Random;
import javax.swing.JViewport;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityLocation;
import micropolisj.testing.CityPanels;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class AutoGotoTest {
  private final Micropolis city = new Micropolis(new Random(1));
  private final MicropolisDrawingArea map = CityPanels.drawingArea(city);
  private final JViewport viewport = new JViewport();
  private boolean drawing;
  private final AutoGoto autoGoto = new AutoGoto(city::getSettings, () -> drawing, map, viewport);

  AutoGotoTest() {
    viewport.setView(map);
    viewport.setSize(160, 160);
    viewport.doLayout();
  }

  private Point follow(@Nullable CityLocation location) {
    autoGoto.follow(location);
    return viewport.getViewPosition();
  }

  private void switchOn() {
    city.getSettings().toggleAutoGo();
  }

  @Test
  void centersOnTheLocationOfAMessage() {
    switchOn();

    assertThat(follow(new CityLocation(60, 50))).isEqualTo(new Point(888, 728));
  }

  @Test
  void stopsAtTheEdgeOfTheMap() {
    switchOn();

    assertThat(follow(new CityLocation(0, 99)))
        .isEqualTo(new Point(0, map.getPreferredSize().height - 160));
  }

  @Test
  void staysWhenSwitchedOff() {
    assertThat(follow(new CityLocation(60, 50))).isEqualTo(new Point(0, 0));
  }

  @Test
  void staysForAMessageWithoutALocation() {
    switchOn();

    assertThat(follow(null)).isEqualTo(new Point(0, 0));
  }

  @Test
  void staysWhileThePlayerDrawsAStroke() {
    switchOn();
    drawing = true;

    assertThat(follow(new CityLocation(60, 50))).isEqualTo(new Point(0, 0));
  }
}
