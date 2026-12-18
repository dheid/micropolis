package micropolisj.presentation.client.minimap;

/** The room the small map takes at an interface size of 100 %, in device independent pixels. */
public final class MiniMapLayout {
  /** The width of the map; wide enough for the statistics beside it. */
  public static final int WIDTH = 260;

  /** The menus, the name of the map and the legend above the map. */
  public static final int HEADER_HEIGHT = 84;

  private MiniMapLayout() {}

  /** The height of the small map and its header for a city of the given proportions. */
  public static int heightFor(int tilesWide, int tilesHigh) {
    return HEADER_HEIGHT + WIDTH * tilesHigh / tilesWide;
  }
}
