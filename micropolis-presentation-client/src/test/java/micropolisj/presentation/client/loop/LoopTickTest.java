package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LoopTickTest {

  @ParameterizedTest
  @CsvSource({
    "FAST, 0, 25, 1",
    "FAST, 25, 25, 1",
    "FAST, 40, 50, 2",
    "FAST, 50, 50, 2",
    "FAST, 100, 100, 4",
    "SUPER_FAST, 0, 25, 5",
    "SUPER_FAST, 50, 50, 10",
    "SUPER_FAST, 100, 100, 20",
    "NORMAL, 100, 125, 1",
    "SUPER_SLOW, 100, 2500, 1"
  })
  void scalesPeriodAndStepsByTheSameFactor(
      Speed speed, int minimumPeriodMillis, int periodMillis, int steps) {
    assertThat(LoopTick.forSpeed(speed, minimumPeriodMillis))
        .isEqualTo(new LoopTick(periodMillis, steps));
  }

  @Test
  void rejectsANegativeMinimum() {
    assertThatThrownBy(() -> LoopTick.forSpeed(Speed.FAST, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
