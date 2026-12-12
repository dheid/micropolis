package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BudgetTimeTest {

  @Test
  void isNotDueInANewCity() {
    assertThat(TestTown.flatCity(1).isBudgetTime()).isFalse();
  }

  @Test
  void becomesDueWhileTheCityRuns() {
    Micropolis city = TestTown.flatCity(1);
    int step = 0;
    while (step < 10_000 && !city.isBudgetTime()) {
      city.animate();
      step++;
    }

    assertThat(city.isBudgetTime()).isTrue();
  }
}
