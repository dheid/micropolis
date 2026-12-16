package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BudgetTimeTest {

  @Test
  void isNotDueInANewCity() {
    assertThat(TownFixture.flatCity(1).getSimulation().time().isBudgetTime()).isFalse();
  }

  @Test
  void becomesDueWhileTheCityRuns() {
    City city = TownFixture.flatCity(1);
    int step = 0;
    while (step < 10_000 && !city.getSimulation().time().isBudgetTime()) {
      city.getSimulation().step().animate();
      step++;
    }

    assertThat(city.getSimulation().time().isBudgetTime()).isTrue();
  }
}
