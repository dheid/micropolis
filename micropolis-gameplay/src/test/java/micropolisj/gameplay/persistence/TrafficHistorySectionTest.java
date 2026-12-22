package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.IntStream;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class TrafficHistorySectionTest {

  private static final int LENGTH = 240;

  private static History traffic(int offset) {
    History history = new History();
    Arrays.setAll(history.getTraffic(), i -> (i + offset) % 256);
    return history;
  }

  private static byte[] saved(History history) {
    return CityFile.toBytes(ExampleCity.VALUES, history, new char[HEIGHT][WIDTH], (x, y) -> false);
  }

  private static History read(byte[] file) throws IOException {
    return read(file, new History());
  }

  private static History read(byte[] file, History history) throws IOException {
    CityFile.read(new ByteArrayInputStream(file), new char[HEIGHT][WIDTH], history);
    return history;
  }

  private static byte[] withTraffic(byte[] content) throws IOException {
    return SectionedCity.sectioned(1, SectionedCity.section("TRAF", content.length, content));
  }

  @Test
  void readsBackTheTrafficHistoryItWrites() throws IOException {
    assertThat(read(saved(traffic(100))).getTraffic()).isEqualTo(traffic(100).getTraffic());
  }

  @Test
  void writesNoSectionForAnEmptyTrafficHistory() {
    assertThat(new String(saved(new History()), US_ASCII)).doesNotContain("TRAF");
  }

  @Test
  void clearsTheTrafficHistoryOfAFileWithoutTheSection() throws IOException {
    assertThat(read(SectionedCity.classicBytes(), traffic(5)).getTraffic()).containsOnly(0);
  }

  @Test
  void rejectsASectionShorterThanTheSeries() {
    assertThatThrownBy(() -> read(withTraffic(new byte[100])))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("traffic");
  }

  @Test
  void readsTheFirstValuesOfALongerSection() throws IOException {
    byte[] content = new byte[300];
    IntStream.range(0, content.length).forEach(i -> content[i] = (byte) (i + 1));

    assertThat(read(withTraffic(content)).getTraffic())
        .containsExactly(IntStream.rangeClosed(1, LENGTH).map(i -> i % 256).toArray());
  }
}
