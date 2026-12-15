package micropolisj.presentation.window;

import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.foundation.map.CityLocation;

/** What using a tool causes outside of the map. */
interface ToolFeedback {
  void queried(int x, int y);

  /** Whether the player wants to bulldoze a large building. */
  boolean confirmDemolition();

  void built();

  void message(MicropolisMessage message);

  void sound(Sound sound, CityLocation location);
}
