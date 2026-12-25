package micropolisj.gameplay.run;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.economy.TaxCollector;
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
 * @param aids the aids used so far, in the order of their numbers
 * @param laterAids the bits of the aids that only a newer game knows, the bit of an aid being its
 *     number; a file keeps them, and a run that has one has used an aid
 */
public record RunState(
    long id,
    RunStart start,
    long seed,
    int startWeek,
    int level,
    GameMode mode,
    Set<CityRule> rules,
    List<RunYear> years,
    Set<RunAid> aids,
    long laterAids) {

  /** A run counts for a century; the years after it add nothing. */
  public static final int MAX_YEARS = 100;

  /** The years close with the taxes, once every this many weeks. */
  private static final int WEEKS_PER_YEAR = TaxCollector.TAXFREQ;

  /** Refuses values that no run has and keeps copies of the collections. */
  public RunState {
    checkNotNull(start);
    checkNotNull(mode);
    checkArgument(startWeek >= 0, "negative start week: %s", startWeek);
    checkArgument(GameLevel.isValid(level), "unknown game level: %s", level);
    checkArgument(years.size() <= MAX_YEARS, "too many years: %s", years.size());
    checkArgument(
        (laterAids & RunAid.bitsOf(EnumSet.allOf(RunAid.class))) == 0,
        "bits of known aids among the later ones: %s",
        laterAids);
    rules = Sets.immutableEnumSet(rules);
    years = List.copyOf(years);
    aids = Sets.immutableEnumSet(aids);
  }

  /** A run that has used no aid. */
  public RunState(
      long id,
      RunStart start,
      long seed,
      int startWeek,
      int level,
      GameMode mode,
      Set<CityRule> rules,
      List<RunYear> years) {
    this(id, start, seed, startWeek, level, mode, rules, years, Set.of(), 0);
  }

  /** Whether the run used any aid, one that only a newer game knows included. */
  public boolean hasAids() {
    return !aids.isEmpty() || laterAids != 0;
  }

  /** Whether the run was brought back to an earlier moment, in the city or by an older file. */
  public boolean hasGoneBack() {
    return aids.contains(RunAid.WENT_BACK);
  }

  /** This run after another year, or unchanged once it has all the years it can have. */
  RunState afterYear(RunYear year) {
    if (years.size() == MAX_YEARS) {
      return this;
    }
    return with(ImmutableList.<RunYear>builder().addAll(years).add(year).build(), aids);
  }

  /** This run after it used the aid. */
  RunState withAid(RunAid aid) {
    return with(years, Sets.union(aids, Set.of(aid)));
  }

  /** This run, which also used the aids of the other one. */
  RunState withAidsOf(RunState other) {
    return new RunState(
        id,
        start,
        seed,
        startWeek,
        level,
        mode,
        rules,
        years,
        Sets.union(aids, other.aids),
        laterAids | other.laterAids);
  }

  /** This run with only the years that had been closed by the end of the given week. */
  RunState until(int week) {
    int closed = Math.floorDiv(week, WEEKS_PER_YEAR) - startWeek / WEEKS_PER_YEAR;
    return with(years.subList(0, Math.clamp(closed, 0, years.size())), aids);
  }

  /** Whether the mode, or a rule that changes the simulation, is not as it was at the start. */
  boolean differsFrom(GameMode otherMode, Set<CityRule> otherRules) {
    return mode != otherMode
        || Sets.symmetricDifference(rules, otherRules).stream()
            .anyMatch(CityRule::changesSimulation);
  }

  private RunState with(List<RunYear> otherYears, Set<RunAid> otherAids) {
    return new RunState(
        id, start, seed, startWeek, level, mode, rules, otherYears, otherAids, laterAids);
  }
}
