package micropolisj.engine.view;

import micropolisj.engine.CityListener;

/** Where to hear what happens in a city. */
public interface CityEventSource {

  void subscribe(CityListener listener);

  void unsubscribe(CityListener listener);
}
