package micropolisj.presentation.playtest;

import java.util.List;
import java.util.Locale;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.command.ScreenshotCommand;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Turns a screenshot command into what the painter is asked for. */
final class PictureFraming {

  /** The pixels per tile of the original graphics. */
  private static final int NATIVE_TILE = 16;

  private static final int SMALLEST_TILE = 2;

  /** The longer edge of a map picture without zoom stays within this, to save tokens. */
  private static final int SMALL_PIXELS = 640;

  /** The edge of the map section around the tile of a finding. */
  private static final int TILES_AROUND_FINDING = 20;

  static PictureRequest request(
      TileView city,
      ScreenshotCommand command,
      @Nullable Finding finding,
      List<MicropolisMessage> messages)
      throws CommandException {
    PictureView view = command.view() == null ? PictureView.MAP : command.view();
    Tile mark = mark(command, finding);
    if (view == PictureView.ZONE && mark == null) {
      throw new CommandException("ZONE needs x and y");
    }
    TileArea area = area(city, view, command, mark);
    Integer zoom = command.zoom();
    int tileSize =
        zoom == null ? smallTileSize(area) : Range.require(zoom, SMALLEST_TILE, NATIVE_TILE);
    MapState overlay = command.overlay() == null ? MapState.ALL : command.overlay();
    Locale locale = command.locale() == null ? Locale.US : command.locale();
    return new PictureRequest(view, area, tileSize, overlay, mark, messages, locale);
  }

  private static @Nullable Tile mark(ScreenshotCommand command, @Nullable Finding finding) {
    // x and y of a map section are its corner, not a tile to frame
    if (finding == null && command.width() != null) {
      return null;
    }
    Integer x = finding == null ? command.x() : finding.x();
    Integer y = finding == null ? command.y() : finding.y();
    return x == null || y == null ? null : new Tile(x, y);
  }

  private static TileArea area(
      TileView city, PictureView view, ScreenshotCommand command, @Nullable Tile mark)
      throws CommandException {
    TileArea whole = new TileArea(0, 0, city.getWidth(), city.getHeight());
    if (view != PictureView.MAP) {
      if (mark != null) {
        Range.require(mark.x(), 0, city.getWidth() - 1);
        Range.require(mark.y(), 0, city.getHeight() - 1);
      }
      return whole;
    }
    if (command.x() == null
        && command.y() == null
        && command.width() == null
        && command.height() == null) {
      return mark == null ? whole : around(whole, mark);
    }
    return section(city, command);
  }

  private static TileArea section(TileView city, ScreenshotCommand command)
      throws CommandException {
    Integer x = command.x();
    Integer y = command.y();
    Integer width = command.width();
    Integer height = command.height();
    if (x == null || y == null || width == null || height == null) {
      throw new CommandException("x, y, width and height go together");
    }
    int left = Range.require(x, 0, city.getWidth() - 1);
    int top = Range.require(y, 0, city.getHeight() - 1);
    return new TileArea(
        left,
        top,
        Range.require(width, 1, city.getWidth() - left),
        Range.require(height, 1, city.getHeight() - top));
  }

  private static TileArea around(TileArea map, Tile tile) {
    int half = TILES_AROUND_FINDING / 2;
    int left = Math.clamp(tile.x() - half, 0, map.width() - TILES_AROUND_FINDING);
    int top = Math.clamp(tile.y() - half, 0, map.height() - TILES_AROUND_FINDING);
    return new TileArea(left, top, TILES_AROUND_FINDING, TILES_AROUND_FINDING);
  }

  private static int smallTileSize(TileArea area) {
    int longer = Math.max(area.width(), area.height());
    return Math.clamp(SMALL_PIXELS / longer, SMALLEST_TILE, NATIVE_TILE);
  }

  private PictureFraming() {}
}
