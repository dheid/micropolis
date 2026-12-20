package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.control.CityDecisions;
import micropolisj.presentation.playtest.control.SessionControl;

/** The parts of a session that carry out the commands, each for one kind of command. */
public interface Playing {

  /** Founds, loads, saves and advances the city. */
  SessionControl session();

  /** Acts on the map like the player. */
  PlayerActions play();

  /** Decides what the player decides in menus and the budget window. */
  CityDecisions options();

  /** Answers what the player can look at. */
  CityQuestions view();

  /** Takes pictures of the city. */
  CityCamera pictures();
}
