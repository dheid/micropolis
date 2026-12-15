package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class BudgetOptionsModelTest {
  private final CitySettings settings = new City(new Random(5)).getSettings();
  private final BudgetOptionsModel model = new BudgetOptionsModel(settings);

  @Test
  void pausesTheGame() {
    model.apply(model.isAutoBudget(), /* paused= */ true);

    assertThat(settings.getOptions().simSpeed()).isEqualTo(Speed.PAUSED);
  }

  @Test
  void resumesAPausedGameAtNormalSpeed() {
    settings.setSpeed(Speed.PAUSED);

    model.apply(model.isAutoBudget(), /* paused= */ false);

    assertThat(settings.getOptions().simSpeed()).isEqualTo(Speed.NORMAL);
  }

  @Test
  void switchesTheAutomaticBudget() {
    boolean before = model.isAutoBudget();

    model.apply(!before, model.isPaused());

    assertThat(settings.getOptions().autoBudget()).isEqualTo(!before);
  }

  @Test
  void keepsTheSpeedWhenNothingChanges() {
    settings.setSpeed(Speed.FAST);

    model.apply(model.isAutoBudget(), /* paused= */ false);

    assertThat(settings.getOptions().simSpeed()).isEqualTo(Speed.FAST);
  }
}
