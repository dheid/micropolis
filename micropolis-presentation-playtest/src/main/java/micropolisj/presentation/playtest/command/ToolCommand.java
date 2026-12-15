package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Uses a tool, dragged if there is an end. */
public record ToolCommand(
    @JsonProperty(required = true) MicropolisTool tool,
    @JsonProperty(required = true) int x,
    @JsonProperty(required = true) int y,
    @Nullable Integer toX,
    @Nullable Integer toY)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.play().tool(this);
  }
}
