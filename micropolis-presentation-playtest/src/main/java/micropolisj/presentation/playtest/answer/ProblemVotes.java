package micropolisj.presentation.playtest.answer;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.jspecify.annotations.Nullable;

/**
 * The share of the citizens who name a problem.
 *
 * @param votesChange the change of the share since the evaluation before, in points; left out while
 *     there was none
 */
record ProblemVotes(
    String problem,
    int votesPercent,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer votesChange) {}
