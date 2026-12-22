package micropolisj.presentation.playtest;

import java.util.function.BiConsumer;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolResult;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.command.PlayerActions;
import micropolisj.presentation.playtest.command.ToolCommand;
import micropolisj.presentation.playtest.protocol.CommandException;

/** What the player does on the map, along the same code paths as the game window. */
@RequiredArgsConstructor
final class PlayCommands implements PlayerActions {

  private final PlayedCity played;

  @Override
  public ActionOutcome tool(ToolCommand command) throws CommandException {
    return tool(command, (used, area) -> {});
  }

  /** Like {@link #tool(ToolCommand)}, and tells {@code built} where the tool built something. */
  ActionOutcome tool(ToolCommand command, BiConsumer<MicropolisTool, CityRect> built)
      throws CommandException {
    MicropolisTool tool = command.tool();
    Integer toX = command.toX();
    Integer toY = command.toY();
    PlayedParts city = played.current();
    if (!tool.changesCity()) {
      throw new CommandException(tool + " changes nothing; to ask about a tile use \"query\"");
    }
    ToolStroke stroke =
        tool.beginStroke(city.toolTarget(), column(city, command.x()), row(city, command.y()));
    if (toX != null || toY != null) {
      if (toX == null || toY == null) {
        throw new CommandException("toX and toY go together");
      }
      stroke.dragTo(column(city, toX), row(city, toY));
    }
    played.getEvents().drain();
    ToolResult result = stroke.apply();
    if (result == ToolResult.SUCCESS) {
      built.accept(tool, stroke.getBounds());
    }
    return played.outcome(result.name(), city);
  }

  @Override
  public ActionOutcome disaster(Disaster disaster) throws CommandException {
    PlayedParts city = played.current();
    played.getEvents().drain();
    switch (disaster) {
      case MONSTER -> city.disasters().monster();
      case FIRE -> city.disasters().fire();
      case FLOOD -> city.disasters().flood();
      case TORNADO -> city.disasters().tornado();
      case EARTHQUAKE -> city.disasters().earthquake();
      case MELTDOWN -> requireStarted(city.disasters().meltdown(), "no nuclear power plant");
      case AIR_CRASH -> requireStarted(city.disasters().airCrash(), "no airplane in the air");
    }
    return played.outcome(null, city);
  }

  private static void requireStarted(boolean started, String reason) throws CommandException {
    if (!started) {
      throw new CommandException(reason);
    }
  }

  private static int column(PlayedParts city, int x) throws CommandException {
    return Range.require(x, 0, city.map().getWidth() - 1);
  }

  private static int row(PlayedParts city, int y) throws CommandException {
    return Range.require(y, 0, city.map().getHeight() - 1);
  }
}
