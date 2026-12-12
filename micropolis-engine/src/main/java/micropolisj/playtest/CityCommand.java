package micropolisj.playtest;

import micropolisj.engine.Micropolis;

/** The commands that act on the city being played, named like the words that call them. */
enum CityCommand {
  TOOL,
  DISASTER,
  TAX,
  FUNDING,
  SET,
  LEVEL,
  STATUS,
  BUDGET,
  QUERY,
  MAP;

  // one branch per command: the switch is the list of commands
  @SuppressWarnings("PMD.CyclomaticComplexity")
  String run(Micropolis city, Arguments arguments, EventLog events) throws CommandException {
    return switch (this) {
      case TOOL -> PlayerActions.useTool(city, arguments, events);
      case DISASTER -> PlayerActions.invoke(city, arguments, events);
      case TAX -> CityOptions.tax(city, arguments);
      case FUNDING -> CityOptions.funding(city, arguments);
      case SET -> CityOptions.option(city, arguments);
      case LEVEL -> CityOptions.level(city, arguments);
      case STATUS -> CityReport.status(city);
      case BUDGET -> CityReport.budget(city);
      case QUERY -> CityViewer.query(city, arguments);
      case MAP -> CityViewer.map(city, arguments);
    };
  }
}
