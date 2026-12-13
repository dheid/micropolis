package micropolisj.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.playtest.answer.SaveOutcome;
import micropolisj.playtest.protocol.CommandException;

/** Saves the city. */
public record SaveCommand(@JsonProperty(required = true) String file)
    implements Command<SaveOutcome> {

  @Override
  public SaveOutcome execute(Playing playing) throws CommandException {
    return playing.session().save(file);
  }
}
