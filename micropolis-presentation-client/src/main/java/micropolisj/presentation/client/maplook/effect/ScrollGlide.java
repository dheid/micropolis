package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.map.MapView;

/**
 * The place of the view on its way to the place the keys chose. A step during the glide adds to its
 * target, and no target lies beyond the edge of the map, so that the way back is as long as it
 * looks.
 */
@RequiredArgsConstructor
final class ScrollGlide {
  private final MapView view;
  private ViewGlide x = new ViewGlide(0);
  private ViewGlide y = new ViewGlide(0);

  @Getter(AccessLevel.PACKAGE)
  private boolean active;

  private boolean isStarted;
  private boolean isPending;
  private int targetX;
  private int targetY;

  /** Glides by {@code dx}, {@code dy} more than the glide under way, or the view, shows. */
  void request(int dx, int dy) {
    int fromX = active ? targetX : view.getOriginX();
    int fromY = active ? targetY : view.getOriginY();
    targetX = clamp(fromX + dx, view.getColumns() * view.getTileSize(), view.getWidth());
    targetY = clamp(fromY + dy, view.getRows() * view.getTileSize(), view.getHeight());
    active = true;
    isPending = true;
  }

  /** Shows the place of {@code nowMillis}; the glide begins with the first frame it sees. */
  void step(long nowMillis) {
    if (isPending) {
      if (!isStarted) {
        x = new ViewGlide(view.getOriginX());
        y = new ViewGlide(view.getOriginY());
        isStarted = true;
      }
      x.glideTo(targetX, nowMillis);
      y.glideTo(targetY, nowMillis);
      isPending = false;
    }
    view.scrollTo((int) Math.round(x.valueAt(nowMillis)), (int) Math.round(y.valueAt(nowMillis)));
    if (x.isSettled(nowMillis) && y.isSettled(nowMillis)) {
      cancel();
    }
  }

  /** Takes the place at once. */
  void finish() {
    view.scrollTo(targetX, targetY);
    cancel();
  }

  void cancel() {
    active = false;
    isStarted = false;
    isPending = false;
  }

  // the view never shows space beyond the map, whatever the keys ask for
  private static int clamp(int wanted, int mapLength, int viewLength) {
    return Math.clamp(wanted, 0, Math.max(0, mapLength - viewLength));
  }
}
