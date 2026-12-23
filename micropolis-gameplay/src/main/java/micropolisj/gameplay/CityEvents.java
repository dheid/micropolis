package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.view.CityEventSource;
import org.jspecify.annotations.Nullable;

/** Tells the {@link CityListener}s what happens in the city. */
public final class CityEvents implements CityEventSource {

  // replaced, not changed, so that a listener may leave while the others are told
  private List<CityListener> listeners = List.of();

  @Override
  public void subscribe(CityListener listener) {
    List<CityListener> more = new ArrayList<>(listeners);
    more.add(listener);
    listeners = List.copyOf(more);
  }

  @Override
  public void unsubscribe(CityListener listener) {
    List<CityListener> fewer = new ArrayList<>(listeners);
    fewer.remove(listener);
    listeners = List.copyOf(fewer);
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

  public void demandChanged() {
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

  /** Tells the listeners that a disaster is about to change the city. */
  public void disasterStarting() {
    for (CityListener l : listeners) {
      l.disasterStarting();
    }
  }

  public void fundsChanged() {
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
