package micropolisj.presentation.painter;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.minimap.MiniMapCell;
import micropolisj.presentation.client.minimap.MiniMapScene;
import micropolisj.presentation.client.minimap.MiniMapShade;
import micropolisj.subsystem.render.TileImages;

/** The picture of the small map, drawn from the same scene that the game window draws. */
final class MiniMapPicture {
  private static final int TILE = MiniMapScene.TILE_SIZE;

  private MiniMapPicture() {}

  /** The whole city in the map state, three pixels for each tile. */
  static BufferedImage create(MapSource city, MapState state) {
    TileImages tileImages = TileImages.getInstance(TILE, InterpolationMode.NEAREST_NEIGHBOR);
    int width = city.tiles().getWidth();
    int height = city.tiles().getHeight();
    BufferedImage image =
        new BufferedImage(width * TILE, height * TILE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        MiniMapCell cell = MiniMapScene.cellAt(city, state, x, y);
        if (cell.isColor()) {
          fill(graphics, cell.argb(), x * TILE, y * TILE, TILE);
        } else {
          graphics.drawImage(tileImages.getTileImage(cell.tile()), x * TILE, y * TILE, null);
        }
      }
    }
    for (MiniMapShade shade : MiniMapScene.shades(city, state)) {
      fill(graphics, shade.argb(), shade.x() * TILE, shade.y() * TILE, shade.size() * TILE);
    }
    graphics.dispose();
    return image;
  }

  private static void fill(Graphics2D graphics, int argb, int x, int y, int size) {
    graphics.setColor(new Color(argb, true));
    graphics.fillRect(x, y, size, size);
  }
}
