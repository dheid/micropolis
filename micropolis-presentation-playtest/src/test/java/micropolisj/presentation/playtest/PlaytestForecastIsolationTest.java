package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.ForecastFixture.FORECAST_300;
import static micropolisj.presentation.playtest.ForecastFixture.STEP_300;
import static micropolisj.presentation.playtest.ForecastFixture.TOWN;
import static micropolisj.presentation.playtest.ForecastFixture.townThen;
import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** A forecast leaves the session as it was. */
class PlaytestForecastIsolationTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void theCityOfTheSessionStaysAsItWas() throws CommandException {
    run(session, TOWN);
    String before = run(session, FULL_STATUS);

    run(session, FORECAST_300);

    assertThat(run(session, FULL_STATUS)).isEqualTo(before);
  }

  @Test
  void theSessionGoesOnAsIfItWasNeverAskedForAForecast() throws CommandException {
    run(session, TOWN);
    run(session, FORECAST_300, STEP_300);

    assertThat(run(session, FULL_STATUS)).isEqualTo(run(townThen(STEP_300), FULL_STATUS));
  }

  @Test
  void forecastsDoNotCountAsStepsOfTheSession() throws CommandException {
    run(session, NEW_CITY, FORECAST_300);

    assertThat(session.stepsTaken()).isZero();
  }
}
