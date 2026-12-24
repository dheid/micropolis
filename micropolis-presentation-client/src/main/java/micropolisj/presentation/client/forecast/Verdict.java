package micropolisj.presentation.client.forecast;

/** Whether a change is good news, which the card tells by a sign beside the number. */
public enum Verdict {
  BETTER,
  WORSE,
  /** The copies did not agree, so the change may be luck. */
  UNCLEAR
}
