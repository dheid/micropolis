package micropolisj.playtest.command;

import micropolisj.playtest.answer.BudgetReport;
import micropolisj.playtest.answer.CityOption;
import micropolisj.playtest.answer.Department;
import micropolisj.playtest.answer.Difficulty;
import micropolisj.playtest.answer.DifficultyChange;
import micropolisj.playtest.answer.SettingChange;
import micropolisj.playtest.protocol.CommandException;

/** What the player decides in menus and the budget window. */
public interface CityDecisions {

  /** Sets the tax rate. */
  BudgetReport tax(int rate) throws CommandException;

  /** Sets the funding of a department. */
  BudgetReport funding(Department department, int percent) throws CommandException;

  /** Switches an option of the city on or off. */
  SettingChange switchOption(CityOption option, boolean on) throws CommandException;

  /** Changes the difficulty. */
  DifficultyChange difficulty(Difficulty difficulty) throws CommandException;
}
