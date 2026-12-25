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
import micropolisj.gameplay.setting.Tuning;

/**
 * The choices of the player for a city; all but the disasters and the tuning are saved with it.
 *
 * @param autoGo the view follows messages that have a location (Auto Goto of the original)
 * @param rules the rules of the modern mode that are switched on
 * @param tuning the balancing values chosen for the city; ask {@link #tuningInForce()} for those
 *     that count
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
    Set<CityRule> rules,
    Tuning tuning) {

  /** Whether the rule is on, which counts in the modern mode only. */
  public boolean has(CityRule rule) {
    return mode == GameMode.MODERN && rules.contains(rule);
  }

  /** The balancing values the city plays with: the classic mode never changes one. */
  public Tuning tuningInForce() {
    return mode == GameMode.MODERN ? tuning : Tuning.DEFAULT;
  }

  public CityOptions {
    checkNotNull(mode);
    checkNotNull(tuning);
    rules = Sets.immutableEnumSet(rules);
    checkArgument(GameLevel.isValid(gameLevel), "unknown game level: %s", gameLevel);
  }

  /** The options of a new city. */
  public static CityOptions initial() {
    return new CityOptions(
        /* autoBulldoze= */ true,
        /* autoBudget= */ false,
        /* autoGo= */ false,
        Speed.NORMAL,
        /* noDisasters= */ true,
        0,
        GameMode.CLASSIC,
        Set.of(),
        Tuning.DEFAULT);
  }

  /**
   * These options with those of a city file, which is untrusted. No file stores the disasters or
   * the tuning, so they stay.
   */
  CityOptions restoredFrom(CityRecord city) {
    return new CityOptions(
        city.autoBulldoze(),
        city.autoBudget(),
        city.autoGo(),
        city.simSpeed(),
        noDisasters,
        GameLevel.isValid(city.gameLevel()) ? city.gameLevel() : 0,
        city.mode(),
        city.rules(),
        tuning);
  }
}
