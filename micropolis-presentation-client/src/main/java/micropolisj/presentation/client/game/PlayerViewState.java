package micropolisj.presentation.client.game;

import static com.google.common.base.Preconditions.checkArgument;

import lombok.Getter;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/** Keeps the {@link PlayerView} for the front end, which reports changes and reads it back. */
public final class PlayerViewState {
  private static final int DEFAULT_TILE_SIZE = 16;

  /** The current view, for storing it. */
  @Getter private PlayerView view = new PlayerView(null, 0, 0, DEFAULT_TILE_SIZE);

  /** Takes up {@code tool}, or puts the tool down. */
  public void selectTool(@Nullable MicropolisTool tool) {
    view = new PlayerView(tool, view.centerX(), view.centerY(), view.tileSize());
  }

  /** Remembers the visible area: the middle tile and the tile size in pixels. */
  public void showArea(int centerX, int centerY, int tileSize) {
    checkArgument(centerX >= 0 && centerY >= 0, "Negative center %s,%s", centerX, centerY);
    view = new PlayerView(view.tool(), centerX, centerY, ZoomLevels.nearest(tileSize));
  }

  /** Takes over a stored view. */
  public void restore(PlayerView stored) {
    view = stored;
    showArea(stored.centerX(), stored.centerY(), stored.tileSize());
  }
}
