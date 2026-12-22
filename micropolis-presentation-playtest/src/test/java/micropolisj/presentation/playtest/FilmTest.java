package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.FilmSession.NEW;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.answer.FilmOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Films of the city, made by command. */
class FilmTest {

  private final FakeStudio studio = new FakeStudio();
  private final FakeFfmpeg ffmpeg = new FakeFfmpeg();

  @TempDir private Path folder;

  private FilmSession session;

  @BeforeEach
  void openSession() throws IOException {
    session = new FilmSession(folder, studio, ffmpeg);
  }

  @Test
  void answersWithTheVideoItsFramesAndItsSteps() throws CommandException {
    assertThat(session.run(NEW, "{'command':'film','steps':15,'name':'town'}"))
        .isEqualTo(
            Protocol.JSON.writeValueAsString(
                new FilmOutcome(folder.resolve("town.mp4").toString(), 30, 1.0, 15)));
  }

  @Test
  void namesTheVideoAfterSeedAndWeek() throws CommandException {
    assertThat(session.run(NEW, "{'command':'film','steps':1}"))
        .contains("seed42-week0-film-1.mp4");
  }

  @Test
  void advancesTheCityByTheSteps() throws CommandException {
    session.run(NEW, "{'command':'film','steps':8}");

    assertThat(session.stepsTaken()).isEqualTo(8);
  }

  @Test
  void givesTheEncoderEveryFrame() throws CommandException {
    session.run(NEW, "{'command':'film','steps':4}");

    assertThat(ffmpeg.received()).isEqualTo(8);
  }

  @Test
  void tellsTheEncoderTheSizeOfThePictures() throws CommandException {
    session.run(NEW, "{'command':'film','steps':1,'x':0,'y':0,'width':10,'height':8,'zoom':24}");

    assertThat(ffmpeg.getCommand()).containsSequence("-video_size", "240x192");
  }

  @Test
  void showsTheWholeMapWithoutASection() throws CommandException {
    session.run(NEW, "{'command':'film','steps':1}");

    assertThat(studio.getRequests())
        .singleElement()
        .satisfies(request ->
            assertThat(request.area().width() + "x" + request.area().height())
                .isEqualTo("120x100"));
  }

  @Test
  void appliesTheToolWhileFilming() throws CommandException {
    session.run(
        NEW,
        "{'command':'film','steps':1,'tool':{'command':'tool','tool':'ROADS','x':1,'y':1,'toX':3,'toY':1}}");

    assertThat(studio.getTools()).containsExactly(MicropolisTool.ROADS);
  }

  @Test
  void closesTheFilm() throws CommandException {
    session.run(NEW, "{'command':'film','steps':1}");

    assertThat(studio.isClosed()).isTrue();
  }
}
