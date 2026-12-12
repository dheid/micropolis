package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

/** Founds a city. */
record NewCommand(@JsonProperty(required = true) long seed, @Nullable Difficulty difficulty)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.session().found(seed, difficulty);
  }
}
