package micropolisj.presentation.client.prompt;

import java.util.Optional;
import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.scenario.Scenario;

/**
 * Lets the player pick one of the scenarios shipped with the game, so that tests can answer the
 * question without a window.
 */
@FunctionalInterface
public interface ScenarioChooser {
  /** The scenario the player picked, empty if they left the list. */
  CompletionStage<Optional<Scenario>> chooseScenario();
}
