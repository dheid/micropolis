package micropolisj.presentation.client.score.online;

import micropolisj.gameplay.replay.ReplayProblem;

/** Why a submitted run is not in the lists; {@code docs/HIGHSCORES.md} explains each one. */
public enum RefusalReason {
  /** A file is missing or cannot be read, or the check of the record failed. */
  DAMAGED,
  /** The record is larger or lasts longer than the game follows one. */
  TOO_LONG,
  /** A move that no player can make, or moves that do not lead to what the record says. */
  IMPOSSIBLE_MOVE,
  /** The replay gives another value, or does not reach the board at all. */
  VALUE_DIFFERS,
  /** The board does not fit the start of the run. */
  WRONG_START,
  /** The result used an aid. */
  AIDED,
  /** The run was played with another simulation number. */
  OTHER_VERSION,
  /** The replay took more than two minutes. */
  TIMEOUT,
  /** The list of a map of the week was already closed when the run arrived. */
  CLOSED,
  /** The list holds this run already. */
  DUPLICATE;

  public static RefusalReason from(ReplayProblem problem) {
    return switch (problem) {
      case TOO_LONG -> TOO_LONG;
      case INVALID_MOVE, DIVERGED -> IMPOSSIBLE_MOVE;
      case STOPPED -> TIMEOUT;
      case FAILED -> DAMAGED;
    };
  }
}
