package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.persistence.CityOrigin;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** New and restored cities and the recent ones. */
class CityStartTest {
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
  void aNewCityIsUnnamed() {
    savedCity();
    game.getFiles().started(game.city(), CityOrigin.unnamed());

    assertThat(game.getShownCaption())
        .isEqualTo(GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  @Test
  void forgetsAllRecentCities() {
    savedCity();
    new RecentCities(game.getSettings(), () -> {}).clear();

    assertThat(game.getSettings().getRecentCities()).isEmpty();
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

    assertThat(game.getFiles().mayDiscard()).isCompletedWithValue(false);
  }

  @Test
  void doesNotListAnAutosaveAsRecentCity() {
    autosaved();
    new RecentCities(game.getSettings(), () -> {}).clear();
    game.getRestore().choose();

    assertThat(game.getSettings().getRecentCities()).isEmpty();
  }
}
