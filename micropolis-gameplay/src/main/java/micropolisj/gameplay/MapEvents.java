package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;

/** Tells the listeners of the map what moves and changes on it. */
public final class MapEvents implements MapEventSource {

  private final Collection<MapListener> listeners = new ArrayList<>();
  private final Collection<EarthquakeListener> earthquakeListeners = new ArrayList<>();

  private boolean overlaysDirty;

  /** How often the whole map changed, so that the map notices when others wrote its tiles. */
  @Getter(AccessLevel.PACKAGE)
  private int wholeMapChanges;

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

  /** Reports an event of a frame, such as a moved sprite, to every listener. */
  void report(Consumer<MapListener> event) {
    for (MapListener l : listeners) {
      event.accept(l);
    }
  }

  void tileChanged(int xpos, int ypos) {
    for (MapListener l : listeners) {
      l.tileChanged(xpos, ypos);
    }
  }

  /**
   * Tells the map and the listeners that every tile may have changed. Whoever writes the tiles of
   * the map directly must call this afterwards.
   */
  public void wholeMapChanged() {
    wholeMapChanges++;
    for (MapListener l : listeners) {
      l.wholeMapChanged();
    }
  }
}
