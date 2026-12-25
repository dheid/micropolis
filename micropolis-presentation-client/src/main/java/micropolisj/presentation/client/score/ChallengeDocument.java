package micropolisj.presentation.client.score;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The part of the file that keeps the targets of accepted challenges, read by itself.
 *
 * @param challenges the targets, missing in a file of an earlier game
 */
record ChallengeDocument(@Nullable List<ChallengeTarget> challenges) {

  /** The targets of the file. */
  List<ChallengeTarget> targets() {
    return challenges == null ? List.of() : challenges;
  }
}
