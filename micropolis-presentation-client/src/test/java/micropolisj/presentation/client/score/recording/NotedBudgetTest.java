package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.presentation.client.budget.BudgetForm;
import org.junit.jupiter.api.Test;

class NotedBudgetTest {
  private final PlayedTown played = new PlayedTown();
  private final BudgetForm budget = played.openBudget();

  @Test
  void notesTheCompleteRatesAfterAChange() {
    budget.model().chooseTaxRate(12);

    assertThat(played.getTown().moves()).containsExactly(new RatesMove(12, 1, 1, 1));
  }

  @Test
  void notesTheRatesThatTakingBackBringsAgain() {
    budget.model().fundRoads(50);

    budget.model().cancel();

    assertThat(played.getTown().moves())
        .containsExactly(new RatesMove(7, 0.5, 1, 1), new RatesMove(7, 1, 1, 1));
  }

  @Test
  void notesOnlyTheAmountTheCreditStillGave() {
    played.getCity().getBudget().getLoan().borrow(9_500);

    budget.loan().borrow();

    assertThat(played.getTown().moves()).containsExactly(new LoanMove(500));
  }

  @Test
  void notesARepaymentAsANegativeAmount() {
    played.getCity().getBudget().getLoan().borrow(400);

    budget.loan().repay();

    assertThat(played.getTown().moves()).containsExactly(new LoanMove(-400));
  }
}
