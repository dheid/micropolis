package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutosaveFolderTest {
  @TempDir private Path dir;

  private AutosaveFolder folder() {
    return new AutosaveFolder(dir.resolve("autosave"));
  }

  private void write(int... contents) throws IOException {
    AutosaveFolder folder = folder();
    for (int content : contents) {
      write(folder, content);
    }
  }

  private static void write(AutosaveFolder folder, int content) throws IOException {
    folder.write(new byte[] {(byte) content});
  }

  private byte[] slot(int number) throws IOException {
    return Files.readAllBytes(dir.resolve("autosave/autosave-" + number + ".cty"));
  }

  @Test
  void keepsTheNewestFirst() throws IOException {
    write(1, 2);

    assertThat(slot(1)).containsExactly(2);
  }

  @Test
  void keepsTheThirdNewest() throws IOException {
    write(1, 2, 3, 4);

    assertThat(slot(3)).containsExactly(2);
  }

  @Test
  void keepsOnlyThreeFiles() throws IOException {
    write(1, 2, 3, 4);

    assertThat(dir.resolve("autosave").toFile().list()).hasSize(3);
  }

  @Test
  void isEmptyAtFirst() {
    assertThat(folder().isEmpty()).isTrue();
  }

  @Test
  void isNotEmptyAfterWriting() throws IOException {
    write(1);

    assertThat(folder().isEmpty()).isFalse();
  }
}
