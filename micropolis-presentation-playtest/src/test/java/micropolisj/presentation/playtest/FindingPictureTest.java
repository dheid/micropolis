package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.presentation.playtest.check.Check;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Observation;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.CommandReader;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The pictures that show findings. */
class FindingPictureTest {

  private static final String NEW = "{'command':'new','seed':42}";
  private static final String SLOW_STEP = "{'command':'step','steps':1,'stops':[]}";

  private final FakePainter painter = new FakePainter();
  private final CommandReader reader = new CommandReader();

  @TempDir private Path folder;

  private PlaytestSession session;

  @BeforeEach
  void openSession() throws IOException {
    session = openedSession(painter, ReportFolder.open(folder), 0);
  }

  private static PlaytestSession openedSession(
      CityPainter painter, ReportFolder report, long stepNanos) {
    AtomicLong clock = new AtomicLong();
    return new PlaytestSession(
        100, new Findings(), () -> clock.addAndGet(stepNanos), painter, report);
  }

  private String run(PlaytestSession played, String... commands) throws CommandException {
    String answer = "";
    for (String command : commands) {
      for (Command<?> read : reader.read(command.replace('\'', '"'))) {
        answer = Protocol.JSON.writeValueAsString(played.execute(read));
      }
    }
    return answer;
  }

  private String run(String... commands) throws CommandException {
    return run(session, commands);
  }

  private PictureRequest painted() {
    return painter.getRequests().getLast();
  }

  @Test
  void picturesANewFindingByItself() throws IOException, CommandException {
    PlaytestSession slow = openedSession(painter, ReportFolder.open(folder), 1_000_000_000L);

    run(slow, NEW, SLOW_STEP);

    assertThat(slow.findings().all())
        .extracting(Finding::picture)
        .containsExactly("seed42-week0-F1-map-1.png");
  }

  @Test
  void keepsAFindingThatCannotBePictured() throws IOException, CommandException {
    painter.setBroken(true);
    PlaytestSession slow = openedSession(painter, ReportFolder.open(folder), 1_000_000_000L);

    run(slow, NEW, SLOW_STEP);

    assertThat(slow.findings().all()).extracting(Finding::picture).containsExactly((String) null);
  }

  @Test
  void picturesAFindingAgainOnDemand() throws IOException, CommandException {
    PlaytestSession slow = openedSession(painter, ReportFolder.open(folder), 1_000_000_000L);

    String answer = run(slow, NEW, SLOW_STEP, "{'command':'screenshot','finding':'F1'}");

    assertThat(answer).contains("seed42-week0-F1-map-2.png");
  }

  @Test
  void rejectsAnUnknownFinding() {
    assertThatThrownBy(() -> run(NEW, "{'command':'screenshot','finding':'F9'}"))
        .hasMessage("no finding F9");
  }

  @Test
  void framesTheTileOfAFinding() throws IOException, CommandException {
    Findings findings = new Findings();
    PlaytestSession played =
        new PlaytestSession(10, findings, () -> 0, painter, ReportFolder.open(folder));
    run(played, NEW);

    findings.report(
        new Observation(Check.BUILDINGS, "OVERLAP", "3,4", 3, 4, "overlap"), played.week(), null);

    assertThat(painted())
        .extracting(PictureRequest::area, PictureRequest::mark)
        .containsExactly(new TileArea(0, 0, 20, 20), new Tile(3, 4));
  }
}
