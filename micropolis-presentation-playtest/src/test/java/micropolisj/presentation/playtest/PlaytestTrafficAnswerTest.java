package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** What a session answers to a query about the traffic of a road. */
class PlaytestTrafficAnswerTest {

  private static final String MODERN = "{'command':'set','option':'MODERN_MODE','enabled':true}";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void namesTheTrafficOfARoad() throws CommandException {
    run(session, NEW_CITY, MODERN);

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'ROADS','x':10,'y':10}",
                "{'command':'query','x':10,'y':10}"))
        .contains("\"traffic\":\"NONE\"");
  }

  @Test
  void leavesOutTheTrafficOfARoadInTheClassicMode() throws CommandException {
    run(session, NEW_CITY);

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'ROADS','x':10,'y':10}",
                "{'command':'query','x':10,'y':10}"))
        .doesNotContain("traffic");
  }

  @Test
  void leavesOutTheTrafficWhereThereIsNoRoad() throws CommandException {
    run(session, NEW_CITY, MODERN);

    assertThat(run(session, "{'command':'query','x':10,'y':10}")).doesNotContain("traffic");
  }
}
