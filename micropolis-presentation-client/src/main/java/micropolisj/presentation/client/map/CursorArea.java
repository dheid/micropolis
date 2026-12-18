package micropolisj.presentation.client.map;

import micropolisj.foundation.map.CityRect;

/** The tiles a tool cursor covers, which unlike a {@link CityRect} cannot change. */
public record CursorArea(int x, int y, int width, int height) {

  /** The tiles that {@code area} covers now. */
  public static CursorArea covering(CityRect area) {
    return new CursorArea(area.getX(), area.getY(), area.getWidth(), area.getHeight());
  }
}
