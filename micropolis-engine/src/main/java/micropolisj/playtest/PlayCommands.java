package micropolisj.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.engine.Disaster;
import micropolisj.engine.Micropolis;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolResult;
import micropolisj.engine.tool.ToolStroke;
import micropolisj.playtest.answer.ActionOutcome;
import micropolisj.playtest.command.PlayerActions;
import micropolisj.playtest.command.ToolCommand;
import micropolisj.playtest.protocol.CommandException;

/** What the player does on the map, along the same code paths as the game window. */
@RequiredArgsConstructor
final class PlayCommands implements PlayerActions {

  private final PlayedCity played;

  @Override
  public ActionOutcome tool(ToolCommand command) throws CommandException {
    MicropolisTool tool = command.tool();
    Integer toX = command.toX();
    Integer toY = command.toY();
    Micropolis city = played.current();
    if (tool == MicropolisTool.QUERY) {
      throw new CommandException("use the command \"query\"");
    }
    ToolStroke stroke =
        tool.beginStroke(city.getToolTarget(), column(city, command.x()), row(city, command.y()));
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

  @Override
  public ActionOutcome disaster(Disaster disaster) throws CommandException {
    Micropolis city = played.current();
    played.getEvents().drain();
    switch (disaster) {
      case MONSTER -> city.getDisasters().monster();
      case FIRE -> city.getDisasters().fire();
      case FLOOD -> city.getDisasters().flood();
      case TORNADO -> city.getDisasters().tornado();
      case EARTHQUAKE -> city.getDisasters().earthquake();
      case MELTDOWN -> requireStarted(city.getDisasters().meltdown(), "no nuclear power plant");
      case AIR_CRASH -> requireStarted(city.getDisasters().airCrash(), "no airplane in the air");
    }
    return played.outcome(null, city);
  }

  private static void requireStarted(boolean started, String reason) throws CommandException {
    if (!started) {
      throw new CommandException(reason);
    }
  }

  private static int column(Micropolis city, int x) throws CommandException {
    return Range.require(x, 0, city.getCityMap().getWidth() - 1);
  }

  private static int row(Micropolis city, int y) throws CommandException {
    return Range.require(y, 0, city.getCityMap().getHeight() - 1);
  }
}
