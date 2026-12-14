package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Optional;
import micropolisj.gui.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Saving the city being played. */
class CityFilesTest {
  private final GameFixture game = new GameFixture();

  @TempDir private Path dir;

  private File file(String name) {
    return dir.resolve(name).toFile();
  }

  private File savedCity() {
    game.getPrompts().setFileToSave(Optional.of(file("saved.cty")));
    game.getFiles().saveAs();
    return file("saved.cty");
  }

  @Test
  void addsTheExtensionToTheChosenName() {
    game.getPrompts().setFileToSave(Optional.of(file("town")));
    game.getFiles().save();

    assertThat(file("town.cty")).exists();
  }

  @Test
  void namesTheWindowAfterTheSavedFile() {
    savedCity();

    assertThat(game.getShownCaption()).contains("saved").doesNotContain(".cty");
  }

  @Test
  void remembersASavedCity() {
    File saved = savedCity();

    assertThat(game.getSettings().getRecentCities()).containsExactly(saved.getPath());
  }

  @Test
  void isNotSavedWhenThePlayerCancelsTheFileChoice() {
    assertThat(game.getFiles().save()).isFalse();
  }

  @Test
  void reportsAFileThatCannotBeWritten() {
    game.getPrompts().setFileToSave(Optional.of(file("missing/town.cty")));
    game.getFiles().saveAs();

    assertThat(game.getPrompts().getShown()).containsExactly("error");
  }

  @Test
  void savesToTheSameFileAgainWithoutAsking() {
    File saved = savedCity();
    saved.delete();
    game.getPrompts().setFileToSave(Optional.empty());
    game.getFiles().save();

    assertThat(saved).exists();
  }

  @Test
  void saysThatAFileCannotBeSaved() {
    game.getPrompts().setFileToSave(Optional.of(file("missing/town.cty")));
    game.getFiles().saveAs();

    assertThat(game.getPrompts().getErrors())
        .containsExactly(message("main.error_save_city", file("missing/town.cty")));
  }

  private static String message(String key, File file) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), file.getName());
  }
}
