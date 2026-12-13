package micropolisj.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.playtest.answer.ActionOutcome;
import micropolisj.playtest.answer.Difficulty;
import micropolisj.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Founds a city. */
public record NewCommand(@JsonProperty(required = true) long seed, @Nullable Difficulty difficulty)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.session().found(seed, difficulty);
  }
}
