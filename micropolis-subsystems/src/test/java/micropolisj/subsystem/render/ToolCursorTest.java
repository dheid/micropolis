package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import org.junit.jupiter.api.Test;

class ToolCursorTest {
  private static final int TILE = 16;
  private static final int WHITE = 0xffffffff;
  private static final ToolCursorColors COLORS =
      new ToolCursorColors(new Color(0, 255, 0), new Color(0, 255, 0, 96));

  @Test
  void crossesTheTilesOnWhichTheToolCannotBuild() {
    ToolCursor cursor =
        new ToolCursor(new CityRect(1, 1, 2, 2), COLORS, Set.of(new CityLocation(1, 1)));

    assertThat(paint(cursor).getRGB(TILE + TILE / 2 - 1, TILE + TILE / 2 - 1)).isEqualTo(WHITE);
  }

  @Test
  void leavesTheMiddleOfAFreeTileToTheFill() {
    ToolCursor cursor = new ToolCursor(new CityRect(1, 1, 2, 2), COLORS, Set.of());

    assertThat(paint(cursor).getRGB(TILE + TILE / 2 - 1, TILE + TILE / 2 - 1)).isNotEqualTo(WHITE);
  }

  private static BufferedImage paint(ToolCursor cursor) {
    BufferedImage image = new BufferedImage(5 * TILE, 5 * TILE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    cursor.paint(graphics, TILE, TILE);
    graphics.dispose();
    return image;
  }
}
