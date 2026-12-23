package micropolisj.presentation.client.map;

import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** Moves the map to the place of a message, if the player wants that ("auto go to"). */
@RequiredArgsConstructor
public final class AutoFollow {
  private final BooleanSupplier autoGo;
  private final BooleanSupplier drawing;
  private final MapView view;

  /** Puts the place in the middle of the view, unless a stroke is being drawn. */
  public void follow(@Nullable CityLocation location) {
    if (location == null || !autoGo.getAsBoolean() || drawing.getAsBoolean()) {
      return;
    }
    int tile = view.getTileSize();
    view.getGameMoves()
        .make(() ->
            view.scrollTo(
                location.getX() * tile + tile / 2 - view.getWidth() / 2,
                location.getY() * tile + tile / 2 - view.getHeight() / 2));
  }
}
