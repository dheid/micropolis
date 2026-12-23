package micropolisj.presentation.client.tutorial;

/** Why a lesson is over. */
public enum EndReason {
  /** The player went on after the last step, completed or skipped. */
  FINISHED,
  /** The player ended it. */
  STOPPED,
  /** Another city is played. */
  CITY_REPLACED,
  /** The city left the modern mode or one of its rules, so the texts would no longer be true. */
  MODERN_RULES_LEFT
}
