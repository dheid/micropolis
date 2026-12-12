package micropolisj.playtest;

/** Asks for the budget. */
record BudgetCommand() implements Command<BudgetReport> {

  @Override
  public BudgetReport execute(Playing playing) throws CommandException {
    return playing.view().budget();
  }
}
