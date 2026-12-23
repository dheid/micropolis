package micropolisj.presentation.client.tutorial;

/** How the player moves through a lesson. */
public enum LessonMove {
  /** Goes on after a completed step; does nothing while the step is open. */
  NEXT,
  /** Goes on without completing the step. */
  SKIP,
  /** Goes to the step before; does nothing in the first one. */
  BACK,
  /** Begins again with the first step and forgets what was done; the city stays as it is. */
  RESTART
}
