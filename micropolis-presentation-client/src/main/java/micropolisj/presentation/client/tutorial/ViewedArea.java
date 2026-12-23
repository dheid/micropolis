package micropolisj.presentation.client.tutorial;

import micropolisj.presentation.client.map.MapView;

/** What the view of the map showed: the size of the map and of the view and the part shown. */
record ViewedArea(
    int columns, int rows, int width, int height, int tileSize, int originX, int originY) {

  static ViewedArea from(MapView view) {
    return new ViewedArea(
        view.getColumns(),
        view.getRows(),
        view.getWidth(),
        view.getHeight(),
        view.getTileSize(),
        view.getOriginX(),
        view.getOriginY());
  }

  /** Whether the same view of the same map shows another part than before. */
  boolean isMovedFrom(ViewedArea before) {
    boolean sameView =
        columns == before.columns
            && rows == before.rows
            && width == before.width
            && height == before.height;
    return sameView && (originX != before.originX || originY != before.originY);
  }
}
