package micropolisj.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;

/** What the player decides in menus and the budget window. */
@RequiredArgsConstructor
final class OptionCommands {

  private static final int MAX_PERCENT = 100;
  private static final int MAX_TAX = 20;

  private final PlayedCity played;

  BudgetReport tax(int rate) throws CommandException {
    Micropolis city = played.current();
    city.getBudget().setCityTax(Range.require(rate, 0, MAX_TAX));
    return CityReport.budget(city);
  }

  BudgetReport funding(Department department, int percent) throws CommandException {
    Micropolis city = played.current();
    double share = Range.require(percent, 0, MAX_PERCENT) / (double) MAX_PERCENT;
    switch (department) {
      case ROAD -> city.getBudget().setRoadPercent(share);
      case FIRE -> city.getBudget().setFirePercent(share);
      case POLICE -> city.getBudget().setPolicePercent(share);
    }
    return CityReport.budget(city);
  }

  SettingChange set(CityOption option, boolean on) throws CommandException {
    Micropolis city = played.current();
    switch (option) {
      case AUTOBUDGET -> {
        if (city.getOptions().autoBudget() != on) {
          city.getSettings().toggleAutoBudget();
        }
      }
      case AUTOBULLDOZE -> {
        if (city.getOptions().autoBulldoze() != on) {
          city.getSettings().toggleAutoBulldoze();
        }
      }
      case DISASTERS -> {
        if (city.getOptions().noDisasters() == on) {
          city.getSettings().toggleDisasters();
        }
      }
    }
    return new SettingChange(option, on);
  }

  DifficultyChange difficulty(Difficulty difficulty) throws CommandException {
    played.current().getSettings().setGameLevel(difficulty.getLevel());
    return new DifficultyChange(difficulty);
  }
}
