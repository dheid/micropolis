package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModFolderReaderTest {

  private static final String PICTURE = "graphics/modern/tiles/roads.png";

  @TempDir private Path folder;
  private ModFolderFixture mod;

  @BeforeEach
  void writeManifest() throws IOException {
    mod = ModFolderFixture.withManifest(folder);
  }

  @Test
  void givesTheManifest() {
    assertThat(mod.read().getValue().orElseThrow().manifest().id())
        .isEqualTo(new ModId("night-city"));
  }

  @Test
  void givesTheFilesByTheirPathInTheFolder() throws IOException {
    mod.write(PICTURE, "picture");
    mod.write("README.md", "read me");
    assertThat(mod.read().getValue().orElseThrow().files().keySet())
        .containsExactly("README.md", PICTURE, ModManifest.FILE_NAME);
  }

  @Test
  void saysWhereAFileLies() throws IOException {
    mod.write(PICTURE, "picture");
    assertThat(mod.read().getValue().orElseThrow().files().get(PICTURE)).hasContent("picture");
  }

  @Test
  void acceptsATypeInCapitalLetters() throws IOException {
    mod.write("sounds/modern/SIREN.WAV", "sound");
    assertThat(mod.problems()).isEmpty();
  }

  @Test
  void ignoresFoldersThatStartWithADotSilently() throws IOException {
    mod.write(".git/hooks/pre-commit.exe", "");
    assertThat(mod.problems()).isEmpty();
  }

  @Test
  void acceptsAModFolderThatStartsWithADot() throws IOException {
    ModFolderFixture hidden = ModFolderFixture.withManifest(folder.resolve(".hidden"));
    assertThat(hidden.read().getValue()).isPresent();
  }

  @Test
  void warnsAboutAFileOfAnotherType() throws IOException {
    mod.write("scripts/setup.exe", "");
    assertThat(mod.problems())
        .containsExactly(
            ModProblem.warning("scripts/setup.exe", ModProblem.NO_LINE, "mod.problem.file_type"));
  }

  @Test
  void leavesOutAFileOfAnotherType() throws IOException {
    mod.write("LICENSE", "");
    assertThat(mod.read().getValue().orElseThrow().files()).doesNotContainKey("LICENSE");
  }
}
