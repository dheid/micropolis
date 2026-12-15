package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import micropolisj.gameplay.City;
import micropolisj.gameplay.ReferenceCity;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.testing.CityMaps;
import micropolisj.testing.GoldenImage;
import org.junit.jupiter.api.Test;

/** A road planned over dirt and across the built road, rail and power line. */
class ToolPreviewRenderingTest {

  private static BufferedImage previewedRoad() {
    City city = ReferenceCity.build().getCity();
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    area.setReducedMotion(true);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), 4, 3);
    stroke.dragTo(4, 10);
    area.setToolPreview(stroke.getPreview());
    area.setSize(area.getPreferredSize());
    int width = ReferenceCity.WIDTH * area.getTileWidth();
    int height = ReferenceCity.HEIGHT * area.getTileWidth();
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, width, height);
    area.paint(graphics);
    graphics.dispose();
    return image;
  }

  @Test
  void drawsPlannedTilesAsGhosts() {
    BufferedImage image = previewedRoad();

    assertThat(new GoldenImage("tool-preview").mismatch(image)).isEmpty();
  }

  @Test
  void framesThePlannedArea() {
    BufferedImage image = previewedRoad();

    assertThat(new int[] {image.getRGB(64, 56), image.getRGB(65, 56)})
        .containsExactly(0xff000000, 0xffffffff);
  }

  @Test
  void drawsNoFrameBetweenPlannedTiles() {
    BufferedImage image = previewedRoad();

    assertThat(image.getRGB(72, 64)).isNotIn(0xff000000, 0xffffffff);
  }
}
