package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.forecast.Forecast;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Asks what using a tool would change after some steps, without using it. */
public record ForecastCommand(
    @JsonProperty(required = true) MicropolisTool tool,
    @JsonProperty(required = true) int x,
    @JsonProperty(required = true) int y,
    @Nullable Integer toX,
    @Nullable Integer toY,
    @JsonProperty(required = true) int steps)
    implements Command<Forecast> {

  /** The tool use the forecast is about. */
  public ToolCommand action() {
    return new ToolCommand(tool, x, y, toX, toY);
  }

  @Override
  public Forecast execute(Playing playing) throws CommandException {
    return playing.view().forecast(this);
  }
}
