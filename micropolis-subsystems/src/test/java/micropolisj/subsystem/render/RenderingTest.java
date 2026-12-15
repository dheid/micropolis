package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Locale;
import java.util.Set;
import javax.swing.JComponent;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.City;
import micropolisj.gameplay.ReferenceCity;
import micropolisj.testing.CityMaps;
import micropolisj.testing.GoldenImage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Compares what the game draws of the reference city with stored images. */
class RenderingTest {

  private static BufferedImage render(JComponent component, int width, int height) {
    component.setSize(component.getPreferredSize());
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, width, height);
    component.paint(graphics);
    graphics.dispose();
    return image;
  }

  private static MicropolisDrawingArea drawingArea(City city) {
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    // shows the bolt of unpowered zones without blinking
    area.setReducedMotion(true);
    return area;
  }

  private static BufferedImage renderCity(MicropolisDrawingArea area) {
    int tileSize = area.getTileWidth();
    return render(area, ReferenceCity.WIDTH * tileSize, ReferenceCity.HEIGHT * tileSize);
  }

  @Test
  void drawsTiles() {
    BufferedImage image = renderCity(drawingArea(ReferenceCity.build().getCity()));

    assertThat(new GoldenImage("tiles").mismatch(image)).isEmpty();
  }

  @Test
  void drawsSpritesOnTopOfTiles() {
    ReferenceCity reference = ReferenceCity.build();
    reference.addSprites();
    City city = reference.getCity();

    BufferedImage image = renderCity(drawingArea(city));

    assertThat(new GoldenImage("sprites").mismatch(image)).isEmpty();
  }

  @Test
  void drawsZoomedPixelArt() {
    ReferenceCity reference = ReferenceCity.build();
    reference.addSprites();
    City city = reference.getCity();
    MicropolisDrawingArea area = drawingArea(city);
    area.setInterpolationMode(InterpolationMode.NEAREST_NEIGHBOR);
    area.selectTileSize(8);

    BufferedImage image = renderCity(area);

    assertThat(new GoldenImage("zoomed").mismatch(image)).isEmpty();
  }

  @Test
  void drawsTheToolCursor() {
    MicropolisDrawingArea area = drawingArea(ReferenceCity.build().getCity());
    area.setToolCursor(
        new CityRect(5, 10, 3, 3),
        new ToolCursorColors(new Color(0, 255, 0), new Color(0, 255, 0, 96)),
        Set.of());

    BufferedImage image = renderCity(area);

    assertThat(new GoldenImage("tool-cursor").mismatch(image)).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(MapState.class)
  void drawsMiniMapOverlay(MapState state) {
    ReferenceCity reference = ReferenceCity.build();
    if (state == MapState.LANDVALUE_OVERLAY) {
      reference.simulate();
    }
    OverlayMapView view = CityMaps.overlayMapView(reference.getCity());
    // after creating the view, which recalculates the population density
    reference.addOverlayData();
    view.setMapState(state);

    BufferedImage image = render(view, ReferenceCity.WIDTH * 3, ReferenceCity.HEIGHT * 3);

    String name = "overlay-" + state.name().toLowerCase(Locale.ROOT).replace('_', '-');
    assertThat(new GoldenImage(name).mismatch(image)).isEmpty();
  }
}
