package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StageLightsTest {
  private static final int STEP_MILLIS = 250;

  private static IntStream times() {
    return IntStream.iterate(0, t -> t < StageLights.CYCLE_MILLIS, t -> t + STEP_MILLIS);
  }

  @Test
  void showsNoBeamByDay() {
    assertThat(StageLights.beams(/* isNight= */ false)).isZero();
  }

  @Test
  void showsThreeBeamsAtNight() {
    assertThat(StageLights.beams(/* isNight= */ true)).isEqualTo(3);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2})
  void keepsABeamBetweenItsTwoAngles(int beam) {
    assertThat(times().mapToDouble(t -> StageLights.angle(beam, t)).summaryStatistics())
        .satisfies(angles ->
            assertThat(new double[] {angles.getMin(), angles.getMax()})
                .containsExactly(
                    new double[] {StageLights.minAngle(beam), StageLights.maxAngle(beam)},
                    offset(0.01)));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2})
  void comesBackToWhereItStartedAfterTheCycle(int beam) {
    assertThat(StageLights.angle(beam, StageLights.CYCLE_MILLIS))
        .isCloseTo(StageLights.angle(beam, 0), offset(1e-9));
  }

  @Test
  void givesEachBeamAColorOfItsOwn() {
    assertThat(IntStream.range(0, 3).map(StageLights::color).distinct().count()).isEqualTo(3);
  }
}
