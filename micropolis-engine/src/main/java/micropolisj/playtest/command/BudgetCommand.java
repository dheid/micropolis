package micropolisj.playtest.command;

import micropolisj.playtest.answer.BudgetReport;
import micropolisj.playtest.protocol.CommandException;

/** Asks for the budget. */
public record BudgetCommand() implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.view().budget();
  }
}
