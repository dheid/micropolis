package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Optional;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import micropolisj.gui.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Opening city files. */
class CityOpeningTest {
  private static final String OTHER = "other.cty";
  private static final String ABSENT = "absent.cty";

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
  void opensTheChosenCity() {
    game.getPrompts().setFileToOpen(Optional.of(savedCity()));
    Micropolis before = game.city();
    game.getFiles().load();

    assertThat(game.city()).isNotSameAs(before);
  }

  @Test
  void keepsTheCityWhenTheChosenFileCannotBeRead() {
    game.getPrompts().setFileToOpen(Optional.of(file(ABSENT)));
    Micropolis before = game.city();
    game.getFiles().load();

    assertThat(game.city()).isSameAs(before);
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
    byte[] classic = Arrays.copyOf(CityStorage.toBytes(game.city()), CLASSIC_LENGTH);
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

  private static String message(String key, File file) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), file.getName());
  }

  @Test
  void forgetsARecentCityThatCannotBeOpened() {
    game.getSettings().addRecentCity(file(ABSENT).getPath());
    game.getFiles().openRecent(file(ABSENT));

    assertThat(game.getSettings().getRecentCities()).isEmpty();
  }
}
