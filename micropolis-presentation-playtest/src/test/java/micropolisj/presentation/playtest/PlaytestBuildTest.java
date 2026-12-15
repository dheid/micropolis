package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.AUTOBUDGET_ON;
import static micropolisj.presentation.playtest.PlaytestCommands.FIRE_STATION;
import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The commands that change the city. */
class PlaytestBuildTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void buildsAlongADrag() throws CommandException {
    run(session, NEW_CITY_7);

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'ROADS','x':0,'y':0,'toX':20,'toY':0}",
                "{'command':'map','x':0,'y':0,'width':21,'height':1}"))
        .contains("\"rows\":[\"" + "=".repeat(21) + "\"]");
  }

  @Test
  void chargesForATool() throws CommandException {
    run(session, NEW_CITY_7);

    assertThat(run(session, FIRE_STATION))
        .isEqualTo("{\"outcome\":\"SUCCESS\",\"changes\":{\"funds\":19500}}");
  }

  @Test
  void warnsAboutMissingPower() throws CommandException {
    run(session, NEW_CITY_7, AUTOBUDGET_ON);

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'RESIDENTIAL','x':2,'y':2}",
                "{'command':'tool','tool':'ROADS','x':0,'y':4,'toX':9,'toY':4}",
                "{'command':'step','steps':200,'stops':[]}"))
        .contains("\"event\":\"NEED_");
  }

  @Test
  void buildsARectangleOfZones() throws CommandException {
    run(session, NEW_CITY_7);

    assertThat(run(session, "{'command':'tool','tool':'RESIDENTIAL','x':2,'y':2,'toX':7,'toY':2}"))
        .isEqualTo("{\"outcome\":\"SUCCESS\",\"changes\":{\"funds\":19796}}");
  }

  @Test
  void setsTaxAndFunding() throws CommandException {
    run(
        session,
        NEW_CITY,
        "{'command':'tax','percent':12}",
        "{'command':'funding','department':'ROAD','percent':50}");

    assertThat(run(session, "{'command':'budget'}"))
        .contains("\"taxPercent\":12", "\"roads\":{\"percent\":50");
  }

  @Test
  void switchesOptions() throws CommandException {
    run(
        session,
        NEW_CITY,
        AUTOBUDGET_ON,
        "{'command':'set','option':'AUTOBULLDOZE','enabled':false}");

    assertThat(run(session, FULL_STATUS)).contains("\"autoBudget\":true", "\"autoBulldoze\":false");
  }

  @Test
  void namesTheDifficultyInsteadOfItsNumber() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'difficulty','difficulty':'HARD'}"))
        .isEqualTo("{\"difficulty\":\"HARD\"}");
  }

  @ParameterizedTest
  @ValueSource(strings = {"FIRE", "FLOOD", "MONSTER", "TORNADO", "EARTHQUAKE"})
  void invokesDisasters(String disaster) throws CommandException {
    run(session, NEW_CITY);

    assertThat(run(session, "{'command':'disaster','disaster':'" + disaster + "'}"))
        .contains("\"changes\":{");
  }
}
