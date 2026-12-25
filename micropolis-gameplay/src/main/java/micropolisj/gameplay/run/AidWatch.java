package micropolisj.gameplay.run;

import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tuning;

/** Is told what the player does that may make the points of a run easier to get. */
public interface AidWatch {

  /** The key word of the original paid out money. */
  void fundsKeywordUsed();

  /** The player changed the difficulty, the mode, a rule or a balancing value. */
  void choicesChanged(int level, GameMode mode, Set<CityRule> rules, Tuning tuning);
}
