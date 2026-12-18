package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class BudgetFormTest {
  private final City city = new City(new Random(5));

  private BudgetForm form() {
    return BudgetForm.from(city.getBudget(), city.getBudgetNumbers(), city.getSettings());
  }

  @Test
  void showsTheTaxRateOfTheCity() {
    assertThat(form().model().getTaxRate()).isEqualTo(city.getBudget().getCityTax());
  }

  @Test
  void showsTheOptionsOfTheCity() {
    assertThat(form().options().isAutoBudget())
        .isEqualTo(city.getSettings().getOptions().autoBudget());
  }

  @Test
  void showsTheBalanceOfTheCity() {
    assertThat(form().model().getBalance().years()).isNotEmpty();
  }
}
