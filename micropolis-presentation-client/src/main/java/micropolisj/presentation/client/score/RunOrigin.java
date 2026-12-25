package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.run.RunStart;

/**
 * Where the run of a result began, which a challenge to a friend repeats. It says nothing about the
 * player.
 *
 * @param start how the run started
 * @param seed the seed of the city
 */
public record RunOrigin(RunStart start, @JsonProperty(required = true) long seed) {

  /** Refuses a missing start. */
  public RunOrigin {
    checkNotNull(start);
  }
}
