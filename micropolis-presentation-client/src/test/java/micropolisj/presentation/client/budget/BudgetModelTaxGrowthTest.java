package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BudgetModelTaxGrowthTest {
  private final RecordingBudget budget = new RecordingBudget();

  private BudgetModel model(GameMode mode, int gameLevel) {
    CitySettings settings = new City(new Random(1)).getSettings();
    settings.setMode(mode);
    settings.setGameLevel(gameLevel);
    return new BudgetModel(budget, budget::forecast, settings::getOptions);
  }

  @ParameterizedTest
  @CsvSource({"0, DRAWS_STRONGLY", "7, NEUTRAL", "9, HOLDS_BACK", "12, HOLDS_BACK_STRONGLY"})
  void tellsHowTheChosenRateMovesTheGrowth(int taxRate, TaxGrowth growth) {
    BudgetModel model = model(GameMode.MODERN, 0);

    model.chooseTaxRate(taxRate);

    assertThat(model.getTaxGrowth()).contains(growth);
  }

  @Test
  void countsTheGameLevel() {
    assertThat(model(GameMode.MODERN, 2).getTaxGrowth()).contains(TaxGrowth.HOLDS_BACK);
  }

  @Test
  void tellsNothingInTheClassicMode() {
    assertThat(model(GameMode.CLASSIC, 0).getTaxGrowth()).isEmpty();
  }
}
