package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.FilmSession.NEW;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Films that cannot be made. */
class FilmRejectionTest {

  private final FakeFfmpeg ffmpeg = new FakeFfmpeg();

  @TempDir private Path folder;

  private FilmSession session;

  @BeforeEach
  void openSession() throws IOException {
    session = new FilmSession(folder, new FakeStudio(), ffmpeg);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      quoteCharacter = '~',
      value = {
        "'speed':'PAUSED'; paused",
        "'zoom':10; zoom is one of",
        "'zoom':48; the film has 5760x4800 pixels",
        "'fps':0; not within",
        "'x':1; go together",
        "'name':'../x'; name takes",
        "'effects':['NIGHT_LOOK']; modern mode",
        "'effects':['PANEL_GLINTS']; modern mode",
        "'effects':['NOPE']; must be one of NIGHT_LOOK"
      })
  void saysWhatIsWrong(String member, String problem) {
    assertThatThrownBy(() ->
            session.run(
                NEW,
                "{'command':'set','option':'MODERN_MODE','enabled':false}",
                "{'command':'film','steps':1," + member + "}"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining(problem);
  }

  @Test
  void saysThatTheEncoderFailed() {
    ffmpeg.setExitCode(1);

    assertThatThrownBy(() -> session.run(NEW, "{'command':'film','steps':1}"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("exit code 1");
  }
}
