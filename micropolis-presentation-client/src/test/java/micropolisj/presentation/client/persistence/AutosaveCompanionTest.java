package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The files next to an autosave move along as newer autosaves push it back. */
class AutosaveCompanionTest {

  @TempDir private Path dir;

  @Test
  void theMovesOfAnAutosaveMoveWithIt() throws IOException {
    AutosaveFolder folder = new AutosaveFolder(dir);
    folder.write(new byte[] {1}, city -> writeMoves(city, "first"));
    folder.write(new byte[] {2}, city -> {});

    assertThat(CompanionFile.MOVES.nextTo(dir.resolve("autosave-2.cty"))).hasContent("first");
  }

  private static void writeMoves(Path city, String content) {
    try {
      Files.writeString(CompanionFile.MOVES.nextTo(city), content);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
