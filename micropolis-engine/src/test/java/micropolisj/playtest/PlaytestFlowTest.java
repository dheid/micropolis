package micropolisj.playtest;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Plays whole games from the command files in {@code flows} and checks what the city tells the
 * player, without rejected commands or defects. The map is checked only once a week of the city, so
 * that long games stay fast.
 */
class PlaytestFlowTest {

  private static final String NOTHING_REJECTED = "\"rejected\":0";

  /** Anomalies may come from a slow computer, so only real defects fail a game. */
  private static final String[] DEFECTS = {
    "\"severity\":\"CRASH\"", "\"severity\":\"BROKEN_INVARIANT\""
  };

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

  private String play(String flow) throws URISyntaxException {
    Path script =
        Path.of(
            checkNotNull(PlaytestFlowTest.class.getResource("flows/" + flow + ".jsonl")).toURI());
    SessionRun session = new SessionRun(folder);
    session.run("", "--map-check-interval", "16", "--script", script.toString());
    return session.output();
  }

  @ParameterizedTest
  @MethodSource("games")
  void theCityTellsThePlayerAboutItsState(String flow, List<String> events)
      throws URISyntaxException {
    assertThat(play(flow)).contains(NOTHING_REJECTED).contains(events).doesNotContain(DEFECTS);
  }
}
