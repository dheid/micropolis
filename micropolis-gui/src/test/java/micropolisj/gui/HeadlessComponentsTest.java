package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JComponent;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.MapState;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.render.ColorParser;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.render.OverlayMapView;
import org.junit.jupiter.api.Test;

/** Renders the Swing components into images; needs no display. */
class HeadlessComponentsTest {

  private static Micropolis city() {
    Micropolis city = new Micropolis(new Random(7));
    city.setFunds(1_000_000);
    MicropolisTool.POWERPLANT.beginStroke(city, 20, 24).apply();
    MicropolisTool.RESIDENTIAL.beginStroke(city, 30, 24).apply();
    for (int i = 0; i < 300; i++) {
      city.animate();
    }
    return city;
  }

  private static BufferedImage paint(JComponent component) {
    Dimension size = component.getPreferredSize();
    if (size.width <= 0 || size.height <= 0) {
      size = new Dimension(200, 200);
    }
    component.setSize(size);
    component.doLayout();
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    component.printAll(g);
    g.dispose();
    return image;
  }

  private static boolean hasContent(BufferedImage image) {
    for (int y = 0; y < image.getHeight(); y += 3) {
      for (int x = 0; x < image.getWidth(); x += 3) {
        if ((image.getRGB(x, y) >>> 24) != 0) {
          return true;
        }
      }
    }
    return false;
  }

  @Test
  void overlayMapViewPaintsEveryMapState() {
    Micropolis city = city();
    OverlayMapView view = new OverlayMapView(city);
    for (MapState state : MapState.values()) {
      view.setMapState(state);
      assertThat(view.getMapState()).isEqualTo(state);
      assertThat(hasContent(paint(view))).as("%s", state).isTrue();
    }
  }

  @Test
  void overlayMapViewReactsToEngineEvents() {
    Micropolis city = city();
    OverlayMapView view = new OverlayMapView(city);
    view.tileChanged(3, 3);
    view.wholeMapChanged();
    view.mapOverlayDataChanged();
    city.getDisasters().monster();
    view.spriteMoved(city.getSprites()[0]);
    assertThat(view.getScrollableTracksViewportWidth()).isFalse();
    assertThat(view.getScrollableTracksViewportHeight()).isFalse();
    assertThat(view.getPreferredScrollableViewportSize()).isNotNull();
    view.setEngine(city());
    assertThat(view.getPreferredSize().width).isPositive();
  }

  @Test
  void drawingAreaPaintsAtAllTileSizes() {
    Micropolis city = city();
    MicropolisDrawingArea area = new MicropolisDrawingArea(city);
    for (int size : new int[] {8, 16, 32}) {
      area.selectTileSize(size);
      assertThat(area.getTileWidth()).isEqualTo(size);
      assertThat(hasContent(paint(area))).isTrue();
    }
    assertThat(area.getCityLocation(40, 40)).isNotNull();
    assertThat(area.getTileBounds(2, 2)).isNotNull();
  }

  @Test
  void drawingAreaHandlesEventsAndShake() {
    Micropolis city = city();
    MicropolisDrawingArea area = new MicropolisDrawingArea(city);
    area.tileChanged(1, 1);
    area.wholeMapChanged();
    area.mapOverlayDataChanged();
    area.shake(3);
    paint(area);
    area.shake(0);
    assertThat(area.getScrollableTracksViewportWidth()).isFalse();
    assertThat(area.getScrollableBlockIncrement(new java.awt.Rectangle(0, 0, 50, 50), 1, 1))
        .isPositive();
    assertThat(area.getScrollableUnitIncrement(new java.awt.Rectangle(0, 0, 50, 50), 1, 1))
        .isPositive();
    area.setEngine(city());
  }

  @Test
  void demandIndicatorPaints() {
    Micropolis city = city();
    DemandIndicator indicator = new DemandIndicator();
    indicator.setEngine(city);
    indicator.demandChanged();
    assertThat(indicator.getMinimumSize()).isEqualTo(indicator.getPreferredSize());
    assertThat(indicator.getMaximumSize()).isEqualTo(indicator.getPreferredSize());
    assertThat(hasContent(paint(indicator))).isTrue();
  }

  @Test
  void evaluationPaneShowsEvaluation() {
    Micropolis city = city();
    EvaluationPane pane = new EvaluationPane(city);
    pane.evaluationChanged();
    pane.setEngine(city());
    assertThat(hasContent(paint(pane))).isTrue();
  }

  @Test
  void graphsPanePaintsEveryGraph() {
    Micropolis city = city();
    GraphsPane pane = new GraphsPane(city);
    pane.censusChanged();
    pane.setEngine(city());
    assertThat(hasContent(paint(pane))).isTrue();
  }

  @Test
  void colorParserParsesColors() {
    assertThat(ColorParser.parseColor("#ff0000")).isEqualTo(Color.RED);
  }
}
