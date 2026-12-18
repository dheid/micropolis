package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Saving over a file that exists. */
class CityReplacingTest {
  private static final String OTHER = "other.cty";
  private static final String OTHER_CONTENT = "another city";

  private final GameFixture game = new GameFixture();

  @TempDir private Path dir;

  private File file(String name) {
    return dir.resolve(name).toFile();
  }

  private File otherCity() throws IOException {
    return Files.writeString(dir.resolve(OTHER), OTHER_CONTENT).toFile();
  }

  @Test
  void asksForTheFileThatExistsOnlyWithTheExtension() throws IOException {
    otherCity();
    game.getPrompts().setFileToSave(Optional.of(file("other")));
    game.getFiles().saveAs();

    assertThat(game.getPrompts().getShown()).containsExactly("replace other.cty?");
  }

  @Test
  void keepsTheExistingFileWhenReplacingIsDeclined() throws IOException {
    game.getPrompts().setFileToSave(Optional.of(otherCity()));
    game.getFiles().saveAs();

    assertThat(file(OTHER)).hasContent(OTHER_CONTENT);
  }

  @Test
  void isNotSavedWhenReplacingIsDeclined() throws IOException {
    game.getPrompts().setFileToSave(Optional.of(otherCity()));

    assertThat(game.getFiles().saveAs()).isCompletedWithValue(false);
  }

  @Test
  void replacesTheExistingFileWhenThePlayerConfirms() throws IOException {
    game.getPrompts().setFileToSave(Optional.of(otherCity()));
    game.getPrompts().setReplaceConfirmed(true);
    game.getFiles().saveAs();

    assertThat(file(OTHER)).content().isNotEqualTo(OTHER_CONTENT);
  }
}
