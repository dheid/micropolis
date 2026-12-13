package micropolisj.engine;

import java.util.ArrayList;
import java.util.Collection;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** Tells the {@link CityListener}s what happens in the city. */
final class CityEvents {

  private final Collection<CityListener> listeners = new ArrayList<>();

  void add(CityListener listener) {
    listeners.add(listener);
  }

  void remove(CityListener listener) {
    listeners.remove(listener);
  }

  void censusChanged() {
    for (CityListener l : listeners) {
      l.censusChanged();
    }
  }

  void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    for (CityListener l : listeners) {
      l.cityMessage(message, loc);
    }
  }

  void citySound(Sound sound, CityLocation loc) {
    for (CityListener l : listeners) {
      l.citySound(sound, loc);
    }
  }

  void demandChanged() {
    for (CityListener l : listeners) {
      l.demandChanged();
    }
  }

  void evaluationChanged() {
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
