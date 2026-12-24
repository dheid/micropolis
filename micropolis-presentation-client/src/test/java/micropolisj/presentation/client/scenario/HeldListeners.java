package micropolisj.presentation.client.scenario;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.view.CityEventSource;

/** A city's events that a test fires by hand. */
final class HeldListeners implements CityEventSource {
  private final List<CityListener> listeners = new ArrayList<>();

  @Override
  public void subscribe(CityListener listener) {
    listeners.add(listener);
  }

  @Override
  public void unsubscribe(CityListener listener) {
    listeners.remove(listener);
  }

  List<CityListener> all() {
    return List.copyOf(listeners);
  }
}
