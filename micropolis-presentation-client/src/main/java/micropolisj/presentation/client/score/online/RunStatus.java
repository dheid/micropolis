package micropolisj.presentation.client.score.online;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * The {@code status/<id>.json} of a run.
 *
 * @param reason why a refused run is not taken, absent for a listed one
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RunStatus(
    String path, Instant updated, StatusState state, @Nullable RefusalReason reason)
    implements ListContent {}
