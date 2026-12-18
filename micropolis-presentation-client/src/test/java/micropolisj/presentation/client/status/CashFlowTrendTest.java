package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CashFlowTrendTest {
  private final StatusBarModel model = new StatusBarModel();

  @Test
  void tellsAGain() {
    model.showFunds(new FakeBudget(1200));

    assertThat(model.getCashFlowTrend()).isEqualTo(1);
  }

  @Test
  void tellsALoss() {
    model.showFunds(new FakeBudget(-300));

    assertThat(model.getCashFlowTrend()).isEqualTo(-1);
  }

  @Test
  void tellsUnchangedFunds() {
    model.showFunds(new FakeBudget(0));

    assertThat(model.getCashFlowTrend()).isZero();
  }
}
