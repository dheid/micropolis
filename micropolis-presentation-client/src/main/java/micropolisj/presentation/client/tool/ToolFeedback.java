package micropolisj.presentation.client.tool;

import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;

/**
 * What using a tool causes outside of the map: the sounds, messages and questions of the player.
 */
public interface ToolFeedback {
  void queried(int x, int y);

  /** Whether the player wants to bulldoze a large building, once they have answered. */
  CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning);

  void built();

  void message(MicropolisMessage message);

  void sound(Sound sound, CityLocation location);

  /** A stroke of this tool that began at {@code location} has been built. */
  void builtWith(MicropolisTool tool, CityLocation location);

  /** The stroke being drawn has taken in more tiles; the pointer is at {@code at}. */
  void strokeGrew(CityLocation at);

  /**
   * A tool was used successfully on these tiles, so that the map can answer the click; never called
   * for a tool that failed, a stroke taken back or applied again.
   */
  default void applied(MicropolisTool tool, CityRect area) {
    // most front ends have nothing to show for it
  }

  /**
   * The player took an action of their own with a tool: chose another one or began to use one on
   * the map (a query excepted, which answers itself), so that what a query left open can close.
   */
  default void playerActed() {
    // most front ends have nothing to close
  }
}
