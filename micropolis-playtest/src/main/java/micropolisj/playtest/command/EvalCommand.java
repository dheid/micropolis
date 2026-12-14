package micropolisj.playtest.command;

import micropolisj.playtest.answer.EvaluationReport;
import micropolisj.playtest.protocol.CommandException;

/** Asks for the evaluation. */
public record EvalCommand() implements Command<EvaluationReport> {

  @Override
  public EvaluationReport execute(Playing playing) throws CommandException {
    return playing.view().eval();
  }
}
