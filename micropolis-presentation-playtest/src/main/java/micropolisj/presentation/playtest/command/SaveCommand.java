package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.SaveOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Saves the city. */
public record SaveCommand(@JsonProperty(required = true) String file)
    implements Command<SaveOutcome> {

  @Override
  public SaveOutcome execute(Playing playing) throws CommandException {
    return playing.session().save(file);
  }
}
