package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;
import static org.assertj.core.api.Assertions.catchIOException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class AtomicFileTest {
  private static final String OLD = "old city";

  @TempDir private Path dir;

  private Path oldFile() throws IOException {
    return Files.writeString(dir.resolve("town.cty"), OLD);
  }

  private static void writeHalfway(Path target) throws IOException {
    AtomicFile.write(
        target,
        out -> {
          out.write('x');
          throw new IOException("disk full");
        });
  }

  private static void writeNew(Path target) throws IOException {
    AtomicFile.write(target, out -> out.write("new".getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  void replacesTheContent() throws IOException {
    Path file = oldFile();
    writeNew(file);

    assertThat(file).hasContent("new");
  }

  @Test
  void passesOnAFailureOfTheWriter() throws IOException {
    Path file = oldFile();

    assertThatIOException().isThrownBy(() -> writeHalfway(file)).withMessage("disk full");
  }

  @Test
  void keepsThePreviousFileWhenWritingFails() throws IOException {
    Path file = oldFile();
    IOException _ = catchIOException(() -> writeHalfway(file));

    assertThat(file).hasContent(OLD);
  }

  @Test
  void leavesNoTemporaryFileWhenWritingFails() throws IOException {
    Path file = oldFile();
    IOException _ = catchIOException(() -> writeHalfway(file));

    assertThat(dir)
        .isDirectoryContaining(file::equals)
        .isDirectoryNotContaining(p -> !p.equals(file));
  }

  @Test
  @DisabledOnOs(OS.WINDOWS)
  void keepsThePermissionsOfTheReplacedFile() throws IOException {
    Path file = oldFile();
    Set<PosixFilePermission> permissions = PosixFilePermissions.fromString("rw-r-----");
    Files.setPosixFilePermissions(file, permissions);
    writeNew(file);

    assertThat(Files.getPosixFilePermissions(file)).isEqualTo(permissions);
  }

  @Test
  @DisabledOnOs(OS.WINDOWS)
  void writesThroughASymbolicLink() throws IOException {
    Path file = oldFile();
    Path link = Files.createSymbolicLink(dir.resolve("link.cty"), file);
    writeNew(link);

    assertThat(file).hasContent("new");
  }
}
