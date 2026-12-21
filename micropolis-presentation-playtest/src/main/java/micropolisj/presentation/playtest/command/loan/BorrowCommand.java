package micropolisj.presentation.playtest.command.loan;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.loan.LoanOutcome;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.Playing;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Borrows money of the loan of the modern mode, as far as the engine allows. */
public record BorrowCommand(@JsonProperty(required = true) int amount)
    implements Command<LoanOutcome> {

  @Override
  public LoanOutcome execute(Playing playing) throws CommandException {
    return playing.options().borrow(amount);
  }
}
