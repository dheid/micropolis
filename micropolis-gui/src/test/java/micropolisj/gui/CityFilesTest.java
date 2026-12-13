package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Optional;
import micropolisj.engine.Micropolis;
import micropolisj.gui.prompt.SaveChoice;
import micropolisj.gui.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings("PMD.TooManyMethods") // one method per behavior
class CityFilesTest {
  private static final String OTHER = "other.cty";
  private static final String ABSENT = "absent.cty";
  private static final String OTHER_CONTENT = "another city";

  /** The length of a city in the classic layout. */
  private static final int CLASSIC_LENGTH = 27_120;

  /** The signature of the sections and a format version that no game reads yet. */
  private static final byte[] NEWER_FORMAT = {'S', 'E', 'C', 'T', 'I', 'O', 'N', 'S', 0, 99};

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
  void discardsAnUnchangedCityWithoutAsking() {
    game.getFiles().mayDiscard();

    assertThat(game.getPrompts().getShown()).isEmpty();
  }

  @Test
  void keepsAChangedCityWhenThePlayerCancels() {
    game.getChanges().playerActed();

    assertThat(game.getFiles().mayDiscard()).isFalse();
  }

  @Test
  void discardsAChangedCityWhenThePlayerSaysSo() {
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.DISCARD);

    assertThat(game.getFiles().mayDiscard()).isTrue();
  }

  @Test
  void keepsAChangedCityWhenSavingIsAbandoned() {
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.SAVE);

    assertThat(game.getFiles().mayDiscard()).isFalse();
  }

  @Test
  void opensTheChosenCity() {
    game.getPrompts().setFileToOpen(Optional.of(savedCity()));
    Micropolis before = game.getCity();
    game.getFiles().load();

    assertThat(game.getCity()).isNotSameAs(before);
  }

  @Test
  void keepsTheCityWhenTheChosenFileCannotBeRead() {
    game.getPrompts().setFileToOpen(Optional.of(file(ABSENT)));
    Micropolis before = game.getCity();
    game.getFiles().load();

    assertThat(game.getCity()).isSameAs(before);
  }

  @Test
  void saysThatAForeignFileIsNotACity() throws IOException {
    game.getPrompts()
        .setFileToOpen(Optional.of(Files.writeString(file(OTHER).toPath(), "x").toFile()));
    game.getFiles().load();

    assertThat(game.getPrompts().getErrors())
        .containsExactly(message("main.error_not_a_city", file(OTHER)));
  }

  @Test
  void saysThatACityOfANewerFormatNeedsANewerGame() throws IOException {
    byte[] classic = Arrays.copyOf(game.getCity().toBytes(), CLASSIC_LENGTH);
    byte[] newer = Arrays.copyOf(classic, CLASSIC_LENGTH + NEWER_FORMAT.length);
    System.arraycopy(NEWER_FORMAT, 0, newer, CLASSIC_LENGTH, NEWER_FORMAT.length);
    game.getPrompts().setFileToOpen(Optional.of(Files.write(file(OTHER).toPath(), newer).toFile()));
    game.getFiles().load();

    assertThat(game.getPrompts().getErrors())
        .containsExactly(message("main.error_newer_city", file(OTHER)));
  }

  @Test
  void saysThatAMissingFileCannotBeOpened() {
    game.getPrompts().setFileToOpen(Optional.of(file(ABSENT)));
    game.getFiles().load();

    assertThat(game.getPrompts().getErrors())
        .containsExactly(message("main.error_open_city", file(ABSENT)));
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

  @Test
  void forgetsARecentCityThatCannotBeOpened() {
    game.getSettings().addRecentCity(file(ABSENT).getPath());
    game.getFiles().openRecent(file(ABSENT));

    assertThat(game.getSettings().getRecentCities()).isEmpty();
  }

  @Test
  void aNewCityIsUnnamed() {
    savedCity();
    game.getFiles().started(game.getCity(), Optional.empty());

    assertThat(game.getShownCaption())
        .isEqualTo(GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  @Test
  void forgetsAllRecentCities() {
    savedCity();
    game.getRecent().clear();

    assertThat(game.getSettings().getRecentCities()).isEmpty();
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

    assertThat(game.getFiles().saveAs()).isFalse();
  }

  @Test
  void replacesTheExistingFileWhenThePlayerConfirms() throws IOException {
    game.getPrompts().setFileToSave(Optional.of(otherCity()));
    game.getPrompts().setReplaceConfirmed(true);
    game.getFiles().saveAs();

    assertThat(file(OTHER)).content().isNotEqualTo(OTHER_CONTENT);
  }

  private File autosaved() {
    File saved = savedCity();
    game.getPrompts().setAutosaveToOpen(Optional.of(saved));
    return saved;
  }

  @Test
  void restoresAnAutosaveAsAnUnnamedCity() {
    autosaved();
    game.getRestore().choose();

    assertThat(game.getShownCaption())
        .isEqualTo(GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  @Test
  void asksToSaveARestoredCityBeforeDiscardingIt() {
    autosaved();
    game.getRestore().choose();

    assertThat(game.getFiles().mayDiscard()).isFalse();
  }

  @Test
  void doesNotListAnAutosaveAsRecentCity() {
    autosaved();
    game.getRecent().clear();
    game.getRestore().choose();

    assertThat(game.getSettings().getRecentCities()).isEmpty();
  }
}
