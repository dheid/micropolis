package micropolisj.presentation.client.score.reading;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ListCacheTest {

  private static final String PATH = "a/all/everyone/summary.json";

  @TempDir private Path folder;

  private final SteppingClock clock = new SteppingClock();

  private ListCache cache(long maxBytes) {
    return new ListCache(folder, clock, maxBytes);
  }

  private ListCache cacheWith(String path) {
    ListCache cache = cache(1000);
    cache.keep(path, "a list".getBytes(US_ASCII));
    return cache;
  }

  @Test
  void givesBackWhatWasKeptAsItWasReceived() throws IOException {
    KeptFile kept = cacheWith(PATH).read(PATH).orElse(null);

    assertThat(kept).isNotNull().extracting(copy -> readText(copy)).isEqualTo("a list");
  }

  @Test
  void datesACopyWithTheTimeItWasRead() {
    assertThat(cacheWith(PATH).read(PATH)).map(KeptFile::readAt).hasValue(SteppingClock.START);
  }

  @Test
  void dropsTheOldestCopiesWhenThereIsNoRoom() {
    ListCache cache = cache(10);
    cache.keep("a/page-1.json", new byte[4]);
    clock.pass(Duration.ofMinutes(1));
    cache.keep("a/page-2.json", new byte[4]);
    clock.pass(Duration.ofMinutes(1));
    cache.keep("a/page-3.json", new byte[4]);

    assertThat(folder.resolve("a").toFile().list())
        .containsExactlyInAnyOrder("page-2.json", "page-3.json");
  }

  @Test
  void forgetsAFile() {
    ListCache cache = cacheWith(PATH);
    cache.forget(PATH, null);

    assertThat(folder.resolve(PATH)).doesNotExist();
  }

  @Test
  void forgetsThePagesThatAListHasNoLonger() {
    ListCache cache = cache(1000);
    cache.keep("a/page-1.json", new byte[1]);
    cache.keep("a/page-2.json", new byte[1]);
    cache.forgetPagesAfter("a", 1);

    assertThat(folder.resolve("a").toFile().list()).containsExactly("page-1.json");
  }

  @Test
  void takesNoPathThatLeavesItsFolder() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> cache(1000).keep("../summary.json", new byte[1]));
  }

  private static String readText(KeptFile copy) {
    try {
      return new String(copy.file().read(), US_ASCII);
    } catch (IOException e) {
      throw new AssertionError(e);
    }
  }
}
