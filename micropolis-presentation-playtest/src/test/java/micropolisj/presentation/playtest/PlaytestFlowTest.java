package micropolisj.presentation.playtest;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.report.ReportFolder;
import micropolisj.presentation.playtest.report.SessionRecord;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Plays whole games from the command files in {@code flows} and checks what the city tells the
 * player, without defects. The map is checked only once a week of the city, so that long games stay
 * fast, and saved cities stay in the folder of the test.
 */
class PlaytestFlowTest {

  private static final String NOTHING_REJECTED = "\"rejected\":0";
  private static final String SUCCESS = "SUCCESS";

  /** Anomalies may come from a slow computer, so only real defects fail a game. */
  private static final String[] DEFECTS = {
    "\"severity\":\"CRASH\"", "\"severity\":\"BROKEN_INVARIANT\""
  };

  private static final int MAX_STEPS = 1_000_000;
  private static final int MAX_COMMANDS = 10_000;
  private static final int STEPS_PER_MAP_CHECK = 16;

  @TempDir private Path folder;

  private static Arguments game(String flow, String... messages) {
    return Arguments.of(
        flow, Stream.of(messages).map(message -> "\"event\":\"" + message + "\"").toList());
  }

  static Stream<Arguments> games() {
    return Stream.of(
        game(
            "growing-city",
            "POP_2K_REACHED",
            "POP_10K_REACHED",
            "BROWNOUTS_REPORT",
            "BLACKOUTS",
            "NEED_RAILS",
            "NEED_STADIUM",
            "NEED_FIRESTATION",
            "NEED_POLICE",
            "HIGH_CRIME",
            "HIGH_POLLUTION",
            "HIGH_TRAFFIC"),
        game(
            "neglected-city",
            "HIGH_TAXES",
            "ROADS_NEED_FUNDING",
            "FIRE_NEED_FUNDING",
            "POLICE_NEED_FUNDING"),
        game("unpowered-town", "NEED_POWER", "BLACKOUTS", "NEED_COM", "NEED_IND"));
  }

  private static Arguments feature(String flow, String... answersInOrder) {
    return Arguments.of(flow, List.of(answersInOrder));
  }

  private static String outcome(String result) {
    return "\"outcome\":\"" + result + "\"";
  }

  private static String event(String message) {
    return "\"event\":\"" + message + "\"";
  }

  private static String powered(boolean powered) {
    return "\"powered\":" + powered;
  }

  static Stream<Arguments> features() {
    return Stream.of(
        feature(
            "building-rules",
            outcome(SUCCESS),
            outcome("NONE"),
            outcome("UH_OH"),
            outcome(SUCCESS),
            outcome("UH_OH"),
            "\"building\":\"RESIDENTIAL\"",
            "\"building\":\"RUBBLE\"",
            outcome("UH_OH"),
            "\"option\":\"AUTOBULLDOZE\",\"enabled\":true",
            outcome(SUCCESS),
            NOTHING_REJECTED),
        feature(
            "empty-treasury",
            "\"funds\":5000",
            outcome("INSUFFICIENT_FUNDS"),
            "\"funds\":1998",
            outcome("INSUFFICIENT_FUNDS"),
            "\"difficulty\":\"HARD\",\"funds\":1998",
            NOTHING_REJECTED),
        feature("power-supply", powered(false), powered(true), powered(false), NOTHING_REJECTED),
        feature(
            "disaster-reports",
            "no nuclear power plant",
            event("MELTDOWN_REPORT"),
            event("FIRE_REPORT"),
            event("FLOOD_REPORT"),
            event("TORNADO_REPORT"),
            event("EARTHQUAKE_REPORT"),
            event("MONSTER_REPORT"),
            "\"rejected\":1"),
        feature(
            "budget-decisions",
            "\"taxPercent\":7,\"taxIncome\":40,\"roads\":{\"percent\":100,\"funded\":10",
            "\"roads\":{\"percent\":50,\"funded\":5,\"requested\":10}",
            "\"police\":{\"percent\":0,\"funded\":0,\"requested\":100}",
            "\"taxPercent\":0,\"taxIncome\":0",
            NOTHING_REJECTED),
        feature(
            "save-and-restore",
            "\"savedTo\":\"town.cty\"",
            "\"difficulty\":\"HARD\"",
            "\"funds\":1882",
            "\"funds\":6898",
            "\"difficulty\":\"MEDIUM\",\"funds\":6898",
            "\"taxPercent\":12",
            "\"autoBudget\":true",
            "\"building\":\"RESIDENTIAL\"",
            NOTHING_REJECTED),
        feature("harbor-demand", event("NEED_SEAPORT"), outcome(SUCCESS), NOTHING_REJECTED),
        feature(
            "first-milestone",
            "\"stoppedBy\":\"MILESTONE\"",
            event("POP_2K_REACHED"),
            NOTHING_REJECTED));
  }

  private String play(String flow) throws URISyntaxException, IOException {
    Path script =
        Path.of(
            checkNotNull(PlaytestFlowTest.class.getResource("flows/" + flow + ".jsonl")).toURI());
    StringWriter answers = new StringWriter();
    try (BufferedReader commands = Files.newBufferedReader(script)) {
      Playtest.play(
          SessionRecord.current(MAX_STEPS, MAX_COMMANDS),
          new Inspector(new Findings(), System::nanoTime, STEPS_PER_MAP_CHECK),
          ReportFolder.none(),
          new ReplayedCityFiles(folder, folder),
          commands,
          new PrintWriter(answers));
    }
    return answers.toString();
  }

  @ParameterizedTest
  @MethodSource("games")
  void theCityTellsThePlayerAboutItsState(String flow, List<String> events)
      throws URISyntaxException, IOException {
    assertThat(play(flow)).contains(NOTHING_REJECTED).contains(events).doesNotContain(DEFECTS);
  }

  @ParameterizedTest
  @MethodSource("features")
  void thePlayerSeesWhatEachActionDoes(String flow, List<String> answersInOrder)
      throws URISyntaxException, IOException {
    assertThat(play(flow))
        .containsSubsequence(answersInOrder.toArray(String[]::new))
        .doesNotContain(DEFECTS);
  }
}
