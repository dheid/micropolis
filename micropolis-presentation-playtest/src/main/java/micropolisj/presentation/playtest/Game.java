package micropolisj.presentation.playtest;

import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** The game as the runner sees it: it takes commands and answers with data. */
interface Game<S extends Record> {

  /** Carries out one command and returns the result, which is written as JSON. */
  Record execute(Command<?> command) throws CommandException;

  /** Whether the game was advanced as far as the session allows. */
  boolean isStepLimitReached();

  /** How far the session advanced the game. */
  int stepsTaken();

  /** What the session found suspicious so far. */
  Findings findings();

  /** The simulation time of the city, 0 without one. */
  int week();

  /** The state of the city, null without one. */
  @Nullable S summary();
}
