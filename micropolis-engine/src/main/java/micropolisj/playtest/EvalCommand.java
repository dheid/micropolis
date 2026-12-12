package micropolisj.playtest;

/** Asks for the evaluation. */
record EvalCommand() implements Command<EvaluationReport> {

  @Override
  public EvaluationReport execute(Playing playing) throws CommandException {
    return playing.view().eval();
  }
}
