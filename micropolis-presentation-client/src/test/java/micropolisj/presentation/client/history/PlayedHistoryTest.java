package micropolisj.presentation.client.history;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.KeptTimeline;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayedHistoryTest {

  private final AtomicReference<City> played = new AtomicReference<>(new City(new Random(1)));
  private final AtomicBoolean enabled = new AtomicBoolean(true);
  private final PlayedHistory history = new PlayedHistory(played::get, enabled::get, move -> {});

  @TempDir private Path dir;

  private Path savedCity() throws IOException {
    Path file = dir.resolve("town.cty");
    Files.write(file, played.get().getStorage().toBytes());
    history.saved(file);
    return file;
  }

  private static int moments(PlayedHistory of) {
    return of.travel().getTimeline().current().moments().size();
  }

  @Test
  void keepsTheMomentsOfThePlayedCity() {
    history.stepped();

    assertThat(moments(history)).isEqualTo(1);
  }

  @Test
  void keepsNothingWhileSwitchedOff() {
    enabled.set(false);

    history.stepped();
    history.disasterStarting();

    assertThat(moments(history)).isZero();
  }

  @Test
  void startsAnewForAnotherCity() {
    history.stepped();

    played.set(new City(new Random(2)));

    assertThat(moments(history)).isZero();
  }

  @Test
  void theTimelineComesBackWithTheCityFile() throws IOException {
    history.stepped();
    Path file = savedCity();
    PlayedHistory later = new PlayedHistory(played::get, enabled::get, move -> {});

    later.opened(file);

    assertThat(moments(later)).isEqualTo(1);
  }

  @Test
  void removesTheTimelineFileOfACityWithoutMoments() throws IOException {
    history.stepped();
    Path file = savedCity();
    played.set(new City(new Random(2)));

    savedCity();

    assertThat(KeptTimeline.fileOf(file)).doesNotExist();
  }

  @Test
  void setsAsideATimelineFileItCannotRead() throws IOException {
    Path file = savedCity();
    Files.write(KeptTimeline.fileOf(file), new byte[] {1, 2, 3});
    history.opened(file);

    savedCity();

    assertThat(dir.resolve("town.cty.history.unreadable")).hasBinaryContent(new byte[] {1, 2, 3});
  }

  @Test
  void keepsEarlierTimelineFilesItCouldNotRead() throws IOException {
    Path file = savedCity();
    Files.write(dir.resolve("town.cty.history.unreadable"), new byte[] {4});
    Files.write(KeptTimeline.fileOf(file), new byte[] {1, 2, 3});

    history.opened(file);

    assertThat(dir.resolve("town.cty.history.unreadable-2")).hasBinaryContent(new byte[] {1, 2, 3});
  }

  @Test
  void aDamagedTimelineFileStartsAnEmptyOne() throws IOException {
    Path file = savedCity();
    Files.write(KeptTimeline.fileOf(file), new byte[] {1, 2, 3});

    history.opened(file);

    assertThat(moments(history)).isZero();
  }
}
