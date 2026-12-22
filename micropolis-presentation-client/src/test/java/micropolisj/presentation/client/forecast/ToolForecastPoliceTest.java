package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.forecast.ForecastTown.BESIDE_THE_ZONES;
import static micropolisj.presentation.client.forecast.ForecastTown.forecast;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.INTEGER;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class ToolForecastPoliceTest {
  private static final int YEAR = 48;

  @Test
  void seesLessCrimeAroundAPoliceStation() {
    ForecastOutcome outcome =
        forecast(
            Runnable::run,
            new ForecastTown().connected().moment(),
            MicropolisTool.POLICE,
            BESIDE_THE_ZONES,
            YEAR);

    assertThat(outcome.around().crime())
        .returns(true, Difference::clear)
        .extracting(Difference::median, as(INTEGER))
        .isNegative();
  }
}
