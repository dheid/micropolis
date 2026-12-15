package micropolisj.presentation.playtest;

import micropolisj.presentation.playtest.command.CityCamera;
import micropolisj.presentation.playtest.command.CityDecisions;
import micropolisj.presentation.playtest.command.CityQuestions;
import micropolisj.presentation.playtest.command.PlayerActions;
import micropolisj.presentation.playtest.command.Playing;
import micropolisj.presentation.playtest.command.SessionControl;

/** The parts of a session that carry out its commands. */
record CommandHandlers(
    SessionControl session,
    PlayerActions play,
    CityDecisions options,
    CityQuestions view,
    CityCamera pictures)
    implements Playing {}
