package micropolisj.presentation.client.score.reading;

import static org.assertj.core.api.Assertions.assertThatCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/** A cache with a folder that the game may not read, which only costs copies. */
@DisabledOnOs(OS.WINDOWS)
class ListCacheFolderTest {

  @TempDir private Path folder;

  private Path locked;

  @BeforeEach
  void lock() throws IOException {
    locked = Files.createDirectory(folder.resolve("locked"));
    Files.setPosixFilePermissions(locked, PosixFilePermissions.fromString("---------"));
  }

  @AfterEach
  void unlock() throws IOException {
    Files.setPosixFilePermissions(locked, PosixFilePermissions.fromString("rwx------"));
  }

  @Test
  void keepsAFileBesideAFolderThatCannotBeRead() {
    ListCache cache = new ListCache(folder, new SteppingClock(), 1000);

    assertThatCode(() -> cache.keep("a/summary.json", new byte[1])).doesNotThrowAnyException();
  }
}
