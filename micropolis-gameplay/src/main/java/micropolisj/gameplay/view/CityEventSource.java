package micropolisj.gameplay.view;

import micropolisj.gameplay.CityListener;

/** Where to hear what happens in a city. */
public interface CityEventSource {

  void subscribe(CityListener listener);

  void unsubscribe(CityListener listener);
}
