package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Sets the funds of a city founded on a terrain sketch, to draw a city without earning it. */
public record FundsCommand(@JsonProperty(required = true) int amount)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.session().grantFunds(amount);
  }
}
