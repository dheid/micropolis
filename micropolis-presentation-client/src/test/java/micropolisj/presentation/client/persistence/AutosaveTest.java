package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutosaveTest {
  private final MutableClock clock = new MutableClock();
  private final City city = new City(new Random(1));
  private final List<Runnable> writes = new ArrayList<>();
  private boolean enabled = true;
  @TempDir private Path dir;

  private final List<Path> timelineFor = new ArrayList<>();
  private final Autosave autosave =
      new Autosave(
          () -> new AutosaveFolder(dir),
          clock,
          writes::add,
          city::getStorage,
          () -> timelineFor::add,
          () -> () -> {},
          () -> enabled);

  @Test
  void keepsTheTimelineNextToTheAutosave() {
    changeAfter(Duration.ofMinutes(5));

    writes.forEach(Runnable::run);

    assertThat(timelineFor).containsExactly(dir.resolve("autosave-1.cty"));
  }

  private void changeAfter(Duration wait) {
    clock.advance(wait);
    autosave.cityChanged();
  }

  @Test
  void waitsForTheInterval() {
    changeAfter(Duration.ofMinutes(4));

    assertThat(writes).isEmpty();
  }

  @Test
  void savesAChangedCityAfterTheInterval() {
    changeAfter(Duration.ofMinutes(5));
    writes.forEach(Runnable::run);

    assertThat(dir.resolve("autosave-1.cty")).hasBinaryContent(city.getStorage().toBytes());
  }

  @Test
  void waitsAgainAfterSaving() {
    changeAfter(Duration.ofMinutes(5));
    changeAfter(Duration.ofMinutes(4));

    assertThat(writes).hasSize(1);
  }

  @Test
  void savesNothingWhenSwitchedOff() {
    enabled = false;
    changeAfter(Duration.ofMinutes(5));

    assertThat(writes).isEmpty();
  }

  @Test
  void knowsThatNoAutosaveExistsYet() {
    assertThat(autosave.hasSaves()).isFalse();
  }

  @Test
  void knowsAWrittenAutosave() {
    changeAfter(Duration.ofMinutes(5));
    writes.forEach(Runnable::run);

    assertThat(autosave.hasSaves()).isTrue();
  }

  @Test
  void savesIntoItsFolder() {
    assertThat(autosave.directory()).isEqualTo(dir);
  }

  @Test
  void startsTheIntervalAnewForAnotherCity() {
    clock.advance(Duration.ofMinutes(5));
    autosave.restart();
    autosave.cityChanged();

    assertThat(writes).isEmpty();
  }
}
