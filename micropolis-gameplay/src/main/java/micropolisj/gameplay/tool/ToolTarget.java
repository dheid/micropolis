package micropolisj.gameplay.tool;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.event.Sound;

/** What a tool may do to a city: change tiles, pay for it and report it. */
public interface ToolTarget extends TileView {

  /** Note: this method clears the PWRBIT of the given location. */
  void setTile(int xpos, int ypos, char newTile);

  int getTotalFunds();

  void spend(int amount);

  void citySound(Sound sound, CityLocation location);

  /** Whether the player lets tools clear what is in the way. */
  boolean isAutoBulldoze();

  RandomGenerator getRandom();
}
