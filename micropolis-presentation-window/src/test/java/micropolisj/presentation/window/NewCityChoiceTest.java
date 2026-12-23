package micropolisj.presentation.window;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.game.NewCityChoice;
import micropolisj.presentation.client.game.OfferedLesson;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NewCityChoiceTest {
  private final GameFixture game = new GameFixture();
  private final List<String> closed = new ArrayList<>();
  private final NewCityChoice choice =
      new NewCityChoice(
          game.getSettings(),
          game.getFiles(),
          game.getPrompts(),
          () -> completedStage(Optional.empty()),
          new OfferedLesson("lesson", () -> {}),
          () -> closed.add("closed"),
          /* firstStart= */ false);

  @Test
  void playingClosesTheDialog() {
    choice.play(game.city(), "Lakeview");

    assertThat(closed).hasSize(1);
  }

  @Test
  void playingPreselectsTheDifficultyNextTime() {
    game.city().getSettings().setGameLevel(2);
    choice.play(game.city(), "Lakeview");

    assertThat(game.getSettings().getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void openingASampleCityClosesTheDialog() {
    game.getPrompts().setSampleToOpen(Optional.of(SampleCity.RADIAL));

    choice.loadSample();

    assertThat(closed).hasSize(1);
  }

  @Test
  void staysOpenWhenNoSampleCityIsChosen() {
    choice.loadSample();

    assertThat(closed).isEmpty();
  }

  @Test
  void continuingAMissingCityKeepsTheDialogOpen() {
    game.getSettings().addRecentCity("gone.cty");

    choice.resume();

    assertThat(closed).isEmpty();
  }

  @Test
  void forgetsACityThatCannotBeContinued() {
    game.getSettings().addRecentCity("gone.cty");

    choice.resume();

    assertThat(game.getSettings().getRecentCities()).isEmpty();
  }

  @Test
  void continuingClosesTheDialog(@TempDir Path dir) throws IOException {
    File file = dir.resolve("town.cty").toFile();
    AtomicFile.write(file.toPath(), game.city().getStorage()::save);
    game.getSettings().addRecentCity(file.getPath());

    choice.resume();

    assertThat(closed).hasSize(1);
  }

  @Test
  void staysOpenWhenNoCityIsLoaded() {
    choice.load();

    assertThat(closed).isEmpty();
  }
}
