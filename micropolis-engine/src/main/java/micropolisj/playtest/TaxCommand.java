package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Sets the tax rate. */
record TaxCommand(@JsonProperty(required = true) int percent) implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.options().tax(percent);
  }
}
