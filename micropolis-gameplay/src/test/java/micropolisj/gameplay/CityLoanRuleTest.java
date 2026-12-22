package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The loan of a city follows the rule {@link CityRule#MUNICIPAL_LOAN} of the modern mode. */
class CityLoanRuleTest {

  private final City city = TownFixture.flatCity(1);

  @Test
  void aModernCityLendsMoney() {
    city.getSettings().setMode(GameMode.MODERN);

    city.getBudget().getLoan().borrow(3_000);

    assertThat(city.getBudget().getLoan().getDebt()).isEqualTo(3_000);
  }

  @Test
  void aClassicCityLendsNothing() {
    city.getSettings().setMode(GameMode.CLASSIC);

    city.getBudget().getLoan().borrow(3_000);

    assertThat(city.getBudget().getLoan().getDebt()).isZero();
  }

  @Test
  void aModernCityWithTheRuleOffLendsNothing() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ false);

    city.getBudget().getLoan().borrow(3_000);

    assertThat(city.getBudget().getLoan().getDebt()).isZero();
  }

  @Test
  void aDebtCanBeRepaidAfterTheRuleWasSwitchedOff() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getBudget().getLoan().borrow(3_000);
    city.getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ false);

    city.getBudget().getLoan().repay(1_000);

    assertThat(city.getBudget().getLoan().getDebt()).isEqualTo(2_000);
  }

  @Test
  void aRestoredCheckpointBringsBackTheDebtOfThatMoment() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getBudget().getLoan().borrow(3_000);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    city.getBudget().getLoan().borrow(2_000);

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(city.getBudget().getLoan().getDebt()).isEqualTo(3_000);
  }
}
