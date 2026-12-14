package micropolisj.playtest;

import static micropolisj.playtest.PlaytestCommands.FIRE_STATION;
import static micropolisj.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.playtest.PlaytestCommands.STATUS;
import static micropolisj.playtest.PlaytestCommands.UNCHANGED;
import static micropolisj.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** What a session tells about the state of the city. */
class PlaytestStatusTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void statusShowsOnlyWhatChangedSinceTheLastAnswer() throws CommandException {
    assertThat(run(session, NEW_CITY, STATUS)).isEqualTo(UNCHANGED);
  }

  @Test
  void aChangeIsReportedOnce() throws CommandException {
    run(session, NEW_CITY_7, FIRE_STATION);

    assertThat(run(session, STATUS)).isEqualTo(UNCHANGED);
  }

  @Test
  void theFirstAnswerGivesTheShortStatus() throws CommandException {
    assertThat(run(session, NEW_CITY))
        .isEqualTo(
            "{\"changes\":{\"date\":\"1900-01\",\"funds\":20000,\"population\":0,"
                + "\"demand\":{\"residential\":0,\"commercial\":0,\"industrial\":0},"
                + "\"problems\":[],\"unpowered\":0}}");
  }

  @Test
  void theFullStatusStaysWithinAboutTwoHundredTokens() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'step','steps':5000,'stops':[]}", FULL_STATUS))
        .hasSizeLessThan(800);
  }
}
