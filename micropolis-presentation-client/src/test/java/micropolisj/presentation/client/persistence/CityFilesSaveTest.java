package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.prompt.SaveChoice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFilesSaveTest {
  @TempDir private Path dir;

  @Test
  void mayDiscardACleanCityWithoutAsking() {
    CityFilesFixture game = new CityFilesFixture(dir);

    assertThat(game.getFiles().mayDiscard()).isCompletedWithValue(true);
  }

  @Test
  void mayNotDiscardWhenTheQuestionIsCancelled() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.CANCEL);

    assertThat(game.getFiles().mayDiscard()).isCompletedWithValue(false);
  }

  @Test
  void mayDiscardWhenTheChangesAreDropped() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.DISCARD);

    assertThat(game.getFiles().mayDiscard()).isCompletedWithValue(true);
  }

  @Test
  void savesTheChangesWhenAskedTo() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.SAVE);
    game.getFiles().started(game.getFirst(), CityOrigin.ofFile(game.file("s.cty")));

    assertThat(game.getFiles().mayDiscard()).isCompletedWithValue(true);
  }

  @Test
  void savesToTheFileTheCityCameFrom() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getFiles().started(game.getFirst(), CityOrigin.ofFile(game.file("a.cty")));

    game.getFiles().save();

    assertThat(game.file("a.cty")).exists();
  }

  @Test
  void saveReportsAFailureWhenWritingFails() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getFiles()
        .started(game.getFirst(), CityOrigin.ofFile(dir.resolve("missing/x.cty").toFile()));

    assertThat(game.getFiles().save()).isCompletedWithValue(false);
  }

  @Test
  void mayDiscardAnswersOnlyOnceThePlayerHasDecided() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();
    game.getPrompts().setAnswered(new CompletableFuture<>());

    assertThat(game.getFiles().mayDiscard()).isNotDone();
  }

  @Test
  void keepsTheGamePausedUntilThePlayerHasDecided() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();
    game.getPrompts().setAnswered(new CompletableFuture<>());

    game.getFiles().mayDiscard();

    assertThat(game.getPause().getEvents()).containsExactly(RunningPause.PAUSED);
  }
}
