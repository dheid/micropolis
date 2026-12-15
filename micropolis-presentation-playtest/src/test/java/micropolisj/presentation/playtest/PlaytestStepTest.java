package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.AUTOBUDGET_ON;
import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.STEP_TO_BUDGET;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** The steps of a session and what stops them. */
class PlaytestStepTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void advancesExactlyTheRequestedSteps() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'step','steps':100,'stops':[]}"))
        .startsWith("{\"steps\":100,\"stoppedBy\":\"DONE\"");
  }

  @Test
  void splittingSteppingDoesNotChangeTheCity() throws CommandException {
    String once = run(session, NEW_CITY, "{'command':'step','steps':1920,'stops':[]}", FULL_STATUS);

    String split =
        run(
            new PlaytestSession(10_000),
            NEW_CITY,
            "{'command':'step','steps':1,'stops':[]}",
            "{'command':'step','steps':1919,'stops':[]}",
            FULL_STATUS);

    assertThat(split).isEqualTo(once);
  }

  @Test
  void stopsWhenTheBudgetIsDue() throws CommandException {
    assertThat(run(session, NEW_CITY, STEP_TO_BUDGET))
        .contains("\"stoppedBy\":\"BUDGET\"", "\"taxPercent\":7");
  }

  @Test
  void goesOnAfterTheBudgetStop() throws CommandException {
    run(session, NEW_CITY, STEP_TO_BUDGET);

    assertThat(run(session, "{'command':'step','steps':20,'stops':['BUDGET']}"))
        .startsWith("{\"steps\":20,\"stoppedBy\":\"DONE\"");
  }

  @Test
  void stopsOnADisaster() throws CommandException {
    run(
        session,
        NEW_CITY,
        "{'command':'tool','tool':'POWERPLANT','x':60,'y':50}",
        "{'command':'disaster','disaster':'EARTHQUAKE'}");

    assertThat(
            run(
                session,
                NEW_CITY,
                "{'command':'set','option':'DISASTERS','enabled':true}",
                "{'command':'step','steps':40000,'stops':['DISASTER']}"))
        .contains("\"stoppedBy\":\"DISASTER\"");
  }

  @Test
  void stopsWhenTheCityWarns() throws CommandException {
    assertThat(run(session, NEW_CITY, "{'command':'step','steps':5000,'stops':['WARNING']}"))
        .contains("\"stoppedBy\":\"WARNING\"", "\"event\":\"NEED_RES\"");
  }

  @Test
  void neverExceedsTheStepLimit() throws CommandException {
    PlaytestSession limited = new PlaytestSession(10);

    assertThat(run(limited, NEW_CITY, "{'command':'step','steps':50,'stops':[]}"))
        .startsWith("{\"steps\":10,\"stoppedBy\":\"STEP_LIMIT\"");
  }

  @Test
  void reportsTheReachedStepLimit() throws CommandException {
    PlaytestSession limited = new PlaytestSession(10);
    run(limited, NEW_CITY, "{'command':'step','steps':10,'stops':[]}");

    assertThat(limited.isStepLimitReached()).isTrue();
  }

  @Test
  void stopsWhenTheMoneyRunsOut() throws CommandException {
    run(
        session,
        "{'command':'new','seed':7,'difficulty':'HARD'}",
        AUTOBUDGET_ON,
        "{'command':'tax','percent':0}");
    for (int station = 0; station < 9; station++) {
      run(
          session,
          "{'command':'tool','tool':'POLICE','x':"
              + (1 + station % 4 * 3)
              + ",'y':"
              + (1 + station / 4 * 3)
              + "}");
    }

    assertThat(run(session, "{'command':'step','steps':5000,'stops':['FUNDS']}"))
        .contains("\"stoppedBy\":\"FUNDS\"", "\"funds\":0");
  }
}
