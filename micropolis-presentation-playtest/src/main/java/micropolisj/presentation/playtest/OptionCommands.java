package micropolisj.presentation.playtest;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.playtest.answer.CityOption;
import micropolisj.presentation.playtest.answer.CityReport;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.DifficultyChange;
import micropolisj.presentation.playtest.answer.SettingChange;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.answer.budget.Department;
import micropolisj.presentation.playtest.answer.loan.LoanOutcome;
import micropolisj.presentation.playtest.answer.rule.RuleChange;
import micropolisj.presentation.playtest.control.CityDecisions;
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
  public LoanOutcome borrow(int amount) throws CommandException {
    PlayedParts city = played.current();
    Range.require(amount, 1, Integer.MAX_VALUE);
    if (!city.settings().has(CityRule.MUNICIPAL_LOAN)) {
      throw new CommandException("The rule " + CityRule.MUNICIPAL_LOAN + " is off");
    }
    LoanControl loan = city.budget().getLoan();
    int before = loan.getDebt();
    loan.borrow(amount);
    return new LoanOutcome(loan.getDebt() - before, loan.getDebt());
  }

  @Override
  public LoanOutcome repay(int amount) throws CommandException {
    LoanControl loan = played.current().budget().getLoan();
    Range.require(amount, 1, Integer.MAX_VALUE);
    int before = loan.getDebt();
    loan.repay(amount);
    return new LoanOutcome(before - loan.getDebt(), loan.getDebt());
  }

  @Override
  public SettingChange switchOption(CityOption option, boolean on) throws CommandException {
    CitySettings settings = played.current().settings();
    if (isOn(settings.getOptions(), option) != on) {
      flip(settings, option);
      CityFounding.chosenAtStart(played.wholeCity());
    }
    return new SettingChange(option, on);
  }

  private static boolean isOn(CityOptions options, CityOption option) {
    return switch (option) {
      case AUTOBUDGET -> options.autoBudget();
      case AUTOBULLDOZE -> options.autoBulldoze();
      case DISASTERS -> !options.noDisasters();
      case MODERN_MODE -> options.mode() == GameMode.MODERN;
      case MODERN_RULES -> options.mode() == GameMode.MODERN && !options.rules().isEmpty();
    };
  }

  private static void flip(CitySettings settings, CityOption option) throws CommandException {
    switch (option) {
      case AUTOBUDGET -> settings.toggleAutoBudget();
      case AUTOBULLDOZE -> settings.toggleAutoBulldoze();
      case DISASTERS -> settings.toggleDisasters();
      case MODERN_MODE ->
          settings.setMode(
              settings.getOptions().mode() == GameMode.MODERN ? GameMode.CLASSIC : GameMode.MODERN);
      case MODERN_RULES -> flipRules(settings);
    }
  }

  /** Switches all rules of the modern mode off if any is on, otherwise all on. */
  private static void flipRules(CitySettings settings) throws CommandException {
    CityOptions options = settings.getOptions();
    if (options.mode() != GameMode.MODERN) {
      throw new CommandException("rules need the modern mode: set MODERN_MODE first");
    }
    boolean on = options.rules().isEmpty();
    for (CityRule rule : CityRule.values()) {
      settings.switchRule(rule, on);
    }
  }

  @Override
  public RuleChange switchRule(CityRule rule, boolean on) throws CommandException {
    CitySettings settings = played.current().settings();
    if (settings.getOptions().mode() != GameMode.MODERN) {
      throw new CommandException("The rules need the modern mode");
    }
    settings.switchRule(rule, on);
    CityFounding.chosenAtStart(played.wholeCity());
    return new RuleChange(rule, on);
  }

  @Override
  public DifficultyChange difficulty(Difficulty difficulty) throws CommandException {
    played.current().settings().setGameLevel(difficulty.getLevel());
    CityFounding.chosenAtStart(played.wholeCity());
    return new DifficultyChange(difficulty);
  }
}
