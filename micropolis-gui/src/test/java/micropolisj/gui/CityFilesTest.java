package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Optional;
import micropolisj.engine.Micropolis;
import micropolisj.gui.prompt.UserPrompts;
import micropolisj.gui.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings("PMD.TooManyMethods") // one method per behavior
class CityFilesTest {
  private static final String OTHER = "other.cty";
  private static final String ABSENT = "absent.cty";
  private static final String OTHER_CONTENT = "another city";

  private final GameFixture game = new GameFixture();
  @TempDir private Path dir;

  private File file(String name) {
    return dir.resolve(name).toFile();
  }

  private File savedCity() {
    game.prompts.fileToSave = Optional.of(file("saved.cty"));
    game.files.saveAs();
    return file("saved.cty");
  }

  @Test
  void addsTheExtensionToTheChosenName() {
    game.prompts.fileToSave = Optional.of(file("town"));
    game.files.save();

    assertThat(file("town.cty")).exists();
  }

  @Test
  void namesTheWindowAfterTheSavedFile() {
    savedCity();

    assertThat(game.shownCaption).contains("saved").doesNotContain(".cty");
  }

  @Test
  void remembersASavedCity() {
    File saved = savedCity();

    assertThat(game.settings.getRecentCities()).containsExactly(saved.getPath());
  }

  @Test
  void isNotSavedWhenThePlayerCancelsTheFileChoice() {
    assertThat(game.files.save()).isFalse();
  }

  @Test
  void reportsAFileThatCannotBeWritten() {
    game.prompts.fileToSave = Optional.of(file("missing/town.cty"));
    game.files.saveAs();

    assertThat(game.prompts.shown).containsExactly("error");
  }

  @Test
  void savesToTheSameFileAgainWithoutAsking() {
    File saved = savedCity();
    saved.delete();
    game.prompts.fileToSave = Optional.empty();
    game.files.save();

    assertThat(saved).exists();
  }

  @Test
  void discardsAnUnchangedCityWithoutAsking() {
    game.files.mayDiscard();

    assertThat(game.prompts.shown).isEmpty();
  }

  @Test
  void keepsAChangedCityWhenThePlayerCancels() {
    game.changes.playerActed();

    assertThat(game.files.mayDiscard()).isFalse();
  }

  @Test
  void discardsAChangedCityWhenThePlayerSaysSo() {
    game.changes.playerActed();
    game.prompts.saveChoice = UserPrompts.SaveChoice.DISCARD;

    assertThat(game.files.mayDiscard()).isTrue();
  }

  @Test
  void keepsAChangedCityWhenSavingIsAbandoned() {
    game.changes.playerActed();
    game.prompts.saveChoice = UserPrompts.SaveChoice.SAVE;

    assertThat(game.files.mayDiscard()).isFalse();
  }

  @Test
  void opensTheChosenCity() {
    game.prompts.fileToOpen = Optional.of(savedCity());
    Micropolis before = game.city;
    game.files.load();

    assertThat(game.city).isNotSameAs(before);
  }

  @Test
  void keepsTheCityWhenTheChosenFileCannotBeRead() {
    game.prompts.fileToOpen = Optional.of(file(ABSENT));
    Micropolis before = game.city;
    game.files.load();

    assertThat(game.city).isSameAs(before);
  }

  @Test
  void saysThatAForeignFileIsNotACity() throws IOException {
    game.prompts.fileToOpen = Optional.of(Files.writeString(file(OTHER).toPath(), "x").toFile());
    game.files.load();

    assertThat(game.prompts.errors).containsExactly(message("main.error_not_a_city", file(OTHER)));
  }

  @Test
  void saysThatAMissingFileCannotBeOpened() {
    game.prompts.fileToOpen = Optional.of(file(ABSENT));
    game.files.load();

    assertThat(game.prompts.errors).containsExactly(message("main.error_open_city", file(ABSENT)));
  }

  @Test
  void saysThatAFileCannotBeSaved() {
    game.prompts.fileToSave = Optional.of(file("missing/town.cty"));
    game.files.saveAs();

    assertThat(game.prompts.errors)
        .containsExactly(message("main.error_save_city", file("missing/town.cty")));
  }

  private static String message(String key, File file) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), file.getName());
  }

  @Test
  void forgetsARecentCityThatCannotBeOpened() {
    game.settings.addRecentCity(file(ABSENT).getPath());
    game.files.openRecent(file(ABSENT));

    assertThat(game.settings.getRecentCities()).isEmpty();
  }

  @Test
  void aNewCityIsUnnamed() {
    savedCity();
    game.files.started(game.city, Optional.empty());

    assertThat(game.shownCaption)
        .isEqualTo(GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  @Test
  void forgetsAllRecentCities() {
    savedCity();
    game.recent.clear();

    assertThat(game.settings.getRecentCities()).isEmpty();
  }

  private File otherCity() throws IOException {
    return Files.writeString(dir.resolve(OTHER), OTHER_CONTENT).toFile();
  }

  @Test
  void asksForTheFileThatExistsOnlyWithTheExtension() throws IOException {
    otherCity();
    game.prompts.fileToSave = Optional.of(file("other"));
    game.files.saveAs();

    assertThat(game.prompts.shown).containsExactly("replace other.cty?");
  }

  @Test
  void keepsTheExistingFileWhenReplacingIsDeclined() throws IOException {
    game.prompts.fileToSave = Optional.of(otherCity());
    game.files.saveAs();

    assertThat(file(OTHER)).hasContent(OTHER_CONTENT);
  }

  @Test
  void isNotSavedWhenReplacingIsDeclined() throws IOException {
    game.prompts.fileToSave = Optional.of(otherCity());

    assertThat(game.files.saveAs()).isFalse();
  }

  @Test
  void replacesTheExistingFileWhenThePlayerConfirms() throws IOException {
    game.prompts.fileToSave = Optional.of(otherCity());
    game.prompts.replaceConfirmed = true;
    game.files.saveAs();

    assertThat(file(OTHER)).content().isNotEqualTo(OTHER_CONTENT);
  }

  private File autosaved() {
    File saved = savedCity();
    game.prompts.autosaveToOpen = Optional.of(saved);
    return saved;
  }

  @Test
  void restoresAnAutosaveAsAnUnnamedCity() {
    autosaved();
    game.restore.choose();

    assertThat(game.shownCaption)
        .isEqualTo(GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  @Test
  void asksToSaveARestoredCityBeforeDiscardingIt() {
    autosaved();
    game.restore.choose();

    assertThat(game.files.mayDiscard()).isFalse();
  }

  @Test
  void doesNotListAnAutosaveAsRecentCity() {
    autosaved();
    game.recent.clear();
    game.restore.choose();

    assertThat(game.settings.getRecentCities()).isEmpty();
  }
}
