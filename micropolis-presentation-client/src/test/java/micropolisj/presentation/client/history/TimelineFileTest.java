package micropolisj.presentation.client.history;

import static micropolisj.presentation.client.history.Moments.left;
import static micropolisj.presentation.client.history.Moments.year;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import micropolisj.gameplay.persistence.CityFileFormatException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TimelineFileTest {

  private static final byte[] CITY = {1, 2, 3};

  @TempDir private Path dir;

  private static CityTimeline twoBranches() {
    CityTimeline timeline = new CityTimeline();
    timeline.record(year(0));
    timeline.record(year(48));
    timeline.travelTo(timeline.current(), year(0), left(60));
    return timeline;
  }

  private Path written() throws IOException {
    Path file = dir.resolve("town.cty.history");
    TimelineFile.write(twoBranches(), CITY, file);
    return file;
  }

  @Test
  void keepsTheBranches() throws IOException {
    Path file = written();

    assertThat(TimelineFile.read(CITY, file).orElseThrow().branches())
        .isEqualTo(twoBranches().branches());
  }

  @Test
  void keepsWhichBranchIsPlayed() throws IOException {
    Path file = written();

    assertThat(TimelineFile.read(CITY, file).orElseThrow().current())
        .isEqualTo(twoBranches().current());
  }

  @Test
  void aCityWithoutTheFileHasNoTimeline() throws IOException {
    assertThat(TimelineFile.read(CITY, dir.resolve("none"))).isEmpty();
  }

  @Test
  void theTimelineOfAnotherCityIsLeftOut() throws IOException {
    Path file = written();

    assertThat(TimelineFile.read(new byte[] {4}, file)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 3, 30, 60, 200})
  void rejectsACutOffFile(int length) throws IOException {
    Path file = written();
    Files.write(file, Arrays.copyOf(Files.readAllBytes(file), length));

    assertThatExceptionOfType(CityFileFormatException.class)
        .isThrownBy(() -> TimelineFile.read(CITY, file));
  }
}
