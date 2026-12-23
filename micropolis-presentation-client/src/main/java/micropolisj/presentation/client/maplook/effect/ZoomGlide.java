package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.map.MapView;

/**
 * The size of the tiles on its way to the size the player chose, while the place under the pointer
 * stays under it: the place is kept in tiles, so that the rounding of the pixels of one frame does
 * not add up to the next.
 */
@RequiredArgsConstructor
final class ZoomGlide {
  private final MapView view;
  private ViewGlide size = new ViewGlide(0);

  @Getter(AccessLevel.PACKAGE)
  private boolean active;

  private boolean isStarted;
  private boolean isPending;

  @Getter(AccessLevel.PACKAGE)
  private int target;

  private int aroundX;
  private int aroundY;
  private double anchorX;
  private double anchorY;

  /** Glides to {@code newTarget} around that pixel of the view, from the size shown. */
  void request(int newTarget, int pointerX, int pointerY) {
    target = newTarget;
    aroundX = pointerX;
    aroundY = pointerY;
    reanchor();
    active = true;
    isPending = true;
  }

  /** The player moved the view during the glide: the place under the pointer is another now. */
  void reanchor() {
    double tile = view.getTileSize();
    anchorX = (view.getOriginX() + aroundX) / tile;
    anchorY = (view.getOriginY() + aroundY) / tile;
  }

  /** Shows the size of {@code nowMillis}; the glide begins with the first frame it sees. */
  void step(long nowMillis) {
    if (isPending) {
      if (!isStarted) {
        size = new ViewGlide(view.getTileSize());
        isStarted = true;
      }
      size.glideTo(target, nowMillis);
      isPending = false;
    }
    int shown = Math.max(1, (int) Math.round(size.valueAt(nowMillis)));
    // zoomTo keeps the place under the pointer as far as the pixels allow; the place kept in tiles
    // is exact, so the rounding of one frame does not add up
    view.zoomTo(shown, aroundX, aroundY);
    // keeping the place under the pointer is part of the zoom, not a move of the player
    view.getGameMoves()
        .make(() ->
            view.scrollTo(
                (int) Math.round(anchorX * shown - aroundX),
                (int) Math.round(anchorY * shown - aroundY)));
    if (size.isSettled(nowMillis)) {
      cancel();
    }
  }

  /** Takes the size at once, around the pointer, wherever the view is now. */
  void finish() {
    view.zoomTo(target, aroundX, aroundY);
    cancel();
  }

  void cancel() {
    active = false;
    isStarted = false;
    isPending = false;
  }
}
