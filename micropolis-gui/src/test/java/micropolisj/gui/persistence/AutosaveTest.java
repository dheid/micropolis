package micropolisj.gui.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutosaveTest {
  private final MutableClock clock = new MutableClock();
  private final Micropolis city = new Micropolis(new Random(1));
  private final List<Runnable> writes = new ArrayList<>();
  private boolean enabled = true;
  @TempDir private Path dir;

  private final Autosave autosave =
      new Autosave(() -> new AutosaveFolder(dir), clock, writes::add, () -> city, () -> enabled);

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

    assertThat(dir.resolve("autosave-1.cty")).hasBinaryContent(CityStorage.toBytes(city));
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
  void startsTheIntervalAnewForAnotherCity() {
    clock.advance(Duration.ofMinutes(5));
    autosave.restart();
    autosave.cityChanged();

    assertThat(writes).isEmpty();
  }
}
