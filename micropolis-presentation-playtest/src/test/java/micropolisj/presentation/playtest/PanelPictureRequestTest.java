package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.CommandReader;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the painter is asked for to show a panel. */
class PanelPictureRequestTest {

  private static final String NEW = "{'command':'new','seed':42}";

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
  void explainsTheWantedTile() throws CommandException {
    run(NEW, "{'command':'screenshot','view':'ZONE','x':7,'y':8}");

    assertThat(painted().mark()).isEqualTo(new Tile(7, 8));
  }

  @Test
  void listsTheMessagesOfTheCity() throws CommandException {
    run(NEW, "{'command':'disaster','disaster':'MONSTER'}");

    run("{'command':'screenshot','view':'MESSAGES'}");

    assertThat(painted().messages()).contains(MicropolisMessage.MONSTER_REPORT);
  }

  @Test
  void forgetsTheMessagesOfTheLastCity() throws CommandException {
    run(NEW, "{'command':'disaster','disaster':'MONSTER'}", NEW);

    run("{'command':'screenshot','view':'MESSAGES'}");

    assertThat(painted().messages()).isEmpty();
  }
}
