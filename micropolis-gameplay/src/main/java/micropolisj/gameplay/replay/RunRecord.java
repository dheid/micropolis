package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.MoveLog;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import org.jspecify.annotations.Nullable;

/**
 * All that a replay needs of a run: how it started and what the player did. It holds no name, path
 * or time of day.
 *
 * @param start how the run started
 * @param scenario the scenario of a run that started one, {@code null} for every other start
 * @param seed the seed the city started with
 * @param id tells the run from others
 * @param level the difficulty at the start; a scenario has its own
 * @param mode the mode at the start; a scenario has its own
 * @param rules the rules of the modern mode that were on at the start; a scenario has its own
 * @param moves what the player did since the start, at most {@link MoveLog#MAX_MOVES}
 * @param framesAfter the frames the simulation ran after the last move
 */
public record RunRecord(
    RunStart start,
    @Nullable Scenario scenario,
    long seed,
    long id,
    int level,
    GameMode mode,
    Set<CityRule> rules,
    List<LoggedMove> moves,
    long framesAfter) {

  /** Refuses values that no run has and keeps copies of the collections. */
  public RunRecord {
    checkNotNull(start);
    checkNotNull(mode);
    checkArgument(
        (start == RunStart.SCENARIO) == (scenario != null),
        "a scenario belongs to a scenario start only: %s",
        start);
    checkArgument(GameLevel.isValid(level), "unknown game level: %s", level);
    checkArgument(moves.size() <= MoveLog.MAX_MOVES, "too many moves: %s", moves.size());
    checkArgument(framesAfter >= 0, "negative frames: %s", framesAfter);
    rules = Sets.immutableEnumSet(rules);
    moves = List.copyOf(moves);
  }
}
