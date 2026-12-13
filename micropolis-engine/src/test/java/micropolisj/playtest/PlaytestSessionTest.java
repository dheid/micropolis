package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.playtest.check.Check;
import micropolisj.playtest.check.Finding;
import micropolisj.playtest.check.Findings;
import micropolisj.playtest.check.Severity;
import micropolisj.playtest.command.Command;
import micropolisj.playtest.command.CommandReader;
import micropolisj.playtest.command.LoadCommand;
import micropolisj.playtest.command.SaveCommand;
import micropolisj.playtest.protocol.CommandException;
import micropolisj.playtest.protocol.Protocol;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// one test per behavior; the commands read best written out
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidDuplicateLiterals"})
class PlaytestSessionTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  /** Carries out commands written with single quotes, which Java strings need not escape. */
  private static String run(PlaytestSession session, String... commands) throws CommandException {
    CommandReader reader = new CommandReader();
    String answer = "";
    for (String command : commands) {
      for (Command<?> read : reader.read(command.replace('\'', '"'))) {
        answer = Protocol.JSON.writeValueAsString(session.execute(read));
      }
    }
    return answer;
  }

  @Test
  void aHealthyCityGivesNoFindings() throws CommandException {
    run(
        session,
        "{'command':'new','seed':42}",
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

    run(slow, "{'command':'new','seed':42}", "{'command':'step','steps':1,'stops':[]}");

    assertThat(slow.findings().all()).extracting(Finding::check).containsExactly(Check.SLOW_STEP);
  }

  @Test
  void foundsACityWithTheFundsOfItsLevel() throws CommandException {
    assertThat(run(session, "{'command':'new','seed':42,'difficulty':'HARD'}"))
        .contains("\"date\":\"1900-01\"", "\"funds\":5000");
  }

  @Test
  void sameSeedGivesTheSameMap() throws CommandException {
    String first = run(session, "{'command':'new','seed':42}", "{'command':'map'}");

    assertThat(run(new PlaytestSession(10), "{'command':'new','seed':42}", "{'command':'map'}"))
        .isEqualTo(first);
  }

  @Test
  void advancesExactlyTheRequestedSteps() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'step','steps':100,'stops':[]}"))
        .startsWith("{\"steps\":100,\"stoppedBy\":\"DONE\"");
  }

  @Test
  void splittingSteppingDoesNotChangeTheCity() throws CommandException {
    String once =
        run(
            session,
            "{'command':'new','seed':42}",
            "{'command':'step','steps':1920,'stops':[]}",
            "{'command':'status','full':true}");

    String split =
        run(
            new PlaytestSession(10_000),
            "{'command':'new','seed':42}",
            "{'command':'step','steps':1,'stops':[]}",
            "{'command':'step','steps':1919,'stops':[]}",
            "{'command':'status','full':true}");

    assertThat(split).isEqualTo(once);
  }

  @Test
  void stopsWhenTheBudgetIsDue() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'step','steps':5000,'stops':['BUDGET']}"))
        .contains("\"stoppedBy\":\"BUDGET\"", "\"taxPercent\":7");
  }

  @Test
  void goesOnAfterTheBudgetStop() throws CommandException {
    run(
        session,
        "{'command':'new','seed':42}",
        "{'command':'step','steps':5000,'stops':['BUDGET']}");

    assertThat(run(session, "{'command':'step','steps':20,'stops':['BUDGET']}"))
        .startsWith("{\"steps\":20,\"stoppedBy\":\"DONE\"");
  }

  @Test
  void stopsOnADisaster() throws CommandException {
    run(
        session,
        "{'command':'new','seed':42}",
        "{'command':'tool','tool':'POWERPLANT','x':60,'y':50}",
        "{'command':'disaster','disaster':'EARTHQUAKE'}");

    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'set','option':'DISASTERS','enabled':true}",
                "{'command':'step','steps':40000,'stops':['DISASTER']}"))
        .contains("\"stoppedBy\":\"DISASTER\"");
  }

  @Test
  void stopsWhenTheCityWarns() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'step','steps':5000,'stops':['WARNING']}"))
        .contains("\"stoppedBy\":\"WARNING\"", "\"event\":\"NEED_RES\"");
  }

  @Test
  void neverExceedsTheStepLimit() throws CommandException {
    PlaytestSession limited = new PlaytestSession(10);

    assertThat(
            run(limited, "{'command':'new','seed':42}", "{'command':'step','steps':50,'stops':[]}"))
        .startsWith("{\"steps\":10,\"stoppedBy\":\"STEP_LIMIT\"");
  }

  @Test
  void reportsTheReachedStepLimit() throws CommandException {
    PlaytestSession limited = new PlaytestSession(10);
    run(limited, "{'command':'new','seed':42}", "{'command':'step','steps':10,'stops':[]}");

    assertThat(limited.isStepLimitReached()).isTrue();
  }

  @Test
  void stopsWhenTheMoneyRunsOut() throws CommandException {
    run(
        session,
        "{'command':'new','seed':7,'difficulty':'HARD'}",
        "{'command':'set','option':'AUTOBUDGET','enabled':true}",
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

  @Test
  void buildsAlongADrag() throws CommandException {
    run(session, "{'command':'new','seed':7}");

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'ROADS','x':0,'y':0,'toX':20,'toY':0}",
                "{'command':'map','x':0,'y':0,'width':21,'height':1}"))
        .contains("\"rows\":[\"" + "=".repeat(21) + "\"]");
  }

  @Test
  void chargesForATool() throws CommandException {
    run(session, "{'command':'new','seed':7}");

    assertThat(run(session, "{'command':'tool','tool':'FIRE','x':2,'y':2}"))
        .isEqualTo("{\"outcome\":\"SUCCESS\",\"changes\":{\"funds\":19500}}");
  }

  @Test
  void warnsAboutMissingPower() throws CommandException {
    run(
        session,
        "{'command':'new','seed':7}",
        "{'command':'set','option':'AUTOBUDGET','enabled':true}");

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'RESIDENTIAL','x':2,'y':2}",
                "{'command':'tool','tool':'ROADS','x':0,'y':4,'toX':9,'toY':4}",
                "{'command':'step','steps':200,'stops':[]}"))
        .contains("\"event\":\"NEED_");
  }

  @Test
  void queriesAZone() throws CommandException {
    run(session, "{'command':'new','seed':42}");

    assertThat(run(session, "{'command':'query','x':10,'y':10}"))
        .contains("\"building\":\"", "\"landValue\":\"SLUM\"", "\"pollution\":\"");
  }

  @Test
  void setsTaxAndFunding() throws CommandException {
    run(
        session,
        "{'command':'new','seed':42}",
        "{'command':'tax','percent':12}",
        "{'command':'funding','department':'ROAD','percent':50}");

    assertThat(run(session, "{'command':'budget'}"))
        .contains("\"taxPercent\":12", "\"roads\":{\"percent\":50");
  }

  @Test
  void switchesOptions() throws CommandException {
    run(
        session,
        "{'command':'new','seed':42}",
        "{'command':'set','option':'AUTOBUDGET','enabled':true}",
        "{'command':'set','option':'AUTOBULLDOZE','enabled':false}");

    assertThat(run(session, "{'command':'status','full':true}"))
        .contains("\"autoBudget\":true", "\"autoBulldoze\":false");
  }

  @Test
  void statusShowsOnlyWhatChangedSinceTheLastAnswer() throws CommandException {
    assertThat(run(session, "{'command':'new','seed':42}", "{'command':'status'}"))
        .isEqualTo("{\"changes\":{}}");
  }

  @Test
  void aChangeIsReportedOnce() throws CommandException {
    run(session, "{'command':'new','seed':7}", "{'command':'tool','tool':'FIRE','x':2,'y':2}");

    assertThat(run(session, "{'command':'status'}")).isEqualTo("{\"changes\":{}}");
  }

  @Test
  void theFirstAnswerGivesTheShortStatus() throws CommandException {
    assertThat(run(session, "{'command':'new','seed':42}"))
        .isEqualTo(
            "{\"changes\":{\"date\":\"1900-01\",\"funds\":20000,\"population\":0,"
                + "\"demand\":{\"residential\":0,\"commercial\":0,\"industrial\":0},"
                + "\"problems\":[],\"unpowered\":0}}");
  }

  @Test
  void theFullStatusStaysWithinAboutTwoHundredTokens() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'step','steps':5000,'stops':[]}",
                "{'command':'status','full':true}"))
        .hasSizeLessThan(800);
  }

  @Test
  void buildsARectangleOfZones() throws CommandException {
    run(session, "{'command':'new','seed':7}");

    assertThat(run(session, "{'command':'tool','tool':'RESIDENTIAL','x':2,'y':2,'toX':7,'toY':2}"))
        .isEqualTo("{\"outcome\":\"SUCCESS\",\"changes\":{\"funds\":19796}}");
  }

  @Test
  void theOverviewOfTheWholeMapIsSmall() throws CommandException {
    assertThat(run(session, "{'command':'new','seed':42}", "{'command':'map'}"))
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
    assertThat(run(session, "{'command':'new','seed':42}", command)).hasSizeLessThanOrEqualTo(2500);
  }

  @Test
  void aMapSectionExplainsItsCharacters() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'map','x':0,'y':0,'width':10,'height':2}"))
        .contains("\"legend\":{\".\":\"dirt\",\"~\":\"water\"");
  }

  @Test
  void evaluatesTheCity() throws CommandException {
    assertThat(run(session, "{'command':'new','seed':42}", "{'command':'eval'}"))
        .contains("\"score\":", "\"sizeClass\":\"VILLAGE\"");
  }

  @Test
  void namesTheDifficultyInsteadOfItsNumber() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42}",
                "{'command':'difficulty','difficulty':'HARD'}"))
        .isEqualTo("{\"difficulty\":\"HARD\"}");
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
                "{'command':'new','seed':42}",
                "{'command':'map','x':0,'y':0,'width':1,'height':1}",
                "{'command':'map'}"))
        .contains("\"scale\":4");
  }

  @Test
  void helpNamesTheProtocolVersion() throws CommandException {
    assertThat(run(session, "{'command':'help'}")).startsWith("{\"protocol\":4,");
  }

  @ParameterizedTest
  @ValueSource(strings = {"FIRE", "FLOOD", "MONSTER", "TORNADO", "EARTHQUAKE"})
  void invokesDisasters(String disaster) throws CommandException {
    run(session, "{'command':'new','seed':42}");

    assertThat(run(session, "{'command':'disaster','disaster':'" + disaster + "'}"))
        .contains("\"changes\":{");
  }

  @Test
  void savedCityLoadsAgain(@TempDir Path folder) throws CommandException {
    Path file = folder.resolve("my city.cty");
    run(
        session,
        "{'command':'new','seed':42}",
        "{'command':'step','steps':100,'stops':[]}",
        // a Windows path needs the escaping of JSON
        Protocol.JSON.writeValueAsString(new SaveCommand(file.toString())));
    String saved = run(session, "{'command':'status','full':true}");

    assertThat(
            run(
                new PlaytestSession(10),
                Protocol.JSON.writeValueAsString(new LoadCommand(1, file.toString())),
                "{'command':'status','full':true}"))
        .isEqualTo(saved);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "not json",
        "[null]",
        "{}",
        "{'command':'fly'}",
        "{'command':'new'}",
        "{'command':'new','seed':'x'}",
        "{'command':'new','seed':1.5}",
        "{'command':'new','seed':1,'difficulty':1}",
        "{'command':'new','seed':1,'colour':2}",
        "{'command':'step','steps':0}",
        "{'command':'step','steps':1,'stops':['RAIN']}",
        "{'command':'tool','tool':'SWORD','x':1,'y':1}",
        "{'command':'tool','tool':'QUERY','x':1,'y':1}",
        "{'command':'tool','tool':'ROADS','x':500,'y':1}",
        "{'command':'tool','tool':'ROADS','x':1}",
        "{'command':'tool','tool':'ROADS','x':1,'y':1,'toX':5}",
        "{'command':'tax','percent':21}",
        "{'command':'funding','department':'SEWER','percent':10}",
        "{'command':'funding','department':'ROAD','percent':101}",
        "{'command':'set','option':'SOUND','enabled':true}",
        "{'command':'set','option':'DISASTERS'}",
        "{'command':'disaster','disaster':'MELTDOWN'}",
        "{'command':'disaster','disaster':'RAIN'}",
        "{'command':'map','x':119,'y':0,'width':2,'height':1}",
        "{'command':'map','x':1,'y':1}",
        "{'command':'map','x':0,'y':0,'width':120,'height':100}",
        "{'command':'status','full':'half'}",
        "{'command':'save'}",
        "{'command':'load','seed':1,'file':'/no/such/file'}",
        "{'command':'save','file':'/no/such/folder/city'}"
      })
  void rejectsWhatItCannotDo(String command) throws CommandException {
    run(session, "{'command':'new','seed':42}");

    assertThatThrownBy(() -> run(session, command)).isInstanceOf(CommandException.class);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{'command':'step','steps':1}",
        "{'command':'status'}",
        "{'command':'map'}",
        "{'command':'tax','percent':7}"
      })
  void needsACityFirst(String command) {
    assertThatThrownBy(() -> run(session, command)).isInstanceOf(CommandException.class);
  }

  @Test
  void playsACityThroughSeveralYearsReproducibly() throws CommandException {
    List<String> commands =
        List.of(
            "{'command':'new','seed':7,'difficulty':'EASY'}",
            "{'command':'set','option':'AUTOBUDGET','enabled':true}",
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
            "{'command':'status','full':true}");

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
