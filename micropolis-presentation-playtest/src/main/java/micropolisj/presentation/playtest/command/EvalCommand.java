package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.answer.EvaluationReport;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Asks for the evaluation. */
public record EvalCommand() implements Command<EvaluationReport> {

  @Override
  public EvaluationReport execute(Playing playing) throws CommandException {
    return playing.view().eval();
  }
}
