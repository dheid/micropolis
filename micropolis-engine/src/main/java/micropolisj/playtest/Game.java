package micropolisj.playtest;

/** The game as the runner sees it: it takes commands and answers in text. */
interface Game {
  /** Carries out one command and returns the answer. */
  String execute(String command) throws CommandException;

  /** Whether the game was advanced as far as the session allows. */
  boolean isStepLimitReached();

  /** The state of the city in one line. */
  String summary();
}
