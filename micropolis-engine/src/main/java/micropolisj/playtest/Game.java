package micropolisj.playtest;

import org.jspecify.annotations.Nullable;

/** The game as the runner sees it: it takes commands and answers with data. */
interface Game<S extends Record> {

  /** Carries out one command and returns the result, which is written as JSON. */
  Record execute(Command<?> command) throws CommandException;

  /** Whether the game was advanced as far as the session allows. */
  boolean isStepLimitReached();

  /** How far the session advanced the game. */
  int stepsTaken();

  /** The state of the city, null without one. */
  @Nullable S summary();
}
