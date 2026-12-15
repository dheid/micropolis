package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.Collection;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Tells the listeners of the map what moves and changes on it. */
public final class MapEvents implements MapEventSource {

  private final Collection<MapListener> listeners = new ArrayList<>();
  private final Collection<EarthquakeListener> earthquakeListeners = new ArrayList<>();

  private boolean overlaysDirty;

  @Override
  public void subscribe(MapListener listener) {
    listeners.add(listener);
  }

  @Override
  public void unsubscribe(MapListener listener) {
    listeners.remove(listener);
  }

  public void addEarthquakeListener(EarthquakeListener listener) {
    earthquakeListeners.add(listener);
  }

  public void removeEarthquakeListener(EarthquakeListener listener) {
    earthquakeListeners.remove(listener);
  }

  void earthquakeStarted() {
    for (EarthquakeListener l : earthquakeListeners) {
      l.earthquakeStarted();
    }
  }

  /** Remembers that overlays have changed, until {@link #reportOverlayChanges}. */
  public void overlaysChanged() {
    overlaysDirty = true;
  }

  /** Reports all changes of the overlays at once, because listeners only repaint. */
  void reportOverlayChanges() {
    if (!overlaysDirty) {
      return;
    }
    overlaysDirty = false;
    for (MapListener l : listeners) {
      l.mapOverlayDataChanged();
    }
  }

  void spriteMoved(SpriteView sprite) {
    for (MapListener l : listeners) {
      l.spriteMoved(sprite);
    }
  }

  void tileChanged(int xpos, int ypos) {
    for (MapListener l : listeners) {
      l.tileChanged(xpos, ypos);
    }
  }

  /** Tells the listeners that every tile of the map may have changed. */
  public void wholeMapChanged() {
    for (MapListener l : listeners) {
      l.wholeMapChanged();
    }
  }
}
