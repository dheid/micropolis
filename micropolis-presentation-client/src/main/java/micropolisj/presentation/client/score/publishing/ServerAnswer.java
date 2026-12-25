package micropolisj.presentation.client.score.publishing;

/** What the server answered to a run or to a request for removal. */
public enum ServerAnswer implements PublishOutcome {
  /** It has it. */
  TAKEN,

  /** It is busy, closed or answered something unexpected. */
  TRY_LATER,

  /** It takes no such request. */
  REFUSED,

  /** It could not be reached or did not answer in time. */
  OFFLINE
}
