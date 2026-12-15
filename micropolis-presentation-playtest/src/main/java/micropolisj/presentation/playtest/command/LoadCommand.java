package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Loads a saved city. */
public record LoadCommand(
    @JsonProperty(required = true) long seed, @JsonProperty(required = true) String file)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.session().load(seed, file);
  }
}
