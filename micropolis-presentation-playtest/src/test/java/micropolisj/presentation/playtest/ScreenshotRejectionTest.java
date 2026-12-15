package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.CommandReader;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The pictures that are not taken. */
class ScreenshotRejectionTest {

  private static final String NEW = "{'command':'new','seed':42}";
  private static final String SCREENSHOT = "{'command':'screenshot'}";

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

  @Test
  void rejectsAHalfGivenSection() {
    assertThatThrownBy(() -> run(NEW, "{'command':'screenshot','x':10,'y':20}"))
        .hasMessage("x, y, width and height go together");
  }

  @Test
  void rejectsASectionOutsideTheMap() {
    assertThatThrownBy(
            () -> run(NEW, "{'command':'screenshot','x':110,'y':0,'width':20,'height':5}"))
        .hasMessage("20 is not within 1..10");
  }

  @Test
  void rejectsAZoneWithoutTile() {
    assertThatThrownBy(() -> run(NEW, "{'command':'screenshot','view':'ZONE'}"))
        .hasMessage("ZONE needs x and y");
  }

  @Test
  void rejectsAPictureWithoutReportFolder() throws IOException {
    PlaytestSession unreported = openedSession(painter, ReportFolder.open(null), 0);

    assertThatThrownBy(() -> run(unreported, NEW, SCREENSHOT))
        .hasMessage("pictures need the option --report");
  }

  @Test
  void rejectsAPictureThatCannotBePainted() {
    painter.setBroken(true);

    assertThatThrownBy(() -> run(NEW, SCREENSHOT))
        .hasMessage("cannot take the picture: out of paint");
  }
}
