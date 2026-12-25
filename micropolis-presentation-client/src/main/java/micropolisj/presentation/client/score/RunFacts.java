package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.google.common.collect.Sets;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import org.jspecify.annotations.Nullable;

/**
 * What the city was like when a result was reached, and under which conditions. A file of another
 * version may lack any of it, so every value may be {@code null}. It holds no time of day and no
 * playing time, which would tell more about the player than about the city.
 *
 * @param population the people of the last evaluation
 * @param rating the score of the last evaluation, 0 to 1000
 * @param approval the percentage approving the mayor
 * @param funds the money of the city
 * @param debt the money the city owes
 * @param taxRate the tax rate in percent
 * @param disasters the disasters that the chronicle tells of since the start of the run; a lower
 *     bound, because it notes a kind once a year at most and drops old moments when it is full
 * @param disastersOn whether chance may bring disasters
 * @param worstProblem the name of the problem most citizens named, absent if none was named
 * @param aids the aids used until the result; names that only a newer game knows are left out
 * @param gameVersion the version of the game that was played
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RunFacts(
    @Nullable Integer population,
    @Nullable Integer rating,
    @Nullable Integer approval,
    @Nullable Integer funds,
    @Nullable Integer debt,
    @Nullable Integer taxRate,
    @Nullable Integer disasters,
    @Nullable Boolean disastersOn,
    @Nullable String worstProblem,
    @JsonFormat(with = JsonFormat.Feature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
        @JsonSetter(contentNulls = Nulls.SKIP)
        @Nullable Set<RunAid> aids,
    @Nullable String gameVersion) {

  private static final int MAX_TEXT_LENGTH = 100;

  /** Refuses counts and texts that no city has and keeps a copy of the aids. */
  public RunFacts {
    checkArgument(population == null || population >= 0, "negative population: %s", population);
    checkArgument(debt == null || debt >= 0, "negative debt: %s", debt);
    checkArgument(disasters == null || disasters >= 0, "negative disasters: %s", disasters);
    checkArgument(isShort(worstProblem) && isShort(gameVersion), "text of the facts too long");
    aids = aids == null ? null : Sets.immutableEnumSet(aids);
  }

  private static boolean isShort(@Nullable String text) {
    return text == null || text.length() <= MAX_TEXT_LENGTH;
  }
}
