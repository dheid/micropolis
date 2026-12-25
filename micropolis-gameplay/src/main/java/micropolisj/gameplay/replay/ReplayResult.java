package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunState;
import org.jspecify.annotations.Nullable;

/**
 * What a replay computed itself. Every value means the same as in the list of the game.
 *
 * @param run the run at the end, with all its years
 * @param unaidedYears how many years had closed before the run used its first aid, so that the
 *     result after a number of years is aided if that number is greater
 * @param weeksToPopulation the weeks since the start of the run until its city reported 10,000,
 *     50,000 and 100,000 people for the first time, under the message that reports it; empty for a
 *     number never reached, and for runs that count for no race
 * @param scenarioWin the points with which the scenario was won, {@code null} if it was not
 * @param citySha256 the {@link ReplayForm#sha256Of hash} of the city at the end
 */
public record ReplayResult(
    RunState run,
    int unaidedYears,
    Map<MicropolisMessage, ReplayedValue> weeksToPopulation,
    @Nullable ReplayedValue scenarioWin,
    String citySha256) {

  /** Keeps a copy of the weeks. */
  public ReplayResult {
    checkNotNull(run);
    weeksToPopulation = ImmutableMap.copyOf(weeksToPopulation);
  }
}
