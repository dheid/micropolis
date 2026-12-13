package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class SimulationClockTest {

  private final SimulationClock clock = new SimulationClock();

  @Test
  void everySecondAnimationFrameIsASimulationStep() {
    assertThat(IntStream.range(0, 4).mapToObj(i -> clock.animate()))
        .containsExactly(false, true, false, true);
  }

  @Test
  void theStepsOfACycleAreNumberedUpToFifteen() {
    assertThat(IntStream.range(0, 17).map(i -> clock.step()).skip(14)).containsExactly(15, 0, 1);
  }

  @Test
  void beginningAWeekAdvancesTheCityTime() {
    clock.setCityTime(47);

    clock.beginWeek();

    assertThat(clock.getCityTime()).isEqualTo(48);
  }

  @Test
  void theWeekCycleStartsOverAfter1024Weeks() {
    IntStream.range(0, 1025).forEach(i -> clock.beginWeek());

    assertThat(clock.getScycle()).isEqualTo(1);
  }

  @Test
  void isBudgetTimeBeforeTheStatisticsStepOfATaxWeek() {
    clock.setCityTime(48);
    IntStream.range(0, 9).forEach(i -> clock.step());
    clock.animate();

    assertThat(clock.isBudgetTime(48)).isTrue();
  }

  @Test
  void isNoBudgetTimeAtTheFoundingOfTheCity() {
    IntStream.range(0, 9).forEach(i -> clock.step());
    clock.animate();

    assertThat(clock.isBudgetTime(48)).isFalse();
  }
}
