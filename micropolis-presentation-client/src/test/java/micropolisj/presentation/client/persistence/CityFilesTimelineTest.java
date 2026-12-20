package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.history.PlayedHistory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFilesTimelineTest {

  private static final String TOWN = "town.cty";

  @TempDir private Path dir;

  private CityFilesFixture savedAs(String name) {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getTimelines().stepped();
    game.getPrompts().setFileToSave(Optional.of(game.file(name)));
    game.getFiles().saveAs();
    return game;
  }

  @Test
  void savingKeepsTheTimelineNextToTheCity() {
    savedAs(TOWN);

    assertThat(PlayedHistory.timelineOf(dir.resolve(TOWN))).exists();
  }

  @Test
  void openingACityTakesUpItsTimeline() throws IOException {
    savedAs(TOWN);
    CityFilesFixture later = new CityFilesFixture(dir);

    later.getFiles().openRecent(later.file(TOWN));

    assertThat(later.getTimelines().travel().getTimeline().isEmpty()).isFalse();
  }
}
