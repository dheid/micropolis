package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/** Symbolic links must not lead the game out of the mod folder. */
@DisabledOnOs(value = OS.WINDOWS, disabledReason = "Windows lets only administrators create links")
class ModFolderLinksTest {

  private static final String LINK = "notes.txt";
  private static final String FOLDER_LINK = "music";

  @TempDir private Path folder;
  @TempDir private Path outside;
  private ModFolderFixture mod;

  @BeforeEach
  void writeManifest() throws IOException {
    mod = ModFolderFixture.withManifest(folder);
  }

  @Test
  void refusesALinkToAFileOutside() throws IOException {
    mod.link(LINK, Files.writeString(outside.resolve("secret.txt"), ""));
    assertThat(mod.problems()).containsExactly(refused(LINK));
  }

  @Test
  void refusesALinkToAFolderOutsideWithoutSearchingIt() throws IOException {
    Files.writeString(outside.resolve("setup.exe"), "");
    mod.link(FOLDER_LINK, outside);
    assertThat(mod.problems()).containsExactly(refused(FOLDER_LINK));
  }

  @Test
  void refusesALinkThatLeadsNowhere() throws IOException {
    mod.link(LINK, Path.of("missing.txt"));
    assertThat(mod.problems()).containsExactly(refused(LINK));
  }

  @Test
  void refusesALinkToTheFolderItself() throws IOException {
    mod.link(FOLDER_LINK, folder);
    assertThat(mod.problems()).containsExactly(refused(FOLDER_LINK));
  }

  @Test
  void doesNotReadAManifestOutside() throws IOException {
    mod.link(ModManifest.FILE_NAME, Files.writeString(outside.resolve("mod.json"), "{"));
    assertThat(mod.problems()).containsExactly(refused(ModManifest.FILE_NAME));
  }

  @Test
  void givesTheFileALinkInsideTheFolderLeadsTo() throws IOException {
    Path target = mod.write("README.md", "read me");
    mod.link(LINK, Path.of("README.md"));
    assertThat(mod.read().getValue().orElseThrow().files())
        .containsEntry(LINK, target.toRealPath());
  }

  @Test
  void readsAModFolderBehindALink() throws IOException {
    Path link = Files.createSymbolicLink(outside.resolve("linked"), folder);
    assertThat(new ModFolderFixture(link).read().getValue()).isPresent();
  }

  private static ModProblem refused(String file) {
    return ModProblem.error(file, ModProblem.NO_LINE, "mod.problem.link");
  }
}
