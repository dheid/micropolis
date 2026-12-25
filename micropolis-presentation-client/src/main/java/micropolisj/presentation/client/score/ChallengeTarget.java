package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The result that a run of an accepted challenge is played to reach.
 *
 * @param runId the run of the challenge
 * @param category what is compared
 * @param target the points to reach, or the weeks of a race to stay within
 * @param told whether the player was told that the run reached it
 */
public record ChallengeTarget(
    @JsonProperty(required = true) long runId,
    @JsonProperty(required = true) ScoreCategory category,
    @JsonProperty(required = true) int target,
    @JsonProperty(required = true) boolean told) {

  /** Refuses values that no target has. */
  public ChallengeTarget {
    checkNotNull(category);
    checkArgument(target >= 0, "negative target: %s", target);
  }

  /** Whether the value is as good as the target or better. */
  public boolean isMetBy(int value) {
    return category.compare(value, target) <= 0;
  }

  /** This target, of which the player has been told. */
  public ChallengeTarget asTold() {
    return new ChallengeTarget(runId, category, target, /* told= */ true);
  }
}
