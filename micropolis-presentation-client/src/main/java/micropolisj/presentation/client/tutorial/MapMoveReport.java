package micropolisj.presentation.client.tutorial;

import micropolisj.presentation.client.map.MapView;

/**
 * Listens to the view of the map and reports what the player did with it: a zoom, or else a move. A
 * window of another size, the map of another city and the moves of the game are neither.
 */
final class MapMoveReport implements Runnable {
  private final Tutorial tutorial;
  private final MapView view;
  private ViewedArea last;

  MapMoveReport(Tutorial tutorial, MapView view) {
    this.tutorial = tutorial;
    this.view = view;
    last = ViewedArea.from(view);
  }

  @Override
  public void run() {
    ViewedArea now = ViewedArea.from(view);
    if (!view.getGameMoves().isMaking()) {
      if (now.tileSize() == last.tileSize()) {
        reportMove(now);
      } else {
        tutorial.playerDid(PlayerAction.ZOOMED_MAP);
      }
    }
    last = now;
  }

  private void reportMove(ViewedArea now) {
    if (now.isMovedFrom(last)) {
      tutorial.playerDid(PlayerAction.MOVED_MAP);
    }
  }
}
