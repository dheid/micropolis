package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Sets;
import java.util.Set;
import lombok.With;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;

/**
 * The choices of the player for a city; all but the disasters are saved with it.
 *
 * @param autoGo the view follows messages that have a location (Auto Goto of the original)
 * @param rules the rules of the modern mode that are switched on
 */
@With
public record CityOptions(
    boolean autoBulldoze,
    boolean autoBudget,
    boolean autoGo,
    Speed simSpeed,
    boolean noDisasters,
    int gameLevel,
    GameMode mode,
    Set<CityRule> rules) {

  /** Whether the rule is on, which counts in the modern mode only. */
  public boolean has(CityRule rule) {
    return mode == GameMode.MODERN && rules.contains(rule);
  }

  public CityOptions {
    checkNotNull(mode);
    rules = Sets.immutableEnumSet(rules);
    checkArgument(GameLevel.isValid(gameLevel), "unknown game level: %s", gameLevel);
  }

  /** The options of a new city. */
  static CityOptions initial() {
    return new CityOptions(
        /* autoBulldoze= */ true,
        /* autoBudget= */ false,
        /* autoGo= */ false,
        Speed.NORMAL,
        /* noDisasters= */ false,
        0,
        GameMode.CLASSIC,
        Set.of());
  }

  /** These options with those of a city file, which is untrusted. */
  CityOptions restoredFrom(CityRecord city) {
    return new CityOptions(
        city.autoBulldoze(),
        city.autoBudget(),
        city.autoGo(),
        city.simSpeed(),
        noDisasters,
        GameLevel.isValid(city.gameLevel()) ? city.gameLevel() : 0,
        city.mode(),
        city.rules());
  }
}
