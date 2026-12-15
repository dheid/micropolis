package micropolisj.presentation.window;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;

/** What using a tool causes outside of the map. */
interface ToolFeedback {
  void queried(int x, int y);

  /** Whether the player wants to bulldoze a large building. */
  boolean confirmDemolition();

  void built();

  void message(MicropolisMessage message);

  void sound(Sound sound, CityLocation location);
}
