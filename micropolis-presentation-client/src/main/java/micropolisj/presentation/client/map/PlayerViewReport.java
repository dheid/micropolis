package micropolisj.presentation.client.map;

import micropolisj.presentation.client.game.PlayerViewState;

/** Reports the visible part of the map and its zoom level as the player moves. */
public final class PlayerViewReport {
  private PlayerViewReport() {}

  /** Reports to {@code state} after every scroll and every change of the zoom level. */
  public static void start(MapView view, PlayerViewState state) {
    view.subscribe(() -> {
      int tile = view.getTileSize();
      state.showArea(
          Math.max(0, (view.getOriginX() + view.getWidth() / 2) / tile),
          Math.max(0, (view.getOriginY() + view.getHeight() / 2) / tile),
          tile);
    });
  }
}
