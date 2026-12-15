package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.Set;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class ToolCursorVisibilityTest {

  private static BufferedImage picture(MicropolisDrawingArea area) {
    Dimension size = area.getPreferredSize();
    area.setSize(size);
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    area.paint(g);
    g.dispose();
    return image;
  }

  /** The keys mark their tile even where no tool says how the cursor should look. */
  @Test
  void theCursorIsVisibleWithoutATool() {
    City city = new City(new Random(11));
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    ToolController tools =
        new ToolController(
            new DrawingAreaToolView(area),
            city::getToolTarget,
            new ToolOutcome(city::getToolTarget, city::getCityMap, new SilentEffects()));

    tools.showAt(10, 10);

    // the frame of a tool that names no color of its own, three pixels before the tile
    assertThat(picture(area).getRGB(10 * 16 - 3, 10 * 16 - 3)).isEqualTo(0xffbf7900);
  }

  @Test
  void theCursorDisappearsOnceItIsHidden() {
    City city = new City(new Random(11));
    MicropolisDrawingArea area = CityMaps.drawingArea(city);
    DrawingAreaToolView view = new DrawingAreaToolView(area);
    int before = picture(area).getRGB(10 * 16 - 3, 10 * 16 - 3);
    view.showCursor(new CityRect(10, 10, 1, 1), null, Set.of());
    view.hideCursor();

    assertThat(picture(area).getRGB(10 * 16 - 3, 10 * 16 - 3)).isEqualTo(before);
  }
}
