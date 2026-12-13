package micropolisj.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.engine.Disaster;
import micropolisj.engine.Micropolis;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolResult;
import micropolisj.engine.tool.ToolStroke;

/** What the player does on the map, along the same code paths as the game window. */
@RequiredArgsConstructor
final class PlayCommands {

  private final PlayedCity played;

  ActionOutcome tool(ToolCommand command) throws CommandException {
    MicropolisTool tool = command.tool();
    Integer toX = command.toX();
    Integer toY = command.toY();
    Micropolis city = played.current();
    if (tool == MicropolisTool.QUERY) {
      throw new CommandException("use the command \"query\"");
    }
    ToolStroke stroke = tool.beginStroke(city, column(city, command.x()), row(city, command.y()));
    if (toX != null || toY != null) {
      if (toX == null || toY == null) {
        throw new CommandException("toX and toY go together");
      }
      stroke.dragTo(column(city, toX), row(city, toY));
    }
    played.getEvents().drain();
    ToolResult result = stroke.apply();
    return played.outcome(result.name(), city);
  }

  ActionOutcome disaster(Disaster disaster) throws CommandException {
    Micropolis city = played.current();
    played.getEvents().drain();
    switch (disaster) {
      case MONSTER -> city.getDisasters().monster();
      case FIRE -> city.getDisasters().fire();
      case FLOOD -> city.getDisasters().flood();
      case TORNADO -> city.getDisasters().tornado();
      case EARTHQUAKE -> city.getDisasters().earthquake();
      case MELTDOWN -> {
        if (!city.getDisasters().meltdown()) {
          throw new CommandException("no nuclear power plant");
        }
      }
    }
    return played.outcome(null, city);
  }

  private static int column(Micropolis city, int x) throws CommandException {
    return Range.require(x, 0, city.getWidth() - 1);
  }

  private static int row(Micropolis city, int y) throws CommandException {
    return Range.require(y, 0, city.getHeight() - 1);
  }
}
