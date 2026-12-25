package micropolisj.presentation.client.score.reading;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ListCacheAgeTest {

  private static final String PATH = "a/all/everyone/summary.json";

  @TempDir private Path folder;

  private final SteppingClock clock = new SteppingClock();

  private ListCache cache;

  @BeforeEach
  void keepOne() {
    cache = new ListCache(folder, clock, 1000);
    cache.keep(PATH, new byte[1]);
  }

  @Test
  void showsACopyOfFourteenDays() {
    clock.pass(Duration.ofDays(14));

    assertThat(cache.read(PATH)).isPresent();
  }

  @Test
  void keepsNoCopyThatIsOlderThanFourteenDays() {
    clock.pass(Duration.ofDays(14).plusSeconds(1));
    Optional<KeptFile> shown = cache.read(PATH);

    assertThat(folder.resolve(PATH)).matches(file -> shown.isEmpty()).doesNotExist();
  }

  @Test
  void dropsOldCopiesOfOtherListsToo() {
    clock.pass(Duration.ofDays(15));
    cache.keep("b/summary.json", new byte[1]);

    assertThat(folder.resolve(PATH)).doesNotExist();
  }
}
