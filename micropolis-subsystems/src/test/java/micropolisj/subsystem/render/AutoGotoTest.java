package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.util.Random;
import javax.swing.JViewport;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class AutoGotoTest {
  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final JViewport viewport = new JViewport();
  private boolean autoGo;
  private boolean drawing;
  private final AutoGoto autoGoto = new AutoGoto(() -> autoGo, () -> drawing, map, viewport);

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
    autoGo = true;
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
