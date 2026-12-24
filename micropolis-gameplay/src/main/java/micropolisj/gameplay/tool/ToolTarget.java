package micropolisj.gameplay.tool;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import micropolisj.gameplay.statistics.Landmark;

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

  /**
   * Tells the city that a tool action changed what conducts power, once for the whole action, after
   * its tiles were set.
   */
  default void gridChanged() {
    // a target without a city has no power to switch
  }

  /** The values that say what a tool costs; a target without settings has the defaults. */
  default Tuning getTuning() {
    return Tuning.DEFAULT;
  }

  /** What the city charges for {@code cost}. */
  default int costOf(Tunable cost) {
    return getTuning().get(cost);
  }

  /** Whether the city has reached what earns the landmark; a target without a past has not. */
  default boolean hasEarned(Landmark landmark) {
    return false;
  }

  /** Whether a rule of the modern mode is on; a target without settings has none on. */
  default boolean hasRule(CityRule rule) {
    return false;
  }
}
