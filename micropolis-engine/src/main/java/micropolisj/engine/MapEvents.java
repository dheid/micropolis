package micropolisj.engine;

import java.util.ArrayList;
import java.util.Collection;

/** Tells the listeners of the map what moves and changes on it. */
final class MapEvents {

  private final Collection<MapListener> listeners = new ArrayList<>();
  private final Collection<EarthquakeListener> earthquakeListeners = new ArrayList<>();

  private boolean overlaysDirty;

  void add(MapListener listener) {
    listeners.add(listener);
  }

  void remove(MapListener listener) {
    listeners.remove(listener);
  }

  void add(EarthquakeListener listener) {
    earthquakeListeners.add(listener);
  }

  void remove(EarthquakeListener listener) {
    earthquakeListeners.remove(listener);
  }

  void earthquakeStarted() {
    for (EarthquakeListener l : earthquakeListeners) {
      l.earthquakeStarted();
    }
  }

  /** Remembers that overlays have changed, until {@link #reportOverlayChanges}. */
  void overlaysChanged() {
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

  void spriteMoved(Sprite sprite) {
    for (MapListener l : listeners) {
      l.spriteMoved(sprite);
    }
  }

  void tileChanged(int xpos, int ypos) {
    for (MapListener l : listeners) {
      l.tileChanged(xpos, ypos);
    }
  }

  void wholeMapChanged() {
    for (MapListener l : listeners) {
      l.wholeMapChanged();
    }
  }
}
