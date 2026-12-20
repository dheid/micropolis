package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** A scenario of the game, started with the command {@code scenario}. */
class PlaytestScenarioGameTest {

  private static final String BERN = "{'command':'scenario','seed':1,'name':'BERN'}";
  private static final String SAN_FRANCISCO =
      "{'command':'scenario','seed':1,'name':'SAN_FRANCISCO'}";

  private final PlaytestSession session = new PlaytestSession(10_000);

  @Test
  void startsBernInItsYearWithItsFunds() throws CommandException {
    String status = run(session, BERN, FULL_STATUS);

    assertThat(status).contains("\"date\":\"1965-01\"", "\"funds\":20000");
  }

  @Test
  void theStatusNamesTheScenarioAndTheWeeksLeft() throws CommandException {
    String status = run(session, BERN, FULL_STATUS);

    assertThat(status).contains("\"scenario\":{\"name\":\"BERN\",\"weeksLeft\":480}");
  }

  @Test
  void theWeeksLeftCountDown() throws CommandException {
    String status = run(session, BERN, "{'command':'step','steps':160,'stops':[]}", FULL_STATUS);

    assertThat(status).contains("\"weeksLeft\":470");
  }

  @Test
  void theStatusTellsTheVerdictAfterTheDeadline() throws CommandException {
    String status =
        run(session, SAN_FRANCISCO, "{'command':'step','steps':3900,'stops':[]}", FULL_STATUS);

    assertThat(status).contains("\"weeksLeft\":0,\"verdict\":\"lost\"");
  }

  @Test
  void aNewCityHasNoScenario() throws CommandException {
    String status = run(session, BERN, PlaytestCommands.NEW_CITY, FULL_STATUS);

    assertThat(status).doesNotContain("scenario");
  }

  @Test
  void aForecastRunsInTheScenarioOfTheSession() throws CommandException {
    String forecast =
        run(session, BERN, "{'command':'forecast','tool':'ROADS','x':2,'y':2,'steps':1}");

    assertThat(forecast).contains("difference");
  }

  @Test
  void rejectsAnUnknownScenario() {
    assertThatThrownBy(() -> run(session, "{'command':'scenario','seed':1,'name':'ATLANTIS'}"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("\"name\" must be one of");
  }
}
