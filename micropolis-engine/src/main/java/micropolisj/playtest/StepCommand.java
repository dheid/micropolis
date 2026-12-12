package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/** Advances the city. */
record StepCommand(@JsonProperty(required = true) int steps, @Nullable Set<StopReason> stops)
    implements Command<StepOutcome> {

  @Override
  public StepOutcome execute(Playing playing) throws CommandException {
    return playing.session().step(steps, stops);
  }
}
