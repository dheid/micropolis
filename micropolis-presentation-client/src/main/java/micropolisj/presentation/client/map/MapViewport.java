package micropolisj.presentation.client.map;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.minimap.MiniMapViewport;
import micropolisj.presentation.client.minimap.ViewFrame;

/** The large map as the small map frames, moves and pans it. */
@RequiredArgsConstructor
public final class MapViewport implements MiniMapViewport {
  /** A step of the arrow keys, in tiles. */
  private static final int TILES_PER_STEP = 3;

  private final MapView view;
  private final ViewMover mover;

  /** Moves the view at once. */
  public MapViewport(MapView view) {
    this(view, view);
  }

  @Override
  public ViewFrame frame() {
    double tile = view.getTileSize();
    return new ViewFrame(
        view.getOriginX() / tile,
        view.getOriginY() / tile,
        view.getWidth() / tile,
        view.getHeight() / tile);
  }

  @Override
  public void centerOn(double tileX, double tileY) {
    int tile = view.getTileSize();
    view.scrollTo(
        (int) (tileX * tile) - view.getWidth() / 2, (int) (tileY * tile) - view.getHeight() / 2);
  }

  @Override
  public void showPlace(double tileX, double tileY) {
    view.getGameMoves().make(() -> centerOn(tileX, tileY));
  }

  // moves at once, so there is no animation that "reduce motion" would have to stop
  @Override
  public void pan(int directionX, int directionY, boolean wholeScreen) {
    int step = TILES_PER_STEP * view.getTileSize();
    mover.scrollBy(
        directionX * (wholeScreen ? view.getWidth() : step),
        directionY * (wholeScreen ? view.getHeight() : step));
  }

  @Override
  public Runnable subscribe(Runnable changed) {
    return view.subscribe(changed);
  }
}
