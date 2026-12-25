package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.AUTOBUDGET_ON;
import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.presentation.playtest.check.Check;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Severity;
import micropolisj.presentation.playtest.command.LoadCommand;
import micropolisj.presentation.playtest.command.SaveCommand;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A session founds, saves and describes cities. */
class PlaytestSessionTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void aHealthyCityGivesNoFindings() throws CommandException {
    run(
        session,
        NEW_CITY,
        "{'command':'step','steps':5,'stops':[]}",
        "{'command':'tool','tool':'POWERPLANT','x':2,'y':2}",
        "{'command':'step','steps':2000,'stops':[]}");

    assertThat(session.findings().all())
        .filteredOn(finding -> finding.severity() != Severity.ANOMALY)
        .isEmpty();
  }

  @Test
  void flagsAStepThatTakesMuchTooLong() throws CommandException {
    AtomicLong clock = new AtomicLong();
    PlaytestSession slow =
        new PlaytestSession(10, new Findings(), () -> clock.addAndGet(1_000_000_000L));

    run(slow, NEW_CITY, "{'command':'step','steps':1,'stops':[]}");

    assertThat(slow.findings().all()).extracting(Finding::check).containsExactly(Check.SLOW_STEP);
  }

  @Test
  void foundsACityWithTheFundsOfItsLevel() throws CommandException {
    assertThat(run(session, "{'command':'new','seed':42,'difficulty':'HARD'}"))
        .contains("\"date\":\"1900-01\"", "\"funds\":5000");
  }

  @Test
  void sameSeedGivesTheSameMap() throws CommandException {
    String first = run(session, NEW_CITY, "{'command':'map'}");

    assertThat(run(new PlaytestSession(10), NEW_CITY, "{'command':'map'}")).isEqualTo(first);
  }

  @Test
  void savedCityLoadsAgain(@TempDir Path folder) throws CommandException {
    Path file = folder.resolve("my city.cty");
    run(
        session,
        NEW_CITY,
        "{'command':'step','steps':100,'stops':[]}",
        // a Windows path needs the escaping of JSON
        Protocol.JSON.writeValueAsString(new SaveCommand(file.toString())));
    String saved = run(session, FULL_STATUS);

    assertThat(
            run(
                new PlaytestSession(10),
                Protocol.JSON.writeValueAsString(new LoadCommand(1, file.toString())),
                FULL_STATUS))
        // a city file does not keep what holds the demand back
        .isEqualTo(
            saved
                .replaceAll(
                    "\"demandBrakes\":\\{[^}]*}",
                    "\"demandBrakes\":"
                        + "{\"residential\":\"NONE\",\"commercial\":\"NONE\",\"industrial\":\"NONE\"}")
                // a city file keeps no run, so a loaded city has none
                .replaceAll(",\"run\":\\{[^}]*}", ""));
  }

  @Test
  void playsACityThroughSeveralYearsReproducibly() throws CommandException {
    List<String> commands =
        List.of(
            "{'command':'new','seed':7,'difficulty':'EASY'}",
            AUTOBUDGET_ON,
            "{'command':'tool','tool':'POWERPLANT','x':2,'y':2}",
            "{'command':'tool','tool':'WIRE','x':5,'y':3,'toX':13,'toY':3}",
            "{'command':'tool','tool':'ROADS','x':1,'y':7,'toX':14,'toY':7}",
            "{'command':'tool','tool':'RESIDENTIAL','x':6,'y':5}",
            "{'command':'tool','tool':'COMMERCIAL','x':10,'y':5}",
            "{'command':'tool','tool':'INDUSTRIAL','x':13,'y':5}",
            "{'command':'step','steps':1920,'stops':[]}",
            "{'command':'tax','percent':9}",
            "{'command':'disaster','disaster':'FIRE'}",
            "{'command':'step','steps':1920,'stops':[]}",
            FULL_STATUS);

    assertThat(play(commands)).isEqualTo(play(commands));
  }

  private static List<String> play(List<String> commands) throws CommandException {
    PlaytestSession replay = new PlaytestSession(10_000);
    List<String> answers = new ArrayList<>();
    for (String command : commands) {
      answers.add(run(replay, command));
    }
    return answers;
  }
}
