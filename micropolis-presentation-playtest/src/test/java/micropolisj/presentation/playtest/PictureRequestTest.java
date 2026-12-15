package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.foundation.map.MapState;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.CommandReader;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the painter is asked for. */
class PictureRequestTest {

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

  private PictureRequest painted() {
    return painter.getRequests().getLast();
  }

  @Test
  void paintsTheWholeMapSmall() throws CommandException {
    run(NEW, SCREENSHOT);

    assertThat(painted())
        .extracting(PictureRequest::area, PictureRequest::tileSize)
        .containsExactly(new TileArea(0, 0, 120, 100), 5);
  }

  @Test
  void paintsASectionAtTheWantedZoom() throws CommandException {
    run(NEW, "{'command':'screenshot','x':10,'y':20,'width':30,'height':25,'zoom':16}");

    assertThat(painted())
        .extracting(PictureRequest::area, PictureRequest::tileSize)
        .containsExactly(new TileArea(10, 20, 30, 25), 16);
  }

  @Test
  void paintsTheWantedOverlayOfTheMiniMap() throws CommandException {
    run(NEW, "{'command':'screenshot','view':'MINIMAP','overlay':'CRIME_OVERLAY'}");

    assertThat(painted().overlay()).isEqualTo(MapState.CRIME_OVERLAY);
  }

  @Test
  void asksForEnglishTextsByDefault() throws CommandException {
    run(NEW, SCREENSHOT);

    assertThat(painted().locale()).isEqualTo(Locale.US);
  }

  @Test
  void asksForTheTextsOfTheWantedLocale() throws CommandException {
    run(NEW, "{'command':'screenshot','view':'BUDGET','locale':'de-CH'}");

    assertThat(painted().locale()).isEqualTo(Locale.forLanguageTag("de-CH"));
  }
}
