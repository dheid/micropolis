package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.setting.LastCity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Whether the game starts with the dialog or with the city played last. */
class ResumeLastCityTest {
  private final GameFixture game = new GameFixture();
  private final List<String> dialogs = new ArrayList<>();
  private final LastCity lastCity = new LastCity(game.getSettings(), game.getFiles()::openRecent);

  @TempDir private Path dir;

  private void resume() {
    lastCity.resumeOr(() -> dialogs.add("new city"));
  }

  private void savedCity() throws IOException {
    File file = dir.resolve("town.cty").toFile();
    AtomicFile.write(file.toPath(), game.city().getStorage()::save);
    game.getSettings().addRecentCity(file.getPath());
  }

  private void resumeWanted() {
    game.getSettings().setOptions(game.getSettings().getOptions().withResumeLastCity(true));
  }

  @Test
  void asksByDefault() throws IOException {
    savedCity();

    resume();

    assertThat(dialogs).hasSize(1);
  }

  @Test
  void opensTheLastCityWithoutAskingIfWanted() throws IOException {
    savedCity();
    resumeWanted();

    resume();

    assertThat(dialogs).isEmpty();
  }

  @Test
  void showsTheOpenedCity() throws IOException {
    savedCity();
    resumeWanted();

    resume();

    assertThat(game.getShownCaption()).contains("town");
  }

  @Test
  void asksIfThereIsNoLastCity() {
    resumeWanted();

    resume();

    assertThat(dialogs).hasSize(1);
  }

  @Test
  void asksIfTheLastCityIsMissing() {
    game.getSettings().addRecentCity(dir.resolve("gone.cty").toString());
    resumeWanted();

    resume();

    assertThat(dialogs).hasSize(1);
  }

  @Test
  void tellsThePlayerThatTheLastCityIsMissing() {
    game.getSettings().addRecentCity(dir.resolve("gone.cty").toString());
    resumeWanted();

    resume();

    assertThat(game.getPrompts().getErrors()).hasSize(1);
  }
}
