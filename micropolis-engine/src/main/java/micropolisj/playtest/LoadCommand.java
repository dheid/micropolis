package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Loads a saved city. */
record LoadCommand(
    @JsonProperty(required = true) long seed, @JsonProperty(required = true) String file)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.session().load(seed, file);
  }
}
