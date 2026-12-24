package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The limits of {@code docs/MODS.md} hold before a file is read. */
class ModFolderLimitsTest {

  private static final int MEBIBYTE = 1024 * 1024;
  private static final String WHOLE_FOLDER = "";
  private static final String SCRIPT = "scripts/main.lua";

  @TempDir private Path folder;
  private ModFolderFixture mod;

  @BeforeEach
  void writeManifest() throws IOException {
    mod = ModFolderFixture.withManifest(folder);
  }

  @Test
  void acceptsAScriptOfTheLargestSize() throws IOException {
    mod.writeSparse(SCRIPT, MEBIBYTE);
    assertThat(mod.problems()).isEmpty();
  }

  @Test
  void refusesALargerScript() throws IOException {
    mod.writeSparse(SCRIPT, MEBIBYTE + 1);
    assertThat(mod.problems()).containsExactly(error(SCRIPT, "file_too_large", "1 MiB"));
  }

  @Test
  void refusesALargerManifest() throws IOException {
    mod.writeSparse(ModManifest.FILE_NAME, MEBIBYTE + 1);
    assertThat(mod.problems())
        .containsExactly(error(ModManifest.FILE_NAME, "file_too_large", "1 MiB"));
  }

  @Test
  void refusesAModThatIsTooLarge() throws IOException {
    mod.writeSparse("music/long.mp3", 500L * MEBIBYTE);
    assertThat(mod.problems()).containsExactly(error(WHOLE_FOLDER, "mod_too_large", "500 MiB"));
  }

  @Test
  void refusesAModWithTooManyFiles() throws IOException {
    for (int number = 0; number < 5_000; number++) {
      mod.write("texts/" + number + ".txt", "");
    }
    assertThat(mod.problems()).containsExactly(error(WHOLE_FOLDER, "too_many_files", "5000"));
  }

  private static ModProblem error(String file, String key, String limit) {
    return ModProblem.error(file, ModProblem.NO_LINE, "mod.problem." + key, limit);
  }
}
