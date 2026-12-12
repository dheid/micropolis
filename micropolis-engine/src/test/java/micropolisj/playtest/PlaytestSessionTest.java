package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// one test per behavior; the commands read best written out
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidDuplicateLiterals"})
class PlaytestSessionTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  private static String run(PlaytestSession session, String... commands) throws CommandException {
    String answer = "";
    for (String command : commands) {
      answer = session.execute(command);
    }
    return answer;
  }

  @Test
  void foundsACityWithTheFundsOfItsLevel() throws CommandException {
    assertThat(run(session, "new 42 2")).contains("date=1900-01", "funds=5000", "level=2");
  }

  @Test
  void sameSeedGivesTheSameMap() throws CommandException {
    String first = run(session, "new 42", "map");

    assertThat(run(new PlaytestSession(10), "new 42", "map")).isEqualTo(first);
  }

  @Test
  void advancesExactlyTheRequestedSteps() throws CommandException {
    assertThat(run(session, "new 42", "step 100 none")).startsWith("ok steps=100 stop=done");
  }

  @Test
  void splittingSteppingDoesNotChangeTheCity() throws CommandException {
    String once = run(session, "new 42", "step 1920 none", "status");

    String split =
        run(new PlaytestSession(10_000), "new 42", "step 1 none", "step 1919 none", "status");

    assertThat(split).isEqualTo(once);
  }

  @Test
  void stopsWhenTheBudgetIsDue() throws CommandException {
    assertThat(run(session, "new 42", "step 5000 budget")).contains("stop=budget", "tax=7");
  }

  @Test
  void goesOnAfterTheBudgetStop() throws CommandException {
    run(session, "new 42", "step 5000 budget");

    assertThat(run(session, "step 20 budget")).startsWith("ok steps=20 stop=done");
  }

  @Test
  void stopsOnADisaster() throws CommandException {
    run(session, "new 42", "tool powerplant 60 50", "disaster earthquake");

    assertThat(run(session, "new 42", "set disasters on", "step 40000 disaster"))
        .contains("stop=disaster");
  }

  @Test
  void stopsWhenTheCityWarns() throws CommandException {
    assertThat(run(session, "new 42", "step 5000 warning")).contains("stop=warning", "NEED_RES");
  }

  @Test
  void neverExceedsTheStepLimit() throws CommandException {
    PlaytestSession limited = new PlaytestSession(10);

    assertThat(run(limited, "new 42", "step 50 none")).startsWith("ok steps=10 stop=limit");
  }

  @Test
  void reportsTheReachedStepLimit() throws CommandException {
    PlaytestSession limited = new PlaytestSession(10);
    run(limited, "new 42", "step 10 none");

    assertThat(limited.isStepLimitReached()).isTrue();
  }

  @Test
  void stopsWhenTheMoneyRunsOut() throws CommandException {
    run(session, "new 7 2", "set autobudget on", "tax 0");
    for (int station = 0; station < 9; station++) {
      run(session, "tool police " + (1 + station % 4 * 3) + " " + (1 + station / 4 * 3));
    }

    assertThat(run(session, "step 5000 funds")).contains("stop=funds", "funds=0");
  }

  @Test
  void buildsAlongADrag() throws CommandException {
    run(session, "new 7");

    assertThat(run(session, "tool roads 0 0 20 0", "map 0 0 21 1")).endsWith("=".repeat(21));
  }

  @Test
  void chargesForATool() throws CommandException {
    run(session, "new 7");

    assertThat(run(session, "tool fire 2 2")).isEqualTo("ok SUCCESS funds=19500");
  }

  @Test
  void warnsAboutMissingPower() throws CommandException {
    run(session, "new 7", "set autobudget on");

    assertThat(run(session, "tool residential 2 2", "tool roads 0 4 9 4", "step 200 none"))
        .contains("NEED_");
  }

  @Test
  void queriesAZone() throws CommandException {
    run(session, "new 42");

    assertThat(run(session, "query 10 10")).contains("landValue=");
  }

  @Test
  void setsTaxAndFunding() throws CommandException {
    run(session, "new 42", "tax 12", "funding road 50");

    assertThat(run(session, "budget")).contains("tax=12", "roadFunding=50");
  }

  @Test
  void switchesOptions() throws CommandException {
    run(session, "new 42", "set autobudget on", "set autobulldoze off");

    assertThat(run(session, "status")).contains("autobudget=on", "autobulldoze=off");
  }

  @ParameterizedTest
  @ValueSource(strings = {"fire", "flood", "monster", "tornado", "earthquake"})
  void invokesDisasters(String disaster) throws CommandException {
    run(session, "new 42");

    assertThat(run(session, "disaster " + disaster)).startsWith("ok");
  }

  @Test
  void savedCityLoadsAgain(@TempDir Path folder) throws CommandException {
    Path file = folder.resolve("my city.cty");
    run(session, "new 42", "step 100 none", "save " + file);
    String saved = run(session, "status");

    assertThat(run(new PlaytestSession(10), "load 1 " + file)).isEqualTo(saved);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "fly",
        "new",
        "new x",
        "new 1 7",
        "step 0",
        "step 1 rain",
        "tool sword 1 1",
        "tool query 1 1",
        "tool roads 500 1",
        "tool roads 1",
        "tax 21",
        "funding sewer 10",
        "funding road 101",
        "set sound on",
        "set disasters maybe",
        "disaster meltdown",
        "disaster rain",
        "map 119 0 2 1",
        "load 1 /no/such/file",
        "save /no/such/folder/city"
      })
  void rejectsWhatItCannotDo(String command) throws CommandException {
    run(session, "new 42");

    assertThatThrownBy(() -> session.execute(command)).isInstanceOf(CommandException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"step 1", "status", "map", "tax 7"})
  void needsACityFirst(String command) {
    assertThatThrownBy(() -> session.execute(command)).isInstanceOf(CommandException.class);
  }

  @Test
  void playsACityThroughSeveralYearsReproducibly() throws CommandException {
    List<String> commands =
        List.of(
            "new 7 0",
            "set autobudget on",
            "tool powerplant 2 2",
            "tool wire 5 3 13 3",
            "tool roads 1 7 14 7",
            "tool residential 6 5",
            "tool commercial 10 5",
            "tool industrial 13 5",
            "step 1920 none",
            "tax 9",
            "disaster fire",
            "step 1920 none",
            "status");

    assertThat(play(commands)).isEqualTo(play(commands));
  }

  private static List<String> play(List<String> commands) throws CommandException {
    PlaytestSession replay = new PlaytestSession(10_000);
    List<String> answers = new ArrayList<>();
    for (String command : commands) {
      answers.add(replay.execute(command));
    }
    return answers;
  }
}
