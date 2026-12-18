package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatusBarModelTest {
  private final City city = new City(new Random(1));
  private final StatusBarModel model = new StatusBarModel();

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void showsTheFundsOfTheBudget() {
    model.showFunds(city.getBudget());

    assertThat(model.getFunds()).isEqualTo("$" + city.getBudget().getTotalFunds());
  }

  @Test
  void showsTheCashFlowWithASign() {
    model.showFunds(city.getBudget());

    assertThat(model.getCashFlow()).contains("$0");
  }

  @Test
  void showsThePopulation() {
    model.showCensus(city.getSimulation().time(), 12_345);

    assertThat(model.getPopulation()).isEqualTo("12,345");
  }

  @Test
  void showsTheDateOfTheCity() {
    model.showCensus(city.getSimulation().time(), 0);

    assertThat(model.getDate()).isNotEmpty();
  }

  @Test
  void showsTheNameOfTheCity() {
    model.showName(Optional.of("Bruce"));

    assertThat(model.getCityName()).isEqualTo("Bruce");
  }

  @Test
  void hasNoNameForACityWithoutOne() {
    model.showName(Optional.of("Bruce"));
    model.showName(Optional.empty());

    assertThat(model.getCityName()).isEmpty();
  }

  @Test
  void showsTheChosenSpeed() {
    model.showSpeed(Speed.FAST, /* waiting= */ false);

    assertThat(model.getSpeed()).isEqualTo(Speed.FAST);
  }

  @Test
  void showsThePauseWhileTheGameWaits() {
    model.showSpeed(Speed.FAST, /* waiting= */ true);

    assertThat(model.getSpeed()).isEqualTo(Speed.PAUSED);
  }
}
