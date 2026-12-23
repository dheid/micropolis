package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFilesStartTest {
  @TempDir private Path dir;

  @Test
  void showsTheStartedCity() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().started(game.getSecond(), CityOrigin.unnamed());

    assertThat(game.getHost().city()).isSameAs(game.getSecond());
  }

  @Test
  void remembersTheFileOfAStartedCity() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().started(game.getSecond(), CityOrigin.ofFile(game.file("a.cty")));

    assertThat(game.getRecent().getRemembered()).containsExactly(game.file("a.cty").getPath());
  }

  @Test
  void namesTheStartedCityAfterItsFile() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().started(game.getSecond(), CityOrigin.ofFile(game.file("a.cty")));

    assertThat(game.getHost().getNames()).containsExactly("a");
  }

  @Test
  void leavesAStartedCityWithoutChanges() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getChanges().playerActed();

    game.getFiles().started(game.getSecond(), CityOrigin.unnamed());

    assertThat(game.getChanges().isDirty()).isFalse();
  }

  @Test
  void remembersNoFileForAnUnsavedStart() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().started(game.getSecond(), CityOrigin.unnamed());

    assertThat(game.getRecent().getRemembered()).isEmpty();
  }
}
