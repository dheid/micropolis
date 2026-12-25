package micropolisj.presentation.client.score.publishing;

import micropolisj.presentation.client.score.online.RefusalReason;
import org.jspecify.annotations.Nullable;

/**
 * The state of a published run.
 *
 * @param reason why a refused run is not taken, absent if this game does not know the reason
 */
public record RunCheck(CheckState state, @Nullable RefusalReason reason) {}
