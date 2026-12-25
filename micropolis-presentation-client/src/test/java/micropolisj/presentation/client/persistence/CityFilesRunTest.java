package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The cities that city files open without a run. */
class CityFilesRunTest {
  @TempDir private Path dir;

  @Test
  void aSampleCityHasNoRun() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setSampleToOpen(Optional.of(SampleCity.BERLIN));

    game.getFiles().getSamples().load();

    assertThat(game.getHost().city().getRun().getState()).isEmpty();
  }
}
