package micropolisj.presentation.painter;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** A section of the map with its sprites, drawn like in the game. */
final class MapPicture {

  private static final Color MARK = Color.MAGENTA;
  private static final int MARK_WIDTH = 2;

  private MapPicture() {}

  static BufferedImage paint(MapSource map, PictureRequest request) {
    TileArea area = request.area();
    int tile = request.tileSize();
    MicropolisDrawingArea view = new MicropolisDrawingArea(map);
    // the bolt of zones without power is shown instead of blinking
    view.setReducedMotion(true);
    view.selectTileSize(tile);
    view.setSize(view.getPreferredSize());
    BufferedImage image =
        new BufferedImage(area.width() * tile, area.height() * tile, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.translate(-area.x() * tile, -area.y() * tile);
    graphics.setClip(area.x() * tile, area.y() * tile, image.getWidth(), image.getHeight());
    view.print(graphics);
    view.dispose();
    Tile mark = request.mark();
    if (mark != null) {
      graphics.setColor(MARK);
      graphics.setStroke(new BasicStroke(MARK_WIDTH));
      graphics.drawRect(mark.x() * tile + 1, mark.y() * tile + 1, tile - 1, tile - 1);
    }
    graphics.dispose();
    return image;
  }
}
