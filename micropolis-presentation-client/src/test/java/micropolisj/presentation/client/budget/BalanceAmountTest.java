package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class BalanceAmountTest {

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void incomeIsAGain() {
    assertThat(BalanceAmount.income(5).tone()).isEqualTo(AmountTone.GAIN);
  }

  @Test
  void anExpenseIsALoss() {
    assertThat(BalanceAmount.expense(5).tone()).isEqualTo(AmountTone.LOSS);
  }

  @Test
  void anExpenseCarriesAMinusSign() {
    assertThat(BalanceAmount.expense(5).text()).isEqualTo(GameFormats.fundsChange(-5));
  }

  @Test
  void aNegativeExpenseIsAGain() {
    assertThat(BalanceAmount.expense(-5).tone()).isEqualTo(AmountTone.GAIN);
  }

  @Test
  void nothingIsNeutral() {
    assertThat(BalanceAmount.income(0).tone()).isEqualTo(AmountTone.NEUTRAL);
  }

  @Test
  void cashHasNoSign() {
    assertThat(BalanceAmount.cash(5).text()).isEqualTo(GameFormats.funds(5));
  }
}
