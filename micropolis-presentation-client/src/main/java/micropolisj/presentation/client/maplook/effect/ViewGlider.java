package micropolisj.presentation.client.maplook.effect;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.map.ViewMover;

/**
 * Moves the view of the large map by glides in the modern mode: a zoom step glides to the new size
 * around the pointer, and a step of the keys glides to the new place, each with an ease-out curve
 * over {@link ViewGlide#GLIDE_MILLIS}. The view itself is what is shown at every frame, so a click
 * during a glide hits the tile under the pointer at that moment, and a drag that moves the view
 * ends the glide and follows the pointer without lag. Off, every call takes effect at once, as in
 * the classic mode.
 */
public final class ViewGlider implements ViewMover {
  private final MapView view;
  private final ZoomGlide zoom;
  private final ScrollGlide scroll;
  private final List<Runnable> listeners = new ArrayList<>();
  private boolean isGliding;

  /** How many glides were asked for, so that a view can tell that frames are needed again. */
  @Getter private int requests;

  private int shownSize;
  private int shownX;
  private int shownY;

  public ViewGlider(MapView view) {
    this.view = view;
    zoom = new ZoomGlide(view);
    scroll = new ScrollGlide(view);
  }

  /** Lets the view glide, or has it jump; switching off takes a glide under way to its end. */
  public void setGliding(boolean gliding) {
    if (!gliding && isMoving()) {
      jumpToTargets();
    }
    isGliding = gliding;
  }

  /** Whether a glide is under way, so that frames are needed. */
  public boolean isMoving() {
    return zoom.isActive() || scroll.isActive();
  }

  /** Moves the view along its glides to the state at {@code nowMillis}. */
  public void frame(long nowMillis) {
    if (!isMoving()) {
      return;
    }
    if (isMovedByOthers()) {
      yieldToPlayer();
      return;
    }
    if (zoom.isActive()) {
      zoom.step(nowMillis);
    }
    if (scroll.isActive()) {
      scroll.step(nowMillis);
    }
    remember();
  }

  @Override
  public void zoomTo(int size, int aroundX, int aroundY) {
    if (!isGliding) {
      view.zoomTo(size, aroundX, aroundY);
      return;
    }
    endGlidesOfOthers();
    if (scroll.isActive()) {
      scroll.finish();
    }
    zoom.request(size, aroundX, aroundY);
    remember();
    announce();
  }

  @Override
  public void scrollBy(int dx, int dy) {
    if (!isGliding) {
      view.scrollBy(dx, dy);
      return;
    }
    endGlidesOfOthers();
    if (zoom.isActive()) {
      view.scrollBy(dx, dy);
      zoom.reanchor();
    } else {
      scroll.request(dx, dy);
    }
    remember();
    announce();
  }

  @Override
  public int getTargetTileSize() {
    return zoom.isActive() ? zoom.getTarget() : view.getTileSize();
  }

  /** Calls the listener when a glide begins, so that frames are drawn; the result stops it. */
  public Runnable subscribe(Runnable began) {
    listeners.add(began);
    return () -> listeners.remove(began);
  }

  private void announce() {
    requests++;
    listeners.forEach(Runnable::run);
  }

  private boolean isMovedByOthers() {
    return view.getTileSize() != shownSize
        || view.getOriginX() != shownX
        || view.getOriginY() != shownY;
  }

  // a player who drags or scrolls the view during a glide takes it over: the glide ends where the
  // player is, except for the size, which the player chose
  private void endGlidesOfOthers() {
    if (isMoving() && isMovedByOthers()) {
      yieldToPlayer();
    }
  }

  private void yieldToPlayer() {
    if (zoom.isActive()) {
      zoom.finish();
    }
    scroll.cancel();
    remember();
  }

  private void jumpToTargets() {
    if (zoom.isActive()) {
      zoom.finish();
    }
    if (scroll.isActive()) {
      scroll.finish();
    }
    remember();
  }

  private void remember() {
    shownSize = view.getTileSize();
    shownX = view.getOriginX();
    shownY = view.getOriginY();
  }
}
