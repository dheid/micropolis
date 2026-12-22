package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.answer.budget.Department;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Sets the funding of a department. */
public record FundingCommand(
    @JsonProperty(required = true) Department department,
    @JsonProperty(required = true) int percent)
    implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.options().funding(department, percent);
  }
}
