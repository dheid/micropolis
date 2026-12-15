package micropolisj.subsystem.render;

import static micropolisj.testing.HeadlessRendering.city;
import static micropolisj.testing.HeadlessRendering.paintsContent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.swing.SwingConstants;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import micropolisj.testing.MapReplacement;
import org.junit.jupiter.api.Test;

/** Renders the map views into images; needs no display. */
class HeadlessMapViewsTest {

  @Test
  void overlayMapViewPaintsEveryMapState() {
    OverlayMapView view = CityMaps.overlayMapView(city());

    assertThat(
            Arrays.stream(MapState.values())
                .filter(state -> {
                  view.setMapState(state);
                  return view.getMapState() != state || !paintsContent(view);
                }))
        .isEmpty();
  }

  @Test
  void overlayMapViewReactsToEngineEvents() {
    City city = city();
    OverlayMapView view = CityMaps.overlayMapView(city);
    city.getDisasters().monster();

    assertThatCode(
            () -> {
              view.tileChanged(3, 3);
              view.wholeMapChanged();
              view.mapOverlayDataChanged();
              view.spriteMoved(city.getMapSource().sprites().get()[0]);
              MapReplacement.show(view, city());
            })
        .doesNotThrowAnyException();
  }

  @Test
  void overlayMapViewKeepsItsOwnSizeInAScrollPane() {
    OverlayMapView view = CityMaps.overlayMapView(city());

    assertThat(view)
        .extracting(
            OverlayMapView::getScrollableTracksViewportWidth,
            OverlayMapView::getScrollableTracksViewportHeight)
        .containsOnly(false);
  }

  @Test
  void drawingAreaPaintsAtAllTileSizes() {
    MicropolisDrawingArea area = CityMaps.drawingArea(city());

    assertThat(
            IntStream.of(8, 16, 32)
                .filter(size -> {
                  area.selectTileSize(size);
                  return area.getTileWidth() != size || !paintsContent(area);
                })
                .boxed())
        .isEmpty();
  }

  @Test
  void drawingAreaHandlesEventsAndShake() {
    MicropolisDrawingArea area = CityMaps.drawingArea(city());

    assertThatCode(
            () -> {
              area.tileChanged(1, 1);
              area.wholeMapChanged();
              area.mapOverlayDataChanged();
              area.shake(3);
              paintsContent(area);
              area.shake(0);
              MapReplacement.show(area, city());
            })
        .doesNotThrowAnyException();
  }

  @Test
  void drawingAreaScrollsByMoreThanNothing() {
    MicropolisDrawingArea area = CityMaps.drawingArea(city());
    Rectangle visible = new Rectangle(0, 0, 50, 50);

    assertThat(
            IntStream.of(
                area.getScrollableBlockIncrement(visible, SwingConstants.VERTICAL, 1),
                area.getScrollableUnitIncrement(visible, SwingConstants.VERTICAL, 1)))
        .allMatch(increment -> increment > 0);
  }
}
