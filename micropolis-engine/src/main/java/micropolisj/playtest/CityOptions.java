package micropolisj.playtest;

import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.GameLevel;

/** What the player decides in menus and the budget window. */
final class CityOptions {
  private static final int MAX_PERCENT = 100;
  private static final int MAX_TAX = 20;

  private CityOptions() {}

  static String tax(Micropolis city, Arguments arguments) throws CommandException {
    city.setCityTax(arguments.number(1, 0, MAX_TAX));
    return "ok " + CityReport.budget(city);
  }

  static String funding(Micropolis city, Arguments arguments) throws CommandException {
    String department = arguments.word(1);
    double share = arguments.number(2, 0, MAX_PERCENT) / (double) MAX_PERCENT;
    switch (department) {
      case "road" -> city.setRoadPercent(share);
      case "fire" -> city.setFirePercent(share);
      case "police" -> city.setPolicePercent(share);
      default -> throw new CommandException("unknown department: " + department);
    }
    return "ok " + CityReport.budget(city);
  }

  static String option(Micropolis city, Arguments arguments) throws CommandException {
    String option = arguments.word(1);
    boolean on = arguments.onOff(2);
    switch (option) {
      case "autobudget" -> {
        if (city.isAutoBudget() != on) {
          city.toggleAutoBudget();
        }
      }
      case "autobulldoze" -> {
        if (city.isAutoBulldoze() != on) {
          city.toggleAutoBulldoze();
        }
      }
      case "disasters" -> {
        if (city.isNoDisasters() == on) {
          city.toggleDisasters();
        }
      }
      default -> throw new CommandException("unknown option: " + option);
    }
    return "ok " + option + "=" + arguments.word(2);
  }

  static String level(Micropolis city, Arguments arguments) throws CommandException {
    int level = arguments.number(1, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
    city.setGameLevel(level);
    return "ok level=" + level;
  }
}
