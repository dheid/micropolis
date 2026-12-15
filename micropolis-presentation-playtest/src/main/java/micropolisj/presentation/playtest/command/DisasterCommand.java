package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Starts a disaster. */
public record DisasterCommand(@JsonProperty(required = true) Disaster disaster)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.play().disaster(disaster);
  }
}
