package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Sets the funding of a department. */
record FundingCommand(
    @JsonProperty(required = true) Department department,
    @JsonProperty(required = true) int percent)
    implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.options().funding(department, percent);
  }
}
