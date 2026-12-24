package micropolisj.gameplay.run;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;

/**
 * A run as it stands: when and how it started and what the city had reached after each year.
 *
 * @param id tells two runs apart
 * @param start how the run started
 * @param seed the seed the city started with
 * @param startWeek the city time at the start
 * @param level the difficulty at the start
 * @param mode the mode at the start
 * @param rules the rules of the modern mode that were on at the start
 * @param years the years closed so far, the oldest first, at most {@link #MAX_YEARS}
 */
public record RunState(
    long id,
    RunStart start,
    long seed,
    int startWeek,
    int level,
    GameMode mode,
    Set<CityRule> rules,
    List<RunYear> years) {

  /** A run counts for a century; the years after it add nothing. */
  public static final int MAX_YEARS = 100;

  /** Refuses values that no run has and keeps copies of the collections. */
  public RunState {
    checkNotNull(start);
    checkNotNull(mode);
    checkArgument(startWeek >= 0, "negative start week: %s", startWeek);
    checkArgument(GameLevel.isValid(level), "unknown game level: %s", level);
    checkArgument(years.size() <= MAX_YEARS, "too many years: %s", years.size());
    rules = Sets.immutableEnumSet(rules);
    years = List.copyOf(years);
  }

  /** This run after another year, or unchanged once it has all the years it can have. */
  RunState afterYear(RunYear year) {
    if (years.size() == MAX_YEARS) {
      return this;
    }
    List<RunYear> longer = ImmutableList.<RunYear>builder().addAll(years).add(year).build();
    return new RunState(id, start, seed, startWeek, level, mode, rules, longer);
  }
}
