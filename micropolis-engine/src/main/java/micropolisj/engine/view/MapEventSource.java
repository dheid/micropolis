package micropolisj.engine.view;

import micropolisj.engine.MapListener;

/** Where to hear what moves and changes on a map. */
public interface MapEventSource {

  void subscribe(MapListener listener);

  void unsubscribe(MapListener listener);
}
