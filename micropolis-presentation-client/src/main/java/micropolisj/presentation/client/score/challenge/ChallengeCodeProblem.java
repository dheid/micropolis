package micropolisj.presentation.client.score.challenge;

/** Why a text is no challenge that can be played, so that the player can be told. */
public enum ChallengeCodeProblem {
  /** A character is wrong, missing or too much. */
  TYPING_MISTAKE,
  /** A newer game made the code: its version, category, mode or difficulty is unknown here. */
  NEWER_GAME,
  /** The text is something else. */
  NOT_A_CODE
}
