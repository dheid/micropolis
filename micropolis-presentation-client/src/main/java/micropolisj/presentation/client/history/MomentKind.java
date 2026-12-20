package micropolisj.presentation.client.history;

/** Why a moment was kept. */
public enum MomentKind {
  /** The city entered a new year. */
  YEAR,
  /** A disaster was about to change the city. */
  BEFORE_DISASTER,
  /** The player left the branch here, so that it can be taken up again. */
  LEFT
}
