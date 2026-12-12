package micropolisj.playtest;

import micropolisj.engine.Micropolis;
import micropolisj.engine.map.TileConstants;

/** The map as text, one character per tile. */
final class MapView {
  private static final int FIRST_TREE = TileConstants.WOODS_LOW;
  private static final int FIRST_RUBBLE = TileConstants.RUBBLE;
  private static final int LAST_WIRE = TileConstants.LASTPOWER;
  private static final int LAST_RAIL = TileConstants.LASTRAIL;
  private static final int FIRST_RESIDENTIAL = 240;

  private MapView() {}

  static String render(Micropolis city, int left, int top, int width, int height) {
    StringBuilder view = new StringBuilder("map ");
    view.append(left).append(' ').append(top).append(' ').append(width).append(' ').append(height);
    for (int y = top; y < top + height; y++) {
      view.append('\n');
      for (int x = left; x < left + width; x++) {
        view.append(symbol(city.getTile(x, y)));
      }
    }
    return view.toString();
  }

  private static char symbol(int tile) {
    if (tile == TileConstants.DIRT) {
      return '.';
    }
    if (tile < FIRST_TREE) {
      return '~';
    }
    if (tile < FIRST_RUBBLE) {
      return 't';
    }
    if (tile < TileConstants.FLOOD) {
      return 'r';
    }
    if (tile < TileConstants.RADTILE) {
      return 'f';
    }
    if (tile < TileConstants.FIRE) {
      return '!';
    }
    if (tile < TileConstants.ROADBASE) {
      return '*';
    }
    return builtSymbol(tile);
  }

  private static char builtSymbol(int tile) {
    if (tile < TileConstants.POWERBASE) {
      return '=';
    }
    if (tile <= LAST_WIRE) {
      return '-';
    }
    if (tile <= LAST_RAIL) {
      return '+';
    }
    if (tile < FIRST_RESIDENTIAL) {
      return 'B';
    }
    if (tile < TileConstants.COMBASE) {
      return 'R';
    }
    if (tile < TileConstants.INDBASE) {
      return 'C';
    }
    return tile < TileConstants.PORTBASE ? 'I' : 'B';
  }
}
