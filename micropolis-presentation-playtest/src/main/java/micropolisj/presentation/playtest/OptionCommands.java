package micropolisj.presentation.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.answer.BudgetReport;
import micropolisj.presentation.playtest.answer.CityOption;
import micropolisj.presentation.playtest.answer.CityReport;
import micropolisj.presentation.playtest.answer.Department;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.DifficultyChange;
import micropolisj.presentation.playtest.answer.SettingChange;
import micropolisj.presentation.playtest.command.CityDecisions;
import micropolisj.presentation.playtest.protocol.CommandException;

/** What the player decides in menus and the budget window. */
@RequiredArgsConstructor
final class OptionCommands implements CityDecisions {

  private static final int MAX_PERCENT = 100;
  private static final int MAX_TAX = 20;

  private final PlayedCity played;

  @Override
  public BudgetReport tax(int rate) throws CommandException {
    PlayedParts city = played.current();
    city.budget().setCityTax(Range.require(rate, 0, MAX_TAX));
    return CityReport.budget(city.reported());
  }

  @Override
  public BudgetReport funding(Department department, int percent) throws CommandException {
    PlayedParts city = played.current();
    double share = Range.require(percent, 0, MAX_PERCENT) / (double) MAX_PERCENT;
    switch (department) {
      case ROAD -> city.budget().setRoadPercent(share);
      case FIRE -> city.budget().setFirePercent(share);
      case POLICE -> city.budget().setPolicePercent(share);
    }
    return CityReport.budget(city.reported());
  }

  @Override
  public SettingChange switchOption(CityOption option, boolean on) throws CommandException {
    PlayedParts city = played.current();
    switch (option) {
      case AUTOBUDGET -> {
        if (city.settings().getOptions().autoBudget() != on) {
          city.settings().toggleAutoBudget();
        }
      }
      case AUTOBULLDOZE -> {
        if (city.settings().getOptions().autoBulldoze() != on) {
          city.settings().toggleAutoBulldoze();
        }
      }
      case DISASTERS -> {
        if (city.settings().getOptions().noDisasters() == on) {
          city.settings().toggleDisasters();
        }
      }
    }
    return new SettingChange(option, on);
  }

  @Override
  public DifficultyChange difficulty(Difficulty difficulty) throws CommandException {
    played.current().settings().setGameLevel(difficulty.getLevel());
    return new DifficultyChange(difficulty);
  }
}
