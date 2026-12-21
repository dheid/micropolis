package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** What a session answers to a query about a zone whose trips drive along a road to a shop. */
class PlaytestRouteAnswerTest {

  private static final String MODERN = "{'command':'set','option':'MODERN_MODE','enabled':true}";
  private static final String HOME = "{'command':'tool','tool':'RESIDENTIAL','x':6,'y':5}";
  private static final String SHOP = "{'command':'tool','tool':'COMMERCIAL','x':10,'y':5}";
  private static final String ROAD =
      "{'command':'tool','tool':'ROADS','x':1,'y':7,'toX':14,'toY':7}";
  private static final String QUERY = "{'command':'query','x':6,'y':5}";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void countsTheTilesOfTheRouteOfAZone() throws CommandException {
    run(session, NEW_CITY, MODERN);

    assertThat(run(session, HOME, SHOP, ROAD, QUERY)).containsPattern("\"routeLength\":[1-9]");
  }

  @Test
  void leavesOutTheRouteInTheClassicMode() throws CommandException {
    run(session, NEW_CITY);

    assertThat(run(session, HOME, SHOP, ROAD, QUERY)).doesNotContain("routeLength");
  }
}
