package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Optional;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Saving again to the file the city came from. */
class CityResavingTest {
  private final GameFixture game = new GameFixture();

  @TempDir private Path dir;

  private File saved;

  @BeforeEach
  void saveOnce() throws IOException {
    Path folder = Files.createDirectory(dir.resolve("folder"));
    saved = folder.resolve("town.cty").toFile();
    game.getPrompts().setFileToSave(Optional.of(saved));
    game.getFiles().saveAs();
    game.getPrompts().setFileToSave(Optional.empty());
  }

  @Test
  void savesToTheSameFileAgainWithoutAsking() throws IOException {
    Files.delete(saved.toPath());
    game.getFiles().save();

    assertThat(saved).exists();
  }

  @Test
  void saysThatTheSameFileCannotBeSavedAgain() throws IOException {
    Files.delete(saved.toPath());
    Files.delete(saved.toPath().getParent());
    game.getFiles().save();

    assertThat(game.getPrompts().getErrors())
        .containsExactly(
            MessageFormat.format(
                GuiStrings.STRINGS.getString("main.error_save_city"), saved.getName()));
  }
}
