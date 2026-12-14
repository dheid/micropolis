package micropolisj.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.playtest.answer.BudgetReport;
import micropolisj.playtest.answer.Department;
import micropolisj.playtest.protocol.CommandException;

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
