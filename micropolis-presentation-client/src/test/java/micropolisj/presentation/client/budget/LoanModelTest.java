package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.Test;

class LoanModelTest {
  private final LoanFixture fixture = new LoanFixture();
  private final City city = fixture.getCity();

  @Test
  void isShownWhileTheRuleIsOn() {
    fixture.modern(true);

    assertThat(fixture.model().isShown()).isTrue();
  }

  @Test
  void isHiddenInAClassicCity() {
    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(fixture.model().isShown()).isFalse();
  }

  @Test
  void isHiddenWithTheRuleOffAndNoDebt() {
    fixture.modern(false);

    assertThat(fixture.model().isShown()).isFalse();
  }

  @Test
  void isShownWithTheRuleOffWhileThereIsDebt() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(2_000);
    fixture.modern(false);

    assertThat(fixture.model().isShown()).isTrue();
  }

  @Test
  void showsTheCreditLimitWithoutDebt() {
    fixture.modern(true);

    assertThat(fixture.model().getAvailableCreditText()).isEqualTo(GameFormats.funds(10_000));
  }

  @Test
  void showsTheDebt() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(2_500);

    assertThat(fixture.model().getDebtText()).isEqualTo(GameFormats.funds(2_500));
  }

  @Test
  void showsTheInterestOfTheYear() {
    fixture.modern(true);

    assertThat(fixture.model().getInterestDueText()).isEqualTo(GameFormats.funds(0));
  }

  @Test
  void namesTheYearlyRate() {
    assertThat(LoanModel.getInterestPercent()).isEqualTo(CityLoan.INTEREST_PERCENT);
  }

  @Test
  void namesTheStepOfTheButtons() {
    assertThat(LoanModel.getStepText()).isEqualTo(GameFormats.funds(1_000));
  }
}
