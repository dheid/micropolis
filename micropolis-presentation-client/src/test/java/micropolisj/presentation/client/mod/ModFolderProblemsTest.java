package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Each defect of a mod folder gives one problem with the file it concerns. */
class ModFolderProblemsTest {

  private static final String WHOLE_FOLDER = "";

  @TempDir private Path folder;
  private ModFolderFixture mod;

  @BeforeEach
  void writeManifest() throws IOException {
    mod = ModFolderFixture.withManifest(folder);
  }

  @Test
  void theFolderMustExist() {
    assertThat(new ModFolderFixture(folder.resolve("missing")).problems())
        .containsExactly(error(WHOLE_FOLDER, "folder_unreadable"));
  }

  @Test
  void aFolderWithoutManifestIsNotSearched() throws IOException {
    mod.write("music/setup.exe", "");
    assertThat(new ModFolderFixture(folder.resolve("music")).problems())
        .containsExactly(error(WHOLE_FOLDER, "manifest_missing"));
  }

  @Test
  void aFolderIsNoManifest() throws IOException {
    Files.delete(folder.resolve(ModManifest.FILE_NAME));
    Files.createDirectory(folder.resolve(ModManifest.FILE_NAME));
    assertThat(mod.problems()).containsExactly(error(WHOLE_FOLDER, "manifest_missing"));
  }

  @Test
  void namesAFolderThatCannotBeRead() throws IOException {
    Path music = Files.createDirectory(folder.resolve("music"));
    assumeThat(lock(music)).isTrue();
    assertThat(mod.problems()).containsExactly(error("music", "unreadable"));
  }

  @Test
  void namesAManifestThatCannotBeRead() throws IOException {
    Path manifest = folder.resolve(ModManifest.FILE_NAME);
    assumeThat(lock(manifest)).isTrue();
    assertThat(mod.problems()).containsExactly(error(ModManifest.FILE_NAME, "unreadable"));
  }

  @Test
  void collectsTheProblemsOfTheManifestAndTheFiles() throws IOException {
    mod.write(ModManifest.FILE_NAME, "{");
    mod.write("music/setup.exe", "");
    mod.write("setup.exe", "");
    assertThat(mod.problems())
        .extracting(ModProblem::file)
        .containsExactlyInAnyOrder("music/setup.exe", "setup.exe", ModManifest.FILE_NAME);
  }

  /** Whether nobody can read the file now; Windows and the user root do not allow that. */
  private static boolean lock(Path path) {
    return path.toFile().setReadable(/* readable= */ false) && !Files.isReadable(path);
  }

  private static ModProblem error(String file, String key) {
    return ModProblem.error(file, ModProblem.NO_LINE, "mod.problem." + key);
  }
}
