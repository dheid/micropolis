package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Sets;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;

/**
 * The options changed; these are all options after the change. The balancing values are not among
 * them, because a run that changed one cannot be replayed. A reload keeps the options that the city
 * file stores and forgets the others, so that whatever the game sets then is noted as such a move.
 *
 * @param autoBulldoze whether tools clear the ground by themselves
 * @param autoBudget whether the budget is paid without asking
 * @param autoGo whether the view follows messages
 * @param speed how fast the city runs
 * @param noDisasters whether chance leaves out disasters
 * @param gameLevel the difficulty
 * @param mode classic or modern
 * @param rules the rules of the modern mode that are switched on
 */
public record OptionsMove(
    boolean autoBulldoze,
    boolean autoBudget,
    boolean autoGo,
    Speed speed,
    boolean noDisasters,
    int gameLevel,
    GameMode mode,
    Set<CityRule> rules)
    implements PlayerMove {

  /** Refuses missing values and keeps its own copy of the rules. */
  public OptionsMove {
    checkNotNull(speed);
    checkNotNull(mode);
    rules = Sets.immutableEnumSet(rules);
  }
}
