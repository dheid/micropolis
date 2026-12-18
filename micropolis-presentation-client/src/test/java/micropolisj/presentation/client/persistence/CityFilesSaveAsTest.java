package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFilesSaveAsTest {
  private static final String LATER = "later.cty";

  @TempDir private Path dir;

  @Test
  void asksForAFileWhenSavingAnUnnamedCity() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(game.file("new.cty")));

    assertThat(game.getFiles().save()).isCompletedWithValue(true);
  }

  @Test
  void saveAsWritesTheChosenFile() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(game.file("new")));

    game.getFiles().saveAs();

    assertThat(game.file("new.cty")).exists();
  }

  @Test
  void saveAsReportsNothingSavedWhenNoFileIsChosen() {
    CityFilesFixture game = new CityFilesFixture(dir);

    assertThat(game.getFiles().saveAs()).isCompletedWithValue(false);
  }

  @Test
  void saveAsKeepsAnExistingFileWhenReplacingIsDeclined() throws Exception {
    CityFilesFixture game = new CityFilesFixture(dir);
    CityFilesFixture.writeCity(game.file("taken.cty"), game.getSecond());
    game.getPrompts().setFileToSave(Optional.of(game.file("taken.cty")));
    game.getPrompts().setReplaceConfirmed(false);

    assertThat(game.getFiles().saveAs()).isCompletedWithValue(false);
  }

  @Test
  void saveAsShowsAnErrorWhenWritingFails() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(dir.resolve("missing/x.cty").toFile()));

    game.getFiles().saveAs();

    assertThat(game.getPrompts().getErrors()).hasSize(1);
  }

  @Test
  void saveAsWritesNothingBeforeThePlayerHasChosen() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(game.file(LATER)));
    game.getPrompts().setAnswered(new CompletableFuture<>());

    game.getFiles().saveAs();

    assertThat(game.file(LATER)).doesNotExist();
  }

  @Test
  void saveAsWritesTheFileOnceThePlayerHasChosen() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(game.file(LATER)));
    CompletableFuture<Boolean> chosen = new CompletableFuture<>();
    game.getPrompts().setAnswered(chosen);
    game.getFiles().saveAs();

    chosen.complete(true);

    assertThat(game.file(LATER)).exists();
  }
}
