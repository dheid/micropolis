package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.ForecastFixture.FORECAST_300;
import static micropolisj.presentation.playtest.ForecastFixture.TOWN;
import static micropolisj.presentation.playtest.ForecastFixture.fundsDifference;
import static micropolisj.presentation.playtest.ForecastFixture.fundsWithMinusWithout;
import static micropolisj.presentation.playtest.ForecastFixture.json;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** What a forecast answers, and what it refuses. */
class PlaytestForecastAnswerTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void theDifferenceIsTheFutureWithTheActionMinusTheOneWithout() throws CommandException {
    run(session, TOWN);
    JsonNode forecast = json(run(session, FORECAST_300));

    assertThat(fundsDifference(forecast)).isEqualTo(fundsWithMinusWithout(forecast));
  }

  @Test
  void anActionThatCostsMoneyShowsInTheDifference() throws CommandException {
    run(session, TOWN);

    assertThat(fundsDifference(json(run(session, FORECAST_300)))).isNegative();
  }

  @Test
  void answersWithTheOutcomeOfTheAction() throws CommandException {
    run(session, TOWN);

    assertThat(json(run(session, FORECAST_300)).get("outcome").asString()).isEqualTo("SUCCESS");
  }

  @Test
  void needsACity() {
    assertThatThrownBy(() -> run(session, FORECAST_300)).hasMessageContaining("no city yet");
  }

  @Test
  void rejectsAForecastBeyondTheLongestHorizon() {
    assertThatThrownBy(() ->
            run(
                session,
                NEW_CITY,
                "{'command':'forecast','tool':'POLICE','x':63,'y':53,'steps':10001}"))
        .hasMessageContaining("10001");
  }
}
