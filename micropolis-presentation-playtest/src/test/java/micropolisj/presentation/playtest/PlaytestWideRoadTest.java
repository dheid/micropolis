package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** A wide road shows on the map with a sign of its own (#1144). */
class PlaytestWideRoadTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void marksAWideRoadOnTheMap() throws CommandException {
    run(session, NEW_CITY_7, "{'command':'set','option':'MODERN_MODE','enabled':true}");

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'WIDE_ROADS','x':10,'y':10,'toX':12,'toY':10}",
                "{'command':'map','x':10,'y':10,'width':3,'height':1}"))
        .contains("\"###\"");
  }
}
