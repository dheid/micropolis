package micropolisj.presentation.client.score.challenge;

import lombok.Getter;

/** A text that was refused as a challenge. */
public final class ChallengeCodeException extends Exception {

  private static final long serialVersionUID = 1L;

  /** What the player can be told. */
  @Getter private final ChallengeCodeProblem problem;

  ChallengeCodeException(ChallengeCodeProblem problem) {
    super("no challenge: " + problem);
    this.problem = problem;
  }
}
