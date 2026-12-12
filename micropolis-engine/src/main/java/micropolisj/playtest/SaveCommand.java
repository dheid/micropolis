package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Saves the city. */
record SaveCommand(@JsonProperty(required = true) String file) implements Command<SaveOutcome> {

  @Override
  public SaveOutcome execute(Playing playing) throws CommandException {
    return playing.session().save(file);
  }
}
