package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.playtest.answer.ActionOutcome;

/** Starts a scenario of the game with its city and rules, as the Scenarios dialog does. */
public record GameScenarioCommand(
    @JsonProperty(required = true) long seed, @JsonProperty(required = true) Scenario name)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) {
    return playing.session().startScenario(seed, name);
  }
}
