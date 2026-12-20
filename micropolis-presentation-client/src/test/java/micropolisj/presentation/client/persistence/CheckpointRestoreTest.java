package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CheckpointRestoreTest {
  private final ScriptedConfirmation confirmation = new ScriptedConfirmation();
  @TempDir private Path dir;

  private Path kept() {
    return dir.resolve("kept").resolve("checkpoint.cty");
  }

  private CheckpointRestore restore(CityFilesFixture game) {
    return new CheckpointRestore(
        game.getFiles(),
        new Checkpoint(
            () -> dir.resolve("kept"),
            InstantSource.system(),
            Runnable::run,
            () -> game.getHost().city().getStorage(),
            () -> true),
        new CityReader(() -> new City(new Random(4))),
        game.getPrompts(),
        confirmation,
        game.getPause(),
        game.getChanges());
  }

  private void keepACity(CityFilesFixture game) throws IOException {
    Files.createDirectories(kept().getParent());
    Files.write(kept(), game.getSecond().getStorage().toBytes());
  }

  @Test
  void isNotPossibleWithoutACheckpoint() {
    assertThat(restore(new CityFilesFixture(dir)).isPossible()).isFalse();
  }

  @Test
  void isPossibleWithACheckpoint() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    keepACity(game);

    assertThat(restore(game).isPossible()).isTrue();
  }

  @Test
  void showsTheCheckpointOnceTheMayorConfirms() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    keepACity(game);
    restore(game).restore();

    assertThat(game.getHost().city()).isNotSameAs(game.getFirst());
  }

  @Test
  void keepsTheCityWhenTheMayorDeclines() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    keepACity(game);
    confirmation.setConfirmed(false);
    restore(game).restore();

    assertThat(game.getHost().city()).isSameAs(game.getFirst());
  }

  @Test
  void asksNothingWithoutACheckpoint() {
    restore(new CityFilesFixture(dir)).restore();

    assertThat(confirmation.getAsked()).isZero();
  }

  @Test
  void playsTheCheckpointAsAnUnsavedCity() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    keepACity(game);
    restore(game).restore();

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void reportsADamagedCheckpoint() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    Files.createDirectories(kept().getParent());
    Files.writeString(kept(), "not a city");
    restore(game).restore();

    assertThat(game.getPrompts().getErrors()).hasSize(1);
  }

  @Test
  void keepsTheCityWhenTheCheckpointIsDamaged() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    Files.createDirectories(kept().getParent());
    Files.writeString(kept(), "not a city");
    restore(game).restore();

    assertThat(game.getHost().city()).isSameAs(game.getFirst());
  }
}
