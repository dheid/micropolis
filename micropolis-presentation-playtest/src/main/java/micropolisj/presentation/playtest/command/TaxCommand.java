package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Sets the tax rate. */
public record TaxCommand(@JsonProperty(required = true) int percent)
    implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.options().tax(percent);
  }
}
