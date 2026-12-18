package micropolisj.presentation.client.map;

/** Views of a map that tests have sized by hand. */
final class MapViews {
  private MapViews() {}

  /** A view of a map of {@code columns} by {@code rows} tiles, {@code width} by {@code height}. */
  static MapView sized(int columns, int rows, int tileSize, int width, int height) {
    MapView view = new MapView(columns, rows, tileSize);
    view.resize(width, height);
    return view;
  }
}
