package micropolisj.presentation.client.tool;

import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;

/**
 * What using a tool causes outside of the map: the sounds, messages and questions of the player.
 */
public interface ToolFeedback {
  void queried(int x, int y);

  /** Whether the player wants to bulldoze a large building, once they have answered. */
  CompletionStage<Boolean> confirmDemolition();

  void built();

  void message(MicropolisMessage message);

  void sound(Sound sound, CityLocation location);
}
