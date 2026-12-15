package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import micropolisj.gameplay.City;
import micropolisj.gameplay.ReferenceCity;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

/** Planned tiles that do not come from a tool. */
class PlannedTilesViewRenderingTest {

  @Test
  void drawsTheFramedGhostOfAnyPlan() {
    City city = ReferenceCity.build().getCity();
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    area.setReducedMotion(true);
    area.setToolPreview(new SinglePlannedRoad(2, 2));
    area.setSize(area.getPreferredSize());
    int tileWidth = area.getTileWidth();
    BufferedImage image =
        new BufferedImage(4 * tileWidth, 4 * tileWidth, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, image.getWidth(), image.getHeight());

    area.paint(graphics);
    graphics.dispose();

    int left = 2 * tileWidth;
    int middle = 2 * tileWidth + tileWidth / 2;
    assertThat(new int[] {image.getRGB(left, middle), image.getRGB(left + 1, middle)})
        .containsExactly(0xff000000, 0xffffffff);
  }
}
