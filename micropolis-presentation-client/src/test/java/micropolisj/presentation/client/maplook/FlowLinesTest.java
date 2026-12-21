package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FlowLinesTest {
  @ParameterizedTest
  @ValueSource(ints = {0, 39})
  void drawsNoDashesBelowTheMinimumDensity(int density) {
    assertThat(FlowLines.opacity(density)).isZero();
  }

  @Test
  void drawsDashesFromTheMinimumDensity() {
    assertThat(FlowLines.opacity(FlowLines.MIN_DENSITY)).isPositive();
  }

  @Test
  void packsTheDashesCloserWhereTheTrafficIsDenser() {
    assertThat(FlowLines.spacing(250)).isLessThan(FlowLines.spacing(100));
  }

  @Test
  void slowsTheDashesWhereTheTrafficJams() {
    assertThat(FlowLines.speed(250)).isLessThan(FlowLines.speed(130));
  }

  @Test
  void passesAWholeNumberOfCyclesInAPeriodThatMatchesTheSpeed() {
    float cycles = FlowLines.speed(130) / FlowLines.spacing(130) * FlowLines.PERIOD_SECONDS;

    assertThat(FlowLines.cyclesPerPeriod(130)).isEqualTo(Math.round(cycles));
  }

  @ParameterizedTest
  @ValueSource(ints = {40, 130, 255})
  void keepsTheCyclesWithinAByte(int density) {
    assertThat(FlowLines.cyclesPerPeriod(density)).isBetween(1, 255);
  }

  @Test
  void speedsTheDashesUpFromTheMinimumToTheFlowingTraffic() {
    assertThat(FlowLines.speed(130)).isGreaterThan(FlowLines.speed(FlowLines.MIN_DENSITY));
  }

  @ParameterizedTest
  @ValueSource(ints = {40, 130, 255})
  void keepsTheSpacingWithinTheScaleOfThePicture(int density) {
    assertThat(FlowLines.spacing(density)).isBetween(0f, FlowLines.MAX_SPACING);
  }

  @ParameterizedTest
  @ValueSource(ints = {40, 130, 255})
  void keepsTheSpeedWithinTheScaleOfThePicture(int density) {
    assertThat(FlowLines.speed(density)).isBetween(0f, FlowLines.MAX_SPEED);
  }
}
