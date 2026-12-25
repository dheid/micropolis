package micropolisj.presentation.client.score.recording;

import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.PlayerMove;

/** The loan of the played city, which notes the amount that really changed hands. */
@RequiredArgsConstructor
final class NotedLoan implements LoanControl {
  private final LoanControl loan;
  private final Consumer<PlayerMove> notes;

  @Override
  public void borrow(int amount) {
    change(() -> loan.borrow(amount));
  }

  @Override
  public void repay(int amount) {
    change(() -> loan.repay(amount));
  }

  @Override
  public int getDebt() {
    return loan.getDebt();
  }

  @Override
  public int getAvailableCredit() {
    return loan.getAvailableCredit();
  }

  @Override
  public int getInterestDue() {
    return loan.getInterestDue();
  }

  private void change(Runnable payment) {
    int before = loan.getDebt();
    payment.run();
    int paid = loan.getDebt() - before;
    if (paid != 0) {
      notes.accept(new LoanMove(paid));
    }
  }
}
