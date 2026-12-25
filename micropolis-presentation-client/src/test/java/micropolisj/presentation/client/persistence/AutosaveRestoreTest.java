package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.prompt.SaveChoice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutosaveRestoreTest {
  @TempDir private Path dir;

  private AutosaveRestore restore(CityFilesFixture game) {
    return new AutosaveRestore(
        game.getFiles(),
        new Autosave(
            () -> new AutosaveFolder(dir),
            InstantSource.system(),
            Runnable::run,
            () -> game.getHost().city().getStorage(),
            () -> cityFile -> {},
            () -> () -> {},
            () -> true),
        new CityReader(() -> new City(new Random(4)), game.getSeenRuns()),
        game.getPrompts(),
        game.getPause(),
        game.getChanges(),
        game.getTimelines());
  }

  @Test
  void isNotPossibleWithoutAutosaves() {
    CityFilesFixture game = new CityFilesFixture(dir);

    assertThat(restore(game).isPossible()).isFalse();
  }

  @Test
  void isPossibleWithAnAutosave() throws Exception {
    CityFilesFixture game = new CityFilesFixture(dir);
    AutosaveFixture.writeAutosave(dir, game.getSecond().getStorage().toBytes());

    assertThat(restore(game).isPossible()).isTrue();
  }

  @Test
  void showsTheChosenAutosave() throws Exception {
    CityFilesFixture game = new CityFilesFixture(dir);
    AutosaveFixture.writeAutosave(dir, game.getSecond().getStorage().toBytes());
    game.getPrompts().setAutosaveToOpen(Optional.of(dir.resolve("autosave-1.cty").toFile()));

    restore(game).choose();

    assertThat(game.getHost().city()).isNotSameAs(game.getFirst());
  }

  @Test
  void marksTheRestoredCityAsChanged() throws Exception {
    CityFilesFixture game = new CityFilesFixture(dir);
    AutosaveFixture.writeAutosave(dir, game.getSecond().getStorage().toBytes());
    game.getPrompts().setAutosaveToOpen(Optional.of(dir.resolve("autosave-1.cty").toFile()));

    restore(game).choose();

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void keepsTheCityWhenNoAutosaveIsChosen() {
    CityFilesFixture game = new CityFilesFixture(dir);

    restore(game).choose();

    assertThat(game.getHost().city()).isSameAs(game.getFirst());
  }

  @Test
  void keepsAnUnsavedCityWhenDiscardIsCancelled() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.CANCEL);

    restore(game).choose();

    assertThat(game.getHost().city()).isSameAs(game.getFirst());
  }
}
