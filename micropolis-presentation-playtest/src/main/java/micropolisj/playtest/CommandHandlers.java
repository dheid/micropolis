package micropolisj.playtest;

import micropolisj.playtest.command.CityCamera;
import micropolisj.playtest.command.CityDecisions;
import micropolisj.playtest.command.CityQuestions;
import micropolisj.playtest.command.PlayerActions;
import micropolisj.playtest.command.Playing;
import micropolisj.playtest.command.SessionControl;

/** The parts of a session that carry out its commands. */
record CommandHandlers(
    SessionControl session,
    PlayerActions play,
    CityDecisions options,
    CityQuestions view,
    CityCamera pictures)
    implements Playing {}
