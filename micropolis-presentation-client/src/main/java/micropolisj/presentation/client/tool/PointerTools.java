package micropolisj.presentation.client.tool;

import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.chalk.ChalkPen;

/**
 * What the mouse asks of the selected tool: what the keyboard asks, and also queries with the other
 * button and straight lines while Ctrl is held.
 */
public interface PointerTools extends CursorTools {

  /** The chalk or the eraser, which the mouse moves more finely than tile by tile. */
  ChalkPen getPen();

  /** Asks what is at this tile, whatever tool is selected. */
  void query(CityLocation at);

  /** Asks again while the query button is dragged, unless the tile is the same. */
  void queryNext(CityLocation at);

  /** Whether the player asks for a straight line. */
  void setStraightLine(boolean straightLine);

  /** Whether the player asks to bulldoze with the selected tool kept, which Shift does. */
  void setBulldozing(boolean bulldozing);
}
