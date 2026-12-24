package micropolisj.presentation.playtest.control;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.playtest.answer.CityOption;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.DifficultyChange;
import micropolisj.presentation.playtest.answer.SettingChange;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.answer.budget.Department;
import micropolisj.presentation.playtest.answer.loan.LoanOutcome;
import micropolisj.presentation.playtest.answer.rule.RuleChange;
import micropolisj.presentation.playtest.protocol.CommandException;

/** What the player decides in menus and the budget window. */
public interface CityDecisions {

  /** Sets the tax rate. */
  BudgetReport tax(int rate) throws CommandException;

  /** Sets the funding of a department. */
  BudgetReport funding(Department department, int percent) throws CommandException;

  /** Borrows from the loan of the modern mode. */
  LoanOutcome borrow(int amount) throws CommandException;

  /** Repays the loan. */
  LoanOutcome repay(int amount) throws CommandException;

  /** Switches an option of the city on or off. */
  SettingChange switchOption(CityOption option, boolean on) throws CommandException;

  /** Switches one rule of the modern mode on or off. */
  RuleChange switchRule(CityRule rule, boolean on) throws CommandException;

  /** Changes the difficulty. */
  DifficultyChange difficulty(Difficulty difficulty) throws CommandException;
}
