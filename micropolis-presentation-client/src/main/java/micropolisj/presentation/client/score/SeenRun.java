package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.run.RunState;

/**
 * How far one run had come when one of its cities was last written.
 *
 * @param runId the run
 * @param years the years it had closed
 */
record SeenRun(
    @JsonProperty(required = true) long runId, @JsonProperty(required = true) int years) {

  /** Refuses a number of years that no run has. */
  SeenRun {
    checkArgument(years > 0 && years <= RunState.MAX_YEARS, "impossible years: %s", years);
  }
}
