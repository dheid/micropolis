package micropolisj.presentation.client.map;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.UserSettings;

/** Zooms the map while the spot the player looks at stays in place. */
@RequiredArgsConstructor
public final class MapZoom {
  private final MapView view;
  private final UserSettings settings;
  private final ViewMover mover;

  /** Zooms the view at once. */
  public MapZoom(MapView view, UserSettings settings) {
    this(view, settings, view);
  }

  /** Zooms one level in (positive) or out (negative) around the middle of the view. */
  public void step(int direction) {
    step(direction, view.getWidth() / 2, view.getHeight() / 2);
  }

  /** Like {@link #step(int)}, around that pixel of the view; the new zoom is remembered. */
  public void step(int direction, int aroundX, int aroundY) {
    int size = ZoomLevels.next(mover.getTargetTileSize(), direction);
    mover.zoomTo(size, aroundX, aroundY);
    GameOptions options = settings.getOptions();
    settings.setOptions(options.withDifficultyAndZoom(options.difficulty(), size));
    settings.store();
  }

  /** Shows the tiles that many pixels large, around the middle of the view. */
  public void zoomTo(int size) {
    mover.zoomTo(size, view.getWidth() / 2, view.getHeight() / 2);
  }
}
