package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.answer.Difficulty;
import org.jspecify.annotations.Nullable;

/** Founds a city. */
public record NewCommand(@JsonProperty(required = true) long seed, @Nullable Difficulty difficulty)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) {
    return playing.session().found(seed, difficulty);
  }
}
