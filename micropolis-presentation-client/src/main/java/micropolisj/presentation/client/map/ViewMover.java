package micropolisj.presentation.client.map;

/**
 * What the player does to the view with the zoom steps and the keys: the view takes it at once or,
 * in the modern mode, glides to it.
 */
public interface ViewMover {
  /** Gives the tiles another size, so that the place at that pixel of the view stays there. */
  void zoomTo(int size, int aroundX, int aroundY);

  /** Moves the view by that many pixels. */
  void scrollBy(int dx, int dy);

  /** The size of the tiles when a glide that is under way has ended. */
  int getTargetTileSize();
}
