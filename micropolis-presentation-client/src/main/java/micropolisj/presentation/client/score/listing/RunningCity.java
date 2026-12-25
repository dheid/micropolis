package micropolisj.presentation.client.score.listing;

import java.util.Optional;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;

/**
 * What the highscores need to know of the city being played.
 *
 * @param run its run, empty for a city that enters no list
 * @param scenario the scenario being played, empty for an ordinary city
 */
public record RunningCity(Optional<RunState> run, Optional<Scenario> scenario) {}
