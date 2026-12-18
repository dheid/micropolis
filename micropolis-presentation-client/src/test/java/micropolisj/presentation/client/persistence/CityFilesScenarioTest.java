package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFilesScenarioTest {
  @TempDir private Path dir;

  @Test
  void announcesTheScenarioAfterItsCityIsShown() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().getScenarios().open(() -> completedStage(Optional.of(Scenario.DULLSVILLE)));

    assertThat(game.getAnnounced()).singleElement().asString().contains("Dullsville");
  }

  @Test
  void announcesNothingWhenThePlayerPicksNoScenario() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().getScenarios().open(() -> completedStage(Optional.empty()));

    assertThat(game.getAnnounced()).isEmpty();
  }
}
