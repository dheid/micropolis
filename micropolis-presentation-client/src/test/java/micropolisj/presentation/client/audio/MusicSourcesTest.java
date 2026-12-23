package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Every shipped piece of music can be made again: it has a row in the SOURCES.md of its folder, and
 * the script named there is in the repository (docs/MUSIC.md).
 */
class MusicSourcesTest {
  private static final Path MUSIC = Path.of("src/main/resources/music");
  private static final Path PIECES = Path.of("../tools/music/pieces");
  private static final String SHIPPED = "music/village-day.mp3";
  private static final String TABLE = "music/SOURCES.md";
  private static final String ROW = "| `village-day.mp3` | `village_day.py` | Claude |\n";

  @TempDir private Path folder;

  @Test
  void explainsEveryShippedPiece() throws IOException {
    assertThat(new MusicSources(MUSIC, PIECES).unexplained()).isEmpty();
  }

  @Test
  void acceptsAMissingFolder() throws IOException {
    assertThat(new MusicSources(folder.resolve("music"), folder).unexplained()).isEmpty();
  }

  @Test
  void acceptsAFileWithARowThatNamesItsScript() throws IOException {
    write(SHIPPED, "");
    write(TABLE, ROW);
    write("pieces/village_day.py", "");

    assertThat(unexplained()).isEmpty();
  }

  @Test
  void namesAFileWithoutARow() throws IOException {
    write(SHIPPED, "");
    write(TABLE, "| `other.mp3` | `village_day.py` |\n");
    write("pieces/village_day.py", "");

    assertThat(unexplained()).containsExactly("village-day.mp3: no row in SOURCES.md");
  }

  @Test
  void namesAFileInAFolderWithoutSources() throws IOException {
    write("music/layers/drums.mp3", "");

    assertThat(unexplained()).containsExactly("layers/drums.mp3: no row in SOURCES.md");
  }

  @Test
  void namesARowWithoutAScript() throws IOException {
    write(SHIPPED, "");
    write(TABLE, "| `village-day.mp3` | Claude |\n");

    assertThat(unexplained()).containsExactly("village-day.mp3: its row names no script");
  }

  @Test
  void namesAScriptThatIsNotThere() throws IOException {
    write(SHIPPED, "");
    write(TABLE, ROW);

    assertThat(unexplained())
        .containsExactly("village-day.mp3: the script village_day.py is missing");
  }

  private Iterable<String> unexplained() throws IOException {
    return new MusicSources(folder.resolve("music"), folder.resolve("pieces")).unexplained();
  }

  private void write(String name, String content) throws IOException {
    Path file = folder.resolve(name);
    Files.createDirectories(file.resolveSibling(""));
    Files.writeString(file, content);
  }
}
