package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Asks for the budget. */
public record BudgetCommand() implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.view().budget();
  }
}
