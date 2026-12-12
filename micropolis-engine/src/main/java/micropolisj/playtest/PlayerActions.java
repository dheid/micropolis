package micropolisj.playtest;

import micropolisj.engine.Disaster;
import micropolisj.engine.Micropolis;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolResult;
import micropolisj.engine.tool.ToolStroke;

/** What the player does on the map, along the same code paths as the game window. */
final class PlayerActions {
  /** Where the end of a drag starts in the words of a tool command. */
  private static final int DRAG = 4;

  private PlayerActions() {}

  static String useTool(Micropolis city, Arguments arguments, EventLog events)
      throws CommandException {
    MicropolisTool tool = arguments.choice(1, MicropolisTool.class);
    if (tool == MicropolisTool.QUERY) {
      throw new CommandException("use the query command");
    }
    ToolStroke stroke =
        tool.beginStroke(
            city, Coordinates.column(city, arguments, 2), Coordinates.row(city, arguments, 3));
    if (arguments.has(DRAG)) {
      stroke.dragTo(
          Coordinates.column(city, arguments, DRAG), Coordinates.row(city, arguments, DRAG + 1));
    }
    events.drain();
    ToolResult result = stroke.apply();
    return "ok " + result + " funds=" + city.getBudget().getTotalFunds() + events.drain();
  }

  static String invoke(Micropolis city, Arguments arguments, EventLog events)
      throws CommandException {
    Disaster disaster = arguments.choice(1, Disaster.class);
    events.drain();
    switch (disaster) {
      case MONSTER -> city.makeMonster();
      case FIRE -> city.makeFire();
      case FLOOD -> city.makeFlood();
      case TORNADO -> city.makeTornado();
      case EARTHQUAKE -> city.makeEarthquake();
      case MELTDOWN -> {
        if (!city.makeMeltdown()) {
          throw new CommandException("no nuclear power plant");
        }
      }
    }
    return "ok" + events.drain();
  }
}
