package micropolisj.presentation.client.score.online;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import micropolisj.presentation.client.score.RunFacts;
import org.jspecify.annotations.Nullable;

/**
 * One entry of a list.
 *
 * @param rank the place in the whole list, from 1
 * @param id the random id of the run
 * @param name the public name
 * @param value the points or weeks of the replay
 * @param day the day the server took the run
 * @param platform what the run was played on
 * @param country two capital letters, if the player named one
 * @param version the version of the game that sent the run
 * @param facts what the replayed city was like
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListRow(
    int rank,
    String id,
    ListedName name,
    int value,
    LocalDate day,
    Platform platform,
    @Nullable String country,
    String version,
    @Nullable RunFacts facts) {}
