package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import micropolisj.presentation.playtest.answer.StepOutcome;
import micropolisj.presentation.playtest.answer.StopReason;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Advances the city. */
public record StepCommand(@JsonProperty(required = true) int steps, @Nullable Set<StopReason> stops)
    implements Command<StepOutcome> {

  // Copies the stops in the order of their kinds, so that the command stays as it was read.
  public StepCommand {
    stops = stops == null ? null : Collections.unmodifiableSet(inKindOrder(stops));
  }

  private static Set<StopReason> inKindOrder(Set<StopReason> stops) {
    Set<StopReason> ordered = EnumSet.noneOf(StopReason.class);
    ordered.addAll(stops);
    return ordered;
  }

  @Override
  public StepOutcome execute(Playing playing) throws CommandException {
    return playing.session().step(steps, stops);
  }
}
