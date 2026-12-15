package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFilesSaveAsTest {
  @TempDir private Path dir;

  @Test
  void asksForAFileWhenSavingAnUnnamedCity() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(game.file("new.cty")));

    assertThat(game.getFiles().save()).isTrue();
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

    assertThat(game.getFiles().saveAs()).isFalse();
  }

  @Test
  void saveAsKeepsAnExistingFileWhenReplacingIsDeclined() throws Exception {
    CityFilesFixture game = new CityFilesFixture(dir);
    CityFilesFixture.writeCity(game.file("taken.cty"), game.getSecond());
    game.getPrompts().setFileToSave(Optional.of(game.file("taken.cty")));
    game.getPrompts().setReplaceConfirmed(false);

    assertThat(game.getFiles().saveAs()).isFalse();
  }

  @Test
  void saveAsShowsAnErrorWhenWritingFails() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setFileToSave(Optional.of(dir.resolve("missing/x.cty").toFile()));

    game.getFiles().saveAs();

    assertThat(game.getPrompts().getErrors()).hasSize(1);
  }
}
