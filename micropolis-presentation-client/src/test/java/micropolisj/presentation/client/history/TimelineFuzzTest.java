package micropolisj.presentation.client.history;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Timeline files are untrusted input: whatever they contain, reading either succeeds or fails with
 * an {@link IOException}. Runs the seeds as regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class TimelineFuzzTest {

  private static final byte[] CITY = {1, 2, 3};

  @TempDir private Path dir;

  static Stream<Arguments> timelines() throws IOException {
    Path file = Files.createTempFile("timeline", null);
    CityTimeline timeline = new CityTimeline();
    timeline.record(Moments.year(0));
    TimelineFile.write(timeline, CITY, file);
    byte[] saved = Files.readAllBytes(file);
    Files.delete(file);
    byte[] zeros = saved.clone();
    for (int i = 38; i < zeros.length; i++) {
      zeros[i] = 0;
    }
    return Stream.of(saved, zeros, TimelineFileTest.writtenBeforeTheVisits())
        .map(bytes -> Arguments.of((Object) bytes));
  }

  @MethodSource("timelines")
  @FuzzTest(maxDuration = "5m")
  void readsOrRejectsAnyFile(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("fuzzed.cty.history"), content);
    Optional<CityTimeline> read;
    try {
      read = TimelineFile.read(CITY, file);
    } catch (IOException rejected) {
      return;
    }
    read.ifPresent(timeline -> timeline.record(Moments.year(48)));
  }
}
