package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** What a session answers to queries and how short it is. */
class PlaytestAnswerTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void queriesAZone() throws CommandException {
    run(session, NEW_CITY);

    assertThat(run(session, "{'command':'query','x':10,'y':10}"))
        .contains("\"building\":\"", "\"landValue\":\"SLUM\"", "\"pollution\":\"");
  }

  @Test
  void namesWhyAZoneWithoutPowerDoesNotWork() throws CommandException {
    run(session, NEW_CITY);

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'RESIDENTIAL','x':10,'y':10}",
                "{'command':'query','x':10,'y':10}"))
        .contains("\"causes\":[\"NO_POWER\"");
  }

  @Test
  void leavesOutTheCausesWhereNothingIsWrong() throws CommandException {
    run(session, NEW_CITY);

    assertThat(run(session, "{'command':'query','x':10,'y':10}")).doesNotContain("causes");
  }

  @Test
  void theOverviewOfTheWholeMapIsSmall() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'map'}"))
        .contains("\"scale\":4")
        .hasSizeLessThan(1500);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{'command':'map','x':0,'y':0,'width':120,'height':13}",
        "{'command':'map','x':0,'y':0,'width':16,'height':100}",
        "{'command':'help'}"
      })
  void theLargestAnswersStayWithinTheLimit(String command) throws CommandException {
    assertThat(run(session, NEW_CITY, command)).hasSizeLessThanOrEqualTo(2500);
  }

  @Test
  void aMapSectionExplainsItsCharacters() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'map','x':0,'y':0,'width':10,'height':2}"))
        .contains("\"legend\":{\".\":\"dirt\",\"~\":\"water\"");
  }

  @Test
  void evaluatesTheCity() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'eval'}"))
        .contains("\"score\":", "\"sizeClass\":\"VILLAGE\"");
  }

  @Test
  void helpListsTheCommandsWithTheirArguments() throws CommandException {
    assertThat(run(session, "{'command':'help'}"))
        .contains(
            "{\"command\":\"new\",\"seed\":42,\"difficulty\":\"EASY\"}", "\"command\":\"step\"");
  }

  @Test
  void anOptionalArgumentIsForgottenAfterItsCommand() throws CommandException {
    assertThat(
            run(
                session,
                NEW_CITY,
                "{'command':'map','x':0,'y':0,'width':1,'height':1}",
                "{'command':'map'}"))
        .contains("\"scale\":4");
  }

  @Test
  void helpNamesTheProtocolVersion() throws CommandException {
    assertThat(run(session, "{'command':'help'}")).startsWith("{\"protocol\":4,");
  }
}
