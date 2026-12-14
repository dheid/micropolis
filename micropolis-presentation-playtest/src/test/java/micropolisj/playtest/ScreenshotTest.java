package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.playtest.answer.PictureOutcome;
import micropolisj.playtest.check.Findings;
import micropolisj.playtest.command.Command;
import micropolisj.playtest.command.CommandReader;
import micropolisj.playtest.picture.CityPainter;
import micropolisj.playtest.protocol.CommandException;
import micropolisj.playtest.protocol.Protocol;
import micropolisj.playtest.report.ReportFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pictures of the city, taken by command and for findings. */
class ScreenshotTest {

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
  void answersWithThePathOfThePicture() throws CommandException {
    assertThat(run(NEW, SCREENSHOT))
        .isEqualTo(
            Protocol.JSON.writeValueAsString(
                new PictureOutcome(folder.resolve("seed42-week0-map-1.png").toString())));
  }

  @Test
  void writesThePictureIntoTheReportFolder() throws CommandException {
    run(NEW, "{'command':'screenshot','view':'BUDGET'}");

    assertThat(folder.resolve("seed42-week0-budget-1.png")).hasContent("picture");
  }
}
