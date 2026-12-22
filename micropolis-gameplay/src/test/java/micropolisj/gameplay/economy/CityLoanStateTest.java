package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

class CityLoanStateTest {

  private final AtomicBoolean rule = new AtomicBoolean(true);
  private final CityLoan loan = new CityLoan(new CityBudget(), rule::get, () -> {});

  private CityLoan restored() {
    StateCursor writing = StateCursor.writing();
    loan.sync(writing);
    CityLoan copy = new CityLoan(new CityBudget(), rule::get, () -> {});
    copy.sync(StateCursor.reading(writing.written(), StateLayout.CURRENT));
    return copy;
  }

  @Test
  void aCheckpointRestoresTheDebt() {
    loan.borrow(3_000);

    assertThat(restored().getDebt()).isEqualTo(3_000);
  }

  @Test
  void aCheckpointRestoresTheInterestOfTheYear() {
    loan.borrow(3_000);
    IntStream.range(0, 24).forEach(week -> loan.accrueWeek());

    assertThat(restored().getInterestDue()).isEqualTo(150);
  }

  @Test
  void aDebtKeepsCostingInterestWhileTheRuleIsOff() {
    loan.borrow(3_000);
    rule.set(false);
    IntStream.range(0, TaxCollector.TAXFREQ).forEach(week -> loan.accrueWeek());

    assertThat(loan.chargeInterest(10_000)).isEqualTo(300);
  }
}
