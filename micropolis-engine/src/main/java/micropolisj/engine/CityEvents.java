package micropolisj.engine;

import java.util.ArrayList;
import java.util.Collection;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** Tells the {@link CityListener}s what happens in the city. */
public final class CityEvents {

  private final Collection<CityListener> listeners = new ArrayList<>();

  public void addListener(CityListener listener) {
    listeners.add(listener);
  }

  public void removeListener(CityListener listener) {
    listeners.remove(listener);
  }

  void censusChanged() {
    for (CityListener l : listeners) {
      l.censusChanged();
    }
  }

  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    for (CityListener l : listeners) {
      l.cityMessage(message, loc);
    }
  }

  /** Tells the listeners that a sound was caused at the given place. */
  public void citySound(Sound sound, CityLocation loc) {
    for (CityListener l : listeners) {
      l.citySound(sound, loc);
    }
  }

  void demandChanged() {
    for (CityListener l : listeners) {
      l.demandChanged();
    }
  }

  /** Tells the listeners that the evaluation of the city has changed. */
  public void evaluationChanged() {
    for (CityListener l : listeners) {
      l.evaluationChanged();
    }
  }

  void fundsChanged() {
    for (CityListener l : listeners) {
      l.fundsChanged();
    }
  }

  void optionsChanged() {
    for (CityListener l : listeners) {
      l.optionsChanged();
    }
  }
}
